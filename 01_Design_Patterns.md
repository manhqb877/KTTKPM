# 📚 Ôn Thi Giữa Kỳ — Design Patterns (Java)

> **Môn:** Fundamentals of Software Architecture  
> **Phần 1:** Design Patterns — Code Java + Dạng bài thi + Cách áp dụng vào thi

---

## 🎯 Dạng bài thi Design Patterns — Có thể gặp gì?

Dựa trên cấu trúc môn học, bài thi Design Patterns thường có **3 dạng chính:**

### Dạng 1 — Đọc đặc tả → Chọn pattern + Giải thích + Code
> *"Cho đặc tả hệ thống sau. Hãy xác định Design Pattern phù hợp, giải thích lý do chọn, và viết code minh họa."*

**Cách làm 4 bước:**
1. Đọc đặc tả → tìm **từ khóa** nhận diện pattern
2. Nêu tên pattern + **giải thích tại sao** phù hợp (1–2 câu)
3. Liệt kê các **class cần tạo** (interface, abstract class, concrete class)
4. Viết code Java minh họa

### Dạng 2 — Cho code xấu → Refactor bằng pattern
> *"Đoạn code sau vi phạm OCP/SRP. Hãy áp dụng Design Pattern phù hợp để cải thiện."*

### Dạng 3 — Demo pattern theo chủ đề cho sẵn
> *"Hãy triển khai Strategy Pattern cho hệ thống tính phí vận chuyển."*

---

## 🔑 Bảng nhận biết pattern từ đề thi

| Từ khóa trong đề | Pattern |
|-----------------|---------|
| "chỉ một instance", "dùng chung toàn ứng dụng", "kết nối duy nhất" | **Singleton** |
| "tạo đối tượng mà không biết loại cụ thể", "subclass quyết định tạo gì" | **Factory Method** |
| "tạo bộ components liên quan", "theme", "platform-specific" | **Abstract Factory** |
| "hành vi thay đổi theo trạng thái", "đơn hàng/vé/phòng có vòng đời" | **State** |
| "nhiều cách thực hiện", "thuật toán hoán đổi", "nhiều phương thức thanh toán" | **Strategy** |
| "thông báo cho nhiều đối tượng", "khi X xảy ra thì Y và Z phản ứng" | **Observer** |
| "thêm tính năng linh hoạt", "wrap đối tượng", "addon tùy chọn" | **Decorator** |

---

## 📌 Pattern 1 — Singleton

### Nhận dạng khi thi
Đặc tả có: *"chỉ một"*, *"dùng chung"*, *"toàn ứng dụng"*, *"connection pool"*, *"logger"*, *"config"*

### Đề thi mẫu — Dạng 1
> **Đề:** Thiết kế hệ thống quản lý cấu hình cho ứng dụng. Đảm bảo chỉ có **một đối tượng** `AppConfig` tồn tại trong toàn bộ chương trình, kể cả trong môi trường đa luồng.

### Cách trả lời
> *"Tôi chọn **Singleton Pattern** vì đặc tả yêu cầu chỉ một instance AppConfig dùng chung. Tôi dùng Double-Checked Locking để đảm bảo thread-safe: kiểm tra null 2 lần (1 lần ngoài synchronized để tăng hiệu năng, 1 lần trong synchronized để đảm bảo an toàn). Constructor private ngăn tạo instance từ bên ngoài."*

```java
public class AppConfig {
    // volatile: đảm bảo visibility giữa các thread
    private static volatile AppConfig instance;

    private String dbUrl;
    private String appName;
    private int maxConnections;

    // Constructor private — chặn new AppConfig() từ bên ngoài
    private AppConfig() {
        this.dbUrl = "jdbc:mysql://localhost:3306/mydb";
        this.appName = "MyApp v1.0";
        this.maxConnections = 10;
        System.out.println("[AppConfig] Khởi tạo lần đầu.");
    }

    // Double-Checked Locking — thread-safe + hiệu năng tốt
    public static AppConfig getInstance() {
        if (instance == null) {                      // Lần kiểm tra 1
            synchronized (AppConfig.class) {
                if (instance == null) {              // Lần kiểm tra 2
                    instance = new AppConfig();
                }
            }
        }
        return instance;
    }

    public String getDbUrl() { return dbUrl; }
    public String getAppName() { return appName; }
    public int getMaxConnections() { return maxConnections; }
    public void setDbUrl(String url) { this.dbUrl = url; }
}

// === Kiểm tra ===
public class Main {
    public static void main(String[] args) {
        AppConfig c1 = AppConfig.getInstance();
        AppConfig c2 = AppConfig.getInstance();

        System.out.println(c1 == c2);            // true — cùng 1 instance
        System.out.println(c1.getAppName());     // MyApp v1.0

        c1.setDbUrl("jdbc:postgresql://prod/db");
        System.out.println(c2.getDbUrl());       // c2 cũng thấy thay đổi
    }
}
```

