package com.abcbank.ekyc.exception;

import com.abcbank.ekyc.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Bộ xử lý ngoại lệ toàn cục (Global Exception Handler) được chuẩn hóa.
 * Chuyển đổi toàn bộ các ngoại lệ thành định dạng ErrorResponse DTO thống nhất.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Xử lý ngoại lệ lỗi nghiệp vụ hệ thống (CustomException).
     * 
     * @param ex Ngoại lệ nghiệp vụ ném ra từ Validator hoặc Service
     * @return ResponseEntity chứa ErrorResponse và HttpStatus 400 Bad Request
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(CustomException ex) {
        log.warn("[BUSINESS ERROR] Xảy ra lỗi nghiệp vụ. Mã lỗi: {}, Lý do: {}", ex.getErrorCode(), ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ex.getErrorCode())
                .errorReason(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Xử lý các lỗi Validation định dạng đầu vào.
     * Gom tất cả các lỗi thuộc tính thành một chuỗi thông điệp và trả về.
     * 
     * @param ex Ngoại lệ ném ra do lỗi validation @Valid
     * @return ResponseEntity chứa ErrorResponse và HttpStatus 400 Bad Request
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        log.warn("[VALIDATION ERROR] Dữ liệu Client gửi lên không hợp lệ");

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode("ERR_VALIDATION_FAILED")
                .errorReason(errors.toString()) // Chuyển map chi tiết lỗi thành chuỗi mô tả
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Bắt các ngoại lệ runtime hệ thống chung chưa được khai báo xử lý.
     * 
     * @param ex Ngoại lệ hệ thống chung
     * @return ResponseEntity chứa ErrorResponse và HttpStatus 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("[CRITICAL SYSTEM ERROR] Lỗi hệ thống nghiêm trọng: ", ex);

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .errorCode("ERR_INTERNAL_SYSTEM")
                .errorReason("Đã xảy ra lỗi hệ thống nghiêm trọng. Vui lòng liên hệ quản trị viên.")
                .timestamp(LocalDateTime.now())
                .build();

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
