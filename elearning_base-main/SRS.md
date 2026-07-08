# SRS - Đặc tả yêu cầu tính năng hỏi đáp cho hệ thống E-Learning

## 1. Giới thiệu

### 1.1 Mục đích tài liệu

Tài liệu này được tổng hợp sau khi phân tích dự án nền Java Spring Boot của hệ thống E-Learning. Dự án đã có sẵn các thành phần chính như `User`, `Course`, xác thực JWT, repository, controller, service và exception handler. Nội dung tài liệu tập trung vào việc đặc tả tính năng diễn đàn hỏi đáp theo từng khóa học.

Mục tiêu của tài liệu là làm rõ:

- Cấu trúc dữ liệu cần bổ sung.
- Quy tắc nghiệp vụ khi tạo câu hỏi, tạo câu trả lời và vote.
- Quy tắc cộng/trừ điểm uy tín của user.
- Quy tắc khóa quyền trả lời khi user có điểm uy tín âm.
- Các API cần xây dựng cho học viên sử dụng.
- Các trường hợp lỗi và kịch bản kiểm thử.

### 1.2 Phạm vi

Tính năng hỏi đáp cho phép học viên tương tác trong từng khóa học. Mỗi khóa học có thể có nhiều câu hỏi. Mỗi câu hỏi có thể có nhiều câu trả lời. Người dùng khác có thể upvote hoặc downvote câu trả lời.

Phạm vi thực hiện:

- Bổ sung entity và repository mới.
- Cập nhật entity `User` để lưu điểm uy tín.
- Xây dựng service xử lý nghiệp vụ cốt lõi.
- Xây dựng controller cung cấp API cho client.
- Xử lý lỗi chuẩn bằng `BusinessException` và `GlobalExceptionHandler`.

Ngoài phạm vi:

- Không xây dựng giao diện Front-end.
- Không xây dựng chức năng sửa/xóa câu hỏi hoặc câu trả lời.
- Không xây dựng phân trang nâng cao.
- Không xây dựng hệ thống thông báo real-time.

## 2. Bối cảnh hệ thống hiện tại

Dự án nền là một ứng dụng Spring Boot cho hệ thống E-Learning. Dự án đã có:

- `User`: lưu thông tin người dùng.
- `Course`: lưu thông tin khóa học.
- `AuthController` và `AuthService`: đăng ký, đăng nhập.
- `SecurityConfig`, `JwtAuthenticationFilter`, `JwtUtil`: xác thực bằng JWT.
- `BusinessException` và `GlobalExceptionHandler`: xử lý lỗi tập trung.
- `ApiResponse`: chuẩn hóa response trả về.

Tính năng mới được xây dựng tiếp trên cấu trúc này, không thay đổi kiến trúc chính của dự án.

## 3. Tác nhân sử dụng

### 3.1 Học viên

Học viên là user đã đăng nhập vào hệ thống. Học viên có thể:

- Tạo câu hỏi trong một khóa học.
- Xem danh sách câu hỏi của một khóa học.
- Tạo câu trả lời cho một câu hỏi.
- Xem danh sách câu trả lời.
- Upvote hoặc downvote câu trả lời của người khác.

### 3.2 Hệ thống

Hệ thống chịu trách nhiệm:

- Xác định user hiện tại thông qua JWT.
- Kiểm tra dữ liệu đầu vào.
- Kiểm tra điểm uy tín trước khi cho phép trả lời.
- Cập nhật số vote và điểm uy tín trong transaction.
- Trả response hoặc lỗi đúng định dạng.

## 4. Yêu cầu chức năng

### FR-01: Tạo câu hỏi cho khóa học

Người dùng đã đăng nhập có thể tạo câu hỏi trong một khóa học.

Input:

- `courseId`
- `title`
- `content`

Điều kiện:

- `courseId` phải tồn tại.
- `title` không được rỗng.
- `content` không được rỗng.
- User phải đăng nhập hợp lệ.

Kết quả:

- Hệ thống tạo một bản ghi `Question`.
- Câu hỏi liên kết với `Course` và `User` tạo câu hỏi.
- API trả về thông tin câu hỏi vừa tạo.

