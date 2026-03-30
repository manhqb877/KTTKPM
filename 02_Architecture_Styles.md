# 📐 Ôn Thi Giữa Kỳ — Architecture Styles

> **Môn:** Fundamentals of Software Architecture  
> **Phần 2:** Architecture Styles — Sơ đồ, lý do chọn & câu hỏi tự luận

---

## Tổng quan: Monolithic vs Distributed

```
┌─────────────────────────────────────────────────────────┐
│                  ARCHITECTURE STYLES                    │
├────────────────────────┬────────────────────────────────┤
│      MONOLITHIC        │        DISTRIBUTED             │
├────────────────────────┼────────────────────────────────┤
│ • Layered (N-tier)     │ • Service-Based Architecture   │
│ • Pipeline             │ • Event-Driven Architecture    │
│ • Microkernel          │ • Space-Based Architecture     │
│                        │ • SOA (Service-Oriented)       │
│                        │ • Microservices                │
└────────────────────────┴────────────────────────────────┘
```

---

## 1. Layered Architecture (N-tier)

### Sơ đồ kiến trúc

```
┌──────────────────────────────────────────┐
│            PRESENTATION LAYER            │  ← UI, Controllers
│         (Web / Mobile / Desktop)         │
├──────────────────────────────────────────┤
│             BUSINESS LAYER               │  ← Business Logic,
│          (Services, Use Cases)           │    Domain Rules
├──────────────────────────────────────────┤
│           PERSISTENCE LAYER              │  ← Repositories,
│         (DAOs, ORM, Queries)             │    Data Mappers
├──────────────────────────────────────────┤
│            DATABASE LAYER                │  ← SQL, NoSQL
│        (MySQL, PostgreSQL, etc.)         │
└──────────────────────────────────────────┘

     Luồng request: TOP → BOTTOM (downward only)
     Mỗi layer chỉ giao tiếp với layer liền kề
```

### Ví dụ thực tế
- Hệ thống quản lý sinh viên, e-commerce đơn giản, CRUD application.

### Tại sao chọn Layered?

| Tiêu chí | Đánh giá |
|---------|---------|
| Dễ hiểu, dễ học | ✅ Cấu trúc quen thuộc |
| Separation of Concerns | ✅ Mỗi layer 1 trách nhiệm |
| Testability | ✅ Mock từng layer |
| Scalability | ❌ Khó scale từng phần |
| Deployability | ❌ Deploy toàn bộ cùng lúc |
| Performance | ⚠️ Request phải đi qua mọi layer |

**Chọn khi:** Hệ thống nhỏ/vừa, team nhỏ, timeline ngắn, logic nghiệp vụ đơn giản, không yêu cầu scale cao.

---

## 2. Microkernel Architecture (Plugin Architecture)

### Sơ đồ kiến trúc

```
┌─────────────────────────────────────────────┐
│                  CORE SYSTEM                │
│  ┌───────────────────────────────────────┐  │
│  │         PLUGIN REGISTRY               │  │
│  │  (quản lý, load/unload plugins)       │  │
│  └───────────────────────────────────────┘  │
│  ┌─────────────┐   ┌─────────────────────┐  │
│  │ Base Engine │   │  Core Functionality │  │
│  └─────────────┘   └─────────────────────┘  │
└──────┬────────┬────────┬──────────┬─────────┘
       │        │        │          │
       ▼        ▼        ▼          ▼
  ┌────────┐ ┌──────┐ ┌──────┐ ┌────────┐
  │Plugin A│ │Plug B│ │Plug C│ │Plug D  │
  │(Tax VN)│ │(PDF) │ │(SMS) │ │(Report)│
  └────────┘ └──────┘ └──────┘ └────────┘

  Plugin giao tiếp với Core qua interface chuẩn
  Plugin KHÔNG biết sự tồn tại của plugin khác
```

### Ví dụ thực tế
- IDE (VS Code + extensions), trình duyệt web (+ extensions), CMS (WordPress + plugins), tax software.

### Tại sao chọn Microkernel?

