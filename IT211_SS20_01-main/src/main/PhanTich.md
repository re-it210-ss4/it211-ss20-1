I. PHÂN TÍCH NGHIỆP VỤ (DẠNG TEXT ĐỂ COPY README)
1. Tổng quan hệ thống

Hệ thống Employee Management System sử dụng cơ chế xác thực Stateless bằng JWT.

Thay vì lưu Session trên Server, toàn bộ thông tin xác thực được lưu trong Access Token và Refresh Token.

Kiến trúc này giúp:

Tăng hiệu năng
Dễ mở rộng hệ thống
Giảm tải bộ nhớ server
Hỗ trợ Microservice sau này

Tuy nhiên JWT có nhược điểm là sau khi phát hành sẽ vẫn hợp lệ cho đến khi hết hạn.

Để giải quyết vấn đề này, hệ thống thiết kế thêm bảng Token trong database để quản lý trạng thái token.

2. Vai trò của Access Token

Access Token là token được sử dụng để truy cập các API nghiệp vụ.

Ví dụ:

Xem danh sách nhân viên
Thêm nhân viên
Xóa nhân viên

Mỗi lần gọi API, client phải gửi:

Authorization: Bearer access_token

Access Token có thời gian sống ngắn.

Ví dụ:

15 phút

Mục đích:

Giảm thiểu rủi ro khi token bị đánh cắp.
Kẻ tấn công chỉ có thể sử dụng trong thời gian ngắn.

Payload của Access Token chứa:

username
roles
issuedAt
expiration

Danh sách roles được lấy bằng Stream API.

Ví dụ:

employee.getRoles()
.stream()
.map(Role::getName)
.toList();
3. Vai trò của Refresh Token

Refresh Token không dùng để truy cập API.

Chức năng duy nhất:

Xin cấp Access Token mới

Refresh Token có thời gian sống dài hơn.

Ví dụ:

7 ngày

Khi Access Token hết hạn:

Client gửi Refresh Token
↓
Server kiểm tra
↓
Sinh Access Token mới
↓
Trả về Client

Người dùng không cần đăng nhập lại.

4. Tại sao phải lưu Token vào Database

Nếu chỉ dùng JWT thuần túy:

JWT hợp lệ
=
Được phép truy cập

Ngay cả khi người dùng logout thì JWT vẫn còn hiệu lực.

Ví dụ:

Token sống 15 phút

Người dùng logout sau 1 phút

=> Token vẫn dùng được thêm 14 phút

Đây là lỗ hổng bảo mật.

Do đó hệ thống tạo bảng:

Token

để theo dõi trạng thái của token.

5. Ý nghĩa cờ revoked

Trong bảng Token:

revoked = false

Token đang hoạt động.

revoked = true

Token bị thu hồi.

Mỗi lần request:

Kiểm tra JWT
+
Kiểm tra DB

Nếu:

revoked = true

=> từ chối truy cập.

6. Quy trình Login

Bước 1:

Client gửi:

{
"username": "admin",
"password": "123456"
}

Bước 2:

Spring Security xác thực tài khoản.

Bước 3:

Sinh:

Access Token
Refresh Token

Bước 4:

Lưu Token vào database.

revoked = false
expired = false

Bước 5:

Trả về:

{
"accessToken": "...",
"refreshToken": "..."
}
7. Quy trình Authentication Filter

Mỗi request đi qua JWT Filter.

Filter thực hiện:

Bước 1

Lấy token từ Header

Authorization: Bearer xxx
Bước 2

Kiểm tra chữ ký JWT.

Bước 3

Kiểm tra hạn sử dụng JWT.

Bước 4

Tìm token trong database.

tokenRepository.findByToken(token)
Bước 5

Kiểm tra:

revoked = false
expired = false

Nếu hợp lệ:

Cho phép request tiếp tục

Nếu không:

401 Unauthorized
8. Quy trình Refresh Token

Khi Access Token hết hạn:

Client gửi:

{
"refreshToken":"..."
}

Server:

Bước 1

Tìm Refresh Token trong DB.

Bước 2

Kiểm tra:

revoked = false
expired = false
Bước 3

Kiểm tra JWT còn hạn.

Bước 4

Sinh Access Token mới.

Bước 5

Trả về:

{
"accessToken":"new-token"
}
9. Quy trình Logout

Khi người dùng logout.

Server lấy toàn bộ token còn hiệu lực.

Ví dụ:

List<Token> validTokens

Sử dụng Stream API:

validTokens.stream()
.peek(token -> {
token.setRevoked(true);
token.setExpired(true);
})
.toList();

Sau đó lưu lại DB.

Kết quả:

Tất cả token đều bị vô hiệu hóa ngay lập tức.
10. Rủi ro khi lộ Access Token

Nếu hacker lấy được Access Token:

Có thể gọi API

Nhưng chỉ trong thời gian ngắn.

Ví dụ:

15 phút

Sau đó token hết hiệu lực.

11. Rủi ro khi lộ Refresh Token

Đây là nguy cơ nghiêm trọng hơn.

Nếu hacker có Refresh Token:

Có thể xin Access Token mới liên tục

Trong suốt thời gian:

7 ngày

Do đó Refresh Token cần:

Lưu HttpOnly Cookie
Không lưu LocalStorage
Có cơ chế revoke
12. Vai trò của bảng Token trong việc phòng chống rủi ro

Khi phát hiện token bị đánh cắp:

Admin hoặc người dùng logout.

Hệ thống cập nhật:

revoked = true
expired = true

Ngay lập tức.

Khi hacker dùng token:

JWT hợp lệ

nhưng:

revoked = true

=> bị từ chối.

Đây là lý do phải kết hợp:

JWT
+
Database Token Store

thay vì chỉ dùng JWT thuần túy.