### FR-02: Xem danh sách câu hỏi theo khóa học

Người dùng đã đăng nhập có thể xem danh sách câu hỏi của một khóa học.

Input:

- `courseId`

Điều kiện:

- Khóa học phải tồn tại.

Kết quả:

- API trả về danh sách câu hỏi thuộc khóa học.
- Câu hỏi mới được sắp xếp trước.

### FR-03: Tạo câu trả lời cho câu hỏi

Người dùng đã đăng nhập có thể tạo câu trả lời cho một câu hỏi.

Input:

- `questionId`
- `content`

Điều kiện:

- `questionId` phải tồn tại.
- `content` không được rỗng.
- User hiện tại phải có `reputation >= 0`.

Kết quả:

- Nếu hợp lệ, hệ thống tạo một bản ghi `Answer`.
- Nếu user có `reputation < 0`, hệ thống từ chối và trả HTTP `403 Forbidden`.

### FR-04: Xem danh sách câu trả lời theo câu hỏi

Người dùng đã đăng nhập có thể xem danh sách câu trả lời của một câu hỏi.

Input:

- `questionId`

Điều kiện:

- Câu hỏi phải tồn tại.

Kết quả:

- API trả về danh sách câu trả lời theo thứ tự cũ đến mới.

### FR-05: Vote câu trả lời

Người dùng đã đăng nhập có thể upvote hoặc downvote câu trả lời của người khác.

Input:

- `answerId`
- `voteType`: `UPVOTE` hoặc `DOWNVOTE`

Điều kiện:

- `answerId` phải tồn tại.
- `voteType` không được rỗng.
- User không được vote câu trả lời của chính mình.
- Mỗi user chỉ có một vote trên một câu trả lời.

Kết quả:

- Nếu vote lần đầu, hệ thống tạo bản ghi `AnswerVote`.
- Nếu vote lại cùng loại, hệ thống không cộng/trừ điểm thêm.
- Nếu đổi loại vote, hệ thống hoàn tác vote cũ rồi áp dụng vote mới.
- API trả về số upvote, downvote và reputation mới của tác giả câu trả lời.

## 5. Yêu cầu phi chức năng

### NFR-01: Tính toàn vẹn dữ liệu

Các thao tác vote phải chạy trong transaction vì cập nhật đồng thời nhiều bảng:

- `answer_votes`
- `answers`
- `users`

Nếu một thao tác thất bại, toàn bộ thay đổi phải được rollback.

### NFR-02: Bảo mật

Các API hỏi đáp yêu cầu user đã đăng nhập. Hệ thống lấy user hiện tại từ `Authentication`, cụ thể là email trong JWT.

### NFR-03: Tính rõ ràng của lỗi

Khi có lỗi nghiệp vụ, API phải trả về status code phù hợp và message rõ ràng để Front-end có thể hiển thị.

### NFR-04: Khả năng kiểm thử

Dự án cần chạy được test mà không phụ thuộc MySQL local. Vì vậy môi trường test dùng H2 in-memory database.

## 6. Thiết kế dữ liệu

### 6.1 Entity `User`

Entity có sẵn được cập nhật thêm:

| Trường | Kiểu dữ liệu | Ý nghĩa |
| --- | --- | --- |
| `reputation` | `int` | Điểm uy tín của user, mặc định bằng `0` |

Quy tắc:

- User mới có reputation bằng `0`.
- Reputation tăng khi câu trả lời của user được upvote.
- Reputation giảm khi câu trả lời của user bị downvote.
- Nếu reputation nhỏ hơn `0`, user bị khóa quyền đăng câu trả lời mới.

### 6.2 Entity `Course`

Entity `Course` giữ nguyên. Entity `Question` sẽ tham chiếu đến `Course`.

### 6.3 Entity `Question`

| Trường | Kiểu dữ liệu | Ý nghĩa |
| --- | --- | --- |
| `id` | `Long` | Khóa chính |
| `title` | `String` | Tiêu đề câu hỏi |
| `content` | `String` dạng `TEXT` | Nội dung câu hỏi |
| `createdAt` | `LocalDateTime` | Thời điểm tạo |
| `course` | `Course` | Khóa học chứa câu hỏi |
| `author` | `User` | Người tạo câu hỏi |

