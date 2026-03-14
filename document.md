# TÀI LIỆU YÊU CẦU NGHIỆP VỤ (BUSINESS REQUIREMENTS DOCUMENT - BRD)
## Dự án: Hệ thống Quản lý và Đặt lịch khám Bệnh viện (Hospital Appointment Booking System v3)

---

## 1. TỔNG QUAN DỰ ÁN (EXECUTIVE SUMMARY)

### 1.1. Mục tiêu kinh doanh
Số hóa và tối ưu quy trình đặt lịch khám bệnh, giảm thiểu thời gian chờ đợi tại cơ sở y tế. Nâng cao chất lượng dịch vụ chăm sóc khách hàng và hiệu suất làm việc của đội ngũ y bác sĩ, nhân viên quản lý thông qua một nền tảng quản lý tập trung.

### 1.2. Mục đích hệ thống
Xây dựng một ứng dụng web toàn diện cho phép:
- **Bệnh nhân:** Chủ động tạo hồ sơ, tìm kiếm bác sĩ/chuyên khoa, đặt lịch khám trực tuyến, thanh toán và quản lý lịch sử khám bệnh cá nhân/người thân.
- **Bác sĩ:** Quản lý lịch làm việc, tiếp nhận thông tin bệnh nhân, thực hiện khám bệnh và kê đơn thuốc (có hỗ trợ gửi qua email).
- **Nhân viên (Staff) / Quản trị viên (Admin):** Quản lý toàn bộ dữ liệu danh mục (khoa, bác sĩ, dịch vụ, thuốc), điều phối lịch khám, hỗ trợ check-in và xử lý các giao dịch thanh toán.

### 1.3. Phạm vi dự án
- **In-scope:** Quy trình đăng ký/đăng nhập, Đặt lịch khám, Check-in, Khám bệnh & Kê đơn, Thanh toán, Phân quyền người dùng, Gửi thông báo qua Email.
- **Out-of-scope:** Tích hợp máy móc xét nghiệm (LIS), Quản lý kho dược phức tạp, Quản lý bệnh án nội trú.

---

## 2. CÁC BÊN LIÊN QUAN VÀ VAI TRÒ (STAKEHOLDERS & USER ROLES)

| Vai trò (Role) | Mô tả & Quyền hạn chính |
|----------------|--------------------------|
| **PATIENT** (Bệnh nhân) | Người sử dụng dịch vụ y tế. Có thể quản lý hồ sơ bản thân và người phụ thuộc, tìm kiếm và đặt lịch khám, thanh toán, nhận đơn thuốc. |
| **DOCTOR** (Bác sĩ) | Người cung cấp dịch vụ y tế. Xem lịch hẹn khám hằng ngày, xem hồ sơ bệnh nhân, ghi nhận chẩn đoán và xuất đơn thuốc. |
| **STAFF** (Nhân viên) | Nhân viên lễ tân/CSKH. Theo dõi danh sách lịch hẹn, thực hiện thủ tục check-in (tiếp đón), xác nhận thanh toán tại quầy. |
| **ADMIN** (Quản trị viên) | Người quản lý hệ thống. Thiết lập danh mục khoa, phòng, bác sĩ, thiết lập lịch làm việc mẫu (schedules), quản lý danh sách thuốc. |

---

## 3. YÊU CẦU CHỨC NĂNG (FUNCTIONAL REQUIREMENTS)

### 3.1. Phân hệ Bệnh nhân (Patient Portal)
- **Quản lý Tài khoản & Hồ sơ:** Đăng kí/Đăng nhập. Quản lý hồ sơ y tế cá nhân và người phụ thuộc (Dependents).
- **Trải nghiệm Đặt lịch (Booking Flow):** Tìm kiếm khoa -> Chọn bác sĩ -> Chọn ngày & khung giờ trống -> Xác nhận thông tin -> Đặt lịch.
- **Thanh toán:** Thực hiện thanh toán trực tuyến hoặc chọn thanh toán tại quầy.
- **Quản lý lịch hẹn:** Xem danh sách lịch sắp đến, tra cứu lịch sử khám, hủy lịch hẹn (theo chính sách).
- **Đơn thuốc & Nhắc nhở:** Nhận đơn thuốc điện tử qua email, xem lại đơn thuốc trên hệ thống.

