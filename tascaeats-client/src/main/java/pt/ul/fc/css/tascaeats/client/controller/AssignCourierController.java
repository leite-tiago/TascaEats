package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.AssignCourierRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Order;
import pt.ul.fc.css.tascaeats.grpc.OrderServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.User;
import pt.ul.fc.css.tascaeats.grpc.UserRole;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;

public class AssignCourierController {

  @FXML private TextField orderIdField;
  @FXML private ListView<Long> orderListView;
  @FXML private VBox orderDetailsPane;
  @FXML private TextField detailOrderIdField;
  @FXML private TextField detailCustomerField;
  @FXML private TextField detailTotalField;
  @FXML private TextField detailAddressField;
  @FXML private TextField detailStatusField;

  @FXML private VBox courierSelectionPane;
  @FXML private ListView<Long> courierListView;
  @FXML private TextField courierNameField;
  @FXML private TextField courierEmailField;
  @FXML private TextField courierAddressField;
  @FXML private TextField courierIdField;

  @FXML private HBox assignButtonPane;
  @FXML private Label statusLabel;

  private long currentOrderId;
  private long selectedCourierId;
  private ObservableList<Long> availableCouriers;
  private ObservableList<Long> allOrderIds;

  @FXML
  public void initialize() {
    allOrderIds = FXCollections.observableArrayList();
    orderListView.setItems(allOrderIds);

    availableCouriers = FXCollections.observableArrayList();
    courierListView.setItems(availableCouriers);

    // Order list cell factory
    orderListView.setCellFactory(param -> new ListCell<Long>() {
      @Override
      protected void updateItem(Long orderId, boolean empty) {
        super.updateItem(orderId, empty);
        if (empty || orderId == null) {
          setText(null);
        } else {
          try {
            Order o = getOrderStub().getOrder(GetByIdRequest.newBuilder().setId(orderId).build());
            setText("Pedido #" + orderId + " " + o.getStatus());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("Pedido #" + orderId);
          }
        }
      }
    });

    // Order list selection listener
    orderListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadOrderDetails(newVal);
      }
    });

    // Courier list cell factory
    courierListView.setCellFactory(param -> new ListCell<Long>() {
      @Override
      protected void updateItem(Long courierId, boolean empty) {
        super.updateItem(courierId, empty);
        if (empty || courierId == null) {
          setText(null);
        } else {
          try {
            User courier = getUserStub().getUser(GetByIdRequest.newBuilder().setId(courierId).build());
            setText("ID " + courierId + " " + courier.getName());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("ID " + courierId);
            setStyle("-fx-text-fill: #a0a0a0;");
          }
        }
      }
    });

    // Listen to courier selection
    courierListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        displayCourierDetails(newVal);
      }
    });

    loadAllOrders();
  }

  private void loadAllOrders() {
    try {
      allOrderIds.clear();
      pt.ul.fc.css.tascaeats.grpc.OrderList response = getOrderStub()
          .listOrders(com.google.protobuf.Empty.newBuilder().build());
      for (Order o : response.getOrdersList()) {
        allOrderIds.add(o.getId());
      }
    } catch (Exception e) {
      showError("Erro ao carregar pedidos: " + e.getMessage());
    }
  }

  private void loadOrderDetails(long id) {
    try {
      Order order = getOrderStub().getOrder(GetByIdRequest.newBuilder().setId(id).build());
      displayOrder(order);
    } catch (Exception e) {
      showError("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayOrder(Order order) {
    if (order.getStatus().toString().equals("READY") || order.getStatus().toString().equals("IN_DELIVERY")) {
      currentOrderId = order.getId();

      detailOrderIdField.setText(String.valueOf(order.getId()));
      detailCustomerField.setText("Cliente ID: " + order.getCustomerId());
      detailTotalField.setText(String.format("€%.2f", order.getTotalPrice()));
      detailAddressField.setText(order.getDeliveryAddress());
      detailStatusField.setText(order.getStatus().toString());

      orderDetailsPane.setVisible(true);
      loadAvailableCouriers();
      showSuccess("Pedido carregado! Selecione um entregador.");
    } else {
      showError("O pedido deve estar em estado READY ou IN_DELIVERY para atribuir entregador.");
      orderDetailsPane.setVisible(false);
      courierSelectionPane.setVisible(false);
      assignButtonPane.setVisible(false);
    }
  }

  private OrderServiceGrpc.OrderServiceBlockingStub getOrderStub() {
    return GrpcClient.getInstance().getOrderServiceStub();
  }

  private UserServiceGrpc.UserServiceBlockingStub getUserStub() {
    return GrpcClient.getInstance().getUserServiceStub();
  }

  @FXML
  private void handleLoadOrder() {
    String idStr = orderIdField.getText().trim();
    if (idStr.isEmpty()) {
      showError("Insira o ID do pedido.");
      return;
    }

    try {
      long orderId = Long.parseLong(idStr);

      // Get order
      Order order = getOrderStub().getOrder(GetByIdRequest.newBuilder().setId(orderId).build());

      orderListView.getSelectionModel().clearSelection();
      displayOrder(order);
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro ao carregar pedido: " + e.getMessage());
      orderDetailsPane.setVisible(false);
    }
  }

  private void loadAvailableCouriers() {
    try {
      availableCouriers.clear();
      pt.ul.fc.css.tascaeats.grpc.CourierList response = getUserStub()
          .listAvailableCouriers(com.google.protobuf.Empty.newBuilder().build());

      for (pt.ul.fc.css.tascaeats.grpc.User courier : response.getCouriersList()) {
        availableCouriers.add(courier.getId());
      }

      courierSelectionPane.setVisible(true);
      assignButtonPane.setVisible(true);
      
      if (!availableCouriers.isEmpty()) {
        courierListView.getSelectionModel().selectFirst();
      }
    } catch (Exception e) {
      showError("Erro ao carregar entregadores: " + e.getMessage());
    }
  }

  private void displayCourierDetails(Long courierId) {
    try {
      User courier = getUserStub().getUser(GetByIdRequest.newBuilder().setId(courierId).build());
      
      selectedCourierId = courierId;
      courierNameField.setText(courier.getName());
      courierEmailField.setText(courier.getEmail());
      courierAddressField.setText(courier.getAddress());
      courierIdField.setText(String.valueOf(courier.getId()));
    } catch (Exception e) {
      showError("Erro ao carregar detalhes do entregador: " + e.getMessage());
    }
  }

  @FXML
  private void handleAssignCourier() {
    if (selectedCourierId == 0) {
      showError("Selecione um entregador.");
      return;
    }

    try {
      AssignCourierRequest request = AssignCourierRequest.newBuilder()
          .setOrderId(currentOrderId)
          .setCourierId(selectedCourierId)
          .build();

      getOrderStub().assignCourier(request);
      
      showSuccess("Entregador " + courierNameField.getText() + " atribuído com sucesso!");
      
      // Reset after a moment
      Thread.sleep(1500);
      orderIdField.clear();
      courierNameField.clear();
      courierEmailField.clear();
      courierAddressField.clear();
      courierIdField.clear();
      orderDetailsPane.setVisible(false);
      courierSelectionPane.setVisible(false);
      assignButtonPane.setVisible(false);
    } catch (Exception e) {
      showError("Erro ao atribuir entregador: " + e.getMessage());
    }
  }

  @FXML
  private void handleBack() {
    try {
      Parent root = FXMLLoader.load(getClass().getResource("/fxml/main_menu.fxml"));
      Stage stage = (Stage) statusLabel.getScene().getWindow();
      stage.getScene().setRoot(root);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void showError(String message) {
    statusLabel.setText(message);
    statusLabel.setStyle("-fx-text-fill: #f44336;");
  }

  private void showSuccess(String message) {
    statusLabel.setText(message);
    statusLabel.setStyle("-fx-text-fill: #4CAF50;");
  }
}
