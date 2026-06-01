package pt.ul.fc.css.tascaeats.grpc.impl;

import io.grpc.stub.StreamObserver;
import java.util.stream.Collectors;
import net.devh.boot.grpc.server.service.GrpcService;
import pt.ul.fc.css.tascaeats.grpc.CreateReviewRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Review;
import pt.ul.fc.css.tascaeats.grpc.ReviewList;
import pt.ul.fc.css.tascaeats.grpc.ReviewServiceGrpc;
import pt.ul.fc.css.tascaeats.service.ReviewService;
import pt.ul.fc.css.tascaeats.web_dto.ReviewRequest;

@GrpcService
public class GrpcReviewService extends ReviewServiceGrpc.ReviewServiceImplBase {

  private final ReviewService reviewService;

  public GrpcReviewService(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @Override
  public void createReview(CreateReviewRequest request, StreamObserver<Review> responseObserver) {
    try {
      ReviewRequest domainReq =
          new ReviewRequest(
              request.getRating(),
              request.getComment(),
              request.getCustomerId(),
              request.getRestaurantId(),
              request.getOrderId());
      var result = reviewService.createReview(domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listRestaurantReviews(
      GetByIdRequest request, StreamObserver<ReviewList> responseObserver) {
    try {
      var reviews = reviewService.getReviewsByRestaurant(request.getId());
      var protoList = reviews.stream().map(this::mapToProto).collect(Collectors.toList());
      responseObserver.onNext(ReviewList.newBuilder().addAllReviews(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  private Review mapToProto(pt.ul.fc.css.tascaeats.web_dto.ReviewResponse res) {
    return Review.newBuilder()
        .setId(res.id())
        .setOrderId(res.orderId())
        .setCustomerId(res.customerId())
        .setRestaurantId(res.restaurantId())
        .setRating(res.rating())
        .setComment(res.comment())
        .setCustomerName(res.customerName())
        .setCreatedAt(res.createdAt().toString())
        .build();
  }
}
