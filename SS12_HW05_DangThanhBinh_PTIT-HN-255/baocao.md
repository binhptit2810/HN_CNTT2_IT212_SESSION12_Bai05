# BÁO CÁO CẢI TIẾN HỆ THỐNG (IMPROVEMENT SUMMARY) - BÀI TẬP 05

**Dự án:** Phân hệ eKYC Onboarding - ABC Bank  
**Người thực hiện:** Đặng Thanh Bình  
**Lớp:** PTIT-HN-255  
**Cố vấn Review:** Antigravity AI Code Reviewer  

---

## 1. PHÂN TÍCH MÃ NGUỒN CŨ (CODE REVIEW & SMELL DETECTION)

Trước khi tiến hành Refactor, mã nguồn thô của `OnboardingServiceImpl` từ Bài tập 03 chứa một số "mùi code" (Code Smells) và điểm vi phạm các nguyên lý thiết kế SOLID như sau:

### 1.1 Các Code Smells phát hiện:
1.  **God Method (Phương thức ôm đồm):**
    *   Phương thức `registerAccount` thực hiện quá nhiều nhiệm vụ: Vừa tự mình kiểm định định dạng dữ liệu, vừa kiểm tra trùng lặp thông tin từ CSDL, vừa tự sinh các dữ liệu tài khoản ngân hàng, vừa thực hiện lưu trữ DB.
2.  **Hardcoded Validation (Kiểm tra cứng nhắc):**
    *   Tự viết các cấu trúc kiểm tra `if-else` thô sơ cho Số điện thoại để ném lỗi thay vì tận dụng và mở rộng hệ thống kiểm duyệt Bean Validation của Spring.
3.  **Bảo mật & Logging yếu kém:**
    *   Sử dụng lệnh in ra Console thô sơ `System.out.println` cho các thông báo quan trọng. Lệnh này không ghi vết được luồng lỗi, không có mức độ cảnh báo (Level) và làm giảm hiệu năng hệ thống trên môi trường sản xuất.
4.  **Xử lý ngoại lệ phân tán (Scattered Exception Handling):**
    *   Ném trực tiếp ngoại lệ `RuntimeException` thô hoặc ném lỗi phân tán tại nhiều điểm mà không được quy hoạch gom về một trung tâm quản lý ngoại lệ để trả ra JSON chuẩn.

### 1.2 Vi phạm nguyên lý thiết kế SOLID:
*   **Vi phạm Single Responsibility Principle (SRP - Đơn trách nhiệm):**
    *   `OnboardingServiceImpl` có nhiều hơn một lý do để thay đổi: Thay đổi khi nghiệp vụ đăng ký thay đổi, thay đổi khi định dạng/quy tắc so khớp trùng lặp (ví dụ đổi thuật toán mã hóa CCCD) thay đổi.
*   **Vi phạm Open/Closed Principle (OCP - Đóng/Mở):**
    *   Khi muốn bổ sung một quy tắc kiểm duyệt mới (ví dụ: kiểm tra Blacklist/PEP), ta buộc phải can thiệp sửa đổi trực tiếp vào thân hàm xử lý chính của `OnboardingServiceImpl`.

---

## 2. QUÁ TRÌNH TÁI CẤU TRÚC (REFACTORING PROCESS)

Để khắc phục các điểm hạn chế trên, chúng tôi đã cấu trúc lại hệ thống như sau:

1.  **Tách cấu phần Validator nghiệp vụ:**
    *   Tạo lớp [OnboardingValidator.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/Session12/SS12_HW05_DangThanhBinh_PTIT-HN-255/src/main/java/com/abcbank/ekyc/validation/OnboardingValidator.java) chịu trách nhiệm duy nhất là kiểm tra sự trùng lặp (SĐT, Email, CCCD) trước khi ghi nhận phiên. Giúp giải phóng Service khỏi các logic kiểm duyệt CSDL.
