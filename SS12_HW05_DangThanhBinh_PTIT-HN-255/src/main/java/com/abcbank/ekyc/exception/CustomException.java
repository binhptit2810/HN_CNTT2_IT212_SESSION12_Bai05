package com.abcbank.ekyc.exception;

import lombok.Getter;

/**
 * Lớp ngoại lệ tùy chỉnh phục vụ bắt lỗi nghiệp vụ đặc thù (Business Logic Errors) trong hệ thống eKYC.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@Getter
public class CustomException extends RuntimeException {

    /**
     * Mã lỗi nghiệp vụ hệ thống (ví dụ: ERR_EMAIL_EXIST, ERR_CCCD_EXIST)
     */
    private final String errorCode;

    /**
     * Khởi tạo ngoại lệ với thông điệp lỗi và mã lỗi đi kèm.
     * 
     * @param message Thông điệp lỗi chi tiết
     * @param errorCode Mã lỗi nghiệp vụ hệ thống
     */
    public CustomException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
