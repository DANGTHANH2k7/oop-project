# 🏛️ TÀI LIỆU KỸ THUẬT & SƠ ĐỒ UML MODULE DASHBOARD (CHUẨN 4 TRỤ CỘT OOP)

> **Package:** `app.dashboard`  
> **Dự án:** OOP Java 17 Swing Game Project  
> **Kiến trúc:** Đáp ứng chuẩn chỉnh **4 Trụ Cột Lập Trình Hướng Đối Tượng (OOP)**

---

## 1. 4 TRỤ CỘT OOP TRONG MODULE DASHBOARD

Module `app.dashboard` được tái cấu trúc (refactor) bài bản nhằm thể hiện mẫu mực 4 trụ cột của lập trình hướng đối tượng:

```mermaid
mindmap
  root((4 Trụ Cột OOP trong Dashboard))
    Đóng Gói (Encapsulation)
      Private / Protected fields
      InteractiveItem đóng gói Hitbox, Hover, Callback
      BaseDocsDialog đóng gói Layout, Theme, Phím ESC
    Kế Thừa (Inheritance)
      BaseDocsDialog kế thừa JDialog
      TankDocsDialog kế thừa BaseDocsDialog
      WeaponDocsDialog kế thừa BaseDocsDialog
      DashboardPanel kế thừa JPanel
    Đa Hình (Polymorphism)
      DashboardPanel hiện thực Scene (SceneManager điều hướng)
      BaseDocsDialog điều hướng minigame đa hình qua getGameSceneTarget
      InteractiveItem hỗ trợ Callback đa hình qua Runnable
    Trừu Tượng (Abstraction)
      Interface Scene trừu tượng hóa màn hình
      BaseDocsDialog áp dụng Template Method Pattern
      AssetLoader ẩn giấu cơ chế nạp stream và cache ảnh
```

### 🔹 1.1. Tính Đóng Gói (Encapsulation)

- **Bảo vệ dữ liệu:** Tất cả thuộc tính của `InteractiveItem`, `BaseDocsDialog`, `DashboardPanel` đều được đặt phạm vi truy cập `private` hoặc `protected`. Dữ liệu chỉ được truy xuất qua getter/setter có kiểm soát.
- **Đóng gói hành vi (Behavioral Encapsulation):**
  - Lớp [`InteractiveItem`](../src/app/dashboard/InteractiveItem.java) đóng gói toàn bộ tọa độ hình học `Rectangle`, trạng thái di chuột `hovered`, nhãn hiển thị và hành vi click `Runnable onClickAction`.
  - Lớp [`BaseDocsDialog`](../src/app/dashboard/BaseDocsDialog.java) đóng gói toàn bộ cấu hình modal, màu sắc chủ đạo (`BG_DARK`, `CARD_BG`, `TEXT_MUTED`), đăng ký phím tắt `ESC` cấp độ cửa sổ (`getRootPane().registerKeyboardAction`).

### 🔹 1.2. Tính Kế Thừa (Inheritance)

- **Phân cấp kế thừa chuẩn mực:**
  ```text
  JDialog (Swing)
     └── BaseDocsDialog (Lớp trừu tượng khung sườn hồ sơ bảo tàng)
            ├── TankDocsDialog (Hồ sơ Xe tăng 843)
            └── WeaponDocsDialog (Ma trận hồ sơ Vũ khí & Khí tài)
  ```
- **Tái sử dụng mã nguồn (Code Reuse):**
  - `TankDocsDialog` và `WeaponDocsDialog` không cần lặp lại bất kỳ dòng code nào về việc tạo cửa sổ, định vị kích thước, tạo nút Đóng (ESC), đăng ký phím tắt hay tạo thanh Header/Footer. Toàn bộ logic nền tảng được thừa kế từ [`BaseDocsDialog`](../src/app/dashboard/BaseDocsDialog.java).

### 🔹 1.3. Tính Đa Hình (Polymorphism)

- **Đa hình qua Interface:** `DashboardPanel` hiện thực interface [`Scene`](../src/app/core/Scene.java). `SceneManager` chỉ cần gọi `currentScene.onEnter()` và `currentScene.onExit()` mà không cần biết đó là màn hình Dashboard, Xe Tăng hay Bắn Súng.
- **Đa hình qua Lớp trừu tượng (Template Method Pattern):**
  - Trong `BaseDocsDialog`, nút bấm chơi game ở footer gọi:

    ```java
    SceneManager.getInstance().switchScene(getGameSceneTarget());
    ```

    - Nếu đối tượng thực thi là `TankDocsDialog` $\rightarrow$ `getGameSceneTarget()` trả về `"TANK_GAME"`.
    - Nếu đối tượng thực thi là `WeaponDocsDialog` $\rightarrow$ `getGameSceneTarget()` trả về `"SHOOTER_GAME"`.

