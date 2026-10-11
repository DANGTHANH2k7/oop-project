# 🎯 TÀI LIỆU KỸ THUẬT & SƠ ĐỒ UML MODULE SHOOTER GAME (CHUẨN 4 TRỤ CỘT OOP)

> **Package:** `app.games.shooter`  
> **Dự án:** OOP Java 17 Swing Game Project  
> **Kiến trúc:** Đáp ứng chuẩn chỉnh **4 Trụ Cột Lập Trình Hướng Đối Tượng (OOP)** & **Nguyên Lý SOLID**

---

## 1. 4 TRỤ CỘT OOP TRONG MODULE SHOOTER

Module `app.games.shooter` được thiết kế và tái cấu trúc (refactor) bài bản nhằm thể hiện mẫu mực 4 trụ cột của lập trình hướng đối tượng kết hợp các Design Patterns kinh điển:

```mermaid
mindmap
  root((4 Trụ Cột OOP trong Shooter Game))
    Đóng Gói (Encapsulation)
      Private / Protected fields chuẩn mực
      Target đóng gói tọa độ World, máu HP, thanh máu renderHealthBar
      Weapon đóng gói thông số đạn, sát thương, hiệu ứng nổ súng
      WeaponInventory đóng gói cơ chế kho vũ khí và kiểm tra hết đạn
      Camera đóng gói Viewport, World Bounds, chuyển đổi hệ tọa độ
    Kế Thừa (Inheritance)
      ShootingLobbyScene kế thừa GamePanel
      ShootingMiniGame kế thừa GamePanel
      Target là abstract class lớp cha
      StaticTarget kế thừa Target
      RandomMovingTarget kế thừa Target
    Đa Hình (Polymorphism)
      MovementStrategy hỗ trợ đa hình hành vi di chuyển (Strategy Pattern)
      Target.getCurrentImageName đa hình qua Template Method Pattern
      ShootingMiniGame quản lý danh sách đa hình List~Target~
      WeaponInventory quản lý danh sách đa hình List~Weapon~
      MiniGameListener callback đa hình qua Observer Pattern
    Trừu Tượng (Abstraction)
      Abstract class Target trừu tượng hóa mục tiêu bắn
      Interface MovementStrategy trừu tượng hóa quy luật chuyển động
      TargetFactory trừu tượng hóa logic sinh bia theo độ sâu
      ShooterAssetManager ẩn giấu nạp ảnh, bộ nhớ đệm và xóa phông trắng
      ShootingResultOverlay tách biệt trách nhiệm vẽ bảng tổng kết
```

### 🔹 1.1. Tính Đóng Gói (Encapsulation)

- **Bảo vệ dữ liệu (Data Hiding):**
  - Toàn bộ các thuộc tính trong [`Target`](../src/app/games/shooter/Target.java) (`x, y, width, height, maxHp, currentHp, isHit, movementStrategy`), [`Weapon`](../src/app/games/shooter/Weapon.java) (`name, damage, maxAmmo, currentAmmo, isFiring`), [`Camera`](../src/app/games/shooter/Camera.java) (`offsetX, offsetY, viewportWidth, worldWidth...`) đều được đặt phạm vi truy cập `private`. Dữ liệu chỉ được đọc/ghi qua các phương thức getter/setter có kiểm soát logic nghiệp vụ.
- **Phân định ranh giới Model - View (World Space vs. Screen Space):**
  - Lớp `Target` chỉ quản lý tọa độ thực tế trong thế giới game (`World Space`). Phương thức `contains(double worldX, double worldY)` kiểm tra va chạm thuần túy theo tọa độ thực, không để rò rỉ đối tượng hiển thị `Camera` vào trong Model.
  - Lớp `Camera` đóng gói công thức chuyển đổi từ tọa độ màn hình sang tọa độ thế giới: `toWorldX(screenX)` và `toWorldY(screenY)`.