| Tiêu chí | Đánh giá |
|---------|---------|
| Extensibility | ✅✅ Thêm plugin mà không sửa core |
| Customizability | ✅✅ Khách hàng tự cài plugin |
| Testability | ✅ Test từng plugin độc lập |
| Deployability | ✅ Deploy plugin riêng lẻ |
| Scalability | ❌ Core vẫn là single unit |
| Fault Tolerance | ⚠️ Plugin lỗi có thể ảnh hưởng core |

**Chọn khi:** Sản phẩm cần customization cao cho từng khách hàng, hệ thống plugin-based như IDE hoặc CMS.

---

## 3. Service-Based Architecture

### Sơ đồ kiến trúc

```
┌─────────────────────────────────────────────────┐
│              USER INTERFACE                     │
│         (Single Deployed UI)                    │
└───────────────┬─────────────────────────────────┘
                │  REST / RPC
                ▼
        ┌──────────────┐
        │  API Gateway │  (optional)
        └──┬───┬───┬───┘
           │   │   │
    ┌──────┘   │   └──────┐
    ▼          ▼          ▼
┌────────┐ ┌────────┐ ┌────────┐
│Order   │ │User    │ │Product │   Domain Services
│Service │ │Service │ │Service │   (4–12 services)
└────┬───┘ └────┬───┘ └────┬───┘
     │          │          │
     └──────────┴──────────┘
                │
                ▼
      ┌───────────────────┐
      │  SHARED DATABASE  │   ← Một monolithic DB chung
      └───────────────────┘
```

### Đặc điểm nổi bật
- Số lượng service: **4–12**, trung bình **7 services**
- Mỗi service là **coarse-grained** (hạt thô, to hơn microservice)
- Dùng **shared database** (khác microservices)
- Dễ chuyển đổi từ monolith hơn microservices

### Tại sao chọn Service-Based?

| Tiêu chí | Đánh giá |
|---------|---------|
| Deployability | ✅✅ Deploy từng domain riêng |
| Testability | ✅✅ Scope nhỏ hơn monolith |
| Agility | ✅✅ Team độc lập per domain |
| Fault Tolerance | ✅ 1 service lỗi không crash toàn bộ |
| Scalability | ⚠️ Chia sẻ database gây bottleneck |
| Complexity | ⚠️ Thấp hơn microservices |

**Chọn khi:** Tổ chức có monolith muốn migrate dần sang distributed mà không cần đập toàn bộ.

---

## 4. Event-Driven Architecture (EDA)

### Topology 1: Broker (Choreography)

```
                    EVENT BUS / MESSAGE BROKER
                  (Kafka, RabbitMQ, AWS SNS/SQS)
                           │
          ┌────────────────┼────────────────┐
          │                │                │
          ▼                ▼                ▼
    ┌──────────┐    ┌──────────┐    ┌──────────┐
    │ Order    │    │ Payment  │    │ Inventory│
    │ Service  │    │ Service  │    │ Service  │
    └────┬─────┘    └────┬─────┘    └────┬─────┘
         │               │               │
    publishes        publishes       publishes
    OrderPlaced    PaymentDone    StockUpdated
         │               │               │
         └───────────────┴───────────────┘
                   (subscriptions)

  Không có coordinator trung tâm — services tự biết phản ứng
```

### Topology 2: Mediator (Orchestration)

```
  Client Request
       │
       ▼
  ┌─────────────────┐
  │  EVENT MEDIATOR │  ← orchestrator trung tâm
  │  (Orchestrator) │    biết toàn bộ workflow
  └───┬──────┬──────┘
      │      │      └────────┐
      ▼      ▼               ▼
 ┌────────┐ ┌────────┐ ┌────────┐
 │Service │ │Service │ │Service │
 │   A    │ │   B    │ │   C    │
 └────────┘ └────────┘ └────────┘
 
  Mediator điều phối thứ tự gọi, xử lý lỗi, retry
```

### So sánh Broker vs Mediator

| | Broker (Choreography) | Mediator (Orchestration) |
|--|--|--|
| Coordinator | Không có | Có (1 orchestrator) |
| Coupling | Thấp | Cao hơn |
| Workflow kiểm soát | Khó theo dõi | Dễ kiểm soát |
| Scalability | Cao | Orchestrator có thể bottleneck |
| Error handling | Phức tạp | Tập trung, dễ xử lý |
| Use case | High throughput, loose coupling | Complex workflow cần kiểm soát |

