package com.example.demo.controller;

import com.example.demo.model.Revenue;
import com.example.demo.service.RevenueService;
import com.example.demo.repository.RevenueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

@RestController
@RequestMapping("/api/revenue")
public class RevenueController {

    @Autowired
    private RevenueRepository revenueRepository;

    @Autowired
    private RevenueService revenueService;   // ⭐ 必须注入，否则预测功能无法使用

    /**
     * ⭐ 获取某餐厅每日营业额
     */
    @GetMapping("/{restaurantId}/day")
    public Map<String, Double> getDayRevenue(@PathVariable Long restaurantId) {

        List<Revenue> list = revenueRepository.findByRestaurantIdOrderByDate(restaurantId);

        Map<String, Double> result = new LinkedHashMap<>();

        for (Revenue r : list) {
            result.put(r.getDate().toString(), r.getAmount());
        }

        return result;
    }

    /**
     * ⭐ 获取某餐厅月营业额
     */
    @GetMapping("/{restaurantId}/month")
    public Map<String, Double> getMonthRevenue(@PathVariable Long restaurantId) {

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
     * ⭐ 获取某餐厅周营业额
     */
    @GetMapping("/{restaurantId}/week")
    public Map<String, Double> getWeekRevenue(@PathVariable Long restaurantId) {

        List<Revenue> list = revenueRepository.findByRestaurantIdOrderByDate(restaurantId);
        WeekFields wf = WeekFields.ISO;

        Map<String, Double> result = new LinkedHashMap<>();

        for (Revenue r : list) {
            int year = r.getDate().getYear();
            int week = r.getDate().get(wf.weekOfWeekBasedYear());

            String key = year + "-W" + String.format("%02d", week);
            result.put(key, result.getOrDefault(key, 0.0) + r.getAmount());
        }

        return result;
    }

    /**
     * ⭐ 手动添加营业额
     */
    @PostMapping("/{restaurantId}")
    public Revenue addManualRevenue(
            @PathVariable Long restaurantId,
            @RequestBody Map<String, Object> body) {

        String dateStr = body.get("date").toString();
        Double amount = Double.valueOf(body.get("amount").toString());
        LocalDate date = LocalDate.parse(dateStr);

        Revenue revenue = revenueRepository
                .findByRestaurantIdAndDate(restaurantId, date)
                .orElse(new Revenue(restaurantId, date, 0.0));

        revenue.setAmount(revenue.getAmount() + amount);

        return revenueRepository.save(revenue);
    }

    /**
     * ⭐ 未来 7 天营业额预测
     * GET /api/revenue/{restaurantId}/forecast/day
     */
    @GetMapping("/{restaurantId}/forecast/day")
    public Map<String, Double> getForecastNext7Days(@PathVariable Long restaurantId) {
        return revenueService.predictNext7Days(restaurantId);
    }
}
