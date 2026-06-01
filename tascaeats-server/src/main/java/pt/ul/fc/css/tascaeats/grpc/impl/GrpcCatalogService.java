package pt.ul.fc.css.tascaeats.grpc.impl;

import io.grpc.stub.StreamObserver;
import java.util.stream.Collectors;
import net.devh.boot.grpc.server.service.GrpcService;
import pt.ul.fc.css.tascaeats.grpc.AssociateMenuRequest;
import pt.ul.fc.css.tascaeats.grpc.CatalogServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.CreateMenuRequest;
import pt.ul.fc.css.tascaeats.grpc.CreateProductRequest;
import pt.ul.fc.css.tascaeats.grpc.Menu;
import pt.ul.fc.css.tascaeats.grpc.Product;
import pt.ul.fc.css.tascaeats.grpc.SearchProductsRequest;
import pt.ul.fc.css.tascaeats.service.MenuService;
import pt.ul.fc.css.tascaeats.service.ProductService;
import pt.ul.fc.css.tascaeats.web_dto.MenuRequest;

@GrpcService
public class GrpcCatalogService extends CatalogServiceGrpc.CatalogServiceImplBase {

  private final MenuService menuService;
  private final ProductService productService;

  public GrpcCatalogService(MenuService menuService, ProductService productService) {
    this.menuService = menuService;
    this.productService = productService;
  }