- **Đóng gói hành vi (Behavioral Encapsulation):**
  - [`Weapon`](../src/app/games/shooter/Weapon.java): Tự đóng gói logic tiêu hao đạn, kích hoạt trạng thái bắn chớp sáng (`triggerFire()`), kiểm tra còn đạn (`canShoot()`) và thời gian hồi súng (`update(dt)`).
  - [`WeaponInventory`](../src/app/games/shooter/WeaponInventory.java): Đóng gói toàn bộ cơ chế chuyển đổi vũ khí vòng tròn qua phím `Q` (`nextWeapon()`), cập nhật đồng thời nhiều khẩu súng và kiểm tra điều kiện toàn bộ kho súng hết đạn (`isAllOutOfAmmo()`).

---

### 🔹 1.2. Tính Kế Thừa (Inheritance)

- **Phân cấp kế thừa thực thể mục tiêu (Target Hierarchy):**
  ```text
  Target (Lớp trừu tượng đóng gói tọa độ, máu, thanh máu và cơ chế nhận sát thương)
     ├── StaticTarget (Mục tiêu đứng yên, điểm thưởng 10đ)
     └── RandomMovingTarget (Mục tiêu tuần tra di chuyển ngang, đổi hướng ngẫu nhiên, điểm thưởng 15đ)
  ```
- **Phân cấp kế thừa giao diện màn chơi (Scene Hierarchy):**
  ```text
  GamePanel (app.games.common)
     ├── ShootingLobbyScene (Sảnh chờ chọn độ khó & bảng quy tắc)
     └── ShootingMiniGame (Màn chơi ngắm bắn góc nhìn người thứ nhất FPS)
  ```
- **Tái sử dụng mã nguồn (Code Reuse):**
  - `StaticTarget` và `RandomMovingTarget` kế thừa toàn bộ logic nhận sát thương `takeDamage()`, tính phần trăm máu `currentHp / maxHp`, vẽ thanh máu đổi màu từ xanh sang đỏ `renderHealthBar()` và kiểm tra trúng đạn `contains()` từ lớp cha `Target` mà không cần viết lặp lại dù chỉ 1 dòng code.

---

### 🔹 1.3. Tính Đa Hình (Polymorphism)

- **Đa hình qua Interface (Strategy Pattern):**
  - Interface [`MovementStrategy`](../src/app/games/shooter/MovementStrategy.java) định nghĩa hành vi `update(Target target, double dt)`.
  - [`StaticMovementStrategy`](../src/app/games/shooter/StaticMovementStrategy.java) thực thi cho mục tiêu đứng yên (không thay đổi tọa độ).
  - [`HorizontalPatrolStrategy`](../src/app/games/shooter/HorizontalPatrolStrategy.java) thực thi thuật toán tuần tra qua lại, dội ngược khi chạm biên và đổi hướng ngẫu nhiên sau 1-2 giây.
  - Khi gọi `target.update(dt)`, hành vi di chuyển thực tế sẽ được quyết định linh hoạt tại thời điểm chạy (Runtime Polymorphism).
- **Đa hình qua Lớp trừu tượng (Template Method Pattern):**
  - Phương thức `render(Graphics2D g, Camera camera)` trong `Target` dùng chung cho mọi mục tiêu. Tuy nhiên, nó gọi phương thức trừu tượng `protected abstract String getCurrentImageName()`.
  - `StaticTarget` trả về `"soldier_standing.png"` hoặc `"dead_soldier_standing.png"`.
  - `RandomMovingTarget` dựa vào `movementStrategy.isMovingLeft()` để trả về ảnh quay trái hoặc quay phải tương ứng (`"soldier_movingleft.png"` / `"soldier_movingright.png"`).
- **Đa hình trong quản lý kho vũ khí (`WeaponInventory`):**
  - `ShootingMiniGame` không cần biết nó đang cầm súng AK-47 hay Súng Lục Pistol. Nó chỉ tương tác với đối tượng `inventory.getCurrentWeapon()`. Khi cần bắn, gọi `currentWeapon.triggerFire()` và lấy sát thương `currentWeapon.getDamage()`.