Quan hệ:

- `Question` - `Course`: `ManyToOne`
- `Question` - `User`: `ManyToOne`

### 6.4 Entity `Answer`

| Trường | Kiểu dữ liệu | Ý nghĩa |
| --- | --- | --- |
| `id` | `Long` | Khóa chính |
| `content` | `String` dạng `TEXT` | Nội dung câu trả lời |
| `upvoteCount` | `int` | Số lượt upvote |
| `downvoteCount` | `int` | Số lượt downvote |
| `createdAt` | `LocalDateTime` | Thời điểm tạo |
| `question` | `Question` | Câu hỏi được trả lời |
| `author` | `User` | Người tạo câu trả lời |

Quan hệ:

- `Answer` - `Question`: `ManyToOne`
- `Answer` - `User`: `ManyToOne`

### 6.5 Entity `AnswerVote`

| Trường | Kiểu dữ liệu | Ý nghĩa |
| --- | --- | --- |
| `id` | `Long` | Khóa chính |
| `answer` | `Answer` | Câu trả lời được vote |
| `voter` | `User` | Người vote |
| `voteType` | `VoteType` | Loại vote |
| `votedAt` | `LocalDateTime` | Thời điểm vote gần nhất |

Ràng buộc:

```text
UNIQUE(answer_id, voter_id)
```

Mục đích ràng buộc:

- Ngăn một user tạo nhiều vote cho cùng một answer.
- Cho phép cập nhật vote cũ khi user đổi từ upvote sang downvote hoặc ngược lại.

### 6.6 Enum `VoteType`

Giá trị hợp lệ:

- `UPVOTE`
- `DOWNVOTE`

## 7. Quy tắc nghiệp vụ

### BR-01: Quy tắc cộng/trừ reputation

| Hành động | Thay đổi vote count | Thay đổi reputation của tác giả answer |
| --- | --- | --- |
| Upvote lần đầu | `upvoteCount + 1` | `+5` |
| Downvote lần đầu | `downvoteCount + 1` | `-2` |
| Vote lại cùng loại | Không đổi | Không đổi |
| Đổi từ upvote sang downvote | `upvoteCount - 1`, `downvoteCount + 1` | `-7` |
| Đổi từ downvote sang upvote | `downvoteCount - 1`, `upvoteCount + 1` | `+7` |

### BR-02: Không cho phép tự vote

User không được vote câu trả lời do chính mình tạo.

Nếu vi phạm:

- HTTP status: `400 Bad Request`
- Message: `User cannot vote for their own answer`

### BR-03: Khóa quyền trả lời khi reputation âm

Khi user tạo answer mới, hệ thống kiểm tra:

```text
user.reputation < 0
```

Nếu đúng:

- Không tạo answer.
- Trả HTTP status `403 Forbidden`.
- Message: `User reputation is below 0, so this user is not allowed to post answers`

Nếu user có reputation bằng `0` hoặc lớn hơn `0`, user vẫn được trả lời.

### BR-04: Vote phải chạy trong transaction

Hàm vote phải dùng `@Transactional` vì một lần vote có thể ảnh hưởng đến:

- Bản ghi vote của user.
- Số lượng upvote/downvote của answer.
- Điểm reputation của tác giả answer.

## 8. Repository

### 8.1 `UserRepository`

Hàm sử dụng:

```java
Optional<User> findByEmail(String email);
```

Mục đích:

- Lấy user hiện tại từ email trong JWT.

### 8.2 `CourseRepository`

Mục đích:

- Kiểm tra khóa học tồn tại khi tạo câu hỏi.
- Kiểm tra khóa học tồn tại khi lấy danh sách câu hỏi.

### 8.3 `QuestionRepository`

Hàm bổ sung:

```java
List<Question> findByCourseIdOrderByCreatedAtDesc(Long courseId);
```

Mục đích:

- Lấy danh sách câu hỏi theo khóa học.
- Sắp xếp câu hỏi mới lên trước.

### 8.4 `AnswerRepository`

Hàm bổ sung:

```java
List<Answer> findByQuestionIdOrderByCreatedAtAsc(Long questionId);
```

Mục đích:

- Lấy danh sách câu trả lời theo câu hỏi.
- Sắp xếp câu trả lời từ cũ đến mới.

### 8.5 `AnswerVoteRepository`

Hàm bổ sung:

```java
Optional<AnswerVote> findByAnswerIdAndVoterId(Long answerId, Long voterId);
```

Mục đích:

- Kiểm tra user đã vote answer này chưa.
- Quyết định tạo vote mới, bỏ qua vote trùng, hoặc cập nhật vote cũ.

## 9. Service

Service chính: `QnaService`.

### 9.1 `createQuestion`

Input:

- `CreateQuestionRequest`
- Email user hiện tại

Xử lý:

- Kiểm tra `title` và `content`.
- Kiểm tra course tồn tại.
- Lấy user hiện tại.
- Tạo và lưu `Question`.

Output:

- `QuestionResponse`

### 9.2 `getQuestionsByCourse`

Input:

- `courseId`

Xử lý:

- Kiểm tra course tồn tại.
- Lấy danh sách question theo course.

Output:

- `List<QuestionResponse>`

### 9.3 `createAnswer`

Input:

- `CreateAnswerRequest`
- Email user hiện tại

Xử lý:

- Kiểm tra `content`.
- Lấy user hiện tại.
- Kiểm tra reputation của user.
- Kiểm tra question tồn tại.
- Tạo và lưu `Answer`.

Output:

- `AnswerResponse`

### 9.4 `getAnswersByQuestion`

Input:

- `questionId`

Xử lý:

- Kiểm tra question tồn tại.
- Lấy danh sách answer theo question.

Output:

- `List<AnswerResponse>`

### 9.5 `voteAnswer`

Input:

- `answerId`
- `VoteAnswerRequest`
- Email user hiện tại

Xử lý:

- Kiểm tra `voteType`.
- Kiểm tra answer tồn tại.
- Lấy voter hiện tại.
- Chặn user tự vote answer của mình.
- Kiểm tra lịch sử vote.
- Áp dụng quy tắc vote.
- Lưu `AnswerVote`, `Answer`, `User` trong transaction.

Output:

- `VoteResultResponse`

## 10. API đặc tả

Base path:

```text
/api/v1/qna
```

Tất cả API trong controller này yêu cầu JWT hợp lệ.

### 10.1 Tạo câu hỏi

```http
POST /api/v1/qna/questions
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "courseId": 1,
  "title": "Không hiểu bài Java Spring Boot",
  "content": "Em chưa hiểu cách tạo entity và repository trong Spring Boot."
}
```

Response thành công:

```json
{
  "data": {
    "id": 1,
    "title": "Không hiểu bài Java Spring Boot",
    "content": "Em chưa hiểu cách tạo entity và repository trong Spring Boot.",
    "courseId": 1,
    "author": {
      "id": 2,
      "fullName": "Nguyen Van A",
      "email": "student@example.com",
      "reputation": 0
    },
    "createdAt": "2026-07-08T12:00:00"
  },
  "message": "Question created successfully",
  "code": 200
}
```

### 10.2 Lấy danh sách câu hỏi theo khóa học

```http
GET /api/v1/qna/courses/{courseId}/questions
Authorization: Bearer <token>
```

Response:

```json
{
  "data": [],
  "message": "Fetched questions successfully",
  "code": 200
}
```

### 10.3 Tạo câu trả lời

```http
POST /api/v1/qna/answers
Authorization: Bearer <token>
Content-Type: application/json
```

Request body:

```json
{
  "questionId": 1,
  "content": "Bạn cần tạo entity trước, sau đó tạo repository kế thừa JpaRepository."
}
```

Response thành công:

```json
{
  "data": {
    "id": 1,
    "content": "Bạn cần tạo entity trước, sau đó tạo repository kế thừa JpaRepository.",
    "upvoteCount": 0,
    "downvoteCount": 0,
    "author": {
      "id": 3,
      "fullName": "Tran Thi B",
      "email": "student2@example.com",
      "reputation": 0
    },
    "createdAt": "2026-07-08T12:05:00"
  },
  "message": "Answer created successfully",
  "code": 200
}
```

