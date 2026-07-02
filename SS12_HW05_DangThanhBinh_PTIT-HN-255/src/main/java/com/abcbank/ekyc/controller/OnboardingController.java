package com.abcbank.ekyc.controller;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.ApiResponse;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;
import com.abcbank.ekyc.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller cung cấp các API giao tiếp cho luồng đăng ký tài khoản eKYC (Bản Refactored).
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Slf4j
@RestController
@RequestMapping("/api/accounts")
public class OnboardingController {

    private final OnboardingService onboardingService;

    /**
     * Khởi tạo Controller tích hợp dịch vụ Onboarding Service.
     * 
     * @param onboardingService Dịch vụ định danh eKYC xử lý nghiệp vụ
     */
    @Autowired
    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    /**
     * API tiếp nhận thông tin đăng ký mở tài khoản ngân hàng trực tuyến qua eKYC.
     * 
     * @param request Dữ liệu yêu cầu đăng ký mở tài khoản hợp lệ từ Client
     * @return ResponseEntity chứa ApiResponse chuẩn hóa và HTTP 201 Created
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterAccountResponse>> registerAccount(@Valid @RequestBody RegisterAccountRequest request) {
        log.info("[API REQUEST] Gọi POST /api/accounts/register từ khách hàng: {}", request.getFullName());
        
        // Gọi nghiệp vụ đăng ký tài khoản
        RegisterAccountResponse responseData = onboardingService.registerAccount(request);
        
        // Chuẩn hóa cấu trúc phản hồi bằng cách gói vào ApiResponse
        ApiResponse<RegisterAccountResponse> apiResponse = ApiResponse.<RegisterAccountResponse>builder()
                .status(HttpStatus.CREATED.value())
                .message("Khởi tạo đăng ký tài khoản thành công.")
                .data(responseData)
                .build();
        
        log.info("[API RESPONSE] Đăng ký thành công cho SĐT: {}", request.getPhone());
        return new ResponseEntity<>(apiResponse, HttpStatus.CREATED);
    }
}