- **Đa hình qua Callback (Observer Pattern):**
  - [`MiniGameListener`](../src/app/games/shooter/MiniGameListener.java) định nghĩa `onGameFinished(Reward reward)`. Khi trò chơi kết thúc, `ShootingMiniGame` phát tín hiệu qua listener mà không cần biết đối tượng lắng nghe là `ShootingLobbyScene` hay một Controller nào khác.

---

### 🔹 1.4. Tính Trừu Tượng (Abstraction)

- **Ẩn giấu cơ chế khởi tạo phức tạp (Factory Pattern):**
  - [`TargetFactory`](../src/app/games/shooter/TargetFactory.java) trừu tượng hóa toàn bộ quy trình sinh mục tiêu ngẫu nhiên. Nó đóng gói logic chọn độ cao 3 hàng cây (`Y = 1430, 1500, 1600`), tự động scale kích thước tương ứng với khoảng cách xa/gần (`60x120`, `85x170`, `110x220`), và tính xác suất sinh bia động dựa theo độ khó `Difficulty`.
- **Ẩn giấu nạp tài nguyên & xử lý hình ảnh:**
  - [`ShooterAssetManager`](../src/app/games/shooter/ShooterAssetManager.java) trừu tượng hóa việc đọc file ảnh từ ổ đĩa, tự động khử nền trắng thành trong suốt (`makeColorTransparent`) bằng bộ lọc `RGBImageFilter`, đồng thời lưu trữ trong bộ nhớ đệm `Map<String, Image> cache` để tối ưu hiệu năng render.
- **Tách rời giao diện bảng tổng kết (Single Responsibility Principle):**
  - [`ShootingResultOverlay`](../src/app/games/shooter/ShootingResultOverlay.java) trừu tượng hóa toàn bộ việc vẽ bảng kết quả chiến thắng / hết giờ / hết đạn, huy hiệu và thống kê chi tiết đạn bắn của từng khẩu súng.

---

## 2. SƠ ĐỒ UML CLASS DIAGRAM (MODULE SHOOTER)

