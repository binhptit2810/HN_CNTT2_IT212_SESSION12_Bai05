package com.abcbank.ekyc.validation;

import com.abcbank.ekyc.exception.CustomException;
import com.abcbank.ekyc.repository.OnboardingSessionRepository;
import com.abcbank.ekyc.repository.TempCustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Base64;

/**
 * Cấu phần Validator chuyên biệt dùng để kiểm tra các quy tắc và ràng buộc nghiệp vụ (Business Rules).
 * Tách biệt hoàn toàn logic kiểm tra trùng lặp thông tin ra khỏi Service chính nhằm tuân thủ nguyên lý SRP.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Slf4j
@Component
public class OnboardingValidator {

    private final OnboardingSessionRepository onboardingSessionRepository;
    private final TempCustomerRepository tempCustomerRepository;

    /**
     * Khởi tạo Validator với các repository truy vấn thông tin.
     * 
     * @param onboardingSessionRepository Repository quản lý phiên
     * @param tempCustomerRepository Repository quản lý thông tin khách hàng tạm
     */
    @Autowired
    public OnboardingValidator(OnboardingSessionRepository onboardingSessionRepository,
                                 TempCustomerRepository tempCustomerRepository) {
        this.onboardingSessionRepository = onboardingSessionRepository;
        this.tempCustomerRepository = tempCustomerRepository;
    }

    /**
     * Kiểm tra toàn diện các quy tắc trùng lặp dữ liệu trước khi đăng ký tài khoản.
     * 
     * @param phone Số điện thoại của khách hàng
     * @param email Địa chỉ email của khách hàng
     * @param citizenId Số CCCD gắn chíp
     * @throws CustomException nếu có thông tin trùng lặp trong CSDL
     */
    public void validateRegistration(String phone, String email, String citizenId) {
        log.debug("[VALIDATING] Bắt đầu rà soát kiểm tra trùng lặp thông tin đăng ký...");

        // 1. Kiểm tra trùng số điện thoại
        if (onboardingSessionRepository.existsByPhoneNumber(phone)) {
            log.warn("[VALIDATION FAILURE] Phát hiện trùng lặp Số điện thoại: {}", phone);
            throw new CustomException("Số điện thoại đã được đăng ký trên hệ thống", "ERR_PHONE_EXIST");
        }

        // 2. Kiểm tra trùng địa chỉ email
        if (onboardingSessionRepository.existsByEmail(email)) {
            log.warn("[VALIDATION FAILURE] Phát hiện trùng lặp Email: {}", email);
            throw new CustomException("Địa chỉ email đã được sử dụng trên hệ thống", "ERR_EMAIL_EXIST");
        }

        // Mã hóa CCCD để đối chiếu trùng lặp (giả lập bảo mật dữ liệu)
        String encryptedCccd = Base64.getEncoder().encodeToString(citizenId.getBytes());

        // 3. Kiểm tra trùng số Căn cước công dân (CCCD)
        if (tempCustomerRepository.existsByRawCccdNumber(encryptedCccd)) {
            log.warn("[VALIDATION FAILURE] Phát hiện trùng lặp số Căn cước công dân (citizenId)");
            throw new CustomException("Số Căn cước công dân đã được đăng ký tài khoản trước đây", "ERR_CCCD_EXIST");
        }

        log.info("[VALIDATION SUCCESS] Kiểm tra trùng lặp thông tin hợp lệ. Không phát hiện đụng độ dữ liệu.");
    }
}
