# ⚙️ Ôn Thi Giữa Kỳ — Architecture Characteristics

> **Môn:** Fundamentals of Software Architecture  
> **Phần 3:** Architecture Characteristics (Đặc tính kiến trúc) — Lý thuyết & câu hỏi tự luận

---

## 1. Architecture Characteristics là gì?

### Định nghĩa

Architecture Characteristics (còn gọi là "-ilities") là **các tiêu chí thành công của hệ thống, độc lập với domain functionality** — tức là chúng mô tả hệ thống phải làm việc *như thế nào*, không phải làm *cái gì*.

> Sách còn gọi là: Non-Functional Requirements (NFR), Quality Attributes  
> Tác giả **khuyên dùng tên "Architecture Characteristics"** hơn NFR vì NFR nghe như "không quan trọng"

### 3 tiêu chí để nhận ra một Architecture Characteristic

```
┌─────────────────────────────────────────────────────────┐
│          3 CRITERIA — Architecture Characteristics      │
├─────────────────────────────────────────────────────────┤
│  1. Specifies a NON-DOMAIN design consideration         │
│     → Không liên quan trực tiếp đến business logic      │
│     → Ví dụ: performance, security, scalability         │
├─────────────────────────────────────────────────────────┤
│  2. Influences some STRUCTURAL aspect of the design     │
│     → Yêu cầu quyết định cấu trúc đặc biệt             │
│     → Ví dụ: security đòi hỏi encryption, auth layer    │
├─────────────────────────────────────────────────────────┤
│  3. Critical or IMPORTANT to application success        │
│     → Không phải mọi characteristic đều cần hỗ trợ     │
│     → Chọn ÍT nhất có thể, không phải nhiều nhất        │
└─────────────────────────────────────────────────────────┘
```

### Implicit vs Explicit

| | Implicit (ẩn) | Explicit (rõ ràng) |
|--|--|--|
| Định nghĩa | Không xuất hiện trong requirements nhưng cần thiết | Có ghi rõ trong tài liệu yêu cầu |
| Ví dụ | Availability, Reliability, Security (cơ bản) | "Hệ thống phải xử lý 1 triệu user đồng thời" |
| Ai xác định | Architect phải tự nhận ra | Stakeholder / BA đưa ra |

---

## 2. Phân loại Architecture Characteristics

### A. Operational Characteristics (Vận hành)

Liên quan đến **cách hệ thống hoạt động** trong production.

| Đặc tính | Định nghĩa | Ví dụ |
|---------|-----------|-------|
| **Availability** | Hệ thống sẵn sàng bao lâu? (99.9% = ~8.7h downtime/năm) | Banking: 99.99% uptime |
| **Performance** | Thời gian phản hồi, throughput, capacity | API response < 200ms |
| **Scalability** | Khả năng xử lý khi tải tăng | Auto-scale khi user tăng x10 |
| **Reliability/Safety** | Hệ thống fail-safe? Ảnh hưởng gì nếu lỗi? | Hệ thống y tế không được sai |
| **Recoverability** | Phục hồi nhanh thế nào sau sự cố? | RTO < 4h, RPO < 1h |
| **Robustness** | Xử lý lỗi boundary, mất mạng, hardware fail | Offline mode cho mobile app |
| **Continuity** | Disaster recovery capability | Backup datacenter |

### B. Structural Characteristics (Cấu trúc)

Liên quan đến **cách code được tổ chức và bảo trì**.

| Đặc tính | Định nghĩa | Ví dụ |
|---------|-----------|-------|
| **Maintainability** | Dễ sửa và nâng cấp | Code coverage > 80% |
| **Extensibility** | Dễ thêm tính năng mới | Plugin system |
| **Configurability** | End-user tự thay đổi cấu hình | Settings panel |
| **Modifiability** | Thay đổi không gây side effects | Microservices |
| **Upgradeability** | Upgrade version dễ dàng | Blue-green deployment |
| **Portability** | Chạy trên nhiều platform | Docker container |
| **Installability** | Dễ cài đặt | One-click installer |
| **Reusability** | Tái sử dụng components | Shared library |

