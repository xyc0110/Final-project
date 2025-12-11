package com.example.demo.service;

import com.example.demo.model.Feedback;
import com.example.demo.model.User;
import com.example.demo.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    // ✅ 获取当前顾客的留言
    public List<Feedback> getFeedbackByUser(String username) {
        return feedbackRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    // ✅ 获取餐厅所有留言
    public List<Feedback> getFeedbackByRestaurantId(Long restaurantId) {
        return feedbackRepository.findByRestaurant_IdOrderByCreatedAtDesc(restaurantId);
    }

    // ✅ 添加留言（绑定餐厅 + 顾客）
    public Feedback addFeedback(String username, String content, User restaurant, User customer) {
        Feedback feedback = new Feedback();
        feedback.setUsername(username);
        feedback.setContent(content);
        feedback.setRestaurant(restaurant);
        feedback.setUser(customer);
        return feedbackRepository.save(feedback);
    }

    // ✅ 顾客删除自己的留言
    public boolean deleteFeedbackByUser(Long id, String username) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(id);
        if (feedbackOpt.isPresent()) {
            Feedback fb = feedbackOpt.get();
            if (fb.getUsername().equals(username)) {
                feedbackRepository.deleteById(id);
                System.out.println("✅ 用户 " + username + " 删除留言 ID=" + id);
                return true;
            } else {
                System.out.println("⚠️ 拒绝删除留言：非本人留言");
            }
        }
        return false;
    }

    // ✅ 餐厅删除属于自己的留言
    public boolean deleteFeedbackByRestaurant(Long feedbackId, Long restaurantId) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(feedbackId);
        if (feedbackOpt.isPresent()) {
            Feedback fb = feedbackOpt.get();
            if (fb.getRestaurant() != null && fb.getRestaurant().getId().equals(restaurantId)) {
                feedbackRepository.deleteById(feedbackId);
                System.out.println("✅ 餐厅 " + restaurantId + " 删除留言 ID=" + feedbackId);
                return true;
            }
        }
        return false;
    }
}
