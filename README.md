# 🚀 Hướng Dẫn Toàn Diện Cho Team (Team Walkthrough)
> **Đồ án Lập trình Hướng đối tượng (OOP) - Java 17 Swing**  
> Dự án: **Interactive Dashboard & 2D Minigames (Battle Tank & Target Shooter)**

---

## 📌 1. Chuẩn Bị Môi Trường Làm Việc (Bắt Buộc Cho Cả Team)

### Yêu Cầu Phần Mềm:
1. **Java JDK 17:**
   - Kiểm tra trong Terminal: `java -version` và `javac -version` (bắt buộc phải là Java 17).
   - Nếu chưa có: Tải bản JDK 17 (khuyên dùng Eclipse Temurin 17 hoặc Oracle JDK 17).
2. **VS Code & Extension:**
   - Cài duy nhất extension: **Extension Pack for Java** (của Microsoft).
3. **Cấu hình JDK trên VS Code:**
   - Nhấn `Cmd + Shift + P` (Mac) hoặc `Ctrl + Shift + P` (Win) $\rightarrow$ gõ `Java: Configure Java Runtime`.
   - Tại tab **Project JDKs**, trỏ đường dẫn tới JDK 17 vừa cài.

---

## 🏗️ 2. Cấu Trúc Mã Nguồn & Phân Quyền Kiến Trúc

Dự án được cấu trúc theo mô hình **Domain-Driven tinh gọn**, bắt đầu từ root package `app`:

```text
OOP-Project/
├── .vscode/                          # Cấu hình tự động cho VS Code (F5 là chạy)
├── assets/                           # Nơi chứa tài nguyên game
│   ├── images/                       # dashboard/, tank/, shooter/
│   └── audio/                        # bgm/, sfx/ (.wav)
├── docs/                             # Sơ đồ Astah UML & Tài liệu thiết kế
│   └── TEAM_WALKTHROUGH.md           # File hướng dẫn này
├── bin/                              # Chứa file biên dịch .class (ĐÃ IGNORE TRÊN GIT)
└── src/
    └── app/
        ├── Main.java                 # Entry point khởi chạy ứng dụng
        ├── core/                     # [DÙNG CHUNG] Quản lý khung ứng dụng
        │   ├── GameWindow.java       # JFrame 1280x720 + CardLayout
        │   ├── SceneManager.java     # Điều hướng Dashboard <-> Games
        │   ├── Scene.java            # Interface chung cho mọi màn hình
        │   ├── AssetLoader.java      # Nạp ảnh an toàn (chạy được cả trên JAR)
        │   └── AudioManager.java     # Phát nhạc nền BGM & hiệu ứng SFX (.wav)
        ├── dashboard/                # [TEAM 1 PHỤ TRÁCH] Màn hình chính
        │   ├── DashboardPanel.java   # Phòng tương tác hover/click
        │   └── InteractiveItem.java  # Entity đồ vật phát sáng & bắt sự kiện
        └── games/
            ├── common/               # [TEAM 2 PHỤ TRÁCH] Core Engine dùng chung
            │   ├── GameObject.java   # Lớp cha thực thể (x, y, hitbox AABB)
            │   ├── GamePanel.java    # Khung game loop 60 FPS (Timer)
            │   └── Direction.java    # Enum 4 hướng: UP, DOWN, LEFT, RIGHT
            ├── tank/                 # [TEAM 2 PHỤ TRÁCH] Minigame Xe Tăng
            │   └── TankGamePanel.java
            └── shooter/              # [TEAM 2 PHỤ TRÁCH] Minigame Bắn Súng
                └── ShooterGamePanel.java
```

---

## 🔄 3. Cơ Chế Hoạt Động Cốt Lõi (Architecture Flow)

### Chuyển cảnh Đa hình (`SceneManager`):
Mọi màn hình (Dashboard, Tank Game, Shooter Game) đều implement interface `Scene`.  
`GameWindow` sử dụng `CardLayout` kích thước chuẩn **1280 x 720**.

```mermaid
flowchart TD
    Main[app.Main] -->|Khởi chạy| GameWindow[GameWindow 1280x720]
    GameWindow --> SceneManager[SceneManager]
    SceneManager -->|Mặc định| Dashboard[DashboardPanel]
    Dashboard -->|Bấm nút Xe Tăng| TankGame[TankGamePanel]
    Dashboard -->|Bấm nút Bắn Súng| ShooterGame[ShooterGamePanel]
    TankGame -->|Phím ESC| Dashboard
    ShooterGame -->|Phím ESC| Dashboard
```

### Quy tắc nạp Tài nguyên (Assets):
- Không dùng `new File("assets/...")` vì sẽ lỗi khi đóng gói file JAR.
- Luôn sử dụng bộ nạp tập trung:
  - Ảnh: `BufferedImage img = AssetLoader.loadImage("assets/images/tank/player.png");`
  - Âm thanh: `AudioManager.getInstance().playSfx("assets/audio/sfx/shoot.wav");`

---

