package com.abcbank.ekyc.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Thực thể quản lý phiên đăng ký mở tài khoản (Onboarding Session).
 * Lưu giữ trạng thái và thông tin liên quan trong suốt quá trình eKYC.
 * 
 * @author Đội ngũ Kiến trúc ABC Bank
 * @version 1.0
 */
@Entity
@Table(name = "onboarding_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OnboardingSession {

    /**
     * ID phiên giao dịch định danh duy nhất (UUID v4)
     */
    @Id
    @Column(name = "session_id", updatable = false, nullable = false)
    private UUID sessionId;

    /**
     * Số điện thoại đăng ký của khách hàng
     */
    @Column(name = "phone_number", nullable = false, length = 15)
    private String phoneNumber;

    /**
     * Địa chỉ Email nhận thông tin kích hoạt
     */
    @Column(name = "email", length = 100)
    private String email;

    /**
     * ID tài khoản ngân hàng được sinh tự động
     */
    @Column(name = "account_id", length = 50)
    private String accountId;

    /**
     * Số tài khoản ngân hàng được cấp tự động
     */
    @Column(name = "account_number", length = 20)
    private String accountNumber;


    /**
     * Trạng thái hiện tại của phiên eKYC (ví dụ: INITIATED, OTP_VERIFIED, REJECTED)
     */
    @Column(name = "status", nullable = false, length = 30)
    private String status;

    /**
     * Mã số xác thực OTP gửi qua SMS (6 chữ số)
     */
    @Column(name = "otp_code", length = 6)
    private String otpCode;

    /**
     * Số lần nhập sai mã OTP trong phiên giao dịch
     */
    @Column(name = "otp_attempts")
    private Integer otpAttempts;

    /**
     * Địa chỉ IP của thiết bị gửi yêu cầu
     */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /**
     * Thông tin dòng máy và hệ điều hành của client
     */
    @Column(name = "device_info")
    private String deviceInfo;

    /**
     * Thời điểm khởi tạo phiên giao dịch
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời điểm cập nhật trạng thái phiên lần cuối
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Tự động thiết lập thời gian khi tạo mới bản ghi
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Tự động cập nhật thời gian khi chỉnh sửa bản ghi
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
