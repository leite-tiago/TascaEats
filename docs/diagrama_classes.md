%%{init: {'theme': 'base', 'themeVariables': {'fontSize': '14px', 'fontFamily': 'arial', 'lineColor': '#555', 'primaryColor': '#e8f4fd', 'primaryBorderColor': '#3498db', 'primaryTextColor': '#2c3e50'}}}%%
classDiagram
    direction TB

    %% ═══════════════════════════════════════
    %% PACKAGE: domain
    %% ═══════════════════════════════════════

    namespace domain {
        class AppUser {
            <<Entity>>
            -Long id
            -Long version
            -String name
            -String email
            -String address
            -String city
            -UserRole role
            -boolean active
            -boolean courierAvailable
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +getName() String
            +setName(String)
            +getEmail() String
            +setEmail(String)
            +getAddress() String
            +setAddress(String)
            +getCity() String
            +setCity(String)
            +getRole() UserRole
            +setRole(UserRole)
            +isActive() boolean
            +setActive(boolean)
            +isCourierAvailable() boolean
            +setCourierAvailable(boolean)
        }

        class UserRole {
            <<enum>>
            CUSTOMER
            RESTAURANT_ADMIN
            COURIER
        }

        class Restaurant {
            <<Entity>>
            -Long id
            -Long version
            -String name
            -String nif
            -String address
            -String city
            -RestaurantStatus status
            -AppUser admin
            -List~Product~ products
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +getName() String
            +setName(String)
            +getNif() String
            +setNif(String)
            +getAddress() String
            +setAddress(String)
            +getCity() String
            +setCity(String)
            +getStatus() RestaurantStatus
            +setStatus(RestaurantStatus)
            +getAdmin() AppUser
            +setAdmin(AppUser)
            +getProducts() List~Product~
            +isOpen() boolean
        }

        class RestaurantStatus {
            <<enum>>
            OPEN
            CLOSED
        }

        class Product {
            <<Entity>>
            -Long id
            -Long version
            -String name
            -String description
            -BigDecimal price
            -boolean available
            -boolean deleted
            -Restaurant restaurant
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +getName() String
            +setName(String)
            +getDescription() String
            +setDescription(String)
            +getPrice() BigDecimal
            +setPrice(BigDecimal)
            +isAvailable() boolean
            +setAvailable(boolean)
            +isDeleted() boolean
            +setDeleted(boolean)
            +getRestaurant() Restaurant
            +setRestaurant(Restaurant)
        }

        class Order {
            <<Entity>>
            -Long id
            -Long version
            -LocalDateTime createdAt
            -BigDecimal totalPrice
            -String deliveryAddress
            -OrderStatus status
            -AppUser customer
            -Restaurant restaurant
            -List~OrderItem~ items
            -Payment payment
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +setVersion(Long)
            +getCreatedAt() LocalDateTime
            +setCreatedAt(LocalDateTime)
            +getTotalPrice() BigDecimal
            +setTotalPrice(BigDecimal)
            +getDeliveryAddress() String
            +setDeliveryAddress(String)
            +getStatus() OrderStatus
            +setStatus(OrderStatus)
            +getCustomer() AppUser
            +setCustomer(AppUser)
            +getRestaurant() Restaurant
            +setRestaurant(Restaurant)
            +getItems() List~OrderItem~
            +setItems(List~OrderItem~)
            +getPayment() Payment
            +setPayment(Payment)
            +calculateTotal() BigDecimal
            +isCancellable() boolean
        }

        class OrderItem {
            <<Entity>>
            -Long id
            -Product product
            -int quantity
            -BigDecimal unitPrice
            -Order order
            +getId() Long
            +setId(Long)
            +getProduct() Product
            +setProduct(Product)
            +getQuantity() int
            +setQuantity(int)
            +getUnitPrice() BigDecimal
            +setUnitPrice(BigDecimal)
            +getSubtotal() BigDecimal
            +getOrder() Order
            +setOrder(Order)
        }

        class OrderStatus {
            <<enum>>
            CREATED
            PAID
            PREPARING
            READY
            IN_DELIVERY
            DELIVERED
            CANCELLED
        }

        class Payment {
            <<Entity>>
            -Long id
            -Long version
            -BigDecimal amount
            -PaymentType type
            -LocalDateTime paidAt
            -Order order
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +getAmount() BigDecimal
            +setAmount(BigDecimal)
            +getType() PaymentType
            +setType(PaymentType)
            +getPaidAt() LocalDateTime
            +setPaidAt(LocalDateTime)
            +getOrder() Order
            +setOrder(Order)
        }

        class PaymentType {
            <<enum>>
            MULTIBANCO
            MBWAY
            CASH
        }

        class Delivery {
            <<Entity>>
            -Long id
            -Long version
            -AppUser courier
            -Order order
            -DeliveryStatus status
            -LocalDateTime pickupTime
            -LocalDateTime deliveryTime
            +getId() Long
            +setId(Long)
            +getVersion() Long
            +getCourier() AppUser
            +setCourier(AppUser)
            +getOrder() Order
            +setOrder(Order)
            +getStatus() DeliveryStatus
            +setStatus(DeliveryStatus)
            +getPickupTime() LocalDateTime
            +setPickupTime(LocalDateTime)
            +getDeliveryTime() LocalDateTime
            +setDeliveryTime(LocalDateTime)
        }

        class DeliveryStatus {
            <<enum>>
            ASSIGNED
            PICKED_UP
            DELIVERED
        }
    }

    %% Relações domain
    AppUser --> UserRole : role
    Restaurant --> RestaurantStatus : status
    Restaurant "1" --> "1" AppUser : admin
    Restaurant "1" --> "*" Product : products
    Product "*" --> "1" Restaurant : restaurant
    Order --> OrderStatus : status
    Order "*" --> "1" AppUser : customer
    Order "*" --> "1" Restaurant : restaurant
    Order "1" --> "*" OrderItem : items
    Order "1" --> "0..1" Payment : payment
    OrderItem "*" --> "1" Product : product
    OrderItem "*" --> "1" Order : order
    Payment --> PaymentType : type
    Payment "1" --> "1" Order : order
    Delivery "*" --> "1" AppUser : courier
    Delivery "1" --> "1" Order : order
    Delivery --> DeliveryStatus : status

    %% ═══════════════════════════════════════
    %% PACKAGE: repository
    %% ═══════════════════════════════════════

    namespace repository {
        class AppUserRepository {
            <<interface>>
            +existsByEmailIgnoreCase(String) boolean
            +findByEmailIgnoreCase(String) Optional~AppUser~
            +findByRole(UserRole) List~AppUser~
        }

        class RestaurantRepository {
            <<interface>>
            +findByNameContainingIgnoreCaseAndCityContainingIgnoreCase(String, String) List~Restaurant~
        }

        class ProductRepository {
            <<interface>>
            +findByRestaurantIdAndDeletedFalse(Long) List~Product~
            +findByIdAndDeletedFalse(Long) Optional~Product~
            +findByRestaurantIdAndDeletedFalseAndAvailableTrue(Long) List~Product~
        }

        class OrderRepository {
            <<interface>>
            +findByCustomerId(Long) List~Order~
            +findByRestaurantId(Long) List~Order~
            +findByStatus(OrderStatus) List~Order~
            +findByRestaurantIdAndStatus(Long, OrderStatus) List~Order~
            +findByCustomerIdAndStatus(Long, OrderStatus) List~Order~
        }

        class PaymentRepository {
            <<interface>>
            +findByOrderId(Long) Optional~Payment~
        }

        class DeliveryRepository {
            <<interface>>
            +findByCourierId(Long) List~Delivery~
            +findByOrderId(Long) Optional~Delivery~
            +findByCourierIdAndDeliveryTimeIsNull(Long) List~Delivery~
            +existsByCourierIdAndStatusNot(Long, DeliveryStatus) boolean
        }

        class JpaRepository {
            <<interface>>
        }
    }

    %% Herança repository
    AppUserRepository --|> JpaRepository
    RestaurantRepository --|> JpaRepository
    ProductRepository --|> JpaRepository
    OrderRepository --|> JpaRepository
    PaymentRepository --|> JpaRepository
    DeliveryRepository --|> JpaRepository

    %% ═══════════════════════════════════════
    %% PACKAGE: service
    %% ═══════════════════════════════════════

    namespace service {
        class AuthService {
            <<Service>>
            -AppUserRepository appUserRepository
            +loginMock(String, String) LoginResponse
        }

        class UserService {
            <<Service>>
            -AppUserRepository appUserRepository
            +create(CreateUserRequest) UserResponse
            +findAll() List~UserResponse~
            +findById(Long) UserResponse
            +update(Long, UpdateUserRequest) UserResponse
            +delete(Long)
            #loadUser(Long) AppUser
        }

        class RestaurantService {
            <<Service>>
            -RestaurantRepository restaurantRepository
            -UserService userService
            +create(CreateRestaurantRequest) RestaurantResponse
            +updateStatus(Long, RestaurantStatus) RestaurantResponse
            +search(String, String) List~RestaurantResponse~
            #loadRestaurant(Long) Restaurant
        }

        class ProductService {
            <<Service>>
            -ProductRepository productRepository
            -RestaurantService restaurantService
            +addToRestaurant(Long, CreateProductRequest) ProductResponse
            +listByRestaurant(Long) List~ProductResponse~
            +update(Long, UpdateProductRequest) ProductResponse
            +softDelete(Long)
            #loadProduct(Long) Product
        }

        class OrderService {
            <<Service>>
            -OrderRepository orderRepository
            -UserService userService
            -RestaurantService restaurantService
            -ProductService productService
            +createOrder(CreateOrderRequest) OrderResponse
            +getOrderById(Long) OrderResponse
            +getOrdersByCustomer(Long) List~OrderResponse~
            +updateStatus(Long, OrderStatus) OrderResponse
            +cancelOrder(Long) OrderResponse
            #loadOrder(Long) Order
            #validateRestaurantOpen(Restaurant)
            #validateProductAvailable(Product)
            #validateCancellable(Order)
            #validatePaidBeforePreparing(Order)
        }

        class PaymentService {
            <<Service>>
            -PaymentRepository paymentRepository
            -OrderService orderService
            +processPayment(Long, CreatePaymentRequest) PaymentResponse
            +getPaymentByOrderId(Long) PaymentResponse
        }

        class DeliveryService {
            <<Service>>
            -DeliveryRepository deliveryRepository
            -OrderService orderService
            -UserService userService
            +assignCourier(Long, Long) DeliveryResponse
            +getDeliveryByOrderId(Long) DeliveryResponse
            +getDeliveriesByCourier(Long) List~DeliveryResponse~
            +updatePickupTime(Long, LocalDateTime) DeliveryResponse
            +updateDeliveryTime(Long, LocalDateTime) DeliveryResponse
            +updateStatus(Long, DeliveryStatus) DeliveryResponse
            #validateCourierAvailable(AppUser)
            #validateCourierHasNoActiveDelivery(Long)
        }

        class BusinessException {
            <<RuntimeException>>
            +BusinessException(String)
        }

        class NotFoundException {
            <<RuntimeException>>
            +NotFoundException(String)
        }
    }

    %% Dependências service → repository
    AuthService --> AppUserRepository
    UserService --> AppUserRepository
    RestaurantService --> RestaurantRepository
    ProductService --> ProductRepository
    OrderService --> OrderRepository
    PaymentService --> PaymentRepository
    DeliveryService --> DeliveryRepository

    %% Dependências service → service
    RestaurantService --> UserService
    ProductService --> RestaurantService
    OrderService --> UserService
    OrderService --> RestaurantService
    OrderService --> ProductService
    PaymentService --> OrderService
    DeliveryService --> OrderService
    DeliveryService --> UserService

    %% ═══════════════════════════════════════
    %% PACKAGE: web
    %% ═══════════════════════════════════════

    namespace web {
        class AuthController {
            <<RestController>>
            -AuthService authService
            +login(LoginRequest) LoginResponse
        }

        class UserController {
            <<RestController>>
            -UserService userService
            +create(CreateUserRequest) UserResponse
            +findAll() List~UserResponse~
            +findById(Long) UserResponse
            +update(Long, UpdateUserRequest) UserResponse
            +delete(Long)
        }

        class RestaurantController {
            <<RestController>>
            -RestaurantService restaurantService
            +create(CreateRestaurantRequest) RestaurantResponse
            +search(String, String) List~RestaurantResponse~
            +updateStatus(Long, UpdateRestaurantStatusRequest) RestaurantResponse
        }

        class ProductController {
            <<RestController>>
            -ProductService productService
            +add(Long, CreateProductRequest) ProductResponse
            +list(Long) List~ProductResponse~
            +update(Long, UpdateProductRequest) ProductResponse
            +delete(Long)
        }

        class OrderController {
            <<RestController>>
            -OrderService orderService
            +createOrder(CreateOrderRequest) OrderResponse
            +getById(Long) OrderResponse
            +getByCustomer(Long) List~OrderResponse~
            +updateStatus(Long, UpdateOrderStatusRequest) OrderResponse
            +cancel(Long) OrderResponse
        }

        class PaymentController {
            <<RestController>>
            -PaymentService paymentService
            +processPayment(Long, CreatePaymentRequest) PaymentResponse
            +getByOrderId(Long) PaymentResponse
        }

        class DeliveryController {
            <<RestController>>
            -DeliveryService deliveryService
            +assign(Long, AssignCourierRequest) DeliveryResponse
            +getByOrderId(Long) DeliveryResponse
            +getByCourier(Long) List~DeliveryResponse~
            +updateStatus(Long, UpdateDeliveryStatusRequest) DeliveryResponse
            +updatePickupTime(Long, UpdateDeliveryTimeRequest) DeliveryResponse
            +updateDeliveryTime(Long, UpdateDeliveryTimeRequest) DeliveryResponse
        }

        class RestExceptionHandler {
            <<ControllerAdvice>>
            +handleBusinessException(BusinessException) ApiErrorResponse
            +handleNotFoundException(NotFoundException) ApiErrorResponse
        }

        class ApiErrorResponse {
            <<record>>
            +int status
            +String message
        }
    }

    %% Dependências web → service
    AuthController --> AuthService
    UserController --> UserService
    RestaurantController --> RestaurantService
    ProductController --> ProductService
    OrderController --> OrderService
    PaymentController --> PaymentService
    DeliveryController --> DeliveryService
    RestExceptionHandler --> BusinessException
    RestExceptionHandler --> NotFoundException

    %% ═══════════════════════════════════════
    %% PACKAGE: web.dto
    %% ═══════════════════════════════════════

    namespace web_dto {
        class LoginRequest {
            <<record>>
            +String email
            +String password
        }

        class LoginResponse {
            <<record>>
            +Long userId
            +String name
            +UserRole role
            +String message
        }

        class CreateUserRequest {
            <<record>>
            +String name
            +String email
            +String address
            +String city
            +UserRole role
            +Boolean courierAvailable
        }

        class UpdateUserRequest {
            <<record>>
            +String name
            +String email
            +String address
            +String city
            +UserRole role
            +boolean active
            +boolean courierAvailable
        }

        class UserResponse {
            <<record>>
            +Long id
            +String name
            +String email
            +String address
            +String city
            +UserRole role
            +boolean active
            +boolean courierAvailable
        }

        class CreateRestaurantRequest {
            <<record>>
            +String name
            +String nif
            +String address
            +String city
            +Long adminId
        }

        class RestaurantResponse {
            <<record>>
            +Long id
            +String name
            +String nif
            +String address
            +String city
            +RestaurantStatus status
            +Long adminId
        }

        class UpdateRestaurantStatusRequest {
            <<record>>
            +RestaurantStatus status
        }

        class CreateProductRequest {
            <<record>>
            +String name
            +String description
            +BigDecimal price
            +boolean available
        }

        class UpdateProductRequest {
            <<record>>
            +String name
            +String description
            +BigDecimal price
            +boolean available
        }

        class ProductResponse {
            <<record>>
            +Long id
            +String name
            +String description
            +BigDecimal price
            +boolean available
            +Long restaurantId
        }

        class CreateOrderRequest {
            <<record>>
            +Long customerId
            +Long restaurantId
            +String deliveryAddress
            +List~OrderItemRequest~ items
        }

        class OrderItemRequest {
            <<record>>
            +Long productId
            +int quantity
        }

        class OrderResponse {
            <<record>>
            +Long id
            +LocalDateTime createdAt
            +BigDecimal totalPrice
            +String deliveryAddress
            +OrderStatus status
            +Long customerId
            +Long restaurantId
            +List~OrderItemResponse~ items
        }

        class OrderItemResponse {
            <<record>>
            +Long productId
            +String productName
            +int quantity
            +BigDecimal unitPrice
            +BigDecimal subtotal
        }

        class UpdateOrderStatusRequest {
            <<record>>
            +OrderStatus status
        }

        class CreatePaymentRequest {
            <<record>>
            +PaymentType type
            +BigDecimal amount
        }

        class PaymentResponse {
            <<record>>
            +Long id
            +BigDecimal amount
            +PaymentType type
            +LocalDateTime paidAt
            +Long orderId
        }

        class AssignCourierRequest {
            <<record>>
            +Long courierId
        }

        class UpdateDeliveryStatusRequest {
            <<record>>
            +DeliveryStatus status
        }

        class UpdateDeliveryTimeRequest {
            <<record>>
            +LocalDateTime time
        }

        class DeliveryResponse {
            <<record>>
            +Long id
            +Long courierId
            +Long orderId
            +DeliveryStatus status
            +LocalDateTime pickupTime
            +LocalDateTime deliveryTime
        }
    }

    %% Composição DTOs
    CreateOrderRequest "1" *-- "*" OrderItemRequest : items
    OrderResponse "1" *-- "*" OrderItemResponse : items

    %% DTOs → enums
    LoginResponse --> UserRole
    CreateUserRequest --> UserRole
    UpdateUserRequest --> UserRole
    UserResponse --> UserRole
    RestaurantResponse --> RestaurantStatus
    UpdateRestaurantStatusRequest --> RestaurantStatus
    OrderResponse --> OrderStatus
    UpdateOrderStatusRequest --> OrderStatus
    CreatePaymentRequest --> PaymentType
    PaymentResponse --> PaymentType
    DeliveryResponse --> DeliveryStatus
    UpdateDeliveryStatusRequest --> DeliveryStatus

    %% Controllers → DTOs (usa)
    AuthController ..> LoginRequest
    AuthController ..> LoginResponse
    UserController ..> CreateUserRequest
    UserController ..> UpdateUserRequest
    UserController ..> UserResponse
    RestaurantController ..> CreateRestaurantRequest
    RestaurantController ..> RestaurantResponse
    RestaurantController ..> UpdateRestaurantStatusRequest
    ProductController ..> CreateProductRequest
    ProductController ..> UpdateProductRequest
    ProductController ..> ProductResponse
    OrderController ..> CreateOrderRequest
    OrderController ..> OrderResponse
    OrderController ..> UpdateOrderStatusRequest
    PaymentController ..> CreatePaymentRequest
    PaymentController ..> PaymentResponse
    DeliveryController ..> AssignCourierRequest
    DeliveryController ..> UpdateDeliveryStatusRequest
    DeliveryController ..> UpdateDeliveryTimeRequest
    DeliveryController ..> DeliveryResponse

    %% ═══════════════════════════════════════
    %% PACKAGE: config
    %% ═══════════════════════════════════════

    namespace config {
        class OpenApiConfig {
            <<Configuration>>
            +customOpenApi() OpenAPI
        }
    }

    %% ═══════════════════════════════════════
    %% ESTILOS POR PACKAGE
    %% ═══════════════════════════════════════

    %% DOMAIN — Azul
    style AppUser fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style UserRole fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style Restaurant fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style RestaurantStatus fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style Product fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style Order fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style OrderItem fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style OrderStatus fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style Payment fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style PaymentType fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style Delivery fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f
    style DeliveryStatus fill:#dbeafe,stroke:#3b82f6,color:#1e3a5f

    %% REPOSITORY — Roxo
    style AppUserRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style RestaurantRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style ProductRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style OrderRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style PaymentRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style DeliveryRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a
    style JpaRepository fill:#ede9fe,stroke:#8b5cf6,color:#3b1f7a

    %% SERVICE — Laranja
    style AuthService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style UserService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style RestaurantService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style ProductService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style OrderService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style PaymentService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style DeliveryService fill:#ffedd5,stroke:#f97316,color:#7c2d12
    style BusinessException fill:#fee2e2,stroke:#ef4444,color:#7f1d1d
    style NotFoundException fill:#fee2e2,stroke:#ef4444,color:#7f1d1d

    %% WEB — Verde-azulado
    style AuthController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style UserController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style RestaurantController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style ProductController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style OrderController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style PaymentController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style DeliveryController fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style RestExceptionHandler fill:#ccfbf1,stroke:#14b8a6,color:#134e4a
    style ApiErrorResponse fill:#ccfbf1,stroke:#14b8a6,color:#134e4a

    %% WEB.DTO — Rosa
    style LoginRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style LoginResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style CreateUserRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateUserRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style UserResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style CreateRestaurantRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style RestaurantResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateRestaurantStatusRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style CreateProductRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateProductRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style ProductResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style CreateOrderRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style OrderItemRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style OrderResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style OrderItemResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateOrderStatusRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style CreatePaymentRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style PaymentResponse fill:#fce7f3,stroke:#ec4899,color:#831843
    style AssignCourierRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateDeliveryStatusRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style UpdateDeliveryTimeRequest fill:#fce7f3,stroke:#ec4899,color:#831843
    style DeliveryResponse fill:#fce7f3,stroke:#ec4899,color:#831843

    %% CONFIG — Verde
    style OpenApiConfig fill:#d4edda,stroke:#28a745,color:#000