### Tại sao chọn Event-Driven?

**Chọn khi:** Hệ thống cần xử lý **async**, high throughput, nhiều service cần react với cùng 1 sự kiện (ví dụ: đặt hàng → notify kho, notify email, notify analytics).

---

## 5. Microservices Architecture

### Sơ đồ kiến trúc

```
                     ┌─────────────┐
   Browser/App ───── │  API Gateway│
                     └──────┬──────┘
                            │
        ┌────────┬───────────┼───────────┬────────┐
        ▼        ▼           ▼           ▼        ▼
  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
  │  User    │ │  Order   │ │ Payment  │ │ Delivery │
  │ Service  │ │ Service  │ │ Service  │ │ Service  │
  └────┬─────┘ └─────┬────┘ └────┬─────┘ └─────┬────┘
       │             │           │             │
  ┌────┴─┐      ┌────┴─┐    ┌────┴─┐      ┌────┴─┐
  │UserDB│      │OrdDB │    │PayDB │      │DelDB │
  └──────┘      └──────┘    └──────┘      └──────┘

  Mỗi service: code riêng + database riêng + deploy riêng
  Giao tiếp qua: REST, gRPC, Message Queue
```

### Bounded Context — nguyên tắc cốt lõi

> Mỗi microservice = 1 **bounded context** = 1 domain/subdomain  
> Service không chia sẻ database với service khác  
> "High decoupling over reuse"

### Tại sao chọn Microservices?

| Tiêu chí | Đánh giá |
|---------|---------|
| Scalability | ✅✅ Scale từng service độc lập |
| Fault Tolerance | ✅✅ Lỗi 1 service không sập toàn bộ |
| Deployability | ✅✅ CI/CD từng service |
| Agility | ✅✅ Team nhỏ, autonomous |
| Performance | ❌ Network latency giữa services |
| Complexity | ❌❌ Rất phức tạp (distributed transactions) |
| Operational cost | ❌❌ Infrastructure, monitoring tốn kém |

**Chọn khi:** Hệ thống lớn, team lớn, cần scale độc lập từng phần, greenfield project với DevOps mạnh.

---

## 6. SOA — Service-Oriented Architecture

### Sơ đồ kiến trúc

```
┌──────────────────────────────────────────────────┐
│              Business Services                   │
│   (ExecuteTrade, PlaceOrder — coarse-grained)    │
└───────────────────┬──────────────────────────────┘
                    │
          ┌─────────▼──────────┐
          │  ENTERPRISE SERVICE │
          │       BUS (ESB)     │  ← Orchestration Engine
          │   (Orchestrator +   │    + Integration Hub
          │   Integration Hub)  │
          └─────────┬───────────┘
                    │
    ┌───────────────┼───────────────┐
    ▼               ▼               ▼
┌─────────────┐ ┌─────────┐ ┌────────────┐
│  Enterprise │ │ App     │ │Infrastructure│
│  Services   │ │Services │ │  Services  │
│(fine-grained│ │(one-off)│ │(logging,   │
│CreateCustomer│ │        │ │monitoring) │
└─────────────┘ └─────────┘ └────────────┘
```

### Tại sao chọn SOA?

**Lịch sử:** SOA xuất hiện cuối những năm 1990s khi enterprises cần tái sử dụng code và tích hợp hệ thống.

| Tiêu chí | Đánh giá |
|---------|---------|
| Enterprise integration | ✅✅ ESB tích hợp nhiều hệ thống |
| Reuse | ✅ Mục tiêu chính của SOA |
| Agility | ❌❌ Thay đổi chậm do ESB là bottleneck |
| Testability | ❌ Khó test vì coupling qua ESB |
| Deployability | ❌ Khó deploy độc lập |

**Chọn khi:** Enterprise lớn cần tích hợp nhiều hệ thống legacy, cần orchestration tập trung, yêu cầu reuse cao.

---

## 📊 Bảng so sánh tổng hợp

