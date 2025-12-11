package com.example.demo.repository;

import com.example.demo.model.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    // ✅ 顾客个人留言（按时间倒序）
    List<Feedback> findByUsernameOrderByCreatedAtDesc(String username);

    // ✅ 餐厅留言（按时间倒序）
    List<Feedback> findByRestaurant_IdOrderByCreatedAtDesc(Long restaurantId);

    // ✅ 备用：全部留言（仅测试用）
    List<Feedback> findAllByOrderByCreatedAtDesc();
}