### Điểm cần nhấn khi thi
- `private static volatile` — tại sao cần volatile?
- `private constructor` — ngăn `new AppConfig()`
- Double-checked: lần 1 tránh lock không cần thiết, lần 2 tránh race condition

---

## 📌 Pattern 2 — Factory Method

### Nhận dạng khi thi
Đặc tả có: *"hỗ trợ nhiều loại"*, *"mở rộng thêm type mới"*, *"không biết trước loại cụ thể"*, *"subclass quyết định"*

### Đề thi mẫu — Dạng 1
> **Đề:** Thiết kế hệ thống gửi thông báo cho ứng dụng. Hỗ trợ Email, SMS, Push Notification. Trong tương lai có thể thêm loại mới mà **không sửa code hiện tại**.

### Cách trả lời
> *"Tôi chọn **Factory Method Pattern** vì cần tạo nhiều loại Notification và có thể thêm loại mới trong tương lai. Factory Method cho phép subclass quyết định tạo loại nào, tuân thủ Open/Closed Principle. Khi cần thêm SlackNotification, chỉ cần tạo class mới, không sửa code cũ."*

```java
// ── Product Interface ────────────────────────────
public interface Notification {
    void send(String recipient, String message);
}

// ── Concrete Products ────────────────────────────
public class EmailNotification implements Notification {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[EMAIL] Đến: " + recipient + " | ND: " + message);
    }
}

public class SMSNotification implements Notification {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[SMS] SĐT: " + recipient + " | ND: " + message);
    }
}

public class PushNotification implements Notification {
    @Override
    public void send(String recipient, String message) {
        System.out.println("[PUSH] UserID: " + recipient + " | ND: " + message);
    }
}

// ── Creator (Abstract) ───────────────────────────
public abstract class NotificationService {
    // Factory Method — subclass phải implement
    protected abstract Notification createNotification();

    // Logic dùng chung — gọi factory method
    public void notify(String recipient, String message) {
        Notification n = createNotification();
        System.out.println("[LOG] Đang gửi thông báo...");
        n.send(recipient, message);
    }
}

// ── Concrete Creators ────────────────────────────
public class EmailService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new EmailNotification(); // Subclass quyết định
    }
}

public class SMSService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new SMSNotification();
    }
}

// Thêm loại mới: KHÔNG sửa code trên
public class PushService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new PushNotification();
    }
}

// ── Client ───────────────────────────────────────
public class Main {
    public static void main(String[] args) {
        NotificationService svc;

        // Đọc từ config/DB để chọn loại
        svc = new EmailService();
        svc.notify("user@gmail.com", "Đơn hàng #123 xác nhận");

        svc = new SMSService();
        svc.notify("0909123456", "Mã OTP: 456789");

        svc = new PushService();
        svc.notify("user_id_001", "Có tin nhắn mới");
    }
}
```

---

## 📌 Pattern 3 — Abstract Factory

### Nhận dạng khi thi
Đặc tả có: *"bộ components liên quan nhau"*, *"theme"*, *"platform-specific"*, *"không mix components của loại này với loại kia"*

### Đề thi mẫu — Dạng 1
> **Đề:** Thiết kế hệ thống UI hỗ trợ theme Light và Dark. Mỗi theme có Button và Checkbox riêng. **Đảm bảo không bao giờ mix** Button Light với Checkbox Dark trong cùng một màn hình.

### Cách trả lời
> *"Tôi chọn **Abstract Factory Pattern** vì cần tạo bộ components liên quan (Button + Checkbox) và phải đảm bảo tính nhất quán trong một 'họ' (theme). Abstract Factory tạo một interface với nhiều factory method, mỗi Concrete Factory tạo ra tất cả components cùng theme, không thể mix."*