| Style | Deployability | Scalability | Complexity | Testability | Fault Tolerance |
|-------|:---:|:---:|:---:|:---:|:---:|
| Layered | ⭐⭐ | ⭐⭐ | ⭐ | ⭐⭐⭐ | ⭐⭐ |
| Microkernel | ⭐⭐⭐ | ⭐⭐ | ⭐⭐ | ⭐⭐⭐ | ⭐⭐ |
| Service-Based | ⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ |
| Event-Driven | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐⭐ |
| Microservices | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| SOA | ⭐⭐ | ⭐⭐ | ⭐⭐⭐⭐ | ⭐ | ⭐⭐ |

---

## ❓ Câu hỏi tự luận thường gặp

### Q1: Giải thích sự khác nhau giữa Monolithic và Distributed Architecture. Khi nào nên chọn mỗi loại?

**Gợi ý trả lời:**
- **Monolithic:** Toàn bộ code deploy thành 1 unit. Đơn giản, ít overhead, dễ debug. Phù hợp team nhỏ, sản phẩm mới (startup).
- **Distributed:** Nhiều service deploy độc lập, giao tiếp qua network. Phức tạp hơn nhưng scale tốt, fault-tolerant. Phù hợp hệ thống lớn, nhiều team.
- **8 Fallacies of Distributed Computing:** network reliable, latency zero, bandwidth infinite, network secure, topology never changes, one admin, transport cost zero, homogeneous network — tất cả đều SAI → distributed khó hơn ta nghĩ.

---

### Q2: Microservices khác Service-Based Architecture như thế nào?

**Gợi ý trả lời:**

| | Service-Based | Microservices |
|--|--|--|
| Database | Shared monolithic DB | Mỗi service 1 DB riêng |
| Service size | Coarse-grained (to hơn) | Fine-grained (nhỏ hơn) |
| Số lượng service | 4–12 | Hàng chục đến hàng trăm |
| Phức tạp | Vừa | Rất cao |
| Phù hợp | Migration từ monolith | Greenfield, scale lớn |

---

### Q3: Giải thích Bounded Context trong Microservices. Tại sao nó quan trọng?

**Gợi ý trả lời:**
- Bounded context = phạm vi ngữ cảnh rõ ràng cho 1 domain
- Mỗi service chỉ chứa code và data thuộc domain của nó
- Services KHÔNG chia sẻ database hay class definitions
- Mục đích: **high decoupling** — thay đổi 1 service không ảnh hưởng service khác
- Trade-off: ưu tiên **duplication over reuse** để đạt được decoupling

---

### Q4: Choreography vs Orchestration trong Event-Driven Architecture — so sánh và cho ví dụ.

**Gợi ý trả lời:**
- **Choreography (Broker):** Không có coordinator. Mỗi service subscribe event và tự quyết định hành động. VD: OrderPlaced event → PaymentService tự lắng nghe và xử lý → InventoryService tự lắng nghe và cập nhật.
- **Orchestration (Mediator):** Có 1 orchestrator điều phối. Orchestrator gọi từng service theo thứ tự. VD: OrderOrchestrator gọi PaymentService → sau đó gọi InventoryService → sau đó gọi EmailService.
- **Khi nào chọn:** Choreography khi cần loose coupling, scalability. Orchestration khi workflow phức tạp, cần kiểm soát error handling tập trung.

---

### Q5: Tại sao Microkernel phù hợp với hệ thống CMS hơn Layered Architecture?

**Gợi ý trả lời:**
- CMS cần **customization cao** cho từng khách hàng
- Microkernel cho phép thêm/bỏ plugin (features) mà không sửa core
- Layered architecture sẽ phải sửa nhiều layer khi thêm tính năng mới
- Microkernel tách biệt core functionality với optional features
- Ví dụ WordPress: core xử lý routing, user auth — plugins thêm SEO, payment, contact form

---

### Q6: Giải thích "Architecture Sinkhole Anti-Pattern" trong Layered Architecture.

**Gợi ý trả lời:**
- Xảy ra khi request đi qua tất cả các layer **mà không có business logic** thực sự ở mỗi layer
- VD: Presentation → Business → Persistence, nhưng Business layer chỉ gọi thẳng xuống Persistence mà không xử lý gì
- 80/20 rule: nếu >20% request là "sinkhole" thì nên xem xét lại kiến trúc
- Giải pháp: Open layer (cho phép bypass layer) hoặc chuyển sang architecture khác