### 3.2. Phân hệ Bác sĩ (Doctor Portal)
- **Quản lý Lịch làm việc:** Xem danh sách bệnh nhân đã đặt lịch trong ngày/tuần.
- **Khám bệnh & Kê đơn:** Ghi nhận chẩn đoán bệnh. Tạo đơn thuốc (chọn thuốc từ danh mục hệ thống), ghi chú hướng dẫn sử dụng.
- **Phản hồi:** Đánh dấu hoàn tất phiên khám để tự động gửi kết quả / đơn thuốc tới email bệnh nhân.

### 3.3. Phân hệ Quản trị & Nhân viên (Admin/Staff Portal)
- **Quản lý Danh mục (Master Data):** Xây dựng quản lý Khoa bệnh (Departments), Bác sĩ (Doctors), Thuốc/Vật tư y tế (Medications).
- **Quản lý Lịch hẹn & Check-in:** Dashbroad theo dõi số lượng khám theo ngày. Màn hình thực hiện thủ tục Check-in cho bệnh nhân khi tới viện.
- **Quản lý Ca làm việc (Scheduling):** Thiết lập lịch làm việc cho từng bác sĩ (workDate, time slots, quota). Có tính năng tự động tạo (Auto-generate slots) cho các tuần tiếp theo.
- **Quản lý Thanh toán:** Xác nhận các giao dịch thanh toán tại quầy, đối soát giao dịch.

---

## 4. YÊU CẦU PHI CHỨC NĂNG (NON-FUNCTIONAL REQUIREMENTS)

1. **Hiệu suất (Performance):** Thời gian phản hồi API trung bình < 500ms. Có thể chịu tải từ 10,000 người dùng hệ thống đồng thời (tầng frontend).
2. **Bảo mật (Security):** Sử dụng cơ chế xác thực JWT (Access & Refresh tokens) qua Spring Security. Mật khẩu mã hóa (băm) an toàn.
3. **Tính khả dụng (Availability):** Kiến trúc tách biệt Frontend & Backend, đảm bảo uptime 99.9%.
4. **Trải nghiệm người dùng (UX/UI):** Thiết kế Responsive cho cả Mobile/Tablet/Desktop (áp dụng Ant Design 5). Giao diện tối giản, thân thiện, đồng nhất hệ thống lưới và màu sắc.
5. **Công nghệ cốt lõi:**
   - **Frontend:** Next.js 14 (App Router) + TypeScript
   - **Backend:** Spring Boot 3 + Java 17
   - **Database:** PostgreSQL 16 + Spring Data JPA / Hibernate

---

## 5. MÔ HÌNH DỮ LIỆU & KIẾN TRÚC HỆ THỐNG

### 5.1. Kiến trúc tổng quan
Hệ thống lấy API làm trung tâm (API-first design), giao tiếp bằng RESTful qua định dạng JSON.
- **Tầng Client:** Ứng dụng Next.js giao tiếp cổng 3000.
- **Tầng Server:** Spring Boot chịu trách nhiệm xử lý logic nghiệp vụ, bảo mật và kết nối DB tại cổng 8080.
- **Hệ thống ngoài:** Tích hợp dịch vụ Email (Spring Mail qua SMTP) để thông báo.

### 5.2. Sơ đồ Thực thể Nghiệp vụ (Entity Relationship Diagram)

```mermaid
erDiagram
    User ||--o{ PatientProfile : has
    User ||--o| Doctor : is
    Department ||--o{ Doctor : has
    Doctor ||--o{ DoctorSchedule : has
    DoctorSchedule ||--o{ AppointmentSlot : has
    PatientProfile ||--o{ Appointment : books
    Doctor ||--o{ Appointment : attends
    Department ||--o{ Appointment : in
    AppointmentSlot ||--o{ Appointment : fills
    Appointment ||--o| Payment : has
    Appointment ||--o| CheckIn : has
    Appointment ||--o| Prescription : results_in
    Prescription ||--o{ PrescriptionItem : contains
    Medication ||--o{ PrescriptionItem : references

    User { Long id PK }
    PatientProfile { Long id PK }
    Department { Long id PK }
    Doctor { Long id PK }
    DoctorSchedule { Long id PK }
    AppointmentSlot { Long id PK }
    Appointment { Long id PK }
    Payment { Long id PK }
    CheckIn { Long id PK }
    Medication { Long id PK }
    Prescription { Long id PK }
    PrescriptionItem { Long id PK }
```
*(Ghi chú BA: Cấu trúc chi tiết gồm các attributes như `UserStatus`, `Role`, `PaymentMethod`, `SlotStatus` đã được định nghĩa trong Data Dictionary).*

---

## 6. GIAO DIỆN NGƯỜI DÙNG & LUỒNG TRẢI NGHIỆM (UI/UX & USER FLOWS)