- **Đa hình qua Callback (Functional Interface):** Thuộc tính `Runnable onClickAction` trong `InteractiveItem` cho phép gán đa dạng các hành vi khác nhau (`this::openTankDocs`, `this::openWeaponDocs`, `() -> switchScene(...)`) mà không cần tạo thêm nhiều class con thừa thãi.

### 🔹 1.4. Tính Trừu Tượng (Abstraction)

- **Ẩn giấu độ phức tạp:**
  - `BaseDocsDialog` trừu tượng hóa khái niệm "Hồ sơ bảo tàng". Nó định nghĩa các phương thức trừu tượng:
    ```java
    protected abstract JComponent createBodyContent();
    protected abstract String getBadgeText();
    protected abstract String getTitleText();
    protected abstract String getGameSceneTarget();
    ```
    Các lớp con chỉ cần tập trung 100% vào nghiệp vụ nội dung tài liệu mà không cần quan tâm đến cách chia lưới `BorderLayout`, `BoxLayout` hay cơ chế quản lý Focus của Swing.

---

## 2. SƠ ĐỒ UML CLASS DIAGRAM (MODULE DASHBOARD)

```mermaid
classDiagram
    direction TB

    %% ================= EXTERNAL INTERFACES =================
    class Scene {
        <<interface>>
        +getSceneName() String
        +getPanel() JPanel
        +onEnter() void
        +onExit() void
    }

    class JPanel {
        <<Swing Component>>
    }

    class JDialog {
        <<Swing Dialog>>
    }

    %% ================= DASHBOARD CLASSES =================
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
        +getSceneName() String
        +getPanel() JPanel
        +onEnter() void
        +onExit() void
        #paintComponent(Graphics g) void
        -drawOverlayBars(Graphics2D g, int w, int h) void
        -drawHeader(Graphics2D g, int w) void
        -drawTurnButton(Graphics2D g) void
        -drawTankInteractions(Graphics2D g) void
        -drawExhibitInteractions(Graphics2D g) void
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
        +InteractiveItem(String id, String name, String desc, Rectangle bounds, Runnable action)
        +contains(int mx, int my) boolean
        +render(Graphics2D g) void
        +triggerClick() void
        +getId() String
        +getName() String
        +getDescription() String
        +getBounds() Rectangle
        +isHovered() boolean
        +setHovered(boolean hovered) void
    }

    class BaseDocsDialog {
        <<abstract>>
        #Color BG_DARK$
        #Color CARD_BG$
        #Color TEXT_MUTED$
        +BaseDocsDialog(Frame parent, String title, int width, int height)
        -initLayout() void
        -setupKeyBindings() void
        -createHeaderPanel() JPanel
        -createFooterPanel() JPanel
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
        -createHistoryTab() JScrollPane
        -createSpecsTab() JScrollPane
        #getBadgeText() String
        #getTitleText() String
        #getSubtitleText() String
        #getAccentColor() Color
        #getGameButtonText() String
        #getGameSceneTarget() String
        #getGameButtonColor() Color
    }

    class WeaponDocsDialog {
        -Color CYAN_ACCENT$
        +WeaponDocsDialog(Frame parent)
        #createBodyContent() JComponent
        #getBadgeText() String
        #getTitleText() String
        #getSubtitleText() String
        #getAccentColor() Color
        #getGameButtonText() String
        #getGameSceneTarget() String
        #getGameButtonColor() Color
    }

    %% ================= RELATIONSHIPS =================
    JPanel <|-- DashboardPanel : Kế thừa (Inheritance)
    Scene <|.. DashboardPanel : Hiện thực (Realization)
    JDialog <|-- BaseDocsDialog : Kế thừa (Inheritance)

    BaseDocsDialog <|-- TankDocsDialog : Kế thừa (Inheritance)
    BaseDocsDialog <|-- WeaponDocsDialog : Kế thừa (Inheritance)

    DashboardPanel *-- ViewDirection : currentDirection (Đóng gói)
    DashboardPanel o-- InteractiveItem : Quản lý thực thể (Aggregation)

    DashboardPanel ..> TankDocsDialog : Khởi tạo (Dependency)
    DashboardPanel ..> WeaponDocsDialog : Khởi tạo (Dependency)
```

---

## 3. SƠ ĐỒ UML SEQUENCE DIAGRAM (CHU TRÌNH TƯƠNG TÁC DASHBOARD)

