# 📐 TÀI LIỆU KIẾN TRÚC & SƠ ĐỒ UML TOÀN DỰ ÁN (OOP JAVA 17 SWING)

Tài liệu này cung cấp giải thích chi tiết mã nguồn [`DashboardPanel.java`](../src/app/dashboard/DashboardPanel.java) và hệ thống sơ đồ UML (Class Diagram, Sequence Diagram, Activity Diagram) chuẩn chỉnh cho toàn bộ đồ án OOP.

---

## 1. GIẢI THÍCH CHI TIẾT MÃ NGUỒN `DashboardPanel.java`

`DashboardPanel` kế thừa từ `JPanel` và hiện thực interface `Scene`. Đây là màn hình trung tâm của đồ án, đóng vai trò một **phòng bảo tàng ảo 180 độ** kết nối người dùng với các hiện vật và minigames.

### 🔹 1.1. Kiến trúc Đa hướng nhìn (`enum ViewDirection`)

```java
public enum ViewDirection {
    TANK_VIEW("Gian Xe Tăng 843 (Bảo vật Quốc gia)", "assets/images/dashboard/1.png"),
    EXHIBIT_VIEW("Gian Kỷ Vật & Vũ Khí Chiến Dịch (180°)", "assets/images/dashboard/2.png");
}
```

- **Mục đích:** Đóng gói thông tin của 2 góc nhìn đối xứng 180°. Mỗi trạng thái gắn liền với:
  - Tên tiêu đề hiển thị trên header.
  - Đường dẫn ảnh nền tương ứng (`1.png` và `2.png`).
- **Tính chất OOP:** Ứng dụng **State Pattern** đơn giản hóa thông qua enum, giúp dễ dàng mở rộng thêm góc nhìn thứ 3, thứ 4 nếu sau này bổ sung ảnh.

### 🔹 1.2. Quản lý Tọa độ & Hitbox tương tác

```java
private final Rectangle tankHitbox = new Rectangle(540, 200, 420, 350);
private final Rectangle docsBtnBounds = new Rectangle(760, 275, 190, 36);
private final Rectangle gameBtnBounds = new Rectangle(760, 320, 190, 36);
private final Rectangle turnBtnBounds = new Rectangle(530, 640, 220, 48);
private final Rectangle cabinetHitbox = new Rectangle(400, 240, 480, 360);
```

- **Kỹ thuật Hitbox AABB:** Sử dụng lớp chuẩn `java.awt.Rectangle` để định vị vùng không gian của xe tăng, các nút bấm con, nút quay 180°, và tủ trưng bày trên độ phân giải chuẩn 1280x720.
- **Biến cờ hiệu trạng thái (Flags):** `isTankHovered`, `isDocsBtnHovered`, `isGameBtnHovered`, `isTurnBtnHovered`, `isCabinetHovered` để tối ưu hóa việc đổi màu viền, con trỏ chuột (`HAND_CURSOR`) và chỉ vẽ các thẻ hành động khi cần thiết.

### 🔹 1.3. Cơ chế Lắng nghe Sự kiện (`MouseAdapter` & `KeyAdapter`)

- **`handleMouseMove(mx, my)`:**
  - Kiểm tra xem tọa độ con trỏ chuột `(mx, my)` có nằm trong hitbox nào bằng `bounds.contains(mx, my)`.
  - Tự động chuyển đổi con trỏ chuột: Biến thành hình bàn tay chỉ trỏ (`HAND_CURSOR`) khi chạm vào vật thể tương tác và trở về mặc định khi ra ngoài.
- **`handleMouseClick(mx, my)`:**
  - Nếu click vào `turnBtnBounds`: Gọi `toggleDirection()` để xoay 180°.
  - Nếu click vào `docsBtnBounds` hoặc thân xe tăng: Mở hộp thoại `TankDocsDialog`.
  - Nếu click vào `gameBtnBounds`: Chuyển cảnh sang `TANK_GAME`.
  - Nếu ở hướng tủ kính và click vào `cabinetHitbox`: Chuyển cảnh sang `SHOOTER_GAME`.
