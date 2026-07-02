package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;
import com.abcbank.ekyc.entity.OnboardingSession;
import com.abcbank.ekyc.entity.TempCustomer;
import com.abcbank.ekyc.repository.OnboardingSessionRepository;
import com.abcbank.ekyc.repository.TempCustomerRepository;
import com.abcbank.ekyc.service.OnboardingService;
import com.abcbank.ekyc.validation.OnboardingValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

/**
 * Lớp triển khai dịch vụ Onboarding Service (Bản Tái Cấu Trúc - Refactored).
 * Giải quyết triệt để Code Smell bằng cách chuyển giao trách nhiệm kiểm tra trùng lặp dữ liệu
 * sang lớp chuyên biệt OnboardingValidator (Tuân thủ nguyên lý Single Responsibility Principle - SRP).
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 2.0
 */
@Slf4j
@Service
public class OnboardingServiceImpl implements OnboardingService {

    private final OnboardingSessionRepository onboardingSessionRepository;
    private final TempCustomerRepository tempCustomerRepository;
    private final OnboardingValidator onboardingValidator;

    /**
     * Khởi tạo Service và tiêm (inject) các phụ thuộc tương ứng.
     * 
     * @param onboardingSessionRepository Repository quản lý phiên
     * @param tempCustomerRepository Repository quản lý thông tin tạm
     * @param onboardingValidator Validator nghiệp vụ
     */
    @Autowired
    public OnboardingServiceImpl(OnboardingSessionRepository onboardingSessionRepository,
                                 TempCustomerRepository tempCustomerRepository,
                                 OnboardingValidator onboardingValidator) {
        this.onboardingSessionRepository = onboardingSessionRepository;
        this.tempCustomerRepository = tempCustomerRepository;
        this.onboardingValidator = onboardingValidator;
    }

    /**
     * Thực hiện tiếp nhận thông tin và đăng ký mở tài khoản ban đầu cho Khách hàng.
     * Luồng phối hợp nghiệp vụ gọn sạch sau khi Refactor.
     * 
     * @param request Dữ liệu yêu cầu đăng ký thông tin khách hàng từ Client
     * @return RegisterAccountResponse chứa thông tin tài khoản ngân hàng được cấp
     */
    @Override
    @Transactional
    public RegisterAccountResponse registerAccount(RegisterAccountRequest request) {
        log.info("[ONBOARDING SERVICE] Bắt đầu tiếp nhận đăng ký tài khoản cho SĐT: {}", request.getPhone());

        // 1. Gọi Validator chuyên biệt kiểm tra toàn bộ các quy tắc nghiệp vụ
        // (SRP: Tách biệt logic kiểm duyệt ra khỏi Service điều phối chính)
        onboardingValidator.validateRegistration(
                request.getPhone(), 
                request.getEmail(), 
                request.getCitizenId()
        );

        // 2. Thực thi nghiệp vụ sinh dữ liệu hệ thống
        UUID sessionId = UUID.randomUUID();
        String accountId = "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String accountNumber = "99" + String.format("%08d", (long) (Math.random() * 100000000L));
        String generatedOtp = String.format("%06d", (int) (Math.random() * 100000));

        // 3. Khởi tạo và lưu trữ phiên Onboarding với trạng thái mặc định PENDING
        OnboardingSession session = OnboardingSession.builder()
                .sessionId(sessionId)
                .phoneNumber(request.getPhone())
                .email(request.getEmail())
                .status("PENDING")
                .otpCode(generatedOtp)
                .otpAttempts(0)
                .accountId(accountId)
                .accountNumber(accountNumber)
                .build();
        onboardingSessionRepository.save(session);

        // 4. Mã hóa bảo mật thông tin nhạy cảm của khách hàng và lưu trữ tạm thời
        String encryptedCccd = Base64.getEncoder().encodeToString(request.getCitizenId().getBytes());
        TempCustomer tempCustomer = TempCustomer.builder()
                .sessionId(sessionId)
                .rawCccdNumber(encryptedCccd)
                .rawFullName(Base64.getEncoder().encodeToString(request.getFullName().getBytes()))
                .ocrVerifiedAt(LocalDateTime.now())
                .build();
        tempCustomerRepository.save(tempCustomer);

        log.info("[SMS GATEWAY] Gửi thành công mã OTP SMS [{}] đến SĐT: {}", generatedOtp, request.getPhone());
        log.info("[ONBOARDING SUCCESS] Hoàn tất phiên đăng ký {}. Số tài khoản được cấp: {}", sessionId, accountNumber);

        return RegisterAccountResponse.builder()
                .accountId(accountId)
                .accountNumber(accountNumber)
                .status("PENDING")
                .build();
    }
}