## 👥 4. Phân Công Nhiệm Vụ 2 Team (Roadmap 4 Tuần)

### 🔹 Team 1: Dashboard $\rightarrow$ Shooter Game (Minigame Bắn Súng)
* **Tuần 1:**
  - Thiết kế Use Case và Class Diagram cho Dashboard trên Astah (`docs/usecase.astah`, `docs/class.astah`).
  - Sưu tầm ảnh background phòng thí nghiệm/phòng học và các icon đồ vật đặt trong phòng.
  - Chuẩn bị âm thanh click/hover (.wav).
* **Tuần 2:**
  - Hoàn thiện `DashboardPanel`: Hiệu ứng hover phát sáng viền đồ vật, click mở pop-up dialog giới thiệu hoặc chuyển scene.
  - Nghiệm thu dứt điểm tính năng phòng Dashboard.
* **Tuần 3:**
  - Thiết kế sơ đồ lớp `games.shooter` trong Astah.
  - Triển khai game bắn súng trong `ShooterGamePanel`:
    - Pháo quay nòng theo tọa độ chuột (`Math.atan2`).
    - Click chuột bắn đạn bay theo góc.
    - Quái/mục tiêu rơi từ trên xuống, tính điểm khi đạn chạm mục tiêu.
* **Tuần 4:**
  - Đồng bộ sơ đồ lớp Astah khớp 100% tên biến/hàm với code Java thực tế.
  - Xuất các file ảnh sơ đồ `.png` lưu vào thư mục `docs/`.

---

### 🔹 Team 2: Core Game Engine $\rightarrow$ Tank Game (Minigame Xe Tăng)
* **Tuần 1:**
  - Thiết kế Class Diagram cho Game Engine (`GameObject`, `GamePanel`, `Direction`) và Sequence Diagram va chạm xe tăng.
  - Chuẩn bị sprite xe tăng người chơi, xe tăng địch, gạch, thép và tiếng đạn bắn/nổ.
* **Tuần 2:**
  - Tối ưu hóa Game Loop 60 FPS trong `app.games.common.GamePanel`.
  - Xây dựng ma trận bản đồ 2D cho xe tăng (`MapTile`: tường gạch phá được, tường thép bất tử).
  - Lập trình di chuyển 4 hướng cho xe tăng người chơi bằng phím `W, A, S, D` hoặc phím mũi tên (xử lý va chạm không đi xuyên tường).
* **Tuần 3:**
  - Thêm cơ chế đạn xe tăng bắn phá tường gạch.
  - Thêm AI cho xe tăng địch: Tự động đổi hướng khi gặp vật cản và bắn đạn ngẫu nhiên.
  - Tính điểm và cơ chế trừ máu khi xe tăng bị trúng đạn.
  - Màn hình Game Over / Victory và nút chơi lại.
* **Tuần 4:**
  - Tinh chỉnh cân bằng tốc độ bắn và độ khó minigame.
  - Xuất file chạy thử nghiệm `app.jar` và chạy demo trên cả máy Mac & Windows.

---

## 🛠️ 5. Hướng Dẫn Chạy & Kiểm Thử Cho Thành Viên

### Cách 1: Chạy bằng F5 trên VS Code
1. Mở thư mục gốc `oop-project` bằng VS Code.
2. Mở file `src/app/Main.java`.
3. Nhấn phím **`F5`** (hoặc chọn menu **Run $\rightarrow$ Start Debugging**).

### Cách 2: Chạy và Biên Dịch bằng Terminal
```bash
# 1. Biên dịch toàn bộ mã nguồn vào thư mục bin
javac -d bin -sourcepath src src/app/Main.java

# 2. Khởi chạy ứng dụng
java -cp bin app.Main
```

### Cách 3: Đóng Gói Thành File Chạy Độc Lập (.JAR)
```bash
# Đóng gói Runnable JAR kèm tài nguyên assets
jar --create --file app.jar --main-class app.Main -C bin . -C . assets

# Chạy thử file JAR vừa xuất
java -jar app.jar
```

---

## 🌿 6. Quy Tắc Làm Việc Với Git (Tránh Xung Đột)

1. **Tuyệt đối không commit thư mục `bin/` hay file `.class`:**
   - Repo đã có sẵn file `.gitignore`. Trước khi `git add`, hãy gõ `git status` kiểm tra kỹ.
2. **Quy tắc chia nhánh:**
   - Nhánh `main`: Chỉ chứa code đã chạy ổn định và có thể demo được.
   - Nhánh `feature/dashboard-shooter`: Nhánh làm việc của **Team 1**.
   - Nhánh `feature/engine-tank`: Nhánh làm việc của **Team 2**.
3. **Quy trình đẩy code hàng ngày:**
   ```bash
   git checkout -b feature/ten-tinh-nang
   git add .
   git commit -m "feat: mo ta cong viec da lam"
   git push origin feature/ten-tinh-nang
   ```
   Tạo Pull Request trên GitHub để cả 2 team cùng review trước khi merge vào `main`.