Sơ đồ thể hiện chu trình tương tác đầy đủ giữa người dùng, `DashboardPanel`, các `InteractiveItem` và hệ thống kế thừa `BaseDocsDialog`:

```mermaid
sequenceDiagram
    autonumber
    actor User as Người dùng
    participant DP as DashboardPanel
    participant TankItem as tankItem: InteractiveItem
    participant CabItem as cabinetItem: InteractiveItem
    participant TurnItem as turnButtonItem: InteractiveItem
    participant TankDlg as TankDocsDialog
    participant WpnDlg as WeaponDocsDialog
    participant SM as SceneManager

    %% Luồng 1: Xoay góc nhìn 180 độ
    User->>DP: Click nút "Quay 180°" (hoặc phím Space)
    DP->>TurnItem: triggerClick()
    TurnItem->>DP: toggleDirection()
    DP->>DP: currentDirection = EXHIBIT_VIEW (2.png)
    DP->>DP: repaint() -> Hiển thị Gian Kỷ Vật & Tủ Súng

    %% Luồng 2: Xem Ma trận Vũ khí ở Hướng 2
    User->>DP: Di chuột vào tủ kính vũ khí
    DP->>CabItem: setHovered(true)
    DP->>DP: repaint() (Hiện viền xanh + Card lựa chọn)
    User->>DP: Click nút [📖 Xem Hồ Sơ Vũ Khí (Docs)]
    DP->>WpnDlg: new WeaponDocsDialog(parentFrame)
    WpnDlg->>WpnDlg: super(BaseDocsDialog) -> tạo Header, Matrix Table, Footer, gán phím ESC
    WpnDlg->>User: Hiển thị Ma Trận 2 Hàng (Mũ, AK-47, B-41, Lựu đạn, Vô tuyến)

    %% Thoát dialog bằng phím ESC
    User->>WpnDlg: Bấm phím [ESC]
    WpnDlg->>WpnDlg: dispose() -> Trở về Dashboard an toàn

    %% Luồng 3: Mở Hồ sơ Xe tăng & Chuyển sang Minigame
    User->>DP: Bấm Space quay về Hướng 1 (TANK_VIEW)
    User->>DP: Click nút [📖 Xem Chi Tiết (Docs) Xe Tăng]
    DP->>TankDlg: new TankDocsDialog(parentFrame)
    TankDlg->>User: Hiển thị Hồ sơ Xe Tăng 843 (Lịch sử & Specs)
    User->>TankDlg: Click nút [🎮 Vào Chơi Minigame Xe Tăng]
    TankDlg->>TankDlg: dispose()
    TankDlg->>SM: switchScene(getGameSceneTarget() -> "TANK_GAME")
    SM->>DP: onExit()
    SM->>SM: Lật thẻ giao diện sang TankGamePanel
```

---

## 4. SƠ ĐỒ UML STATE MACHINE DIAGRAM (MÁY TRẠNG THÁI GÓC NHÌN)

```mermaid
stateDiagram-v2
    [*] --> TANK_VIEW : Mặc định khi khởi chạy

    state TANK_VIEW {
        [*] --> Idle_Tank : Chưa rê chuột vào xe tăng
        Idle_Tank --> Hovering_Tank : Rê chuột vào hitbox xe tăng 843
        Hovering_Tank --> Tank_Docs_Opened : Click [Xem Docs Xe Tăng]
        Tank_Docs_Opened --> Hovering_Tank : Phím ESC / Đóng
        Hovering_Tank --> Idle_Tank : Chuột rời khỏi hitbox
    }

    state EXHIBIT_VIEW {
        [*] --> Idle_Exhibit : Chưa rê chuột vào tủ kính
        Idle_Exhibit --> Hovering_Cabinet : Rê chuột vào hitbox tủ kính
        Hovering_Cabinet --> Weapon_Docs_Opened : Click [Xem Docs Vũ Khí]
        Weapon_Docs_Opened --> Hovering_Cabinet : Phím ESC / Đóng
        Hovering_Cabinet --> Idle_Exhibit : Chuột rời khỏi hitbox
    }

    TANK_VIEW --> EXHIBIT_VIEW : Nút "Quay 180°" / Phím Space / Mũi tên
    EXHIBIT_VIEW --> TANK_VIEW : Nút "Quay 180°" / Phím Space / Mũi tên

    TANK_VIEW --> Scene_TankGame : Click "Vào Trận Địa Xe Tăng"
    EXHIBIT_VIEW --> Scene_ShooterGame : Click "Vào Trường Bắn Pháo"

    Scene_TankGame --> TANK_VIEW : Phím ESC trong game
    Scene_ShooterGame --> EXHIBIT_VIEW : Phím ESC trong game
```