- **Phím tắt nhanh:** Lắng nghe phím `Space`, `Left`, `Right` để xoay góc nhìn mà không cần click chuột.

### 🔹 1.4. Vòng đời Scene (`Scene Lifecycle`)

- **`onEnter()`:** Khi chuyển từ game khác về Dashboard, yêu cầu chiếm lại focus bàn phím (`requestFocusInWindow()`) và vẽ lại màn hình (`repaint()`).
- **`onExit()`:** Khi rời khỏi Dashboard để vào Game, reset toàn bộ trạng thái hover về `false` để tránh lưu rác giao diện khi quay lại.

### 🔹 1.5. Pipeline Đồ họa Vẽ 2D (`paintComponent`)

Hàm vẽ được phân tách thành các module con rất rõ ràng:

1. `drawImage(...)`: Nạp ảnh 180° từ cache của `AssetLoader` vẽ tràn khung 1280x720.
2. `drawOverlayBars(...)`: Vẽ dải gradient tối nhẹ ở đỉnh (header) và đáy (footer) giúp chữ và nút bấm luôn nổi bật, dễ đọc.
3. `drawHeader(...)`: Vẽ tiêu đề bảo tàng và góc nhìn hiện tại (0° hoặc 180°).
4. `drawTurnButton(...)`: Vẽ nút bo tròn "Quay 180° (Đổi góc)".
5. `drawTankInteractions(...)`:
   - Khi chưa hover: Vẽ điểm beacon nhấp nháy định vị xe tăng.
   - Khi hover: Vẽ viền quang học nét đứt màu vàng bao quanh xe tăng, đồng thời vẽ **Floating Action Card** chứa 2 nút con `[📖 Xem Chi Tiết (Docs)]` và `[🎮 Vào Trận Địa Xe Tăng]`.
6. `drawExhibitInteractions(...)`: Vẽ highlight tủ kính hiện vật ở góc nhìn 180°.

---

## 2. SƠ ĐỒ UML CLASS DIAGRAM (TOÀN DỰ ÁN)

Sơ đồ thể hiện đầy đủ cấu trúc phân tầng: **Core Engine**, **Dashboard & Docs**, và **Minigames**.

