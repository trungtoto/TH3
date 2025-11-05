# App Quản Lý Sản Phẩm

Ứng dụng Android quản lý sản phẩm sử dụng Firebase Realtime Database.

## Cấu trúc Database

### 1. Loại sản phẩm (`loaiSanPham`)
- `maLoai`: Mã loại sản phẩm
- `tenLoai`: Tên loại sản phẩm
- `danhMuc`: Danh sách danh mục (laptop, điện thoại, phụ kiện)

### 2. Nhà cung cấp (`nhaCungCap`)
- `maNhaCC`: Mã nhà cung cấp
- `hoTen`: Họ tên nhà cung cấp
- `email`: Email
- `diaChi`: Địa chỉ

### 3. Sản phẩm (`sanPham`)
- `maSP`: Mã sản phẩm
- `maLoai`: Mã loại sản phẩm
- `maNhaCC`: Mã nhà cung cấp
- `tenSanPham`: Tên sản phẩm
- `ngayNhap`: Ngày nhập (timestamp)
- `gia`: Giá sản phẩm

## Cài đặt Firebase

1. Tạo project mới trên [Firebase Console](https://console.firebase.google.com/)
2. Thêm Android app vào project với package name: `com.example.th3`
3. Tải file `google-services.json`
4. Đặt file `google-services.json` vào thư mục `app/`
5. Cấu hình Firebase Realtime Database:
   - Vào Firebase Console > Realtime Database
   - Tạo database (chế độ test mode hoặc production)
   - Cập nhật rules để cho phép đọc/ghi (nếu cần)

## Tính năng

### Fragment 1: Danh sách Loại sản phẩm
- Hiển thị danh sách các loại sản phẩm
- Tìm kiếm theo tên loại
- Lọc theo danh mục (checkbox)

### Fragment 2: Danh sách Sản phẩm
- Hiển thị danh sách sản phẩm
- Lọc theo khoảng thời gian (từ năm đến năm)
- Sắp xếp theo ngày nhập giảm dần, nếu cùng ngày thì theo giá giảm dần
- Thống kê sản phẩm theo danh mục
- Click vào sản phẩm để sửa

### Floating Action Button
- Chỉ hiển thị ở tab Sản phẩm
- Mở dialog để thêm sản phẩm mới

## Lưu ý

- Dữ liệu mẫu được tự động thêm khi khởi động app lần đầu
- Nếu muốn tránh thêm dữ liệu mẫu nhiều lần, comment dòng `repository.initializeSampleData()` trong `MainActivity.kt`

