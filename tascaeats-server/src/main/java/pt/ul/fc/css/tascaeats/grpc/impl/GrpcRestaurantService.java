package pt.ul.fc.css.tascaeats.grpc.impl;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import pt.ul.fc.css.tascaeats.domain.RestaurantStatus;
import pt.ul.fc.css.tascaeats.grpc.CreateRestaurantRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Restaurant;
import pt.ul.fc.css.tascaeats.grpc.RestaurantServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.SearchRestaurantsRequest;
import pt.ul.fc.css.tascaeats.grpc.UpdateStatusRequest;
import pt.ul.fc.css.tascaeats.service.RestaurantService;

@GrpcService
public class GrpcRestaurantService extends RestaurantServiceGrpc.RestaurantServiceImplBase {

  private final RestaurantService restaurantService;

  public GrpcRestaurantService(RestaurantService restaurantService) {
    this.restaurantService = restaurantService;
  }

  @Override
  public void createRestaurant(
      CreateRestaurantRequest request, StreamObserver<Restaurant> responseObserver) {
    try {
      pt.ul.fc.css.tascaeats.web_dto.CreateRestaurantRequest domainReq =
          new pt.ul.fc.css.tascaeats.web_dto.CreateRestaurantRequest(
              request.getName(),
              request.getNif(),
              request.getAddress(),
              request.getCity(),
              request.getAdminId());
      var result = restaurantService.create(domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void updateRestaurantStatus(
      UpdateStatusRequest request, StreamObserver<Restaurant> responseObserver) {
    try {
      RestaurantStatus status = request.getOpen() ? RestaurantStatus.OPEN : RestaurantStatus.CLOSED;
      var result = restaurantService.updateStatus(request.getId(), status);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void getRestaurant(GetByIdRequest request, StreamObserver<Restaurant> responseObserver) {
    try {
      var result = restaurantService.findById(request.getId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.NOT_FOUND.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listRestaurants(
      com.google.protobuf.Empty request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.RestaurantList> responseObserver) {
    try {
      var restaurants = restaurantService.findAll();
      var protoList = restaurants.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.RestaurantList.newBuilder()
              .addAllRestaurants(protoList)
              .build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void searchRestaurants(
      SearchRestaurantsRequest request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.RestaurantList> responseObserver) {
    try {
      String name = request.hasName() ? request.getName() : null;
      String address = request.hasAddress() ? request.getAddress() : null;
      String cuisineType = request.hasCuisineType() ? request.getCuisineType() : null;
      Boolean open = request.hasOpen() ? request.getOpen() : null;
      Integer minReviews = request.hasMinReviews() ? request.getMinReviews() : null;
      Integer minOrders = request.hasMinOrders() ? request.getMinOrders() : null;
      java.math.BigDecimal maxAvgPrice =
          request.hasMaxAvgPrice() ? java.math.BigDecimal.valueOf(request.getMaxAvgPrice()) : null;

      var restaurants =
          restaurantService.search(
              name, address, cuisineType, open, minReviews, minOrders, maxAvgPrice);
      var protoList = restaurants.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.RestaurantList.newBuilder()
              .addAllRestaurants(protoList)
              .build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  private Restaurant mapToProto(pt.ul.fc.css.tascaeats.web_dto.RestaurantResponse res) {
    return Restaurant.newBuilder()
        .setId(res.id())
        .setName(res.name())
        .setNif(res.nif())
        .setAddress(res.address())
        .setCity(res.city())
        .setCuisineType(res.cuisineType() != null ? res.cuisineType() : "")
        .setIsOpen(res.isOpen())
        .setAverageRating(res.averageRating())
        .setReviewCount(res.reviewCount())
        .build();
  }
}
