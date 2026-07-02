package com.abcbank.ekyc.repository;

import com.abcbank.ekyc.entity.TempCustomer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

/**
 * Repository cung cấp các phương thức truy vấn Cơ sở dữ liệu cho thực thể TempCustomer.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@Repository
public interface TempCustomerRepository extends JpaRepository<TempCustomer, UUID> {

    /**
     * Kiểm tra xem Căn cước công dân (đã mã hóa) đã tồn tại trong bảng tạm eKYC chưa.
     * 
     * @param rawCccdNumber Số CCCD đã mã hóa AES-256
     * @return true nếu đã tồn tại, ngược lại là false
     */
    boolean existsByRawCccdNumber(String rawCccdNumber);
}
