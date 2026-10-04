package app.dashboard;

public enum ViewDirection {
    TANK_VIEW("Hồ sơ Xe tăng 843", "assets/images/dashboard/tank_bg.png"),
    EXHIBIT_VIEW("Phòng trưng bày vũ khí", "assets/images/dashboard/exhibit_bg.png");

    private final String title;
    private final String imagePath;

    ViewDirection(String title, String imagePath) {
        this.title = title;
        this.imagePath = imagePath;
    }

    public String getTitle() { return title; }
    public String getImagePath() { return imagePath; }
}