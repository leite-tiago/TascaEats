package pt.ul.fc.css.tascaeats.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.util.concurrent.TimeUnit;
import pt.ul.fc.css.tascaeats.grpc.CatalogServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.OrderServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.RestaurantServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.ReviewServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;

/**
 * Gestor central de ligações gRPC para o cliente JavaFX. Evita a criação múltipla de canais e
 * garante que os recursos são libertados corretamente.
 */
public class GrpcClient {

  private static GrpcClient instance;
  private final ManagedChannel channel;

  private final UserServiceGrpc.UserServiceBlockingStub userServiceStub;
  private final RestaurantServiceGrpc.RestaurantServiceBlockingStub restaurantServiceStub;
  private final CatalogServiceGrpc.CatalogServiceBlockingStub catalogServiceStub;
  private final OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;
  private final ReviewServiceGrpc.ReviewServiceBlockingStub reviewServiceStub;

  private GrpcClient() {
    // Cria um canal único para toda a aplicação
    this.channel = ManagedChannelBuilder.forAddress("localhost", 9090).usePlaintext().build();

    // Cria os stubs base
    this.userServiceStub = UserServiceGrpc.newBlockingStub(channel);
    this.restaurantServiceStub = RestaurantServiceGrpc.newBlockingStub(channel);
    this.catalogServiceStub = CatalogServiceGrpc.newBlockingStub(channel);
    this.orderServiceStub = OrderServiceGrpc.newBlockingStub(channel);
    this.reviewServiceStub = ReviewServiceGrpc.newBlockingStub(channel);
  }

  public static synchronized GrpcClient getInstance() {
    if (instance == null) {
      instance = new GrpcClient();
    }
    return instance;
  }

  public UserServiceGrpc.UserServiceBlockingStub getUserServiceStub() {
    return userServiceStub;
  }

  public RestaurantServiceGrpc.RestaurantServiceBlockingStub getRestaurantServiceStub() {
    return restaurantServiceStub;
  }

  public CatalogServiceGrpc.CatalogServiceBlockingStub getCatalogServiceStub() {
    return catalogServiceStub;
  }

  public OrderServiceGrpc.OrderServiceBlockingStub getOrderServiceStub() {
    return orderServiceStub;
  }

  public ReviewServiceGrpc.ReviewServiceBlockingStub getReviewServiceStub() {
    return reviewServiceStub;
  }

  public void shutdown() {
    try {
      if (channel != null && !channel.isShutdown()) {
        channel.shutdown().awaitTermination(2, TimeUnit.SECONDS);
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
