package com.abcbank.ekyc.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * Lớp bọc phản hồi API chuẩn hóa (Standardized API Response Wrapper) cho toàn bộ hệ thống.
 * Đảm bảo tính đồng bộ của cấu trúc dữ liệu trả về cho Client ở cả luồng thành công và luồng lỗi.
 * 
 * @param <T> Kiểu dữ liệu của phần thân phản hồi (data payload)
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    /**
     * Mã phản hồi nội bộ hệ thống (Ví dụ: 200, 201 cho thành công, hoặc mã HttpStatus)
     */
    private int status;

    /**
     * Thông báo kết quả thực thi
     */
    private String message;

    /**
     * Dữ liệu phản hồi chính (Payload)
     */
    private T data;

    /**
     * Thời gian hệ thống ghi nhận phản hồi
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