```mermaid
classDiagram
    direction TB

    %% ================= CORE PACKAGE =================
    namespace app_core {
        class Scene {
            <<interface>>
            +getSceneName() String
            +getPanel() JPanel
            +onEnter() void
            +onExit() void
        }

        class GameWindow {
            -JFrame frame
            -CardLayout cardLayout
            -JPanel container
            +WINDOW_WIDTH int = 1280
            +WINDOW_HEIGHT int = 720
            +addScene(Scene scene) void
            +showScene(String sceneName) void
            +display() void
            +getFrame() JFrame
        }

        class SceneManager {
            -static SceneManager instance
            -GameWindow gameWindow
            -Map~String, Scene~ scenes
            -Scene currentScene
            +getInstance() SceneManager
            +registerScene(Scene scene) void
            +switchScene(String sceneName) void
            +getCurrentScene() Scene
        }

        class AssetLoader {
            -static Map~String, BufferedImage~ CACHE
            +loadImage(String path) BufferedImage
            -loadRawImage(String path) BufferedImage
        }

        class AudioManager {
            -static AudioManager instance
            -Clip currentBgm
            +getInstance() AudioManager
            +loadClip(String path) Clip
            +playBgm(String path, boolean loop) void
            +stopBgm() void
            +playSfx(String path) void
        }
    }

    %% ================= DASHBOARD PACKAGE =================
    namespace app_dashboard {
        class DashboardPanel {
            +SCENE_NAME String = "DASHBOARD"
            -ViewDirection currentDirection
            -BufferedImage bgTankView
            -BufferedImage bgExhibitView
            -InteractiveItem tankItem
            -InteractiveItem docsButtonItem
            -InteractiveItem gameButtonItem
            -InteractiveItem turnButtonItem
            -InteractiveItem cabinetItem
            -InteractiveItem weaponDocsButtonItem
            -InteractiveItem weaponGameButtonItem
            +DashboardPanel()
            -initInteractiveItems() void
            -preloadImages() void
            -setupListeners() void
            +toggleDirection() void
            -openTankDocs() void
            -openWeaponDocs() void
            -handleMouseMove(int mx, int my) void
            -handleMouseClick(int mx, int my) void
            #paintComponent(Graphics g) void
        }

        class ViewDirection {
            <<enumeration>>
            TANK_VIEW
            EXHIBIT_VIEW
            -String title
            -String imagePath
            +getTitle() String
            +getImagePath() String
        }

        class InteractiveItem {
            -String id
            -String name
            -String description
            -Rectangle bounds
            -boolean hovered
            -Runnable onClickAction
            +contains(int mx, int my) boolean
            +render(Graphics2D g) void
            +triggerClick() void
            +isHovered() boolean
            +setHovered(boolean hovered) void
        }

        class BaseDocsDialog {
            <<abstract>>
            #Color BG_DARK$
            #Color CARD_BG$
            #Color TEXT_MUTED$
            +BaseDocsDialog(Frame parent, String title, int width, int height)
            #createBodyContent()* JComponent
            #getBadgeText()* String
            #getTitleText()* String
            #getSubtitleText()* String
            #getAccentColor()* Color
            #getGameButtonText()* String
            #getGameSceneTarget()* String
            #getGameButtonColor()* Color
        }

        class TankDocsDialog {
            -Color GOLD_ACCENT$
            +TankDocsDialog(Frame parent)
            #createBodyContent() JComponent
        }

        class WeaponDocsDialog {
            -Color CYAN_ACCENT$
            +WeaponDocsDialog(Frame parent)
            #createBodyContent() JComponent
        }
    }

    %% ================= GAMES PACKAGE =================
    namespace app_games {
        class GamePanel {
            <<abstract>>
            +TARGET_FPS int = 60
            +FRAME_DELAY_MS int = 16
            #Timer gameTimer
            #boolean running
            #String sceneName
            +startGame() void
            +pauseGame() void
            #updateGame()* void
            #renderGame(Graphics2D g)* void
            #paintComponent(Graphics g) void
        }

        class GameObject {
            <<abstract>>
            #int x
            #int y
            #int width
            #int height
            #boolean active
            +update()* void
            +render(Graphics2D g)* void
            +getBounds() Rectangle
            +collidesWith(GameObject other) boolean
        }

        class Direction {
            <<enumeration>>
            UP
            DOWN
            LEFT
            RIGHT
            -int dx
            -int dy
            +getDx() int
            +getDy() int
        }

        class TankGamePanel {
            +SCENE_NAME String = "TANK_GAME"
            #updateGame() void
            #renderGame(Graphics2D g) void
        }

        class ShooterGamePanel {
            +SCENE_NAME String = "SHOOTER_GAME"
            #updateGame() void
            #renderGame(Graphics2D g) void
        }
    }

    class Main {
        +main(String[] args)$ void
    }

    %% ================= RELATIONSHIPS =================
    Main ..> GameWindow : Khởi tạo
    Main ..> SceneManager : Đăng ký Scenes
    SceneManager o-- GameWindow : Quản lý khung
    SceneManager o-- Scene : Đa hình danh sách Scenes

    Scene <|.. DashboardPanel : implements
    Scene <|.. GamePanel : implements
    GamePanel <|-- TankGamePanel : extends
    GamePanel <|-- ShooterGamePanel : extends

    DashboardPanel *-- ViewDirection : Chứa trạng thái góc nhìn
    DashboardPanel o-- InteractiveItem : Quản lý thực thể tương tác
    BaseDocsDialog <|-- TankDocsDialog : Kế thừa (Inheritance)
    BaseDocsDialog <|-- WeaponDocsDialog : Kế thừa (Inheritance)
    DashboardPanel ..> TankDocsDialog : Khởi tạo xem Docs
    DashboardPanel ..> WeaponDocsDialog : Khởi tạo xem Docs
    DashboardPanel ..> AssetLoader : Nạp ảnh 180°
    DashboardPanel ..> SceneManager : Chuyển cảnh

    GamePanel o-- GameObject : Chứa thực thể game
    GameObject ..> Direction : Sử dụng hướng di chuyển
    BaseDocsDialog ..> SceneManager : Chuyển sang Minigame đa hình
```