2.  **Định hình DTO báo lỗi thống nhất:**
    *   Thiết lập [ErrorResponse.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/Session12/SS12_HW05_DangThanhBinh_PTIT-HN-255/src/main/java/com/abcbank/ekyc/dto/response/ErrorResponse.java) để tất cả phản hồi lỗi khi ném ra đều chung một cấu trúc JSON đồng bộ.
3.  **Tối ưu hóa Exceptions Handler:**
    *   Nâng cấp [GlobalExceptionHandler.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/Session12/SS12_HW05_DangThanhBinh_PTIT-HN-255/src/main/java/com/abcbank/ekyc/exception/GlobalExceptionHandler.java) để gom tất cả lỗi về định dạng `ErrorResponse` chuẩn.
4.  **Bảo trì Service tinh gọn:**
    *   Lớp [OnboardingServiceImpl.java](file:///c:/Users/Dell/OneDrive/Documents/DuLieuCaNhan/IT212_AI/Session12/SS12_HW05_DangThanhBinh_PTIT-HN-255/src/main/java/com/abcbank/ekyc/service/impl/OnboardingServiceImpl.java) sau cải tiến chỉ làm nhiệm vụ điều phối luồng: Gọi Validator $\rightarrow$ Sinh số tài khoản $\rightarrow$ Mã hóa dữ liệu $\rightarrow$ Lưu Repository.
5.  **Logging nâng cao:**
    *   Tích hợp logging SLF4J với các level `@Slf4j` (`info`, `warn`, `error`, `debug`) để ghi vết chi tiết vòng đời của một request đăng ký.

---

## 3. BẢNG SO SÁNH TRƯỚC VÀ SAU KHI REFACTOR (BEFORE VS AFTER SUMMARY)

| Khía cạnh so sánh | Mã nguồn cũ (Trước Refactor) | Mã nguồn mới (Sau Refactor) | Cải tiến mang lại |
| :--- | :--- | :--- | :--- |
| **Trách nhiệm của Service Class** | Ôm đồm cả kiểm tra trùng dữ liệu, mã hóa và lưu trữ (God Class). | Chỉ điều phối luồng nghiệp vụ chính, các kiểm duyệt đẩy qua Validator. | **Đạt nguyên lý SRP**. Service ngắn gọn, dễ đọc và bảo trì tốt. |
| **Logic kiểm tra dữ liệu trùng** | Lẫn lộn chung trong Service impl, khó mở rộng khi có quy tắc mới. | Quy hoạch riêng vào class `OnboardingValidator` độc lập. | **Dễ bảo trì và mở rộng**. Có thể bổ sung check PEP/Blacklist vào Validator mà không sửa Service. |
| **Cơ chế ghi log** | Dùng `System.out.println` thủ công, thiếu dấu vết thời gian và cảnh báo. | Dùng log của **SLF4J** có phân cấp rõ ràng (`info`, `warn`, `error`). | **Chuẩn hóa log**. Hỗ trợ ghi nhật ký tập trung và debug sự cố hệ thống dễ dàng. |
| **Cấu trúc trả lỗi cho Client** | Lỗi định dạng phân tán dạng text hoặc map thô, thiếu nhất quán. | Trả về cấu trúc **`ErrorResponse DTO`** chuẩn hóa JSON đồng bộ. | **Cải thiện tích hợp Front-end**. Client dễ phân tích lỗi tự động để hiển thị UI. |
| **Độ tin cậy xử lý giao dịch** | Ném lỗi `RuntimeException` thô, dễ làm lộ stacktrace nhạy cảm ra ngoài Client. | Bắt toàn bộ lỗi qua `GlobalExceptionHandler`, đóng gói bảo mật. | **Tăng tính bảo mật thông tin**. Không bị lộ thông tin hạ tầng CSDL khi xảy ra lỗi. |
| **Khả năng viết Unit Test** | Khó viết unit test độc lập cho Service vì phụ thuộc cứng vào nhiều truy vấn. | Rất dễ mock các thành phần vì các lớp đã được phân tách rõ ràng. | **Tăng tỷ lệ phủ Test (Coverage)**. Dễ dàng mock logic validation riêng biệt. |
