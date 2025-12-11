package com.example.demo.controller;

import com.example.demo.model.Order;
import com.example.demo.model.OrderItem;
import com.example.demo.service.OrderService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:8081") // Vue 端口
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ✅ 创建订单（带 items 手动建立关联，防止 items 丢失）
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> createOrder(@RequestBody Order order) {
        try {
            System.out.println("✅ 接收到订单请求: " + order);

            // ⚠️ 必须为每个订单项设置父订单，否则 order_id 为空，无法保存
            if (order.getItems() != null) {
                order.getItems().forEach(item -> item.setOrder(order));
            }

            Order savedOrder = orderService.saveOrder(order);
            System.out.println("✅ 订单已保存: ID=" + savedOrder.getId() + "，菜品数=" +
                    (savedOrder.getItems() != null ? savedOrder.getItems().size() : 0));

            return ResponseEntity.ok(savedOrder);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "订单创建失败: " + e.getMessage()));
        }
    }

    
    @GetMapping("/user/{userId}")
    public List<Order> getOrdersByUserId(@PathVariable Long userId) {
        System.out.println("📦 查询顾客订单 userId=" + userId);
        return orderService.getOrdersByUserId(userId);
    }

    
    @GetMapping("/user/name/{username}")
    public List<Order> getOrdersByUsername(@PathVariable String username) {
        System.out.println("📦 按 username 查询顾客订单 username=" + username);
        return orderService.getOrdersByUsername(username);
    }

    // ✅ 餐厅订单查询
    @GetMapping("/restaurant/{restaurantId}")
    public List<Order> getOrdersByRestaurant(@PathVariable Long restaurantId) {
        System.out.println("📦 查询餐厅订单 restaurantId=" + restaurantId);
        return orderService.getOrdersByRestaurant(restaurantId);
    }

    // ✅ 餐厅完成订单
    @PostMapping("/{orderId}/restaurant/{restaurantId}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable Long orderId, @PathVariable Long restaurantId) {
        boolean success = orderService.completeOrderForRestaurant(orderId, restaurantId);
        if (success) {
            System.out.println("✅ 订单 " + orderId + " 已被餐厅 " + restaurantId + " 标记为完成");
            return ResponseEntity.ok(Map.of("message", "订单已完成"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "无法完成订单：非本餐厅订单"));
        }
    }

    // ✅ 查询全部订单项（后续协同过滤用）
    @GetMapping("/items")
    public List<OrderItem> getAllOrderItems() {
        return orderService.getAllOrderItems();
    }
}