```java
// ── Abstract Products ────────────────────────────
public interface Button {
    void render();
}

public interface Checkbox {
    void render();
}

// ── Light Theme ──────────────────────────────────
public class LightButton implements Button {
    @Override
    public void render() {
        System.out.println("[Light Button] Nền trắng, chữ đen ▢");
    }
}

public class LightCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("[Light Checkbox] Nền trắng ☐");
    }
}

// ── Dark Theme ───────────────────────────────────
public class DarkButton implements Button {
    @Override
    public void render() {
        System.out.println("[Dark Button] Nền đen, chữ trắng ■");
    }
}

public class DarkCheckbox implements Checkbox {
    @Override
    public void render() {
        System.out.println("[Dark Checkbox] Nền đen ☑");
    }
}

// ── Abstract Factory ─────────────────────────────
public interface UIFactory {
    Button createButton();
    Checkbox createCheckbox();
}

// ── Concrete Factories ───────────────────────────
public class LightThemeFactory implements UIFactory {
    @Override
    public Button createButton() { return new LightButton(); }
    @Override
    public Checkbox createCheckbox() { return new LightCheckbox(); }
}

public class DarkThemeFactory implements UIFactory {
    @Override
    public Button createButton() { return new DarkButton(); }
    @Override
    public Checkbox createCheckbox() { return new DarkCheckbox(); }
}

// ── Application (Client) ─────────────────────────
public class LoginScreen {
    private Button loginBtn;
    private Checkbox rememberChk;

    // Nhận factory — không biết theme cụ thể
    public LoginScreen(UIFactory factory) {
        loginBtn = factory.createButton();
        rememberChk = factory.createCheckbox();
    }

    public void render() {
        System.out.println("=== Login Screen ===");
        loginBtn.render();
        rememberChk.render();
    }
}

public class Main {
    public static void main(String[] args) {
        // Đọc preference từ settings
        String theme = "DARK";
        UIFactory factory = theme.equals("DARK")
                ? new DarkThemeFactory()
                : new LightThemeFactory();

        LoginScreen screen = new LoginScreen(factory);
        screen.render();
        // Đảm bảo: luôn nhất quán Dark Button + Dark Checkbox
    }
}
```

### So sánh Factory Method vs Abstract Factory (hay bị hỏi)

| | Factory Method | Abstract Factory |
|--|--|--|
| Tạo | 1 loại product | Nhiều loại product có liên quan |
| Cơ chế | Subclass kế thừa | Dùng factory object (composition) |
| Khi nào dùng | Chưa biết loại cụ thể cần tạo | Cần đảm bảo tính nhất quán giữa objects |

---

## 📌 Pattern 4 — State

### Nhận dạng khi thi
Đặc tả có: *"vòng đời"*, *"trạng thái"*, *"chuyển trạng thái"*, *"đơn hàng/phòng/vé/tài khoản"*, *"hành vi khác nhau tùy trạng thái*"

### Đề thi mẫu — Dạng 2 (Refactor code xấu)
> **Đề:** Đoạn code sau dùng if-else để xử lý trạng thái phòng khách sạn. Vi phạm Open/Closed Principle. Hãy refactor bằng Design Pattern phù hợp.

```java
// Code xấu — cần refactor
public class HotelRoom {
    private String status = "AVAILABLE";

    public void reserve() {
        if (status.equals("AVAILABLE")) { status = "RESERVED"; }
        else { System.out.println("Không thể đặt"); }
    }
    public void checkIn() {
        if (status.equals("RESERVED")) { status = "OCCUPIED"; }
        else { System.out.println("Không thể check-in"); }
    }
    // Thêm method mới → phải sửa tất cả if-else = vi phạm OCP
}
```

### Cách trả lời
> *"Tôi chọn **State Pattern** để refactor vì đối tượng có nhiều trạng thái và hành vi thay đổi theo trạng thái. Thay vì if-else, mỗi trạng thái trở thành một class riêng, tự quản lý logic của mình. Khi thêm trạng thái mới chỉ cần thêm class mới, không sửa code cũ."*