```mermaid
classDiagram
    direction TB

    %% ================= BASE & CORE =================
    class GamePanel {
        <<app.games.common>>
        #updateGame()* void
        #renderGame(Graphics2D)* void
    }

    class MiniGameListener {
        <<interface>>
        +onGameFinished(Reward reward) void
    }

    class Reward {
        -String name
        -int score
        +getName() String
        +getScore() int
        +toString() String
    }

    class Difficulty {
        <<enumeration>>
        EASY
        MEDIUM
        HARD
        -int targetCount
        -double speedMultiplier
        -int timeLimitSeconds
        +getTargetCount() int
        +getSpeedMultiplier() double
        +getTimeLimitSeconds() int
    }

    class Camera {
        -double offsetX
        -double offsetY
        -int viewportWidth
        -int viewportHeight
        -int worldWidth
        -int worldHeight
        +Camera(int vpW, int vpH, int worldW, int worldH)
        +move(double dx, double dy) void
        +getOffsetX() int
        +getOffsetY() int
        +toWorldX(int screenX) double
        +toWorldY(int screenY) double
    }

    %% ================= WEAPON SUBSYSTEM =================
    class Weapon {
        -String name
        -String normalImageName
        -String shootingImageName
        -int drawWidth
        -int offsetX
        -int offsetY
        -double rotationDeg
        -double pivotXRatio
        -double pivotYRatio
        -double fireDuration
        -int damage
        -int maxAmmo
        -int currentAmmo
        -boolean isFiring
        -double timeSinceFired
        +Weapon(...)
        +createDefaultAK47()$ Weapon
        +createDefaultPistol()$ Weapon
        +getName() String
        +getDamage() int
        +getMaxAmmo() int
        +getCurrentAmmo() int
        +canShoot() boolean
        +triggerFire() boolean
        +update(double deltaTime) void
        +render(Graphics2D g, int screenW, int screenH) void
        +isFiring() boolean
    }

    class WeaponInventory {
        -List~Weapon~ weapons
        -int currentIndex
        +addWeapon(Weapon weapon) void
        +getCurrentWeapon() Weapon
        +nextWeapon() Weapon
        +update(double deltaTime) void
        +isAllOutOfAmmo() boolean
        +getWeapons() List~Weapon~
        +getWeaponCount() int
    }

    %% ================= TARGET & STRATEGY SUBSYSTEM =================
    class MovementStrategy {
        <<interface>>
        +update(Target target, double deltaTime) void
        +isMovingLeft() boolean
    }

    class StaticMovementStrategy {
        +update(Target target, double deltaTime) void
        +isMovingLeft() boolean
    }

    class HorizontalPatrolStrategy {
        -double vx
        -double speed
        -double timeSinceDirectionChange
        -int minX
        -int maxX
        -Random random
        +HorizontalPatrolStrategy(double speedMultiplier, int minX, int maxX)
        +update(Target target, double deltaTime) void
        +isMovingLeft() boolean
    }

    class Target {
        <<abstract>>
        -double x
        -double y
        -int width
        -int height
        -int maxHp
        -int currentHp
        -boolean isHit
        -MovementStrategy movementStrategy
        +Target(double x, double y, int w, int h, int maxHp, MovementStrategy strategy)
        +getX() double
        +setX(double x) void
        +getY() double
        +setY(double y) void
        +getWidth() int
        +getHeight() int
        +getMaxHp() int
        +getCurrentHp() int
        +isHit() boolean
        +hit() void
        +takeDamage(int damage) boolean
        +contains(double worldX, double worldY) boolean
        +update(double deltaTime) void
        +render(Graphics2D g, Camera camera) void
        -renderHealthBar(Graphics2D g, int screenX, int screenY) void
        +getScore()* int
        #getCurrentImageName()* String
    }

    class StaticTarget {
        +StaticTarget(double x, double y)
        +StaticTarget(double x, double y, int w, int h)
        +getScore() int
        #getCurrentImageName() String
    }

    class RandomMovingTarget {
        +RandomMovingTarget(...)
        +getScore() int
        #getCurrentImageName() String
    }

    class TargetFactory {
        -int[] POSSIBLE_Y$
        -Random rand
        +TargetFactory()
        +TargetFactory(Random rand)
        +createTarget(Difficulty diff, int minX, int maxX, int minY, int maxY) Target
    }

    %% ================= SCENES & UI =================
    class ShootingLobbyScene {
        +SCENE_NAME$ String = "SHOOTER_GAME"
        -Rectangle btnEasy
        -Rectangle btnMedium
        -Rectangle btnHard
        -Rectangle btnExit
        +ShootingLobbyScene()
        -startGame(Difficulty difficulty) void
        #updateGame() void
        #renderGame(Graphics2D g) void
        -drawButton(Graphics2D g, Rectangle rect, String text, Color color) void
    }

    class ShootingMiniGame {
        +SCENE_NAME$ String = "SHOOTER_MINIGAME_INSTANCE"
        -MiniGameListener listener
        -Difficulty difficulty
        -Camera camera
        -List~Target~ targets
        -int score
        -double timeRemaining
        -Robot robot
        -int crosshairX
        -int crosshairY
        -WeaponInventory inventory
        -TargetFactory targetFactory
        -ShootingResultOverlay resultOverlay
        -boolean isGameOver
        +ShootingMiniGame(MiniGameListener listener, Difficulty difficulty)
        -initTargets() void
        -initInput() void
        -handleMouse(int ex, int ey) void
        -shoot() void
        -triggerGameOver() void
        -finishGame() void
        #updateGame() void
        #renderGame(Graphics2D g) void
        -renderWeaponHUD(Graphics2D g) void
    }

    class ShootingResultOverlay {
        -Rectangle btnReturn
        +render(Graphics2D g, int screenW, int screenH, int score, Difficulty diff, double timeRem, List~Target~ targets, WeaponInventory inv) void
        +isReturnButtonClicked(Point p) boolean
        +getReturnButtonBounds() Rectangle
    }

    class ShooterAssetManager {
        -Map~String, Image~ cache$
        +getImage(String name)$ Image
        +getRawImage(String name)$ Image
        -loadBufferedImage(String name)$ BufferedImage
        -makeColorTransparent(BufferedImage im, Color color)$ Image
    }

    %% ================= RELATIONSHIPS =================
    GamePanel <|-- ShootingLobbyScene : Kế thừa (Inheritance)
    GamePanel <|-- ShootingMiniGame : Kế thừa (Inheritance)

    ShootingLobbyScene ..> ShootingMiniGame : Khởi tạo màn chơi (Dependency)
    ShootingLobbyScene ..> Difficulty : Sử dụng (Dependency)
    ShootingMiniGame o-- MiniGameListener : Báo kết quả qua Callback (Aggregation)
    MiniGameListener ..> Reward : Nhận phần thưởng (Dependency)

    ShootingMiniGame *-- Camera : Sở hữu khung nhìn (Composition)
    ShootingMiniGame *-- WeaponInventory : Quản lý kho súng (Composition)
    ShootingMiniGame o-- Target : Quản lý danh sách đa hình (Aggregation)
    ShootingMiniGame *-- TargetFactory : Dùng để sinh mục tiêu (Composition)
    ShootingMiniGame *-- ShootingResultOverlay : Ủy quyền vẽ kết quả (Composition)

    WeaponInventory *-- Weapon : Chứa các đối tượng súng (Composition)

    Target <|-- StaticTarget : Kế thừa (Inheritance)
    Target <|-- RandomMovingTarget : Kế thừa (Inheritance)
    Target *-- MovementStrategy : Ủy quyền di chuyển (Strategy Pattern)
    MovementStrategy <|.. StaticMovementStrategy : Hiện thực (Realization)
    MovementStrategy <|.. HorizontalPatrolStrategy : Hiện thực (Realization)

    TargetFactory ..> Target : Sinh ra đối tượng (Factory Pattern)
    TargetFactory ..> StaticTarget : Tạo (Dependency)
    TargetFactory ..> RandomMovingTarget : Tạo (Dependency)

    Target ..> ShooterAssetManager : Lấy sprite hình ảnh (Dependency)
    Weapon ..> ShooterAssetManager : Lấy sprite hình ảnh (Dependency)
    ShootingLobbyScene ..> ShooterAssetManager : Lấy ảnh nền (Dependency)
```

