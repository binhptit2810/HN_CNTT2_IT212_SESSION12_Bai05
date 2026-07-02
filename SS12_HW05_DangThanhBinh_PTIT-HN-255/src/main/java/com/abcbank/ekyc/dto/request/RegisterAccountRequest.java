package com.abcbank.ekyc.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Đối tượng chứa dữ liệu yêu cầu đăng ký thông tin mở tài khoản ban đầu qua phương thức điện tử (eKYC).
 * Áp dụng các quy tắc Validation kiểm soát định dạng dữ liệu đầu vào.
 * 
 * @author Đội ngũ Phát triển ABC Bank
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterAccountRequest {

    /**
     * Họ và tên đầy đủ của Khách hàng. Bắt buộc phải nhập và không được vượt quá 100 ký tự.
     */
    @NotBlank(message = "Họ và tên bắt buộc phải nhập")
    @Size(max = 100, message = "Họ và tên không được vượt quá 100 ký tự")
    private String fullName;

    /**
     * Số điện thoại liên hệ chính chủ của Khách hàng. Bắt buộc nhập và phải khớp với định dạng số điện thoại Việt Nam.
     */
    @NotBlank(message = "Số điện thoại bắt buộc phải nhập")
    @Pattern(regexp = "^(0|\\+84)[3|5|7|8|9][0-9]{8}$", message = "Số điện thoại di động không đúng định dạng viễn thông Việt Nam")
    private String phone;

    /**
     * Địa chỉ email nhận thông tin đăng nhập và hợp đồng điện tử. Bắt buộc nhập và phải đúng định dạng email.
     */
    @NotBlank(message = "Địa chỉ email bắt buộc phải nhập")
    @Email(message = "Địa chỉ email không đúng định dạng chuẩn (ví dụ: example@abcbank.com)")
    private String email;

    /**
     * Số Căn cước công dân gắn chíp. Bắt buộc nhập và phải chứa chính xác 12 chữ số.
     */
    @NotBlank(message = "Số Căn cước công dân (citizenId) bắt buộc phải nhập")
    @Pattern(regexp = "^[0-9]{12}$", message = "Số Căn cước công dân bắt buộc phải đúng định dạng 12 chữ số")
    private String citizenId;
}
