package pt.ul.fc.css.tascaeats.grpc.impl;

import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import pt.ul.fc.css.tascaeats.domain.UserRole;
import pt.ul.fc.css.tascaeats.grpc.CourierList;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.RegisterUserRequest;
import pt.ul.fc.css.tascaeats.grpc.SearchUsersRequest;
import pt.ul.fc.css.tascaeats.grpc.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.grpc.User;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;
import pt.ul.fc.css.tascaeats.service.UserService;
import pt.ul.fc.css.tascaeats.web_dto.CreateUserRequest;
import pt.ul.fc.css.tascaeats.web_dto.UserResponse;

@GrpcService
public class GrpcUserService extends UserServiceGrpc.UserServiceImplBase {

  private final UserService userService;

  public GrpcUserService(UserService userService) {
    this.userService = userService;
  }

  @Override
  public void registerCustomer(RegisterUserRequest request, StreamObserver<User> responseObserver) {
    register(request, responseObserver);
  }

  @Override
  public void registerAdminOrCourier(
      RegisterUserRequest request, StreamObserver<User> responseObserver) {
    register(request, responseObserver);
  }

  private void register(RegisterUserRequest request, StreamObserver<User> responseObserver) {
    try {
      UserRole domainRole = mapRole(request.getRole());
      CreateUserRequest domainReq =
          new CreateUserRequest(
              request.getName(),
              request.getEmail(),
              request.getAddress(),
              request.getCity(),
              domainRole,
              domainRole == UserRole.COURIER);
      var result = userService.create(domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void getUser(GetByIdRequest request, StreamObserver<User> responseObserver) {
    try {
      var result = userService.findById(request.getId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.NOT_FOUND.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void updateUser(UpdateUserRequest request, StreamObserver<User> responseObserver) {
    try {
      pt.ul.fc.css.tascaeats.web_dto.UpdateUserRequest domainReq =
          new pt.ul.fc.css.tascaeats.web_dto.UpdateUserRequest(
              request.getName(),
              request.getEmail(),
              request.getAddress(),
              request.getCity(),
              mapRole(request.getRole()),
              true, // active
              true // courierAvailable
              );
      var result = userService.update(request.getId(), domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void deactivateUser(GetByIdRequest request, StreamObserver<Empty> responseObserver) {
    try {
      userService.delete(request.getId());
      responseObserver.onNext(Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listAvailableCouriers(Empty request, StreamObserver<CourierList> responseObserver) {
    try {
      var couriers = userService.search(null, UserRole.COURIER, null, null);
      var protoList =
          couriers.stream()
              .filter(UserResponse::active)
              .filter(UserResponse::courierAvailable)
              .map(this::mapToProto)
              .toList();

      responseObserver.onNext(CourierList.newBuilder().addAllCouriers(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listUsers(
      Empty request, StreamObserver<pt.ul.fc.css.tascaeats.grpc.UserList> responseObserver) {
    try {
      var users = userService.findAll();
      var protoList = users.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.UserList.newBuilder().addAllUsers(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void searchUsers(
      SearchUsersRequest request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.UserList> responseObserver) {
    try {
      String name = request.hasName() ? request.getName() : null;
      UserRole role = request.hasRole() ? mapRole(request.getRole()) : null;
      Integer minOrders = request.hasMinOrders() ? request.getMinOrders() : null;
      Integer minDeliveries = request.hasMinDeliveries() ? request.getMinDeliveries() : null;

      var users = userService.search(name, role, minOrders, minDeliveries);
      var protoList = users.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.UserList.newBuilder().addAllUsers(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  private User mapToProto(pt.ul.fc.css.tascaeats.web_dto.UserResponse res) {
    return User.newBuilder()
        .setId(res.id())
        .setName(res.name())
        .setEmail(res.email())
        .setAddress(res.address())
        .setCity(res.city())
        .setRole(mapRole(res.role()))
        .setActive(res.active())
        .build();
  }

  private UserRole mapRole(pt.ul.fc.css.tascaeats.grpc.UserRole protoRole) {
    return switch (protoRole) {
      case CUSTOMER -> UserRole.CUSTOMER;
      case RESTAURANT_ADMIN -> UserRole.RESTAURANT_ADMIN;
      case COURIER -> UserRole.COURIER;
      default -> throw new IllegalArgumentException("Unknown role: " + protoRole);
    };
  }

  private pt.ul.fc.css.tascaeats.grpc.UserRole mapRole(UserRole domainRole) {
    return switch (domainRole) {
      case CUSTOMER -> pt.ul.fc.css.tascaeats.grpc.UserRole.CUSTOMER;
      case RESTAURANT_ADMIN -> pt.ul.fc.css.tascaeats.grpc.UserRole.RESTAURANT_ADMIN;
      case COURIER -> pt.ul.fc.css.tascaeats.grpc.UserRole.COURIER;
    };
  }
}
