package com.abcbank.ekyc.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Đối tượng DTO chuẩn hóa trả về khi có lỗi xảy ra trong toàn hệ thống (Error Response DTO).
 * Thống nhất cấu trúc thông tin lỗi gửi về cho Front-end.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse {

    /**
     * Mã trạng thái HTTP (Ví dụ: 400, 500)
     */
    private int status;

    /**
     * Mã định danh lỗi nghiệp vụ (Ví dụ: ERR_PHONE_EXIST, ERR_VALIDATION_FAILED)
     */
    private String errorCode;

    /**
     * Mô tả chi tiết nguyên nhân lỗi
     */
    private String errorReason;

    /**
     * Thời gian ghi nhận lỗi trên server
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
