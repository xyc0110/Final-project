package com.example.demo.service;

import com.example.demo.model.Revenue;

import com.example.demo.repository.RevenueRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

@Service
public class RevenueService {

    private final RevenueRepository revenueRepository;

    public RevenueService(RevenueRepository revenueRepository) {
        this.revenueRepository = revenueRepository;
    }

    /**
     * ✅ 获取日营业额
     * 返回：{ "2025-01-15": 120000, "2025-01-16": 150000 }
     */
    public Map<String, Double> getDayRevenue(Long restaurantId) {

        List<Revenue> list = revenueRepository.findByRestaurantIdOrderByDate(restaurantId);

        Map<String, Double> result = new LinkedHashMap<>();

        for (Revenue r : list) {
            result.put(r.getDate().toString(), r.getAmount());
        }

        return result;
    }

    /**
     * ✅ 获取月营业额
     * 返回：{ "2025-01": 350000, "2025-02": 480000 }
     */
    public Map<String, Double> getMonthRevenue(Long restaurantId) {

        List<Revenue> list = revenueRepository.findByRestaurantIdOrderByDate(restaurantId);

        Map<String, Double> result = new LinkedHashMap<>();

        for (Revenue r : list) {

            String key = r.getDate().getYear() + "-" +
                    String.format("%02d", r.getDate().getMonthValue());

            result.put(key, result.getOrDefault(key, 0.0) + r.getAmount());
        }

        return result;
    }

    /**
     * ✅ 获取周营业额
     * 返回：{ "2025-W03": 120000, "2025-W04": 145000 }
     */
    

    public Map<String, Double> predictNext7Days(Long restaurantId) {

        List<Revenue> list = revenueRepository.findByRestaurantIdOrderByDate(restaurantId);
        Map<String, Double> result = new LinkedHashMap<>();

        // 少于两周的数据不预测
        if (list.size() < 14) {  
            return result;
        }

        // 构建 history 数组
        List<Double> history = new ArrayList<>();
        for (Revenue r : list) {
            history.add(r.getAmount());
        }

        LocalDate startDate = list.get(0).getDate();

        try {
            // ================================
            // 1. 构造 JSON
            // ================================
            Map<String, Object> payload = new HashMap<>();
            payload.put("history", history);
            payload.put("startDate", startDate.toString());
            payload.put("restaurantId", restaurantId);
            payload.put("window", 7);

            String jsonInput = new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValueAsString(payload);

            // ================================
            // 2. 调用 Python（使用环境变量传 JSON）
            // ================================
            ProcessBuilder pb = new ProcessBuilder(
                    "python",
                    "E:/python-model/rf_predict.py"
            );

            // 设置环境变量（最安全，不会破坏 JSON）
            Map<String, String> env = pb.environment();
            env.put("JSON_INPUT", jsonInput);

            pb.redirectErrorStream(true);
            Process process = pb.start();

            // ================================
            // 3. 接收 Python 输出
            // ================================
            Scanner sc = new Scanner(process.getInputStream());
            StringBuilder output = new StringBuilder();
            while (sc.hasNextLine()) {
                output.append(sc.nextLine()).append("\n");
            }
            sc.close();

            String pythonOutput = output.toString();
            System.out.println("📌 Python 返回内容：\n" + pythonOutput);

            // ================================
            // 4. Traceback 保护
            // ================================
            if (pythonOutput.startsWith("Traceback")) {
                System.err.println("❌ Python 执行出错，输出非 JSON，跳过预测");
                return result;
            }

            // ================================
            // 5. 解析 JSON
            // ================================
            Map<String, Object> pythonResult =
                    new com.fasterxml.jackson.databind.ObjectMapper()
                            .readValue(pythonOutput, Map.class);

            Map<String, Double> forecast =
                    (Map<String, Double>) pythonResult.get("forecast");

            return forecast;

        } catch (Exception e) {
            e.printStackTrace();
            return result;
        }
    }
}