**Dành cho Bệnh nhân:**
- `/` - Trang chủ (Giới thiệu, Nổi bật)
- `/login`, `/register` - Đăng nhập / Đăng ký
- `/dashboard` - Tổng quan lịch hẹn sắp tới
- `/profile`, `/dependents` - Quản lý hồ sơ
- `/booking/[doctorId]` - Luồng Wizard Đặt khám (4 bước: Chọn Ngày -> Khung giờ -> Hồ sơ -> Xác nhận)
- `/appointments`, `/prescriptions` - Tra cứu lịch sử & đơn thuốc

**Dành cho Ban Quản lý (Admin/Staff):**
- `/admin/dashboard` - Bảng điều khiển, số liệu tổng quan
- `/admin/departments`, `/admin/doctors`, `/admin/medications` - Quản lý Danh mục
- `/admin/schedules` - Lịch làm việc tổng, điều chỉnh slot
- `/admin/appointments`, `/admin/checkin` - Theo dõi và tiếp đón bệnh nhân

**Dành cho Bác sĩ:**
- `/doctor/schedule` - Lịch khám bệnh nhân trong ca làm việc
- `/doctor/prescriptions/new/[appointmentId]` - Màn hình tạo chẩn đoán & đơn thuốc

---

## 7. LỘ TRÌNH TRIỂN KHAI (PROJECT MILESTONES & PHASES)

| Giai đoạn | Hạng mục công việc (Scope) | Chú thích |
|:---:|---|---|
| **Phase 1: Khởi tạo (Bootstrap)** | Thiết lập dự án Spring Boot, Next.js. Cấu hình DB, ERD, Security (JWT Auth), và Seed data cơ bản. | MVP nền tảng |
| **Phase 2: Xây dựng Backend Core** | Hoàn thiện các REST API quan trọng: Users, Patients, Departments, Doctors, Schedules, Bookings. | Nghiệp vụ cốt lõi |
| **Phase 3: Cổng Bệnh nhân (Frontend)** | Phát triển luồng cho bệnh nhân: Đăng nhập, Hồ sơ, Luồng Booking (Wizard), Xem lịch sử. | User-facing |
| **Phase 4: Cổng Quản lý & Tiếp đón** | Xây dựng màn hình Admin/Staff: Dashboard, Quản lý danh mục (CRUD), Lên lịch bác sĩ, Màn hình Check-in. | Vận hành |
| **Phase 5: Phân hệ Bác sĩ & Đơn thuốc** | Màn hình bác sĩ khám, quy trình tạo đơn thuốc, tích hợp gửi Email tự động. | Khám & Kê đơn |
| **Phase 6: Hoàn thiện & UAT** | Xử lý thanh toán nâng cao, tối ưu hiệu suất, kiểm thử UAT và sửa lỗi giao diện. | Testing & Lauch |

---

## 8. TIÊU CHÍ NGHIỆM THU (ACCEPTANCE CRITERIA)

**1. Kịch bản Bệnh nhân (Patient Flow):**
- Bệnh nhân có thể đăng nhập, chọn hồ sơ, duyệt chuyên khoa, chọn bác sĩ và một khung giờ trống.
- Hệ thống trừ đúng số lượng (quota) của Slot khi đặt lịch thành công.
- Bệnh nhân xem được chi tiết lịch hẹn, và có thể hủy khi trạng thái là PENDING.

**2. Kịch bản Quản trị / Tiếp đón (Admin / Staff Flow):**
- Admin phải có khả năng tạo bộ lịch rảnh (Generate slots) hàng loạt cho bác sĩ.
- Lễ tân (Staff) tìm kiếm được booking code của bệnh nhân, nhấn nút để chuyển trạng thái sang `CHECKED_IN`.
- Nhân viên chốt thanh toán đối với hình thức `PAY_AT_COUNTER`.

**3. Kịch bản Khám bệnh (Doctor Flow):**
- Bác sĩ đánh dấu hoàn tất khám (COMPLETED), lưu lại chẩn đoán.
- Bác sĩ kê được thuốc từ thư viện có sẵn, gửi email thông báo đơn thuốc tới địa chỉ của bệnh nhân, đảm bảo email chứa định dạng HTML báo cáo.

**4. Kịch bản Hệ thống:**
- Coverage Test (Unit tests Backend) duy trì từ 70% trở lên.
- Giao diện Frontend chạy không gặp lỗi khi kiểm tra với React Testing Library.

*(Tài liệu được cập nhật lần cuối theo phiên bản HMS v3)*
