package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.OnboardingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

/**
 * Repository cung cấp các phương thức truy vấn Cơ sở dữ liệu cho thực thể OnboardingSession.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@Repository
public interface OnboardingSessionRepository extends JpaRepository<OnboardingSession, UUID> {

    /**
     * Kiểm tra xem địa chỉ Email đăng ký đã tồn tại trong hệ thống onboarding chưa.
     * 
     * @param email Địa chỉ email cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại là false
     */
    boolean existsByEmail(String email);

    /**
     * Kiểm tra xem số điện thoại đăng ký đã tồn tại trong hệ thống onboarding chưa.
     * 
     * @param phoneNumber Số điện thoại cần kiểm tra
     * @return true nếu đã tồn tại, ngược lại là false
     */
    boolean existsByPhoneNumber(String phoneNumber);
}