---

## 3. SƠ ĐỒ UML SEQUENCE DIAGRAM (CÁC CHU TRÌNH TƯƠNG TÁC CHÍNH)

### 🔄 Luồng 1: Khởi Chạy Màn Chơi Từ Sảnh Chờ (Lobby $\rightarrow$ Game)

```mermaid
sequenceDiagram
    autonumber
    actor Player as Người Chơi
    participant Lobby as ShootingLobbyScene
    participant SM as SceneManager
    participant Game as ShootingMiniGame
    participant TF as TargetFactory
    participant Inv as WeaponInventory

    Player->>Lobby: Click nút chọn độ khó [KHÓ]
    Lobby->>Lobby: startGame(Difficulty.HARD)
    Lobby->>Game: new ShootingMiniGame(listener, Difficulty.HARD)
    activate Game
    Game->>Inv: addWeapon(createDefaultAK47())
    Game->>Inv: addWeapon(createDefaultPistol())
    Game->>Game: initTargets()
    loop Theo số lượng target (12 mục tiêu)
        Game->>TF: createTarget(Difficulty.HARD, minX, maxX, minY, maxY)
        TF-->>Game: return Target (StaticTarget hoặc RandomMovingTarget)
    end
    Game->>Game: initInput() (Lắng nghe chuột & bàn phím)
    deactivate Game
    Lobby->>SM: registerScene(game)
    Lobby->>SM: switchScene("SHOOTER_MINIGAME_INSTANCE")
    SM->>Game: onEnter() (Ẩn con trỏ chuột, bắt đầu vòng lặp game)
```

