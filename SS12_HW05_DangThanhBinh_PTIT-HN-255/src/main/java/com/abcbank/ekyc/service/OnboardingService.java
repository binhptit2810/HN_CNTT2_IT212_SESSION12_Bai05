package com.abcbank.ekyc.service;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;

/**
 * Service Interface quy định các nghiệp vụ định danh khách hàng eKYC trực tuyến.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
public interface OnboardingService {

    /**
     * Thực hiện tiếp nhận thông tin và đăng ký mở tài khoản ban đầu cho Khách hàng.
     * Chạy các nghiệp vụ kiểm tra email, CCCD tồn tại, sinh ID/Số tài khoản ngẫu nhiên,
     * và khởi tạo trạng thái phiên ban đầu là PENDING.
     * 
     * @param request Dữ liệu yêu cầu đăng ký thông tin khách hàng từ Client
     * @return RegisterAccountResponse chứa thông tin phiên giao dịch eKYC và mã OTP
     */
    RegisterAccountResponse registerAccount(RegisterAccountRequest request);
}