```java
// ── State Interface ──────────────────────────────
public interface RoomState {
    void reserve(HotelRoom room);
    void checkIn(HotelRoom room);
    void checkOut(HotelRoom room);
    void cancel(HotelRoom room);
    String getStateName();
}

// ── Concrete States ──────────────────────────────
public class AvailableState implements RoomState {
    @Override
    public void reserve(HotelRoom room) {
        System.out.println("✅ Đặt phòng thành công.");
        room.setState(new ReservedState());
    }
    @Override
    public void checkIn(HotelRoom room) {
        System.out.println("❌ Phải đặt phòng trước.");
    }
    @Override
    public void checkOut(HotelRoom room) {
        System.out.println("❌ Phòng đang trống.");
    }
    @Override
    public void cancel(HotelRoom room) {
        System.out.println("❌ Không có gì để hủy.");
    }
    @Override
    public String getStateName() { return "Trống (Available)"; }
}

public class ReservedState implements RoomState {
    @Override
    public void reserve(HotelRoom room) {
        System.out.println("❌ Phòng đã được đặt.");
    }
    @Override
    public void checkIn(HotelRoom room) {
        System.out.println("✅ Check-in thành công. Chào mừng!");
        room.setState(new OccupiedState());
    }
    @Override
    public void checkOut(HotelRoom room) {
        System.out.println("❌ Chưa check-in.");
    }
    @Override
    public void cancel(HotelRoom room) {
        System.out.println("✅ Hủy đặt phòng. Phòng trống trở lại.");
        room.setState(new AvailableState());
    }
    @Override
    public String getStateName() { return "Đã đặt (Reserved)"; }
}

public class OccupiedState implements RoomState {
    @Override
    public void reserve(HotelRoom room) {
        System.out.println("❌ Phòng đang có khách.");
    }
    @Override
    public void checkIn(HotelRoom room) {
        System.out.println("❌ Đã check-in rồi.");
    }
    @Override
    public void checkOut(HotelRoom room) {
        System.out.println("✅ Check-out thành công. Cảm ơn!");
        room.setState(new AvailableState());
    }
    @Override
    public void cancel(HotelRoom room) {
        System.out.println("❌ Khách đang ở, không hủy được.");
    }
    @Override
    public String getStateName() { return "Đang có khách (Occupied)"; }
}

// ── Context ──────────────────────────────────────
public class HotelRoom {
    private String roomNumber;
    private RoomState state;

    public HotelRoom(String roomNumber) {
        this.roomNumber = roomNumber;
        this.state = new AvailableState();
    }

    public void reserve()  { state.reserve(this); }
    public void checkIn()  { state.checkIn(this); }
    public void checkOut() { state.checkOut(this); }
    public void cancel()   { state.cancel(this); }

    // Chỉ State objects mới gọi method này
    public void setState(RoomState state) { this.state = state; }

    public void printStatus() {
        System.out.println("Phòng " + roomNumber + ": " + state.getStateName());
    }
}

// ── Test ─────────────────────────────────────────
public class Main {
    public static void main(String[] args) {
        HotelRoom room = new HotelRoom("101");
        room.printStatus();   // Trống

        room.checkIn();       // ❌ Phải đặt trước
        room.reserve();       // ✅ Đặt phòng
        room.reserve();       // ❌ Đã được đặt
        room.checkIn();       // ✅ Check-in
        room.cancel();        // ❌ Đang có khách
        room.checkOut();      // ✅ Check-out
        room.printStatus();   // Trống
    }
}
```

---

## 📌 Pattern 5 — Strategy

### Nhận dạng khi thi
Đặc tả có: *"nhiều phương thức/cách"*, *"thay đổi được tại runtime"*, *"tính phí theo nhiều cách"*, *"thuật toán hoán đổi"*

### Đề thi mẫu — Dạng 1
> **Đề:** Thiết kế module tính phí vận chuyển cho hệ thống logistics. Hỗ trợ 3 loại: Tiêu chuẩn (trọng lượng × 5,000đ), Nhanh (trọng lượng × 15,000đ), Hỏa tốc (trọng lượng × 30,000đ + phụ phí 50,000đ). Khách hàng **chọn loại trước khi xác nhận đơn**.

### Cách trả lời
> *"Tôi chọn **Strategy Pattern** vì có nhiều thuật toán tính phí khác nhau cần hoán đổi tại runtime khi khách chọn. Mỗi cách tính phí là một Strategy độc lập. Đơn hàng (Context) giữ một strategy reference và delegate việc tính phí sang strategy được chọn."*

