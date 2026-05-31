package pt.ul.fc.css.tascaeats.grpc.impl;

import io.grpc.stub.StreamObserver;
import java.util.stream.Collectors;
import net.devh.boot.grpc.server.service.GrpcService;
import pt.ul.fc.css.tascaeats.domain.OrderStatus;
import pt.ul.fc.css.tascaeats.grpc.AssignCourierRequest;
import pt.ul.fc.css.tascaeats.grpc.CreateOrderRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Order;
import pt.ul.fc.css.tascaeats.grpc.OrderServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.PayOrderRequest;
import pt.ul.fc.css.tascaeats.grpc.UpdateOrderStatusRequest;
import pt.ul.fc.css.tascaeats.service.OrderService;
import pt.ul.fc.css.tascaeats.service.PaymentService;
import pt.ul.fc.css.tascaeats.web_dto.CreatePaymentRequest;
import pt.ul.fc.css.tascaeats.web_dto.OrderItemRequest;
import org.springframework.kafka.core.KafkaTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.css.tascaeats.kafka.ManualAssignmentEvent;

@GrpcService
public class GrpcOrderService extends OrderServiceGrpc.OrderServiceImplBase {

  private final OrderService orderService;
  private final PaymentService paymentService;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final ObjectMapper objectMapper;

  public GrpcOrderService(
      OrderService orderService, PaymentService paymentService,
      KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
    this.orderService = orderService;
    this.paymentService = paymentService;
    this.kafkaTemplate = kafkaTemplate;
    this.objectMapper = objectMapper;
  }

  @Override
  public void createOrder(CreateOrderRequest request, StreamObserver<Order> responseObserver) {
    try {
      var items =
          request.getItemsList().stream()
              .map(i -> new OrderItemRequest(i.getProductId(), i.getQuantity()))
              .collect(Collectors.toList());

      pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest domainReq =
          new pt.ul.fc.css.tascaeats.web_dto.CreateOrderRequest(
              request.getCustomerId(), request.getAddressId(), items);

      var result = orderService.createOrder(domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void getOrder(GetByIdRequest request, StreamObserver<Order> responseObserver) {
    try {
      var result = orderService.getOrderById(request.getId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.NOT_FOUND.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listOrders(
      com.google.protobuf.Empty request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.OrderList> responseObserver) {
    try {
      var orders = orderService.findAll();
      var protoList = orders.stream().map(this::mapToProto).toList();
      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.OrderList.newBuilder().addAllOrders(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void payOrder(
      PayOrderRequest request, StreamObserver<com.google.protobuf.Empty> responseObserver) {
    try {
      var order = orderService.getOrderById(request.getOrderId());
      CreatePaymentRequest domainReq =
          new CreatePaymentRequest(
              request.getPaymentType(),
              order.totalPrice(),
              request.getCardFlag(),
              request.getMbwayPhone(),
              java.math.BigDecimal.valueOf(request.getCashChange()));

      paymentService.processPayment(request.getOrderId(), domainReq);
      responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void updateOrderStatus(
      UpdateOrderStatusRequest request, StreamObserver<Order> responseObserver) {
    try {
      OrderStatus status = mapStatus(request.getStatus());
      var result = orderService.updateStatus(request.getOrderId(), status);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void assignCourier(
      AssignCourierRequest request, StreamObserver<com.google.protobuf.Empty> responseObserver) {
    try {
      var order = orderService.getOrderById(request.getOrderId());
      ManualAssignmentEvent event = new ManualAssignmentEvent(
          request.getOrderId(),
          request.getCourierId(),
          order.deliveryAddress().address()
      );
      kafkaTemplate.send("manual-courier-assignment-requested", String.valueOf(request.getOrderId()), objectMapper.writeValueAsString(event));
      responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void cancelOrder(
      GetByIdRequest request, StreamObserver<com.google.protobuf.Empty> responseObserver) {
    try {
      orderService.cancelOrder(request.getId());
      responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  private Order mapToProto(pt.ul.fc.css.tascaeats.web_dto.OrderResponse res) {
    return Order.newBuilder()
        .setId(res.id())
        .setCustomerId(res.customerId())
        .setDeliveryAddress(res.deliveryAddress().address())
        .setStatus(mapStatus(res.status()))
        .setTotalPrice(res.totalPrice().doubleValue())
        .build();
  }

  private OrderStatus mapStatus(pt.ul.fc.css.tascaeats.grpc.OrderStatus protoStatus) {
    return switch (protoStatus) {
      case PENDING -> OrderStatus.CREATED;
      case PAID -> OrderStatus.PAID;
      case PREPARING -> OrderStatus.PREPARING;
      case READY -> OrderStatus.READY;
      case IN_DELIVERY -> OrderStatus.IN_DELIVERY;
      case DELIVERED -> OrderStatus.DELIVERED;
      case CANCELLED -> OrderStatus.CANCELLED;
      default -> OrderStatus.CREATED;
    };
  }

  private pt.ul.fc.css.tascaeats.grpc.OrderStatus mapStatus(OrderStatus domainStatus) {
    return switch (domainStatus) {
      case CREATED -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.PENDING;
      case PAID -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.PAID;
      case PREPARING -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.PREPARING;
      case READY -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.READY;
      case IN_DELIVERY -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.IN_DELIVERY;
      case DELIVERED -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.DELIVERED;
      case CANCELLED -> pt.ul.fc.css.tascaeats.grpc.OrderStatus.CANCELLED;
    };
  }
}
