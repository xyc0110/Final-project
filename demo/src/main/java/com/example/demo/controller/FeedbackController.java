package com.example.demo.controller;

import com.example.demo.model.Feedback;
import com.example.demo.model.User;
import com.example.demo.service.FeedbackService;
import com.example.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "http://localhost:5173")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserService userService; // ✅ 新增依赖

    public FeedbackController(FeedbackService feedbackService, UserService userService) {
        this.feedbackService = feedbackService;
        this.userService = userService;
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<?> getFeedbackByUser(@PathVariable String username) {
        List<Feedback> feedbacks = feedbackService.getFeedbackByUser(username);
        return ResponseEntity.ok(feedbacks);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<?> getFeedbackByRestaurant(@PathVariable Long restaurantId) {
        List<Feedback> feedbacks = feedbackService.getFeedbackByRestaurantId(restaurantId);
        return ResponseEntity.ok(feedbacks);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addFeedback(@RequestBody Map<String, Object> body) {
        try {
            String username = (String) body.get("username");
            String content = (String) body.get("content");
            Long restaurantId = Long.parseLong(String.valueOf(body.get("restaurantId")));

            if (username == null || content == null || username.isEmpty() || content.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户名和留言内容不能为空"));
            }

            User restaurant = new User();
            restaurant.setId(restaurantId);

            // ✅ 通过 username 找出顾客对象
            User customer = userService.findByUsername(username);
            if (customer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "顾客用户不存在"));
            }

            feedbackService.addFeedback(username, content, restaurant, customer);
            return ResponseEntity.ok(Map.of("message", "留言成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "留言失败: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}/user/{username}")
    public ResponseEntity<?> deleteFeedbackByUser(
            @PathVariable Long id,
            @PathVariable String username) {
        boolean deleted = feedbackService.deleteFeedbackByUser(id, username);
        return deleted
                ? ResponseEntity.ok(Map.of("message", "留言删除成功"))
                : ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "无权删除此留言"));
    }

    @DeleteMapping("/{id}/restaurant/{restaurantId}")
    public ResponseEntity<?> deleteFeedbackByRestaurant(
            @PathVariable Long id,
            @PathVariable Long restaurantId) {
        boolean deleted = feedbackService.deleteFeedbackByRestaurant(id, restaurantId);
        return deleted
                ? ResponseEntity.ok(Map.of("message", "留言删除成功"))
                : ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "无权删除此留言"));
    }
}
