package com.example.demo.service;

import com.example.demo.model.Menu;
import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.repository.MenuRepository;
import com.example.demo.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final OrderRepository orderRepository;
    private final MenuRepository menuRepository;

    public RecommendationService(OrderRepository orderRepository, MenuRepository menuRepository) {
        this.orderRepository = orderRepository;
        this.menuRepository = menuRepository;
    }

    /**
     * 🍟 Item-based 协同过滤（余弦相似度版）
     * 根据历史订单构建菜品相似度矩阵
     * 推荐与目标菜相似度最高的其他菜（同餐厅）
     */
    public List<Menu> recommendItemBased(Long menuId) {
        Menu targetMenu = menuRepository.findById(menuId).orElse(null);
        if (targetMenu == null) return Collections.emptyList();

        List<Order> allOrders = orderRepository.findAll();
        if (allOrders.isEmpty()) return Collections.emptyList();

        // 1️⃣ 构建 菜品 → 出现于哪些订单 的映射
        Map<Long, Set<Long>> menuToOrders = new HashMap<>();
        for (Order order : allOrders) {
            for (OrderItem item : order.getItems()) {
                menuToOrders.computeIfAbsent(item.getMenu().getId(), k -> new HashSet<>()).add(order.getId());
            }
        }

        // 2️⃣ 计算共现次数矩阵
        Map<Long, Integer> coCount = new HashMap<>();
        Map<Long, Integer> itemCount = new HashMap<>();

        for (Map.Entry<Long, Set<Long>> entryA : menuToOrders.entrySet()) {
            Long idA = entryA.getKey();
            Set<Long> ordersA = entryA.getValue();
            itemCount.put(idA, ordersA.size()); // 每个菜被点的次数

            // 与其他菜共现统计
            for (Map.Entry<Long, Set<Long>> entryB : menuToOrders.entrySet()) {
                Long idB = entryB.getKey();
                if (idA.equals(idB)) continue;

                // 共现 = 两菜出现在相同订单的次数
                long common = ordersA.stream().filter(ordersB -> entryB.getValue().contains(ordersB)).count();
                if (common > 0) {
                    coCount.put(
                            idA * 1000000 + idB, // 用组合键 (A,B)
                            (int) common
                    );
                }
            }
        }

        // 3️⃣ 计算目标菜与其他菜的余弦相似度
        Map<Long, Double> similarityMap = new HashMap<>();
        for (Map.Entry<Long, Set<Long>> entryB : menuToOrders.entrySet()) {
            Long otherId = entryB.getKey();
            if (otherId.equals(menuId)) continue;

            int co = coCount.getOrDefault(menuId * 1000000 + otherId, 0);
            int countA = itemCount.getOrDefault(menuId, 1);
            int countB = itemCount.getOrDefault(otherId, 1);

            double sim = co / (Math.sqrt(countA * countB)); // ✅ 余弦相似度
            if (sim > 0) similarityMap.put(otherId, sim);
        }

        // 4️⃣ 排序取前5
        List<Long> topIds = similarityMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 5️⃣ 过滤同餐厅菜品
        List<Menu> recommended = menuRepository.findAllById(topIds).stream()
                .filter(m -> Objects.equals(
                        m.getRestaurant().getId(),
                        targetMenu.getRestaurant().getId()
                ))
                .collect(Collectors.toList());

        return recommended;
    }

    //    *  User-based 
    public List<Menu> recommendUserBased(Long userId, Long restaurantId) {

        // 1️⃣ 读取所有订单
        List<Order> allOrders = orderRepository.findAll();
        if (allOrders.isEmpty()) return Collections.emptyList();

        // 收集：用户 -> 点过的 menuId 集合
        Map<Long, Set<Long>> userToMenus = new HashMap<>();

        for (Order order : allOrders) {
            Long uid = (order.getUser() != null)
                    ? order.getUser().getId()
                    : null;

            // 过滤掉空用户（旧数据 username）
            if (uid == null) continue;

            userToMenus
                    .computeIfAbsent(uid, k -> new HashSet<>());

            for (OrderItem item : order.getItems()) {
                userToMenus.get(uid).add(item.getMenu().getId());
            }
        }

        // 如果当前用户没有任何点餐记录 → 无法推荐
        if (!userToMenus.containsKey(userId)) {
            return Collections.emptyList();
        }

        Set<Long> targetMenus = userToMenus.get(userId);

        // 2️⃣ 计算目标用户与其他用户的相似度（Jaccard）
        Map<Long, Double> similarity = new HashMap<>();

        for (Map.Entry<Long, Set<Long>> entry : userToMenus.entrySet()) {
            Long otherUser = entry.getKey();
            if (otherUser.equals(userId)) continue;

            Set<Long> menusOther = entry.getValue();

            // 交集
            long common = targetMenus.stream()
                    .filter(menusOther::contains)
                    .count();

            // 并集
            long total = targetMenus.size() + menusOther.size() - common;

            if (total > 0) {
                double sim = (double) common / total; // Jaccard similarity
                if (sim > 0) similarity.put(otherUser, sim);
            }
        }

        // 取最相似的前 5 名用户
        List<Long> topUsers = similarity.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        if (topUsers.isEmpty()) {
            return Collections.emptyList();
        }

        // 3️⃣ 获取这些相似用户在“当前餐厅”点过的菜品（去重）
        Set<Long> candidateMenus = new HashSet<>();

        for (Order order : allOrders) {
            Long uid = (order.getUser() != null) ? order.getUser().getId() : null;
            if (uid == null) continue;

            // 只取相似用户的订单
            if (!topUsers.contains(uid)) continue;

            // 只取当前餐厅
            if (!order.getRestaurant().getId().equals(restaurantId)) continue;

            for (OrderItem item : order.getItems()) {
                Long mid = item.getMenu().getId();

                // 排除目标用户已经吃过的
                if (!targetMenus.contains(mid)) {
                    candidateMenus.add(mid);
                }
            }
        }

        if (candidateMenus.isEmpty()) {
            return Collections.emptyList();
        }

        // 4️⃣ 查询菜单并返回前几个（最多 5 个）
        return menuRepository.findAllById(candidateMenus)
                .stream()
                .limit(5)
                .collect(Collectors.toList());
    }
   }