### C. Cross-Cutting Characteristics (Xuyên suốt)

Liên quan đến **nhiều phần của hệ thống**.

| Đặc tính | Định nghĩa | Ví dụ |
|---------|-----------|-------|
| **Security** | Bảo vệ dữ liệu, authentication, authorization | JWT, OAuth2, HTTPS |
| **Privacy** | Ẩn giao dịch khỏi nhân viên nội bộ | Encrypted transactions |
| **Usability** | Người dùng đạt được mục tiêu dễ dàng | UX research, A/B testing |
| **Supportability** | Logging, monitoring, debug | ELK Stack, Grafana |
| **Accessibility** | Hỗ trợ người khuyết tật | WCAG 2.1 compliance |

---

## 3. Trade-offs giữa các đặc tính

### Nguyên tắc vàng

> **"Never shoot for the best architecture, but rather the least-worst architecture."**  
> — Fundamentals of Software Architecture

> **First Law of Software Architecture:**  
> *"Everything in software architecture is a trade-off."*

### Xung đột phổ biến

```
Security     ←→    Performance
(mã hóa, auth)      (thêm latency)

Scalability  ←→    Consistency
(distributed)       (CAP theorem)

Availability ←→    Consistency
(always up)         (data sync lag)

Extensibility ←→   Simplicity
(plugin system)     (phức tạp hơn)

Testability  ←→    Performance
(mock layers)       (overhead)
```

### Ví dụ trade-off cụ thể

**Ví dụ 1 — Security vs Performance:**
- Thêm mã hóa TLS + JWT validation → tăng latency mỗi request ~10–50ms
- Quyết định: security **bắt buộc** cho banking, có thể bỏ qua cho internal tool

**Ví dụ 2 — Scalability vs Consistency:**
- Microservices scale tốt nhưng distributed transactions khó giữ consistency
- Quyết định: eventual consistency vs strong consistency tùy nghiệp vụ

---

## 4. Identifying Architecture Characteristics

### Từ Domain Concerns (mối quan tâm nghiệp vụ)

| Domain concern | Architecture Characteristics cần xác định |
|---------------|------------------------------------------|
| Mergers & Acquisitions | Interoperability, Scalability, Extensibility |
| Time to market | Agility, Testability, Deployability |
| User satisfaction | Performance, Availability, Fault Tolerance |
| Competitive advantage | Agility, Deployability, Scalability |
| Time & Budget constraints | Simplicity, Feasibility |
| Compliance/Legal | Security, Privacy, Auditability |

### Từ Requirements

1. **Explicit requirements:** "Hệ thống hỗ trợ 1 triệu user đồng thời" → **Scalability**
2. **Implicit requirements:** University registration system → architect biết sinh viên hay trì hoãn → **Elasticity** (spike handling), không chỉ cần average load
3. **Domain knowledge:** E-commerce sale flash → **Elasticity** cao hơn bình thường

---

## 5. Measuring Architecture Characteristics

### Operational Measurements

```
Performance:
  → Response time (p50, p95, p99 percentiles)
  → Throughput (requests/second)
  → Error rate (%)

Availability:
  → Uptime % = (Total time - Downtime) / Total time × 100
  → 99.9%    = 8.7 giờ downtime/năm
  → 99.99%   = 52 phút downtime/năm
  → 99.999%  = 5.26 phút downtime/năm ("five nines")

Scalability:
  → Thời gian scale-out (thêm instance)
  → Load testing: 1x → 10x → 100x users
```

### Structural Measurements (Code Metrics)

```
Maintainability:
  → Cyclomatic complexity < 10 per function
  → Test coverage > 80%

Coupling:
  → Afferent coupling (Ca): số modules phụ thuộc vào module này
  → Efferent coupling (Ce): số modules mà module này phụ thuộc vào
  → Instability = Ce / (Ca + Ce) [0 = stable, 1 = unstable]

Cohesion:
  → LCOM (Lack of Cohesion in Methods) — thấp là tốt
```

---

## 6. Fitness Functions

