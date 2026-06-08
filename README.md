# 🏥 MediCore — Hệ thống Quản lý Phòng Khám

Ứng dụng REST API quản lý phòng khám y khoa được xây dựng bằng **Spring Boot**, hỗ trợ xác thực JWT, phân quyền theo vai trò (RBAC), và đầy đủ thao tác CRUD cho bệnh nhân, bác sĩ, lịch hẹn, thuốc và đơn thuốc.

---

## 📑 Mục lục

- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Cấu trúc dự án](#-cấu-trúc-dự-án)
- [Cài đặt & Chạy](#-cài-đặt--chạy)
- [Cấu hình](#-cấu-hình)
- [Cơ sở dữ liệu](#-cơ-sở-dữ-liệu)
- [Xác thực & Phân quyền](#-xác-thực--phân-quyền)
- [API Documentation](#-api-documentation)
  - [Authentication](#1-authentication--apiauth)
  - [Admin — Quản lý người dùng](#2-admin--quản-lý-người-dùng--apiadminusers)
  - [Patient — Bệnh nhân](#3-patient--bệnh-nhân--apipatients)
  - [Doctor — Bác sĩ](#4-doctor--bác-sĩ--apidoctors)
  - [Appointment — Lịch hẹn](#5-appointment--lịch-hẹn--apiappointments)
  - [Medicine — Thuốc](#6-medicine--thuốc--apimedicines)
  - [Prescription — Đơn thuốc](#7-prescription--đơn-thuốc--apiprescriptions)
- [Xử lý lỗi](#-xử-lý-lỗi)
- [Dữ liệu mẫu](#-dữ-liệu-mẫu)
- [Testing](#-testing)

---

## 🛠 Công nghệ sử dụng

| Công nghệ | Phiên bản | Mô tả |
|---|---|---|
| Java | 21 | Ngôn ngữ lập trình |
| Spring Boot | 4.0.6 | Framework chính |
| Spring Security | — | Xác thực & phân quyền |
| Spring Data JPA | — | ORM & truy vấn database |
| JWT (JJWT) | 0.12.6 | Token-based authentication |
| H2 Database | — | In-memory database |
| Lombok | — | Giảm boilerplate code |
| Gradle | 9.5.1 | Build tool |
| JUnit 5 + Mockito | — | Testing |
| Jacoco | — | Code coverage |

---

## 📁 Cấu trúc dự án

```
src/main/java/com/miniproject/
├── MiniProjectApplication.java              # Entry point
├── config/
│   ├── SecurityConfig.java                  # Cấu hình Spring Security
│   └── DataInitializer.java                 # Seed data
├── controller/
│   ├── AuthController.java                  # Đăng nhập, đăng xuất, refresh token
│   ├── AdminController.java                 # Quản lý user (lock/unlock/force-logout)
│   ├── PatientController.java               # CRUD bệnh nhân
│   ├── DoctorController.java                # CRUD bác sĩ
│   ├── AppointmentController.java           # Đặt lịch & xem lịch hẹn
│   ├── MedicineController.java              # CRUD thuốc
│   └── PrescriptionController.java          # Tạo đơn thuốc & xem lịch sử
├── dto/
│   ├── LoginRequest.java
│   ├── AuthResponse.java
│   ├── RefreshTokenRequest.java
│   ├── LogoutRequest.java
│   ├── PatientCreateRequest.java
│   ├── PatientUpdateRequest.java
│   ├── DoctorCreateRequest.java
│   ├── DoctorUpdateRequest.java
│   ├── MedicineRequest.java
│   ├── AppointmentCreateRequest.java
│   ├── PrescriptionCreateRequest.java
│   └── PrescriptionItemRequest.java
├── entity/
│   ├── AppUser.java                         # Tài khoản người dùng
│   ├── Patient.java                         # Bệnh nhân
│   ├── Doctor.java                          # Bác sĩ
│   ├── Appointment.java                     # Lịch hẹn
│   ├── Medicine.java                        # Thuốc
│   ├── Prescription.java                    # Đơn thuốc
│   ├── PrescriptionItem.java                # Chi tiết đơn thuốc
│   └── Token.java                           # JWT token lưu DB
├── enums/
│   ├── Role.java                            # ADMIN, DOCTOR, PATIENT
│   ├── TokenType.java                       # ACCESS, REFRESH
│   └── AppointmentStatus.java              # BOOKED, DONE, CANCELLED
├── repository/
│   ├── UserRepository.java
│   ├── PatientRepository.java
│   ├── DoctorRepository.java
│   ├── AppointmentRepository.java
│   ├── MedicineRepository.java
│   ├── PrescriptionRepository.java
│   └── TokenRepository.java
├── service/
│   ├── AuthService.java
│   ├── AdminService.java
│   ├── PatientService.java
│   ├── DoctorService.java
│   ├── AppointmentService.java
│   ├── MedicineService.java
│   └── PrescriptionService.java
├── security/
│   ├── JwtService.java                      # Tạo & validate JWT
│   ├── JwtAuthFilter.java                   # Filter xác thực JWT
│   └── AppUserDetailsService.java           # Load user từ DB
└── exception/
    ├── JwtAuthenticationEntryPoint.java     # Xử lý 401
    ├── GlobalExceptionHandler.java          # Global exception handler
    └── ApiError.java                        # Error response DTO
```

---

## 🚀 Cài đặt & Chạy

### Yêu cầu

- **JDK 21+**
- **Gradle** (hoặc dùng Gradle Wrapper đi kèm)

### Chạy ứng dụng

```bash
# Dùng Gradle Wrapper
./gradlew bootRun

# Hoặc build rồi chạy JAR
./gradlew build
java -jar build/libs/miniProject-0.0.1-SNAPSHOT.jar
```

Ứng dụng chạy tại: **http://localhost:8080**

### H2 Console

Truy cập H2 database console tại: **http://localhost:8080/h2-console**

| Thông tin | Giá trị |
|---|---|
| JDBC URL | `jdbc:h2:mem:medicore_db` |
| Username | `sa` |
| Password | _(để trống)_ |

---

## ⚙️ Cấu hình

File `src/main/resources/application.properties`:

```properties
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:medicore_db
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JWT
jwt.secret-key=<your-secret-key>
jwt.access-token-expiration-ms=1800000       # 30 phút
jwt.refresh-token-expiration-ms=604800000    # 7 ngày
```

---

## 🗄 Cơ sở dữ liệu

### ER Diagram (Entity Relationship)

```
┌──────────────┐       ┌──────────────┐       ┌──────────────┐
│   AppUser    │       │   Patient    │       │   Doctor     │
├──────────────┤       ├──────────────┤       ├──────────────┤
│ id (PK)      │◄──┐   │ id (PK)      │   ┌──►│ id (PK)      │
│ username     │   └──►│ user_id (FK) │   │   │ user_id (FK) │
│ password     │       │ fullName     │   │   │ fullName     │
│ fullName     │       │ dateOfBirth  │   │   │ specialization│
│ role         │       │ gender       │   │   │ phone        │
│ active       │       │ phone        │   │   │ email        │
└──────┬───────┘       │ address      │   │   │ active       │
       │               │ active       │   │   └──────┬───────┘
       │               └──────┬───────┘   │          │
       │                      │           │          │
       │               ┌──────┴───────┐   │          │
       │               │ Appointment  │◄──┘          │
       │               ├──────────────┤              │
       │               │ id (PK)      │              │
       │               │ appointmentTime│            │
       │               │ reason       │              │
       │               │ status       │              │
       │               │ doctor_id(FK)│              │
       │               │ patient_id(FK)│             │
       │               └──────┬───────┘              │
       │                      │                      │
       │               ┌──────┴───────┐              │
       │               │ Prescription │◄─────────────┘
       │               ├──────────────┤
       │               │ id (PK)      │
       │               │ diagnosis    │
       │               │ createdAt    │
       │               │ appointment_id(FK)
       │               │ doctor_id(FK)│
       │               │ patient_id(FK)│
       │               └──────┬───────┘
       │                      │
       │               ┌──────┴──────────┐
       │               │ PrescriptionItem│
       │               ├─────────────────┤
       │               │ id (PK)         │
       │               │ quantity        │
       │               │ dosage          │
       │               │ instructions    │
       │               │ prescription_id(FK)
       │               │ medicine_id (FK)│──► Medicine
       │               └─────────────────┘
       │
       └──────► Token
               ├─────────────┤
               │ id (PK)     │
               │ token       │
               │ tokenType   │
               │ revoked     │
               │ expired     │
               │ expiryDate  │
               │ user_id(FK) │
               └─────────────┘
```

### Chi tiết bảng

#### `users` — Tài khoản người dùng
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| username | VARCHAR | UNIQUE, NOT NULL | Tên đăng nhập |
| password | VARCHAR | NOT NULL | Mật khẩu (BCrypt) |
| full_name | VARCHAR | | Họ tên đầy đủ |
| role | ENUM | NOT NULL | `ADMIN`, `DOCTOR`, `PATIENT` |
| active | BOOLEAN | Default: true | Trạng thái tài khoản |

#### `patients` — Bệnh nhân
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| full_name | VARCHAR | | Họ tên |
| date_of_birth | DATE | | Ngày sinh |
| gender | VARCHAR | | Giới tính |
| phone | VARCHAR | | Số điện thoại |
| address | VARCHAR | | Địa chỉ |
| active | BOOLEAN | Default: true | |
| user_id | BIGINT | FK → users, OneToOne | Tài khoản liên kết |

#### `doctors` — Bác sĩ
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| full_name | VARCHAR | | Họ tên |
| specialization | VARCHAR | | Chuyên khoa |
| phone | VARCHAR | | Số điện thoại |
| email | VARCHAR | | Email |
| active | BOOLEAN | Default: true | |
| user_id | BIGINT | FK → users, OneToOne | Tài khoản liên kết |

#### `appointments` — Lịch hẹn
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| appointment_time | DATETIME | NOT NULL | Thời gian hẹn |
| reason | VARCHAR | | Lý do khám |
| status | ENUM | | `BOOKED`, `DONE`, `CANCELLED` |
| doctor_id | BIGINT | FK → doctors, ManyToOne | Bác sĩ phụ trách |
| patient_id | BIGINT | FK → patients, ManyToOne | Bệnh nhân |

#### `medicines` — Thuốc
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| name | VARCHAR | NOT NULL | Tên thuốc |
| unit | VARCHAR | NOT NULL | Đơn vị tính |
| description | VARCHAR | | Mô tả |
| price | DECIMAL | NOT NULL | Giá |
| active | BOOLEAN | Default: true | |

#### `prescriptions` — Đơn thuốc
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| diagnosis | VARCHAR | NOT NULL | Chẩn đoán |
| created_at | DATETIME | | Ngày tạo |
| appointment_id | BIGINT | FK → appointments, ManyToOne | Lịch hẹn liên kết |
| doctor_id | BIGINT | FK → doctors, ManyToOne | Bác sĩ kê đơn |
| patient_id | BIGINT | FK → patients, ManyToOne | Bệnh nhân |

#### `prescription_items` — Chi tiết đơn thuốc
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| quantity | INT | NOT NULL | Số lượng |
| dosage | VARCHAR | | Liều dùng |
| instructions | VARCHAR | | Hướng dẫn sử dụng |
| prescription_id | BIGINT | FK → prescriptions, ManyToOne | Đơn thuốc |
| medicine_id | BIGINT | FK → medicines, ManyToOne | Thuốc |

#### `tokens` — JWT Token
| Column | Type | Ràng buộc | Mô tả |
|---|---|---|---|
| id | BIGINT | PK, Auto-increment | |
| token | VARCHAR(1200) | UNIQUE, NOT NULL | JWT token string |
| token_type | ENUM | | `ACCESS`, `REFRESH` |
| revoked | BOOLEAN | | Đã thu hồi? |
| expired | BOOLEAN | | Đã hết hạn? |
| expiry_date | DATETIME | | Ngày hết hạn |
| user_id | BIGINT | FK → users, ManyToOne | Chủ sở hữu |

---

## 🔐 Xác thực & Phân quyền

### JWT Authentication Flow

```
1. Client gửi POST /api/auth/login { username, password }
2. Server trả về { accessToken, refreshToken }
3. Client gửi accessToken trong header: Authorization: Bearer <accessToken>
4. Khi accessToken hết hạn (30 phút), gửi POST /api/auth/refresh-token { refreshToken }
5. Server trả về accessToken mới
6. Đăng xuất: POST /api/auth/logout — thu hồi tất cả token
```

### Phân quyền theo Role

| Endpoint | ADMIN | DOCTOR | PATIENT | Public |
|---|:---:|:---:|:---:|:---:|
| `POST /api/auth/login` | | | | ✅ |
| `POST /api/auth/refresh-token` | | | | ✅ |
| `POST /api/auth/logout` | ✅ | ✅ | ✅ | |
| Admin: lock/unlock/force-logout | ✅ | | | |
| CRUD Patient | ✅ | | | |
| `GET /api/patients/me` | | | ✅ | |
| CRUD Doctor | ✅ | | | |
| `GET /api/doctors` | ✅ | | ✅ | |
| `GET /api/doctors/{id}` | ✅ | | ✅ | |
| CRUD Medicine | ✅ | | | |
| `GET /api/medicines` | ✅ | ✅ | | |
| `GET /api/medicines/{id}` | ✅ | ✅ | | |
| `POST /api/appointments` | | | ✅ | |
| `GET /api/appointments/my` | | | ✅ | |
| `GET /api/appointments/doctor/today` | | ✅ | | |
| `POST /api/prescriptions` | | ✅ | | |
| `GET /api/prescriptions/my-history` | | | ✅ | |

---

## 📡 API Documentation

### 1. Authentication — `/api/auth`

#### `POST /api/auth/login` — Đăng nhập

**Access:** Public

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response `200 OK`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

---

#### `POST /api/auth/refresh-token` — Làm mới token

**Access:** Public

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response `200 OK`:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

---

#### `POST /api/auth/logout` — Đăng xuất

**Access:** Authenticated

**Headers:** `Authorization: Bearer <accessToken>`

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response `200 OK`:**
```json
{
  "message": "Đăng xuất thành công"
}
```

---

### 2. Admin — Quản lý người dùng — `/api/admin/users`

> **Yêu cầu role:** `ADMIN`

#### `POST /api/admin/users/{userId}/force-logout` — Ép đăng xuất

**Response `200 OK`:**
```json
{
  "message": "Đã ép tài khoản đăng xuất"
}
```

#### `PATCH /api/admin/users/{userId}/lock` — Khóa tài khoản

**Response `200 OK`:**
```json
{
  "message": "Đã khóa tài khoản"
}
```

#### `PATCH /api/admin/users/{userId}/unlock` — Mở khóa tài khoản

**Response `200 OK`:**
```json
{
  "message": "Đã mở khóa tài khoản"
}
```

---

### 3. Patient — Bệnh nhân — `/api/patients`

#### `POST /api/patients` — Tạo bệnh nhân mới

**Access:** `ADMIN`

**Request:**
```json
{
  "username": "patient2",
  "password": "123456",
  "fullName": "Nguyễn Văn C",
  "dateOfBirth": "1995-08-15",
  "gender": "Male",
  "phone": "0901234567",
  "address": "Hà Nội"
}
```

**Response `200 OK`:**
```json
{
  "id": 2,
  "fullName": "Nguyễn Văn C",
  "dateOfBirth": "1995-08-15",
  "gender": "Male",
  "phone": "0901234567",
  "address": "Hà Nội",
  "active": true,
  "user": {
    "id": 4,
    "username": "patient2",
    "fullName": "Nguyễn Văn C",
    "role": "PATIENT",
    "active": true
  }
}
```

#### `GET /api/patients` — Lấy danh sách bệnh nhân

**Access:** `ADMIN`

**Response `200 OK`:** Trả về `List<Patient>` sắp xếp theo ID.

#### `GET /api/patients/me` — Xem hồ sơ cá nhân

**Access:** `PATIENT`

**Response `200 OK`:** Trả về thông tin bệnh nhân của user đang đăng nhập.

#### `GET /api/patients/{id}` — Lấy bệnh nhân theo ID

**Access:** `ADMIN`

#### `PUT /api/patients/{id}` — Cập nhật thông tin bệnh nhân

**Access:** `ADMIN`

**Request:**
```json
{
  "fullName": "Nguyễn Văn C (Updated)",
  "dateOfBirth": "1995-08-15",
  "gender": "Male",
  "phone": "0912345678",
  "address": "TP. Hồ Chí Minh"
}
```

#### `DELETE /api/patients/{id}` — Xóa bệnh nhân (soft delete)

**Access:** `ADMIN`

**Response:** `204 No Content`

---

### 4. Doctor — Bác sĩ — `/api/doctors`

#### `POST /api/doctors` — Tạo bác sĩ mới

**Access:** `ADMIN`

**Request:**
```json
{
  "username": "doctor2",
  "password": "123456",
  "fullName": "Dr. Lê Văn D",
  "specialization": "Nhi khoa",
  "phone": "0987654321",
  "email": "doctor2@clinic.com"
}
```

#### `GET /api/doctors` — Lấy danh sách bác sĩ

**Access:** `ADMIN`, `PATIENT`

#### `GET /api/doctors/{id}` — Lấy bác sĩ theo ID

**Access:** `ADMIN`, `PATIENT`

#### `PUT /api/doctors/{id}` — Cập nhật thông tin bác sĩ

**Access:** `ADMIN`

**Request:**
```json
{
  "fullName": "Dr. Lê Văn D (Updated)",
  "specialization": "Nhi khoa",
  "phone": "0987654321",
  "email": "doctor2_new@clinic.com"
}
```

#### `DELETE /api/doctors/{id}` — Xóa bác sĩ (soft delete)

**Access:** `ADMIN`

**Response:** `204 No Content`

---

### 5. Appointment — Lịch hẹn — `/api/appointments`

#### `POST /api/appointments` — Đặt lịch hẹn

**Access:** `PATIENT`

**Request:**
```json
{
  "doctorId": 1,
  "appointmentTime": "2026-06-10T09:00:00",
  "reason": "Khám tổng quát"
}
```

> ⚠️ `appointmentTime` phải là thời gian trong tương lai (`@Future`).
> Không thể đặt lịch trùng giờ với bác sĩ.

**Response `200 OK`:**
```json
{
  "id": 1,
  "appointmentTime": "2026-06-10T09:00:00",
  "reason": "Khám tổng quát",
  "status": "BOOKED",
  "doctor": { "id": 1, "fullName": "Dr. Nguyen Van A", ... },
  "patient": { "id": 1, "fullName": "Tran Thi B", ... }
}
```

#### `GET /api/appointments/my` — Lịch hẹn của tôi

**Access:** `PATIENT`

**Response:** Danh sách lịch hẹn của bệnh nhân đang đăng nhập, sắp xếp theo thời gian.

#### `GET /api/appointments/doctor/today` — Lịch hẹn hôm nay của bác sĩ

**Access:** `DOCTOR`

**Response:** Danh sách lịch hẹn trong ngày của bác sĩ đang đăng nhập.

---

### 6. Medicine — Thuốc — `/api/medicines`

#### `POST /api/medicines` — Thêm thuốc mới

**Access:** `ADMIN`

**Request:**
```json
{
  "name": "Amoxicillin",
  "unit": "Viên",
  "description": "Kháng sinh",
  "price": 5000
}
```

#### `GET /api/medicines` — Danh sách thuốc đang hoạt động

**Access:** `ADMIN`, `DOCTOR`

**Response:** Danh sách thuốc có `active = true`, sắp xếp theo ID.

#### `GET /api/medicines/{id}` — Chi tiết thuốc

**Access:** `ADMIN`, `DOCTOR`

#### `PUT /api/medicines/{id}` — Cập nhật thuốc

**Access:** `ADMIN`

#### `DELETE /api/medicines/{id}` — Xóa thuốc (soft delete)

**Access:** `ADMIN`

**Response:** `204 No Content`

---

### 7. Prescription — Đơn thuốc — `/api/prescriptions`

#### `POST /api/prescriptions` — Tạo đơn thuốc

**Access:** `DOCTOR`

**Request:**
```json
{
  "appointmentId": 1,
  "diagnosis": "Viêm họng cấp",
  "items": [
    {
      "medicineId": 1,
      "quantity": 10,
      "dosage": "500mg",
      "instructions": "Uống 3 lần/ngày sau ăn"
    },
    {
      "medicineId": 2,
      "quantity": 30,
      "dosage": "1000mg",
      "instructions": "Uống 1 lần/ngày"
    }
  ]
}
```

> ⚠️ Danh sách `items` phải có ít nhất 1 mục (`@Size(min=1)`).

**Response `200 OK`:**
```json
{
  "id": 1,
  "diagnosis": "Viêm họng cấp",
  "createdAt": "2026-06-10T10:30:00",
  "doctor": { "id": 1, "fullName": "Dr. Nguyen Van A", ... },
  "patient": { "id": 1, "fullName": "Tran Thi B", ... },
  "items": [
    {
      "id": 1,
      "medicine": { "id": 1, "name": "Paracetamol", ... },
      "quantity": 10,
      "dosage": "500mg",
      "instructions": "Uống 3 lần/ngày sau ăn"
    }
  ]
}
```

#### `GET /api/prescriptions/my-history` — Lịch sử đơn thuốc

**Access:** `PATIENT`

**Response:** Danh sách đơn thuốc của bệnh nhân đang đăng nhập.

---

## ⚠️ Xử lý lỗi

Mọi lỗi đều trả về JSON theo format thống nhất:

```json
{
  "timestamp": "2026-06-08T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Patient not found with id: 999",
  "path": "/api/patients/999"
}
```

### Mã lỗi phổ biến

| HTTP Status | Nguyên nhân |
|---|---|
| `400 Bad Request` | Dữ liệu không hợp lệ, validation lỗi |
| `401 Unauthorized` | Token thiếu/hết hạn/không hợp lệ |
| `403 Forbidden` | Không có quyền truy cập |
| `404 Not Found` | Không tìm thấy resource |
| `500 Internal Server Error` | Lỗi server |

---

## 🌱 Dữ liệu mẫu

Ứng dụng tự động tạo dữ liệu mẫu khi khởi chạy (chỉ khi admin chưa tồn tại):

| Username | Password | Role | Thông tin thêm |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | — |
| `doctor1` | `doctor123` | DOCTOR | Dr. Nguyen Van A — Nội tổng quát |
| `patient1` | `patient123` | PATIENT | Tran Thi B — Nữ, 10/05/2000 |

**Thuốc mẫu:**
| Tên | Đơn vị | Giá |
|---|---|---|
| Paracetamol | Viên | 2,500 VND |
| Vitamin C | Viên | 1,500 VND |

---

## 🧪 Testing

### Chạy test

```bash
# Chạy tất cả test
./gradlew test

# Chạy kèm coverage report
./gradlew test jacocoTestReport

# Xem report
open build/reports/jacoco/test/html/index.html
```

### Các test class

| Test class | Mô tả |
|---|---|
| `MiniProjectApplicationTests` | Spring context load test |
| `MedicineServiceTest` | Unit test MedicineService (Mockito) |
| `AppointmentServiceTest` | Unit test AppointmentService |
| `MedicineControllerTest` | Integration test MedicineController |

---

## 📌 Ghi chú

- Database sử dụng **H2 in-memory** → dữ liệu sẽ mất khi restart ứng dụng (`ddl-auto=create-drop`).
- Mọi API (trừ `/api/auth/login` và `/api/auth/refresh-token`) đều yêu cầu JWT token trong header `Authorization: Bearer <token>`.
- Xóa entity là **soft delete** (set `active = false`), không xóa thật khỏi database.
- Password được mã hóa bằng **BCrypt**.