### 10.4 Lấy danh sách câu trả lời theo câu hỏi

```http
GET /api/v1/qna/questions/{questionId}/answers
Authorization: Bearer <token>
```

Response:

```json
{
  "data": [],
  "message": "Fetched answers successfully",
  "code": 200
}
```

### 10.5 Vote câu trả lời

```http
POST /api/v1/qna/answers/{answerId}/votes
Authorization: Bearer <token>
Content-Type: application/json
```

Request upvote:

```json
{
  "voteType": "UPVOTE"
}
```

Request downvote:

```json
{
  "voteType": "DOWNVOTE"
}
```

Response:

```json
{
  "data": {
    "answerId": 1,
    "voteType": "UPVOTE",
    "upvoteCount": 1,
    "downvoteCount": 0,
    "authorReputation": 5
  },
  "message": "Vote submitted successfully",
  "code": 200
}
```

## 11. DTO

### Request DTO

| DTO | Mục đích |
| --- | --- |
| `CreateQuestionRequest` | Nhận dữ liệu tạo câu hỏi |
| `CreateAnswerRequest` | Nhận dữ liệu tạo câu trả lời |
| `VoteAnswerRequest` | Nhận loại vote |

### Response DTO

| DTO | Mục đích |
| --- | --- |
| `UserSummaryResponse` | Trả thông tin user rút gọn, không lộ password |
| `QuestionResponse` | Trả thông tin câu hỏi |
| `AnswerResponse` | Trả thông tin câu trả lời |
| `VoteResultResponse` | Trả kết quả sau khi vote |

Lý do dùng DTO:

- Tránh trả trực tiếp entity JPA.
- Tránh lộ `password`.
- Tránh lỗi vòng lặp quan hệ giữa các entity.
- Giúp response ổn định và dễ dùng cho Front-end.

## 12. Xử lý lỗi

| Trường hợp | HTTP status | Message |
| --- | --- | --- |
| Course không tồn tại | `404` | `Course not found` |
| Question không tồn tại | `404` | `Question not found` |
| Answer không tồn tại | `404` | `Answer not found` |
| User hiện tại không tồn tại | `404` | `Current user not found` |
| Title câu hỏi rỗng | `400` | `Question title is required` |
| Content câu hỏi rỗng | `400` | `Question content is required` |
| Content câu trả lời rỗng | `400` | `Answer content is required` |
| Vote type rỗng | `400` | `Vote type is required` |
| User tự vote answer của mình | `400` | `User cannot vote for their own answer` |
| User reputation âm cố gắng trả lời | `403` | `User reputation is below 0, so this user is not allowed to post answers` |
| Chưa xác thực | `401` | Do Spring Security xử lý |
| Lỗi hệ thống khác | `500` | `Internal Server Error: ...` |

## 13. Kịch bản kiểm thử

### TC-01: Tạo câu hỏi thành công

Tiền điều kiện:

- User đã đăng nhập.
- Course tồn tại.

Bước kiểm thử:

1. Gửi request `POST /api/v1/qna/questions`.
2. Truyền `courseId`, `title`, `content` hợp lệ.

Kết quả mong đợi:

- API trả `200`.
- Response có id câu hỏi mới.
- Câu hỏi được liên kết với course và author.

### TC-02: Tạo câu hỏi với course không tồn tại

Bước kiểm thử:

1. Gửi request tạo câu hỏi với `courseId` không tồn tại.

Kết quả mong đợi:

- API trả `404`.
- Message: `Course not found`.

### TC-03: Tạo câu trả lời khi reputation bằng 0

Tiền điều kiện:

- User có `reputation = 0`.
- Question tồn tại.

Kết quả mong đợi:

- API trả `200`.
- Answer được tạo thành công.

### TC-04: Upvote câu trả lời

Tiền điều kiện:

- User A tạo answer.
- User B đăng nhập.

Bước kiểm thử:

1. User B gửi vote `UPVOTE` cho answer của User A.

Kết quả mong đợi:

- `upvoteCount` tăng lên `1`.
- `downvoteCount` giữ nguyên.
- Reputation của User A tăng `+5`.

