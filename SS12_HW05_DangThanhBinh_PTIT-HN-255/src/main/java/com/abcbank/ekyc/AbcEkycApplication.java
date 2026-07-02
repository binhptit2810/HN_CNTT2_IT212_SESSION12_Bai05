package com.abcbank.ekyc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy chính của hệ thống ABC Bank eKYC Onboarding.
 * Tích hợp tự động quét cấu hình và quét các thành phần trong package com.abcbank.ekyc.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@SpringBootApplication
public class AbcEkycApplication {

    public static void main(String[] args) {
        SpringApplication.run(AbcEkycApplication.class, args);
        System.out.println("=================================================");
        System.out.println("HỆ THỐNG ABC BANK EKYC ONBOARDING KHỞI CHẠY THÀNH CÔNG!");
        System.out.println("=================================================");
    }
}