---

## 3. SƠ ĐỒ UML SEQUENCE DIAGRAM (CHU TRÌNH TOÀN DỰ ÁN)

Sơ đồ trình tự mô tả trọn vẹn luồng từ khi người dùng khởi chạy ứng dụng, tương tác với Dashboard 180°, đọc hồ sơ xe tăng 843, vào minigame xe tăng và ấn ESC quay về.

```mermaid
sequenceDiagram
    autonumber
    actor User as Người dùng
    participant Main as app.Main
    participant GW as GameWindow
    participant SM as SceneManager
    participant Dash as DashboardPanel
    participant Dialog as TankDocsDialog
    participant Tank as TankGamePanel

    Note over User, Main: GIAI ĐOẠN 1: KHỞI TẠO ỨNG DỤNG
    User->>Main: Chạy app (F5 / terminal)
    Main->>GW: new GameWindow("OOP Project")
    GW->>GW: Khởi tạo JFrame 1280x720 + CardLayout
    Main->>SM: new SceneManager(GW)
    Main->>Dash: new DashboardPanel()
    Main->>Tank: new TankGamePanel()
    Main->>SM: registerScene(Dash), registerScene(Tank)
    Main->>SM: switchScene("DASHBOARD")
    SM->>GW: showScene("DASHBOARD")
    SM->>Dash: onEnter() -> requestFocusInWindow()
    Main->>GW: display() (setVisible true)

    Note over User, Dash: GIAI ĐOẠN 2: TƯƠNG TÁC DASHBOARD 180°
    User->>Dash: Di chuột vào nút "Quay 180°" / Bấm Space
    Dash->>Dash: toggleDirection() (Đổi sang EXHIBIT_VIEW 2.png)
    Dash->>Dash: repaint() (Hiển thị gian kỷ vật)
    User->>Dash: Bấm Space lần nữa
    Dash->>Dash: toggleDirection() (Đổi về TANK_VIEW 1.png)

    Note over User, Dialog: GIAI ĐOẠN 3: HOVER XE TĂNG & ĐỌC DOCS
    User->>Dash: Di chuột vào vùng Xe Tăng 843
    Dash->>Dash: handleMouseMove() -> isTankHovered = true
    Dash->>Dash: repaint() (Vẽ viền vàng + Card [Docs] & [Play])
    User->>Dash: Click nút "📖 Xem Chi Tiết (Docs)"
    Dash->>Dialog: new TankDocsDialog(parentFrame)
    Dialog->>User: Hiển thị Modal Docs (Lịch sử 30/4/1975 & Specs xe tăng)

    Note over User, Tank: GIAI ĐOẠN 4: VÀO MINIGAME & THOÁT RA
    User->>Dialog: Bấm "🎮 Vào Chơi Minigame Xe Tăng"
    Dialog->>Dialog: dispose()
    Dialog->>SM: switchScene("TANK_GAME")
    SM->>Dash: onExit() (Tắt hover, dọn trạng thái)
    SM->>GW: showScene("TANK_GAME")
    SM->>Tank: onEnter() -> startGame() (Bật Timer 60 FPS)
    SM->>Tank: requestFocusInWindow() (Nhận phím W, A, S, D)

    loop Game Loop 60 FPS
        Tank->>Tank: updateGame() (Tọa độ xe, đạn)
        Tank->>Tank: repaint() -> renderGame()
    end

    User->>Tank: Bấm phím [ESC]
    Tank->>SM: switchScene("DASHBOARD")
    SM->>Tank: onExit() -> pauseGame() (Dừng Timer 60 FPS)
    SM->>GW: showScene("DASHBOARD")
    SM->>Dash: onEnter() -> vẽ lại phòng bảo tàng
```

---

