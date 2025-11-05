# Hướng dẫn cấu hình Firebase Database

## ⚠️ QUAN TRỌNG: Phân biệt Firestore và Realtime Database

App này sử dụng **Realtime Database**, KHÔNG phải **Cloud Firestore**!

- **Realtime Database**: Rules dạng JSON (`.read`, `.write`)
- **Cloud Firestore**: Rules dạng `match /databases/{database}/documents`

## Vấn đề thường gặp

Nếu app không lưu được dữ liệu vào Firebase, có thể do **Firebase Realtime Database Rules** chặn đọc/ghi.

## Cách kiểm tra và sửa

### 1. Kiểm tra Firebase Realtime Database Rules

1. Vào [Firebase Console](https://console.firebase.google.com/)
2. Chọn project của bạn (`thuchanh3-f0e67`)
3. Vào **Realtime Database** (KHÔNG phải Firestore Database)
4. Click vào tab **Rules**
5. Kiểm tra rules hiện tại

### 2. Cấu hình Rules cho phép đọc/ghi (CHỈ DÙNG CHO TEST/DEVELOPMENT)

**⚠️ CẢNH BÁO:** Rules này cho phép mọi người đọc/ghi dữ liệu. CHỈ DÙNG cho development/test!

```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```

**Sau khi sửa rules, nhớ click nút "Publish" để lưu!**

### 3. Rules an toàn hơn (cho production)

```json
{
  "rules": {
    "loaiSanPham": {
      ".read": true,
      ".write": true
    },
    "nhaCungCap": {
      ".read": true,
      ".write": true
    },
    "sanPham": {
      ".read": true,
      ".write": true
    }
  }
}
```

### 4. Kiểm tra Logs

Mở **Logcat** trong Android Studio và tìm các log có tag `FirebaseRepository`:
- `Thêm loại sản phẩm thành công` - Thành công
- `Lỗi thêm loại sản phẩm` - Có lỗi
- `Lỗi đọc dữ liệu` - Lỗi đọc từ Firebase

### 5. Kiểm tra Firebase Database URL

Đảm bảo Firebase Database URL trong `google-services.json` đúng với database của bạn.

### 6. Kiểm tra Internet

Đảm bảo thiết bị/emulator có kết nối internet.

## Debug

Nếu vẫn gặp vấn đề:
1. Kiểm tra Logcat để xem lỗi cụ thể
2. Kiểm tra Firebase Console > Realtime Database để xem có dữ liệu không
3. Kiểm tra Firebase Database Rules đã cho phép đọc/ghi chưa

