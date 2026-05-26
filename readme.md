1. Ý tưởng hệ thống

Web Service “Thần đèn” là một RESTful API cho phép client gửi các “điều ước”. Mỗi điều ước tương ứng với một API endpoint. Hệ thống chỉ cho phép thực hiện tối đa 3 điều ước thành công. Sau khi hết 3 lượt, mọi yêu cầu điều ước tiếp theo sẽ bị từ chối.

Ngoài ra, hệ thống phải có khả năng:

Kiểm tra dữ liệu đầu vào.
Từ chối điều ước vi phạm quy tắc nghiệp vụ.
Trả về mã trạng thái HTTP phù hợp.
Lưu lịch sử các điều ước đã thực hiện hoặc bị từ chối.
Cho phép client xem lại lịch sử điều ước.
2. Thiết kế các API endpoint
   STT	Chức năng	HTTP Method	Endpoint	Ý nghĩa
   1	Tạo vật phẩm phép thuật	POST	/api/than-den/wishes/items	Điều ước tạo ra một item mới
   2	Thay đổi trạng thái vật phẩm	PATCH	/api/than-den/wishes/items/{id}/status	Điều ước thay đổi trạng thái item
   3	Nhận lời khuyên nghề nghiệp	POST	/api/than-den/wishes/career-advice	Điều ước nhận lời khuyên tìm việc tốt hơn
   4	Xem lịch sử điều ước	GET	/api/than-den/history	Xem danh sách điều ước đã thực hiện hoặc bị từ chối
   5	Xem số lượt còn lại	GET	/api/than-den/status	Xem trạng thái số lượt ước
3. Lựa chọn HTTP Status Code
   Trường hợp	Status Code	Ý nghĩa
   Tạo item thành công	201 Created	Tài nguyên mới đã được tạo
   Cập nhật item thành công	200 OK	Yêu cầu được xử lý thành công
   Nhận lời khuyên thành công	200 OK	Server trả về dữ liệu thành công
   Thiếu dữ liệu hoặc dữ liệu không hợp lệ	400 Bad Request	Request sai định dạng hoặc thiếu trường bắt buộc
   Hết lượt điều ước	403 Forbidden	Server hiểu yêu cầu nhưng từ chối vì hết quyền ước
   Điều ước vi phạm quy tắc nghiệp vụ	403 Forbidden	Điều ước bị cấm, ví dụ: ước giàu có ngay lập tức
   Không tìm thấy item	404 Not Found	Không tồn tại tài nguyên cần thao tác
   Lỗi server không xác định	500 Internal Server Error	Server gặp lỗi trong quá trình xử lý
4. Quy tắc nghiệp vụ

Hệ thống có các quy tắc sau:

Tổng số điều ước thành công tối đa là 3.
Nếu đã dùng hết 3 lượt, mọi điều ước tiếp theo bị từ chối với mã 403 Forbidden.
Nếu request thiếu dữ liệu, trả về 400 Bad Request.

Nếu điều ước có nội dung bị cấm như:

“ước thêm điều ước”
“giàu có ngay lập tức”
“tiền vô hạn”
“bất tử”

thì hệ thống trả về 403 Forbidden.

Mọi điều ước thành công hoặc bị từ chối đều được ghi vào lịch sử.
Lịch sử được lưu tạm thời trong bộ nhớ bằng List.