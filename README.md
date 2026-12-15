# Xanh Bonsai

Web bán cây bonsai viết bằng Servlet/JSP, dữ liệu lưu trên MongoDB Atlas. Đồ án nhóm 3, môn Phát triển Web với JSP & Servlet, Đại học Hoa Sen.

Thành viên: Nguyễn Thành Liêm, Đỗ Nguyễn Tuấn Kiệt, Nguyễn Hùng Trung.

## Chức năng

- Đăng ký, đăng nhập, đăng xuất (mật khẩu băm bằng BCrypt)
- Xem, thêm, sửa, xóa sản phẩm (id, name, category, price)
- Trang chi tiết với thông tin thêm khác nhau cho từng cây
- Đánh giá 1 đến 5 sao kèm lời bình, lưu ngay trong document của cây (mảng reviews), mỗi tài khoản chấm một lần
- Tìm theo tên bằng Atlas Search (gõ không dấu, sai một chữ vẫn ra), lọc danh mục, sắp xếp theo giá, phân trang
- Thống kê theo danh mục và xếp hạng cây được đánh giá cao nhất bằng Aggregation Pipeline

## Công nghệ

JDK 21, Tomcat 10.1, Jakarta Servlet 6 / JSP / JSTL 3, MongoDB Java Driver 5, Bootstrap 5, Maven.

## Cài đặt

1. Trên MongoDB Atlas: tạo cluster M0, tạo Database User, thêm IP của máy vào Network Access.
2. Đặt biến môi trường rồi mở lại IDE:

   | Biến | Giá trị |
   |---|---|
   | `MONGODB_URI` | chuỗi kết nối lấy ở Atlas, mục Connect > Drivers > Java |
   | `MONGODB_DB` | tên database, bỏ trống thì dùng `atlas_product_app` |

3. Build và chạy:

   ```
   mvn clean package
   ```

   Chép `target/atlas-product-app.war` vào thư mục `webapps` của Tomcat, hoặc mở project bằng NetBeans rồi bấm Run.
4. Mở `http://localhost:8080/atlas-product-app/`, đăng ký, đăng nhập, bấm **Nạp dữ liệu mẫu** để có 30 cây.

Chuỗi kết nối chứa mật khẩu, không ghi vào code hay đưa lên Git.

### Atlas Search

Lần tìm đầu tiên, web tự tạo search index tên `timkiem` trên collection `products`; Atlas dựng mất khoảng một phút, trong lúc đó web tìm theo cách thường. Nếu tài khoản database không có quyền tạo index, tạo tay trong Atlas: **Atlas Search > Create Search Index > JSON Editor**, chọn collection `products`, đặt tên `timkiem`, dán định nghĩa:

```json
{ "analyzer": "khongdau", "searchAnalyzer": "khongdau",
  "mappings": { "dynamic": false,
                "fields": { "name": { "type": "string", "analyzer": "khongdau" } } },
  "analyzers": [ { "name": "khongdau", "tokenizer": { "type": "standard" },
                   "tokenFilters": [ { "type": "lowercase" }, { "type": "icuFolding" } ] } ] }
```

MongoDB cài trên máy không có Atlas Search, web tự dùng cách tìm thường.

## Cấu trúc

```
src/main/java/vn/edu/hsu/atlasapp
  config/      kết nối MongoDB Atlas
  listener/    tạo DAO khi web khởi động
  filter/      chặn người chưa đăng nhập
  controller/  FrontController và các controller con
  dao/         đọc, ghi dữ liệu MongoDB
  model/       Product, User, CategoryStat
src/main/webapp
  WEB-INF/     trang JSP và tag file
  assets/      CSS, font, ảnh
```