```java
// ── Strategy Interface ───────────────────────────
public interface ShippingStrategy {
    double calculateFee(double weightKg);
    String getMethodName();
    String getEstimatedTime();
}

// ── Concrete Strategies ──────────────────────────
public class StandardShipping implements ShippingStrategy {
    @Override
    public double calculateFee(double weightKg) {
        return weightKg * 5_000;
    }
    @Override
    public String getMethodName() { return "Tiêu chuẩn"; }
    @Override
    public String getEstimatedTime() { return "3–5 ngày"; }
}

public class ExpressShipping implements ShippingStrategy {
    @Override
    public double calculateFee(double weightKg) {
        return weightKg * 15_000;
    }
    @Override
    public String getMethodName() { return "Nhanh"; }
    @Override
    public String getEstimatedTime() { return "1–2 ngày"; }
}

public class SameDayShipping implements ShippingStrategy {
    private static final double SURCHARGE = 50_000;

    @Override
    public double calculateFee(double weightKg) {
        return weightKg * 30_000 + SURCHARGE;
    }
    @Override
    public String getMethodName() { return "Hỏa tốc"; }
    @Override
    public String getEstimatedTime() { return "Trong ngày"; }
}

// ── Context ──────────────────────────────────────
public class DeliveryOrder {
    private String orderId;
    private double weightKg;
    private ShippingStrategy shippingStrategy; // Strategy được inject

    public DeliveryOrder(String orderId, double weightKg) {
        this.orderId = orderId;
        this.weightKg = weightKg;
        this.shippingStrategy = new StandardShipping(); // Mặc định
    }

    // Thay đổi strategy bất cứ lúc nào trước khi confirm
    public void setShippingStrategy(ShippingStrategy strategy) {
        this.shippingStrategy = strategy;
        System.out.println("Đã chọn: " + strategy.getMethodName());
    }

    public void confirmOrder() {
        double fee = shippingStrategy.calculateFee(weightKg);
        System.out.println("=== XÁC NHẬN ĐƠN HÀNG ===");
        System.out.println("Mã đơn: " + orderId);
        System.out.printf("Trọng lượng: %.1f kg%n", weightKg);
        System.out.println("Phương thức: " + shippingStrategy.getMethodName());
        System.out.println("Thời gian: " + shippingStrategy.getEstimatedTime());
        System.out.printf("Phí ship: %.0f VNĐ%n", fee);
    }
}

// ── Main ─────────────────────────────────────────
public class Main {
    public static void main(String[] args) {
        DeliveryOrder order = new DeliveryOrder("DH-001", 2.5);

        // Khách chọn Tiêu chuẩn
        order.setShippingStrategy(new StandardShipping());
        order.confirmOrder(); // 2.5 × 5,000 = 12,500đ

        System.out.println();

        // Khách đổi sang Hỏa tốc — KHÔNG cần sửa DeliveryOrder
        order.setShippingStrategy(new SameDayShipping());
        order.confirmOrder(); // 2.5 × 30,000 + 50,000 = 125,000đ
    }
}
```

---

## 📌 Pattern 6 — Observer

### Nhận dạng khi thi
Đặc tả có: *"khi X xảy ra thì Y và Z được thông báo"*, *"subscribe/publish"*, *"event"*, *"nhiều module phản ứng với 1 sự kiện"*

### Đề thi mẫu — Dạng 1
> **Đề:** Khi đơn hàng được đặt thành công, hệ thống cần: (1) Gửi email xác nhận, (2) Trừ tồn kho, (3) Ghi log analytics. Các module này **độc lập** và có thể thêm/bỏ tùy cấu hình.

### Cách trả lời
> *"Tôi chọn **Observer Pattern** vì một sự kiện (OrderPlaced) cần thông báo cho nhiều module độc lập. Observer tạo quan hệ one-to-many: OrderService là Subject, các module Email/Inventory/Analytics là Observer. Loose coupling vì Subject không biết cụ thể có những Observer nào."*