---

### 🔫 Luồng 2: Chu Trình Ngắm Bắn, Chuyển Đổi Hệ Tọa Độ & Trừ Máu Mục Tiêu

```mermaid
sequenceDiagram
    autonumber
    actor Player as Người Chơi
    participant Game as ShootingMiniGame
    participant Cam as Camera
    participant Inv as WeaponInventory
    participant Wpn as currentWeapon: Weapon
    participant Tgt as target: Target

    %% 1. Di chuyển chuột ngắm bắn
    Player->>Game: Di chuyển chuột
    Game->>Cam: move(dx * 0.5, dy * 0.5) (Cập nhật góc nhìn Camera)

    %% 2. Click bắn
    Player->>Game: Click chuột trái
    Game->>Inv: getCurrentWeapon()
    Inv-->>Game: return currentWeapon
    Game->>Wpn: canShoot()
    Wpn-->>Game: return true
    Game->>Wpn: triggerFire() (currentAmmo--, isFiring = true)

    %% 3. Chuyển đổi World Space
    Game->>Cam: toWorldX(crosshairX)
    Cam-->>Game: return worldClickX
    Game->>Cam: toWorldY(crosshairY)
    Cam-->>Game: return worldClickY

    %% 4. Kiểm tra va chạm đa hình
    loop Duyệt qua từng target
        Game->>Tgt: contains(worldClickX, worldClickY)
        alt Trúng mục tiêu (Hit)
            Tgt-->>Game: return true
            Game->>Wpn: getDamage() (ví dụ: 40 dmg)
            Wpn-->>Game: return 40
            Game->>Tgt: takeDamage(40)
            alt Mục tiêu hết máu (HP <= 0)
                Tgt->>Tgt: hit() (isHit = true)
                Tgt-->>Game: return true (wasKilled)
                Game->>Tgt: getScore()
                Tgt-->>Game: return score (+15đ)
                Game->>Game: score += 15
            else Còn máu
                Tgt-->>Game: return false
            end
        else Bắn trượt mục tiêu này
            Tgt-->>Game: return false
        end
    end
    alt Không trúng bất kỳ mục tiêu nào
        Game->>Game: score = Math.max(0, score - 5) (Phạt bắn trượt -5đ)
    end
```

---

### 🔄 Luồng 3: Đổi Súng (Phím Q) & Kiểm Tra Kết Thúc Trận Đấu

```mermaid
sequenceDiagram
    autonumber
    actor Player as Người Chơi
    participant Game as ShootingMiniGame
    participant Inv as WeaponInventory
    participant Overlay as ShootingResultOverlay
    participant Listener as MiniGameListener
    participant Lobby as ShootingLobbyScene
    participant SM as SceneManager

    %% Đổi súng
    Player->>Game: Nhấn phím [Q]
    Game->>Inv: nextWeapon()
    Inv->>Inv: currentIndex = (currentIndex + 1) % size
    Inv-->>Game: return currentWeapon (AK-47 <-> SÚNG LỤC)

    %% Cập nhật vòng lặp game
    loop Mỗi khung hình updateGame()
        Game->>Inv: update(dt)
        Game->>Inv: isAllOutOfAmmo()
        alt Hết thời gian HOẶC Diệt hết HOẶC Hết sạch đạn
            Game->>Game: triggerGameOver() (isGameOver = true)
        end
    end

    %% Hiển thị bảng kết quả
    Game->>Overlay: render(g, score, difficulty, timeRemaining, targets, inventory)
    Overlay-->>Player: Hiển thị bảng kính sang trọng & nút "QUAY VỀ MENU"

    %% Quay về Lobby
    Player->>Game: Click nút [QUAY VỀ MENU] (hoặc Enter)
    Game->>Overlay: isReturnButtonClicked(clickPoint)
    Overlay-->>Game: return true
    Game->>Game: finishGame()
    Game->>Listener: onGameFinished(new Reward("Huy hiệu xạ thủ", score))
    Listener->>SM: switchScene("SHOOTER_GAME")
    SM->>Lobby: onEnter() (Trở về sảnh chờ Lobby)
```