  @Override
  public void createMenu(CreateMenuRequest request, StreamObserver<Menu> responseObserver) {
    try {
      MenuRequest domainReq = new MenuRequest(request.getName(), request.getProductIdsList());
      var result = menuService.createMenu(domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void createProduct(
      CreateProductRequest request, StreamObserver<Product> responseObserver) {
    try {
      pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest domainReq =
          new pt.ul.fc.css.tascaeats.web_dto.CreateProductRequest(
              request.getName(),
              request.getDescription(),
              java.math.BigDecimal.valueOf(request.getPrice()),
              true, // available by default
              request.getCategory());
      var result = productService.addToRestaurant(request.getRestaurantId(), domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void associateMenuToRestaurant(
      AssociateMenuRequest request, StreamObserver<com.google.protobuf.Empty> responseObserver) {
    try {
      menuService.attachMenuToRestaurant(request.getMenuId(), request.getRestaurantId());
      responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void getMenu(
      pt.ul.fc.css.tascaeats.grpc.GetByIdRequest request, StreamObserver<Menu> responseObserver) {
    try {
      var result = menuService.getMenuById(request.getId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.NOT_FOUND.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void addProductToMenu(
      pt.ul.fc.css.tascaeats.grpc.MenuProductRequest request,
      StreamObserver<Menu> responseObserver) {
    try {
      var result = menuService.addProductToMenu(request.getMenuId(), request.getProductId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void getProduct(
      pt.ul.fc.css.tascaeats.grpc.GetByIdRequest request,
      StreamObserver<Product> responseObserver) {
    try {
      var result = productService.findById(request.getId());
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.NOT_FOUND.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void updateProduct(
      pt.ul.fc.css.tascaeats.grpc.UpdateProductRequest request,
      StreamObserver<Product> responseObserver) {
    try {
      pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest domainReq =
          new pt.ul.fc.css.tascaeats.web_dto.UpdateProductRequest(
              request.getName(),
              request.getDescription(),
              java.math.BigDecimal.valueOf(request.getPrice()),
              request.getAvailable(),
              request.getCategory());
      var result = productService.update(request.getId(), domainReq);
      responseObserver.onNext(mapToProto(result));
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void deleteProduct(
      pt.ul.fc.css.tascaeats.grpc.GetByIdRequest request,
      StreamObserver<com.google.protobuf.Empty> responseObserver) {
    try {
      productService.softDelete(request.getId());
      responseObserver.onNext(com.google.protobuf.Empty.newBuilder().build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listMenus(
      com.google.protobuf.Empty request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.MenuList> responseObserver) {
    try {
      var menus = menuService.findAll();
      var protoList = menus.stream().map(this::mapToProto).toList();
      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.MenuList.newBuilder().addAllMenus(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void listProducts(
      com.google.protobuf.Empty request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.ProductList> responseObserver) {
    try {
      var products = productService.findAll();
      var protoList = products.stream().map(this::mapToProto).toList();
      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.ProductList.newBuilder().addAllProducts(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void searchProducts(
      SearchProductsRequest request,
      StreamObserver<pt.ul.fc.css.tascaeats.grpc.ProductList> responseObserver) {
    try {
      String name = request.hasName() ? request.getName() : null;
      java.math.BigDecimal minPrice =
          request.hasMinPrice() ? java.math.BigDecimal.valueOf(request.getMinPrice()) : null;
      java.math.BigDecimal maxPrice =
          request.hasMaxPrice() ? java.math.BigDecimal.valueOf(request.getMaxPrice()) : null;
      pt.ul.fc.css.tascaeats.domain.ProductCategory category = null;
      if (request.hasCategory() && !request.getCategory().isEmpty()) {
        try {
          category = pt.ul.fc.css.tascaeats.domain.ProductCategory.valueOf(request.getCategory());
        } catch (IllegalArgumentException ignored) {
        }
      }
      Boolean available = request.hasAvailable() ? request.getAvailable() : null;
      Integer minOrders = request.hasMinOrders() ? request.getMinOrders() : null;
      java.time.LocalDateTime from = null;
      if (request.hasFromDate() && !request.getFromDate().isEmpty()) {
        try {
          from = java.time.LocalDateTime.parse(request.getFromDate());
        } catch (Exception ignored) {
        }
      }
      java.time.LocalDateTime to = null;
      if (request.hasToDate() && !request.getToDate().isEmpty()) {
        try {
          to = java.time.LocalDateTime.parse(request.getToDate());
        } catch (Exception ignored) {
        }
      }

      var products =
          productService.search(
              name, minPrice, maxPrice, category, available, minOrders, from, to, null);
      var protoList = products.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.ProductList.newBuilder().addAllProducts(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  @Override
  public void searchMenus(
      pt.ul.fc.css.tascaeats.grpc.SearchMenusRequest request,
      io.grpc.stub.StreamObserver<pt.ul.fc.css.tascaeats.grpc.MenuList> responseObserver) {
    try {
      String name = request.hasName() ? request.getName() : null;
      Integer minProducts = request.hasMinProducts() ? request.getMinProducts() : null;
      Double maxAvgPrice = request.hasMaxAvgPrice() ? request.getMaxAvgPrice() : null;

      var menus = menuService.search(name, minProducts, maxAvgPrice);
      var protoList = menus.stream().map(this::mapToProto).toList();

      responseObserver.onNext(
          pt.ul.fc.css.tascaeats.grpc.MenuList.newBuilder().addAllMenus(protoList).build());
      responseObserver.onCompleted();
    } catch (Exception e) {
      responseObserver.onError(
          io.grpc.Status.INTERNAL.withDescription(e.getMessage()).asException());
    }
  }

  private Menu mapToProto(pt.ul.fc.css.tascaeats.web_dto.MenuResponse res) {
    return Menu.newBuilder()
        .setId(res.id())
        .setName(res.name())
        .addAllProducts(res.products().stream().map(this::mapToProto).collect(Collectors.toList()))
        .build();
  }

  private Product mapToProto(pt.ul.fc.css.tascaeats.web_dto.ProductResponse res) {
    return Product.newBuilder()
        .setId(res.id())
        .setName(res.name())
        .setDescription(res.description())
        .setPrice(res.price().doubleValue())
        .setAvailable(res.available())
        .setCategory(res.category() != null ? res.category() : "")
        .build();
  }
}