```java
import java.util.*;

// ── Observer Interface ───────────────────────────
public interface OrderObserver {
    void onOrderPlaced(Order order);
}

// ── Order (dữ liệu sự kiện) ──────────────────────
public class Order {
    private String orderId;
    private String customerEmail;
    private List<String> items;
    private double totalAmount;

    public Order(String id, String email, List<String> items, double amount) {
        this.orderId = id;
        this.customerEmail = email;
        this.items = items;
        this.totalAmount = amount;
    }

    public String getOrderId()       { return orderId; }
    public String getCustomerEmail() { return customerEmail; }
    public List<String> getItems()   { return items; }
    public double getTotalAmount()   { return totalAmount; }
}

// ── Subject ──────────────────────────────────────
public class OrderService {
    private List<OrderObserver> observers = new ArrayList<>();

    public void subscribe(OrderObserver o)   { observers.add(o); }
    public void unsubscribe(OrderObserver o) { observers.remove(o); }

    private void notifyAll(Order order) {
        for (OrderObserver o : observers) {
            o.onOrderPlaced(order);
        }
    }

    public void placeOrder(Order order) {
        System.out.println("[OrderService] Lưu đơn " + order.getOrderId() + " vào DB.");
        notifyAll(order); // Fire event
    }
}

// ── Concrete Observers ───────────────────────────
public class EmailObserver implements OrderObserver {
    @Override
    public void onOrderPlaced(Order order) {
        System.out.printf("[EMAIL] Gửi xác nhận đến %s — Đơn %s (%.0f VNĐ)%n",
                order.getCustomerEmail(), order.getOrderId(), order.getTotalAmount());
    }
}

public class InventoryObserver implements OrderObserver {
    @Override
    public void onOrderPlaced(Order order) {
        System.out.println("[INVENTORY] Cập nhật tồn kho:");
        order.getItems().forEach(item -> System.out.println("  - Trừ: " + item));
    }
}

public class AnalyticsObserver implements OrderObserver {
    private int count = 0;
    private double revenue = 0;

    @Override
    public void onOrderPlaced(Order order) {
        count++;
        revenue += order.getTotalAmount();
        System.out.printf("[ANALYTICS] Đơn thứ %d | Doanh thu tích lũy: %.0f VNĐ%n",
                count, revenue);
    }
}

// ── Main ─────────────────────────────────────────
public class Main {
    public static void main(String[] args) {
        OrderService svc = new OrderService();
        svc.subscribe(new EmailObserver());
        svc.subscribe(new InventoryObserver());
        svc.subscribe(new AnalyticsObserver());

        Order o1 = new Order("ORD-001", "a@mail.com",
                Arrays.asList("Laptop", "Chuột"), 15_500_000);
        svc.placeOrder(o1);

        System.out.println();

        Order o2 = new Order("ORD-002", "b@mail.com",
                Arrays.asList("Bàn phím"), 800_000);
        svc.placeOrder(o2);
    }
}
```

---

## 📌 Pattern 7 — Decorator

### Nhận dạng khi thi
Đặc tả có: *"thêm tính năng tùy chọn"*, *"addon"*, *"wrap"*, *"kết hợp nhiều cách"*, *"middleware"*

### Đề thi mẫu — Dạng 1
> **Đề:** Thiết kế hệ thống đồ uống cho quán coffee. Một ly cà phê cơ bản có giá và mô tả riêng. Khách hàng có thể thêm: Sữa (+5,000đ), Đường (+2,000đ), Kem tươi (+10,000đ). Cho phép **kết hợp tùy ý** các topping.

### Cách trả lời
> *"Tôi chọn **Decorator Pattern** vì cần thêm tính năng (topping) động vào object (ly cà phê) mà không sửa class gốc. Mỗi Decorator wrap một Coffee object, thêm giá trị của mình vào kết quả. Cho phép kết hợp bất kỳ, tránh bùng nổ số lượng subclass (CoffeeMilkSugar, CoffeeMilkWhip, v.v.)."*