### TC-05: Downvote câu trả lời

Tiền điều kiện:

- User A tạo answer.
- User B đăng nhập.

Bước kiểm thử:

1. User B gửi vote `DOWNVOTE` cho answer của User A.

Kết quả mong đợi:

- `downvoteCount` tăng lên `1`.
- Reputation của User A giảm `2`.

### TC-06: Vote lại cùng loại

Tiền điều kiện:

- User B đã upvote answer của User A.

Bước kiểm thử:

1. User B tiếp tục gửi vote `UPVOTE` cho cùng answer.

Kết quả mong đợi:

- `upvoteCount` không tăng thêm.
- Reputation của User A không tăng thêm.

### TC-07: Đổi vote từ upvote sang downvote

Tiền điều kiện:

- User B đã upvote answer của User A.

Bước kiểm thử:

1. User B gửi vote `DOWNVOTE` cho cùng answer.

Kết quả mong đợi:

- `upvoteCount` giảm `1`.
- `downvoteCount` tăng `1`.
- Reputation của User A thay đổi tổng cộng `-7` so với trạng thái đang upvote.

### TC-08: User tự vote câu trả lời của mình

Tiền điều kiện:

- User A tạo answer.

Bước kiểm thử:

1. User A gửi vote cho answer của chính mình.

Kết quả mong đợi:

- API trả `400`.
- Message: `User cannot vote for their own answer`.

### TC-09: User reputation âm bị khóa quyền trả lời

Tiền điều kiện:

- User A có `reputation = -2`.

Bước kiểm thử:

1. User A gửi request tạo answer mới.

Kết quả mong đợi:

- API trả `403 Forbidden`.
- Không tạo answer mới.
- Message rõ ràng cho Front-end.

## 14. Các file cài đặt

### Entity

- `src/main/java/com/elearning/models/entities/User.java`
- `src/main/java/com/elearning/models/entities/Question.java`
- `src/main/java/com/elearning/models/entities/Answer.java`
- `src/main/java/com/elearning/models/entities/AnswerVote.java`
- `src/main/java/com/elearning/models/entities/VoteType.java`

### Repository

- `src/main/java/com/elearning/models/repositories/QuestionRepository.java`
- `src/main/java/com/elearning/models/repositories/AnswerRepository.java`
- `src/main/java/com/elearning/models/repositories/AnswerVoteRepository.java`

### DTO

- `src/main/java/com/elearning/models/dto/CreateQuestionRequest.java`
- `src/main/java/com/elearning/models/dto/CreateAnswerRequest.java`
- `src/main/java/com/elearning/models/dto/VoteAnswerRequest.java`
- `src/main/java/com/elearning/models/dto/UserSummaryResponse.java`
- `src/main/java/com/elearning/models/dto/QuestionResponse.java`
- `src/main/java/com/elearning/models/dto/AnswerResponse.java`
- `src/main/java/com/elearning/models/dto/VoteResultResponse.java`

### Service và Controller

- `src/main/java/com/elearning/models/services/QnaService.java`
- `src/main/java/com/elearning/controllers/QnaController.java`

### Cấu hình và tài liệu

- `build.gradle`
- `src/main/resources/application.properties`
- `src/test/resources/application.properties`

## 15. Tiêu chí nghiệm thu

Tính năng đạt yêu cầu khi:

- Có đầy đủ entity, repository, service và controller cho chức năng hỏi đáp.
- User có trường `reputation`.
- Có API tạo câu hỏi và lấy câu hỏi theo khóa học.
- Có API tạo câu trả lời và lấy câu trả lời theo câu hỏi.
- Có API vote câu trả lời.
- Vote áp dụng đúng quy tắc `UPVOTE +5`, `DOWNVOTE -2`.
- Mỗi user chỉ có một vote trên một answer.
- Đổi vote không làm sai số vote và reputation.
- User reputation âm bị chặn khi tạo answer và nhận status `403`.
- Dự án build/test thành công.

## 16. Kết quả kiểm tra

Lệnh kiểm tra build và test:

```bash
./gradlew clean test
```

Kết quả:

```text
BUILD SUCCESSFUL
```
