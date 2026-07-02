package com.abcbank.ekyc.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Thực thể lưu thông tin trích xuất OCR và xác nhận tạm thời của Khách hàng trước khi mở tài khoản chính thức.
 * Các thông tin cá nhân quan trọng bắt buộc phải được mã hóa trước khi lưu xuống Cơ sở dữ liệu.
 * 
 * @author Đội ngũ Kiến trúc ABC Bank
 * @version 1.0
 */
@Entity
@Table(name = "temp_customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TempCustomer {

    /**
     * ID bản ghi tự tăng duy nhất
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Khóa ngoại liên kết duy nhất với phiên giao dịch eKYC
     */
    @Column(name = "session_id", nullable = false, unique = true)
    private UUID sessionId;

    /**
     * Số CCCD đã được mã hóa AES-256
     */
    @Column(name = "raw_cccd_number", nullable = false, length = 255)
    private String rawCccdNumber;

    /**
     * Họ và tên đầy đủ khách hàng đã được mã hóa AES-256
     */
    @Column(name = "raw_full_name", nullable = false, length = 255)
    private String rawFullName;

    /**
     * Ngày tháng năm sinh trích xuất từ CCCD
     */
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /**
     * Giới tính
     */
    @Column(name = "gender", length = 10)
    private String gender;

    /**
     * Quê quán đăng ký trên CCCD
     */
    @Column(name = "origin_address")
    private String originAddress;

    /**
     * Địa chỉ thường trú đăng ký trên CCCD
     */
    @Column(name = "permanent_address")
    private String permanentAddress;

    /**
     * Địa chỉ liên hệ hiện tại của khách hàng
     */
    @Column(name = "current_address")
    private String currentAddress;

    /**
     * Ngày hết hạn hiệu lực của CCCD
     */
    @Column(name = "cccd_expiry_date")
    private LocalDate cccdExpiryDate;

    /**
     * Thời điểm hoàn tất xác minh OCR thông tin giấy tờ
     */
    @Column(name = "ocr_verified_at")
    private LocalDateTime ocrVerifiedAt;
}