```java
// ── Component Interface ──────────────────────────
public interface Coffee {
    double getCost();
    String getDescription();
}

// ── Concrete Component ───────────────────────────
public class BlackCoffee implements Coffee {
    @Override
    public double getCost() { return 20_000; }

    @Override
    public String getDescription() { return "Cà phê đen"; }
}

// ── Base Decorator ───────────────────────────────
public abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee; // Wrap bất kỳ Coffee nào

    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }

    @Override
    public double getCost() { return coffee.getCost(); }

    @Override
    public String getDescription() { return coffee.getDescription(); }
}

// ── Concrete Decorators ──────────────────────────
public class MilkDecorator extends CoffeeDecorator {
    public MilkDecorator(Coffee coffee) { super(coffee); }

    @Override
    public double getCost() { return coffee.getCost() + 5_000; }

    @Override
    public String getDescription() {
        return coffee.getDescription() + " + Sữa";
    }
}

public class SugarDecorator extends CoffeeDecorator {
    public SugarDecorator(Coffee coffee) { super(coffee); }

    @Override
    public double getCost() { return coffee.getCost() + 2_000; }

    @Override
    public String getDescription() {
        return coffee.getDescription() + " + Đường";
    }
}

public class WhipDecorator extends CoffeeDecorator {
    public WhipDecorator(Coffee coffee) { super(coffee); }

    @Override
    public double getCost() { return coffee.getCost() + 10_000; }

    @Override
    public String getDescription() {
        return coffee.getDescription() + " + Kem tươi";
    }
}

// ── Main ─────────────────────────────────────────
public class Main {
    public static void main(String[] args) {
        // Khách 1: Cà phê đen đơn thuần
        Coffee c1 = new BlackCoffee();
        print(c1);

        // Khách 2: Cà phê + Sữa + Đường
        Coffee c2 = new SugarDecorator(new MilkDecorator(new BlackCoffee()));
        print(c2);

        // Khách 3: Cà phê + Sữa + Kem tươi + Đường (thứ tự tùy ý)
        Coffee c3 = new SugarDecorator(
                        new WhipDecorator(
                            new MilkDecorator(new BlackCoffee())));
        print(c3);
    }

    static void print(Coffee c) {
        System.out.printf("%-40s | %.0f VNĐ%n", c.getDescription(), c.getCost());
    }
}
```

**Output:**
```
Cà phê đen                               | 20,000 VNĐ
Cà phê đen + Sữa + Đường                | 27,000 VNĐ
Cà phê đen + Sữa + Kem tươi + Đường     | 37,000 VNĐ
```

---

## 🧪 Đề thi mẫu tổng hợp — Luyện tập

### Đề A
> Hệ thống IoT giám sát nhiệt độ. Khi nhiệt độ > 40°C: (1) Hiện cảnh báo dashboard, (2) Gửi SMS kỹ thuật viên, (3) Ghi log DB. Các module cảnh báo có thể thêm/bớt qua cấu hình.

**Đáp án:** Observer — một sự kiện → nhiều module phản ứng độc lập.

---

### Đề B
> Hệ thống ATM. Thẻ ATM có các trạng thái: Idle (chờ), CardInserted (đã nhét thẻ), PINVerified (đã xác thực PIN), TransactionInProgress (đang giao dịch). Mỗi trạng thái cho phép các hành động khác nhau.

**Đáp án:** State — vòng đời với chuyển trạng thái rõ ràng.

---

### Đề C
> Ứng dụng cần tạo kết nối tới nhiều loại database: MySQL, PostgreSQL, MongoDB. Code không nên phụ thuộc vào loại cụ thể. Tương lai có thể thêm Oracle mà không sửa code cũ.

**Đáp án:** Factory Method — tạo object mà không biết loại cụ thể, dễ mở rộng.

---

### Đề D
> Hệ thống build report. Report cơ bản có text. Có thể thêm: header, footer, mã hóa, đóng khung viền. Các tính năng **kết hợp tùy ý**, thứ tự khác nhau cho kết quả khác nhau.

**Đáp án:** Decorator — thêm tính năng động, kết hợp tự do không cần subclass.

---

## 📊 Bảng tổng hợp nhanh

```
ĐỀ ĐÒI HỎI:                              → PATTERN:
──────────────────────────────────────────────────────
"1 instance duy nhất, dùng chung"         → Singleton
"subclass quyết định tạo gì"             → Factory Method
"bộ objects phải nhất quán với nhau"     → Abstract Factory
"hành vi đổi theo state/trạng thái"      → State
"thuật toán hoán đổi tại runtime"        → Strategy
"1 sự kiện → nhiều nơi cần biết"         → Observer
"wrap object để thêm tính năng tùy ý"    → Decorator
```