### Khái niệm

Fitness Function là **cơ chế kiểm tra tự động** để đảm bảo architecture characteristics được duy trì theo thời gian (Evolutionary Architecture).

```
┌─────────────────────────────────────────────────────┐
│                  FITNESS FUNCTIONS                  │
├─────────────────────┬───────────────────────────────┤
│  Atomic             │  Holistic                     │
│  (per characteristic│  (nhiều characteristics)      │
│   isolated)         │   kết hợp)                    │
├─────────────────────┼───────────────────────────────┤
│ Unit test latency   │ Test security + performance   │
│ Code coverage check │ End-to-end resilience test    │
│ Dependency check    │ Load test + fault injection   │
└─────────────────────┴───────────────────────────────┘
```

### Ví dụ Fitness Function

```python
# Atomic: kiểm tra performance
def test_api_response_time():
    start = time.time()
    response = requests.get("/api/orders")
    elapsed = time.time() - start
    assert elapsed < 0.2, f"Response time {elapsed}s > 200ms threshold"

# Atomic: kiểm tra coupling
def test_module_coupling():
    dependencies = analyze_imports("order_service")
    assert len(dependencies) < 5, "Too many dependencies"

# Holistic: chạy trong CI/CD pipeline
# Performance test + Security scan + Dependency check
# → Chạy tự động khi có PR merge
```

---

## 7. Case Study: Silicon Sandwiches

**Bài toán từ slide:** National sandwich shop muốn làm online ordering.

### Xác định Architecture Characteristics

| Domain Concern | Architecture Characteristic |
|---------------|------------------------------|
| Thousands → Millions users | **Scalability**, **Elasticity** |
| Integrate với mapping services | **Interoperability** |
| Mobile accessibility | **Portability** |
| Delivery dispatch | **Reliability** |
| Online ordering (thay call-in) | **Availability** |
| Không cần compliance đặc biệt | Security ở mức cơ bản |

**Quyết định:** Top 3 ưu tiên → **Scalability, Availability, Interoperability**

---

## ❓ Câu hỏi tự luận thường gặp

### Q1: Architecture Characteristics là gì? Tại sao gọi là "-ilities"? Cho 5 ví dụ.

**Gợi ý trả lời:**
- Là các tiêu chí về "cách hệ thống hoạt động", không phải "hệ thống làm gì"
- Gọi là "-ilities" vì đa số kết thúc bằng "-ility": availability, scalability, reliability, security, testability...
- Chúng xác định **success criteria** cho architecture, orthogonal (trực giao) với domain functionality
- 5 ví dụ: Scalability (xử lý tải tăng), Availability (luôn sẵn sàng), Security (bảo vệ dữ liệu), Maintainability (dễ bảo trì), Testability (dễ kiểm thử)

---

### Q2: Giải thích sự khác nhau giữa Implicit và Explicit Architecture Characteristics. Cho ví dụ mỗi loại.

**Gợi ý trả lời:**
- **Explicit:** Được ghi rõ trong tài liệu requirements. VD: "Hệ thống phải response trong 2 giây" → Performance; "Phải hỗ trợ 100,000 concurrent users" → Scalability
- **Implicit:** Không ghi nhưng bắt buộc phải có. Architect phải tự nhận ra qua domain knowledge. VD: E-commerce luôn cần Availability, Security dù không ai nói; hệ thống y tế cần Reliability/Safety
- Tại sao quan trọng: nếu bỏ sót implicit characteristics → hệ thống fail dù đúng requirements

---

### Q3: Tại sao "Too many architecture characteristics" lại là vấn đề? Architect nên chọn như thế nào?

**Gợi ý trả lời:**
- Mỗi characteristic cần **design effort** và có thể **xung đột** với characteristic khác
- VD: Muốn cả Security (mã hóa) lẫn Performance (nhanh) → mâu thuẫn nhau
- Càng nhiều characteristics → design càng phức tạp → khó implement, test, maintain
- Chiến lược: **prioritize top 3-5** characteristics quan trọng nhất cho nghiệp vụ
- Dùng **Utility Tree** để xếp hạng: High/Medium/Low importance × High/Medium/Low difficulty
- Nguyên tắc: "least-worst architecture" — không tìm perfect, tìm giải pháp tốt nhất trong điều kiện thực tế