---

## 4. SƠ ĐỒ UML STATE MACHINE DIAGRAM (VÒNG ĐỜI VÀ MÁY TRẠNG THÁI MINIGAME)

```mermaid
stateDiagram-v2
    [*] --> LOBBY_STATE : Khởi tạo ShootingLobbyScene

    state LOBBY_STATE {
        [*] --> Browsing_Rules : Người chơi đọc luật & hướng dẫn
        Browsing_Rules --> Difficulty_Selected : Chọn mức DỄ / VỪA / KHÓ
        Difficulty_Selected --> Launching_Game : Click nút bắt đầu
    }

    LOBBY_STATE --> PLAYING_STATE : SceneManager chuyển sang ShootingMiniGame

    state PLAYING_STATE {
        [*] --> Aiming_State : Khởi tạo Camera, Kho súng & Mục tiêu

        state Aiming_State {
            [*] --> Idle_Aim
            Idle_Aim --> Moving_Camera : Rê chuột (Camera dịch chuyển 50% tốc độ)
            Moving_Camera --> Idle_Aim : Dừng di chuột
        }

        Aiming_State --> Firing_Weapon : Click chuột trái / Space
        state Firing_Weapon {
            [*] --> Check_Ammo
            Check_Ammo --> Muzzle_Flash : Còn đạn (currentAmmo > 0)
            Muzzle_Flash --> Apply_Damage : Tạo tia lửa nòng (0.08 - 0.1s)
            Apply_Damage --> Cooldown : Trừ máu bia / Trừ điểm nếu trượt
            Cooldown --> [*] : Súng quay về trạng thái tĩnh (Normal)
            Check_Ammo --> [*] : Hết đạn (Không bắn)
        }
        Firing_Weapon --> Aiming_State

        Aiming_State --> Switching_Weapon : Bấm phím [Q]
        Switching_Weapon --> Aiming_State : inventory.nextWeapon() xoay vòng súng
    }

    state RESULT_OVERLAY_STATE {
        [*] --> Victory_Card : allHit == true (Diệt sạch toàn bộ mục tiêu)
        [*] --> OutOfAmmo_Card : inventory.isAllOutOfAmmo() == true
        [*] --> Timeout_Card : timeRemaining <= 0

        Victory_Card --> Waiting_Return : Hiển thị bảng tổng kết & thống kê đạn
        OutOfAmmo_Card --> Waiting_Return
        Timeout_Card --> Waiting_Return

        Waiting_Return --> Returning_Lobby : Click nút "QUAY VỀ MENU" / Phím Enter
    }

    PLAYING_STATE --> RESULT_OVERLAY_STATE : Điều kiện kết thúc thỏa mãn
    RESULT_OVERLAY_STATE --> LOBBY_STATE : listener.onGameFinished(reward)

    LOBBY_STATE --> [*] : Click nút [THOÁT GAME] -> Về DASHBOARD
```

---

## 5. BẢNG DANH MỤC THÀNH PHẦN (COMPONENT RESPONSIBILITY MATRIX)

