package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.dto.request.RegisterAccountRequest;
import com.abcbank.ekyc.dto.response.RegisterAccountResponse;
import com.abcbank.ekyc.entity.OnboardingSession;
import com.abcbank.ekyc.entity.TempCustomer;
import com.abcbank.ekyc.repository.OnboardingSessionRepository;
import com.abcbank.ekyc.repository.TempCustomerRepository;
import com.abcbank.ekyc.service.OnboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Base64;
import java.util.UUID;

/**
 * PHIÊN BẢN TRƯỚC REFACTOR (BEFORE REFACTOR)
 * 
 * Lớp này vi phạm nguyên lý SOLID (đặc biệt là SRP) do ôm đồm cả việc kiểm tra dữ liệu,
 * mã hóa dữ liệu nhạy cảm, sinh số tài khoản và lưu trữ cơ sở dữ liệu.
 * Không sử dụng logging chuyên nghiệp (dùng System.out.println) và xử lý ngoại lệ rải rác.
 */
@Service
public class OnboardingServiceImpl implements OnboardingService {

    @Autowired
    private OnboardingSessionRepository onboardingSessionRepository;

    @Autowired
    private TempCustomerRepository tempCustomerRepository;

    @Override
    @Transactional
    public RegisterAccountResponse registerAccount(RegisterAccountRequest request) {
        
        // VI PHẠM SRP: Tầng Service ôm cả logic validation trùng lặp dữ liệu và định dạng thô
        
        // 1. Kiểm tra định dạng số điện thoại thủ công
        if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
            throw new RuntimeException("Số điện thoại không được để trống");
        }
        
        // 2. Kiểm tra trùng SĐT trong CSDL
        if (onboardingSessionRepository.existsByPhoneNumber(request.getPhone())) {
            System.out.println("Lỗi: SĐT đã được sử dụng"); // VI PHẠM: Dùng System.out thay vì Logger
            throw new RuntimeException("Số điện thoại đã được đăng ký");
        }

        // 3. Kiểm tra trùng Email
        if (onboardingSessionRepository.existsByEmail(request.getEmail())) {
            System.out.println("Lỗi: Email đã được sử dụng");
            throw new RuntimeException("Email đã được sử dụng");
        }

        // 4. Mã hóa CCCD và kiểm tra trùng CCCD
        String encryptedCccd = Base64.getEncoder().encodeToString(request.getCitizenId().getBytes());
        if (tempCustomerRepository.existsByRawCccdNumber(encryptedCccd)) {
            System.out.println("Lỗi: CCCD đã được sử dụng");
            throw new RuntimeException("Số CCCD đã đăng ký trước đây");
        }

        // 5. Sinh ID và Số tài khoản ngân hàng trực tiếp trong Service
        UUID sessionId = UUID.randomUUID();
        String accountId = "ACC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String accountNumber = "99" + String.format("%08d", (long) (Math.random() * 100000000L));
        String generatedOtp = String.format("%06d", (int) (Math.random() * 1000000));

        // 6. Lưu dữ liệu trực tiếp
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

        TempCustomer tempCustomer = TempCustomer.builder()
                .sessionId(sessionId)
                .rawCccdNumber(encryptedCccd)
                .rawFullName(Base64.getEncoder().encodeToString(request.getFullName().getBytes()))
                .build();
        tempCustomerRepository.save(tempCustomer);

        System.out.println("Đăng ký thành công session: " + sessionId); // VI PHẠM LOGGING

        return RegisterAccountResponse.builder()
                .accountId(accountId)
                .accountNumber(accountNumber)
                .status("PENDING")
                .build();
    }
}
