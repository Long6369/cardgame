# 🎮 Java Multithreaded RPG Battle Arena

## 1. Giới thiệu
Dự án là một ứng dụng Console Game RPG đánh theo lượt được viết bằng Java. Điểm đặc biệt của dự án là việc áp dụng các kỹ thuật **Lập trình đa luồng (Multithreading)** để quản lý logic trận đấu, tranh thứ tự lượt và xử lý thời gian thực.

## 2. Các điểm nổi bật về Kỹ thuật
* **Quản lý luồng nâng cao:** Sử dụng `ExecutorService`, `Future` và `Thread Pool`.
* **Đồng bộ hóa (Synchronization):** Sử dụng cơ chế `wait/notify` và `synchronized` để điều phối lượt giữa các Thread nhân vật.
* **Xử lý Non-blocking:** Cho phép đếm ngược thời gian (Countdown) trong khi chờ người chơi nhập dữ liệu từ bàn phím.
* **Mô hình MVC:** Chia tách rõ ràng giữa dữ liệu (Model), giao diện (View) và logic điều khiển (Controller).

## 3. Cấu trúc thư mục chính
* `org.example.model`: Chứa các thực thể như `Player`, `Boss`, `Entity`, `Card`, `Deck`.
* `org.example.controller`: Chứa `Arena` (điều phối trận đấu) và `GameController` (xử lý lượt chơi).
* `org.example.view`: Chứa `GameView` để hiển thị thông báo.

## 4. Cách chạy dự án
1. Mở dự án trong một IDE (IntelliJ, Eclipse, hoặc VS Code).
2. Đảm bảo file `CardDatabase.csv` nằm đúng đường dẫn `src/main/resources/`.
3. Chạy file `Main.java`.

## 5. Luồng hoạt động chính
1. Khởi tạo người chơi và Boss.
2. Nạp bộ bài từ file CSV.
3. `Arena` kích hoạt cuộc đua giành lượt đánh (Race for Turn Order).
4. Các Thread của nhân vật được khởi chạy và chờ tín hiệu từ `Arena`.
5. Trận đấu diễn ra cho đến khi có một bên chiến thắng.