---

### Q4: Giải thích trade-off giữa Availability và Consistency. Cho ví dụ thực tế.

**Gợi ý trả lời:**
- **CAP Theorem:** Distributed system không thể đồng thời đảm bảo Consistency + Availability + Partition Tolerance
- **Availability cao** → dữ liệu trả về có thể cũ (eventual consistency). VD: Facebook Like count hiển thị không chính xác real-time
- **Consistency cao** → system có thể từ chối request khi đang sync. VD: Bank transfer phải consistent — không thể đọc balance cũ
- **Quyết định thực tế:**
  - Social media → chọn Availability (user không care nếu like count hơi sai)
  - Banking → chọn Consistency (sai số tiền là không chấp nhận được)
  - Shopping cart → chọn Availability (tạm thời hiển thị sai stock OK, xử lý sau khi order)

---

### Q5: Giải thích Fitness Function là gì và cho ví dụ ứng dụng vào một hệ thống cụ thể.

**Gợi ý trả lời:**
- Fitness Function = automated test/check để đảm bảo architecture characteristic được duy trì liên tục
- Là một phần của **Evolutionary Architecture** (kiến trúc tiến hóa)
- **Atomic Fitness Function:** kiểm tra 1 characteristic riêng lẻ. VD: Unit test kiểm tra API latency < 200ms; ArchUnit test kiểm tra không có circular dependency
- **Holistic Fitness Function:** kiểm tra nhiều characteristics kết hợp. VD: Load test + security scan chạy đồng thời để xem performance có bị ảnh hưởng khi có attack không
- **Ứng dụng vào Billing System:**
  - Security: Fitness function quét OWASP top 10 mỗi lần deploy
  - Latency: CI/CD tự động fail nếu p99 latency > 500ms
  - Modifiability: Test coverage < 70% → build fail

---

### Q6: Trình bày các bước xác định Architecture Characteristics cho một hệ thống mới.

**Gợi ý trả lời:**

**Bước 1 — Phân tích Domain Concerns:**
- Dịch mối quan tâm nghiệp vụ sang đặc tính kỹ thuật
- VD: "Ra mắt nhanh" → Deployability, Testability, Agility

**Bước 2 — Đọc kỹ Requirements:**
- Tìm explicit characteristics (số liệu cụ thể)
- VD: "1 triệu user/ngày" → Scalability, "99.9% uptime" → Availability

**Bước 3 — Áp dụng Domain Knowledge:**
- Thêm implicit characteristics mà domain luôn cần
- VD: E-commerce luôn cần Security, Payment system luôn cần Reliability

**Bước 4 — Prioritize:**
- Dùng Utility Tree hoặc vote với stakeholders
- Chọn top 3–5 đặc tính quan trọng nhất

**Bước 5 — Xác định Trade-offs:**
- Với mỗi cặp đặc tính xung đột → quyết định ưu tiên cái nào
- Ghi lại quyết định bằng ADR (Architecture Decision Record)

---

## 📋 Bảng tóm tắt để học nhanh

| Nhóm | Các đặc tính quan trọng | Từ khóa nhận biết |
|------|------------------------|-------------------|
| **Operational** | Availability, Performance, Scalability, Reliability | "uptime", "response time", "concurrent users" |
| **Structural** | Maintainability, Extensibility, Testability | "dễ bảo trì", "thêm tính năng", "CI/CD" |
| **Cross-cutting** | Security, Privacy, Supportability | "authentication", "GDPR", "logging" |

**3 tiêu chí nhận ra Arch Characteristic:** Non-domain + Influences structure + Critical to success  
**First Law:** Everything in SA is a trade-off  
**Second Law:** Why > How  
**Golden rule:** Least-worst architecture, NOT best architecture  
**Chọn ÍT characteristics**, không phải nhiều — mỗi cái thêm vào làm tăng complexity