## 4. SƠ ĐỒ UML ACTIVITY DIAGRAM (SƠ ĐỒ HOẠT ĐỘNG TOÀN DỰ ÁN)

Sơ đồ hoạt động biểu diễn các luồng quyết định, rẽ nhánh tương tác của người dùng từ khi mở ứng dụng cho đến khi kết thúc.

```mermaid
flowchart TD
    Start([Bắt đầu khởi chạy ứng dụng]) --> InitApp[Khởi tạo GameWindow & Đăng ký Scenes]
    InitApp --> ShowDash[Hiển thị Dashboard ở góc nhìn 0° - Gian Xe Tăng 843]

    ShowDash --> UserAction{Người dùng thao tác gì?}

    %% Nhánh 1: Quay góc nhìn
    UserAction -- "Bấm nút 'Quay 180°' hoặc phím Space" --> ToggleView[Chuyển đổi góc nhìn 180°]
    ToggleView --> CheckDir{Góc nhìn hiện tại?}
    CheckDir -- "0° -> 180°" --> View2[Hiển thị Gian Kỷ Vật & Tủ Kính 2.png]
    CheckDir -- "180° -> 0°" --> View1[Hiển thị Gian Xe Tăng 843 1.png]
    View2 --> UserAction
    View1 --> UserAction

    %% Nhánh 2: Tương tác tủ kính ở hướng 2
    UserAction -- "Di chuột vào tủ kính ở hướng 180°" --> HoverCab[Hiển thị highlight tủ vũ khí & Gợi ý vào game]
    HoverCab --> ClickCab{Người dùng click chuột?}
    ClickCab -- Có --> SwitchShooter[SceneManager.switchScene 'SHOOTER_GAME']
    ClickCab -- Không --> UserAction

    %% Nhánh 3: Tương tác Xe Tăng 843 ở hướng 1
    UserAction -- "Di chuột vào Xe Tăng 843 ở hướng 0°" --> HoverTank[Hiển thị viền vàng + Thẻ lựa chọn]
    HoverTank --> TankChoice{Chọn chức năng nào?}

    %% Xem Docs
    TankChoice -- "Click 'Xem Chi Tiết (Docs)'" --> OpenDocs[Mở Modal TankDocsDialog]
    OpenDocs --> ReadDocs[Đọc Lịch Sử 30/4/1975 & Thông Số Kỹ Thuật T-54B]
    ReadDocs --> DocsAction{Thao tác trên Dialog?}
    DocsAction -- "Click Đóng" --> CloseDialog[Đóng Dialog] --> ShowDash
    DocsAction -- "Click 'Vào Chơi Game'" --> CloseAndPlay[Đóng Dialog] --> SwitchTank[SceneManager.switchScene 'TANK_GAME']

    %% Chơi Tank Game trực tiếp
    TankChoice -- "Click 'Vào Trận Địa Xe Tăng'" --> SwitchTank

    %% Luồng Minigame Xe Tăng
    SwitchTank --> StartTankLoop[Kích hoạt GameLoop 60 FPS cho TankGamePanel]
    StartTankLoop --> PlayingTank[Người chơi điều khiển xe tăng chiến đấu]
    PlayingTank --> TankESC{Bấm phím ESC?}
    TankESC -- Có --> StopTankLoop[pauseGame: Dừng GameLoop 60 FPS] --> ShowDash
    TankESC -- Không --> PlayingTank

    %% Luồng Minigame Bắn Súng
    SwitchShooter --> StartShooterLoop[Kích hoạt GameLoop 60 FPS cho ShooterGamePanel]
    StartShooterLoop --> PlayingShooter[Người chơi ngắm bắn mục tiêu]
    PlayingShooter --> ShooterESC{Bấm phím ESC?}
    ShooterESC -- Có --> StopShooterLoop[pauseGame: Dừng GameLoop 60 FPS] --> ShowDash
    ShooterESC -- Không --> PlayingShooter

    %% Nhánh đóng ứng dụng
    UserAction -- "Bấm dấu X góc cửa sổ" --> ExitApp([Kết thúc chương trình])
```