| STT | Tên Lớp (Class) | Trách Nhiệm Thiết Kế (Responsibility) | Nguyên Lý / Pattern Áp Dụng |
| :---: | :--- | :--- | :--- |
| 1 | [`ShootingLobbyScene`](../src/app/games/shooter/ShootingLobbyScene.java) | Sảnh chờ giao diện, chọn mức độ khó, hướng dẫn quy tắc, nạp thông số súng tự động từ Model. | **Observer / Callback**, Kế thừa `GamePanel` |
| 2 | [`ShootingMiniGame`](../src/app/games/shooter/ShootingMiniGame.java) | Lớp điều phối màn chơi chính: game loop, điều khiển camera, ủy quyền bắn và chuyển đổi vũ khí. | **Mediator / Coordinator**, Kế thừa `GamePanel` |
| 3 | [`Camera`](../src/app/games/shooter/Camera.java) | Đóng gói viewport, giới hạn bản đồ thế giới 3000x2000, chuyển đổi tọa độ màn hình sang tọa độ thế giới thực. | **Encapsulation**, Coordinate Transformation |
| 4 | [`Weapon`](../src/app/games/shooter/Weapon.java) | Đóng gói thuộc tính vũ khí, sát thương, số đạn, hoạt ảnh nổ súng góc nhìn FPS và góc quay. | **Encapsulation**, Factory Methods |
| 5 | [`WeaponInventory`](../src/app/games/shooter/WeaponInventory.java) | Quản lý kho súng đa hình, xoay vòng súng bằng phím `Q`, kiểm tra trạng thái hết đạn toàn kho súng. | **Polymorphism**, **Open/Closed Principle (OCP)** |
| 6 | [`Target`](../src/app/games/shooter/Target.java) | Lớp trừu tượng đại diện cho mục tiêu bắn, quản lý máu HP, thanh máu xanh-đỏ và va chạm `contains()`. | **Abstraction**, **Template Method**, **Strategy** |
| 7 | [`StaticTarget`](../src/app/games/shooter/StaticTarget.java) | Mục tiêu đứng yên, sử dụng `StaticMovementStrategy`, điểm thưởng 10đ. | **Inheritance**, **Polymorphism** |
| 8 | [`RandomMovingTarget`](../src/app/games/shooter/RandomMovingTarget.java) | Mục tiêu di chuyển ngang ngẫu nhiên, sử dụng `HorizontalPatrolStrategy`, điểm thưởng 15đ. | **Inheritance**, **Strategy Pattern** |
| 9 | [`MovementStrategy`](../src/app/games/shooter/MovementStrategy.java) | Interface định nghĩa hành vi di chuyển của mục tiêu. | **Strategy Pattern**, **Polymorphism** |
| 10 | [`StaticMovementStrategy`](../src/app/games/shooter/StaticMovementStrategy.java) | Chiến lược đứng yên của bia bắn. | **Strategy Implementation** |
| 11 | [`HorizontalPatrolStrategy`](../src/app/games/shooter/HorizontalPatrolStrategy.java) | Chiến lược di chuyển tuần tra trái/phải, đổi hướng và dội biên. | **Strategy Implementation** |
| 12 | [`TargetFactory`](../src/app/games/shooter/TargetFactory.java) | Đóng gói logic sinh mục tiêu ngẫu nhiên theo độ sâu 3D (3 hàng cây Y) và độ khó game. | **Factory Pattern** |
| 13 | [`ShootingResultOverlay`](../src/app/games/shooter/ShootingResultOverlay.java) | Chuyên trách vẽ bảng kết quả tổng kết trận đấu, bóng đổ, typography và thống kê đạn động. | **Single Responsibility Principle (SRP)** |
| 14 | [`ShooterAssetManager`](../src/app/games/shooter/ShooterAssetManager.java) | Nạp tài nguyên ảnh, bộ nhớ đệm cache và thuật toán xóa phông nền màu trắng trong suốt. | **Flyweight (Caching)**, Utility Abstraction |
| 15 | [`Difficulty`](../src/app/games/shooter/Difficulty.java) | Enum định nghĩa 3 mức độ khó (EASY, MEDIUM, HARD) cùng các tham số giới hạn thời gian, tốc độ. | **Type Safety**, Configuration Encapsulation |
| 16 | [`Reward`](../src/app/games/shooter/Reward.java) | Data Object đóng gói phần thưởng và điểm số khi hoàn thành trò chơi. | **Value Object** |
| 17 | [`MiniGameListener`](../src/app/games/shooter/MiniGameListener.java) | Interface kết nối lỏng giữa minigame và hệ thống ngoài để trả phần thưởng. | **Observer Pattern (Callback)** |
