package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Order;
import pt.ul.fc.css.tascaeats.grpc.OrderServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.OrderStatus;
import pt.ul.fc.css.tascaeats.grpc.UpdateOrderStatusRequest;

public class OrderStatusController {

  @FXML private TextField orderIdField;
  @FXML private ListView<Long> orderListView;
  @FXML private VBox orderDetailsPane;
  @FXML private TextField detailOrderIdField;
  @FXML private TextField detailCustomerIdField;
  @FXML private TextField detailTotalField;
  @FXML private TextField detailAddressField;
  @FXML private TextArea detailItemsArea;

  @FXML private VBox statusUpdatePane;
  @FXML private TextField currentStatusField;
  @FXML private ComboBox<String> newStatusCombo;

  @FXML private HBox updateButtonPane;
  @FXML private Label statusLabel;

  private long currentOrderId;
  private OrderStatus currentStatus;
  private javafx.collections.ObservableList<Long> allOrderIds;

  @FXML
  public void initialize() {
    allOrderIds = javafx.collections.FXCollections.observableArrayList();
    orderListView.setItems(allOrderIds);

    // Setup status options
    newStatusCombo.setItems(FXCollections.observableArrayList(
        "PENDING", "PAID", "PREPARING", "READY", "IN_DELIVERY", "DELIVERED", "CANCELLED"));

    // Cell factory
    orderListView.setCellFactory(param -> new javafx.scene.control.ListCell<Long>() {
      @Override
      protected void updateItem(Long orderId, boolean empty) {
        super.updateItem(orderId, empty);
        if (empty || orderId == null) {
          setText(null);
        } else {
          try {
            Order o = getStub().getOrder(GetByIdRequest.newBuilder().setId(orderId).build());
            setText("Pedido #" + orderId + " " + o.getStatus());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("Pedido #" + orderId);
          }
        }
      }
    });

    // Listener
    orderListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadOrderDetails(newVal);
      }
    });

    loadAllOrders();
  }

  private void loadAllOrders() {
    try {
      allOrderIds.clear();
      pt.ul.fc.css.tascaeats.grpc.OrderList response = getStub()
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
      Order order = getStub().getOrder(GetByIdRequest.newBuilder().setId(id).build());
      displayOrder(order);
    } catch (Exception e) {
      showError("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayOrder(Order order) {
    currentOrderId = order.getId();
    currentStatus = order.getStatus();

    detailOrderIdField.setText(String.valueOf(order.getId()));
    detailCustomerIdField.setText("Cliente ID: " + order.getCustomerId());
    detailTotalField.setText(String.format("%.2f", order.getTotalPrice()) + " €");
    detailAddressField.setText(order.getDeliveryAddress());

    detailItemsArea.setText("DETALHES DO PEDIDO #" + order.getId() + "\n" +
        "--------------------------\n" +
        "Total: " + String.format("%.2f", order.getTotalPrice()) + "€\n" +
        "Estado: " + order.getStatus());

    currentStatusField.setText(order.getStatus().toString());

    orderDetailsPane.setVisible(true);
    statusUpdatePane.setVisible(true);
    updateButtonPane.setVisible(true);
  }

  private OrderServiceGrpc.OrderServiceBlockingStub getStub() {
    return GrpcClient.getInstance().getOrderServiceStub();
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
      Order order = getStub().getOrder(GetByIdRequest.newBuilder().setId(orderId).build());

      orderListView.getSelectionModel().clearSelection();
      displayOrder(order);
      showSuccess("Pedido carregado com sucesso!");
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro ao carregar pedido: " + e.getMessage());
      orderDetailsPane.setVisible(false);
      statusUpdatePane.setVisible(false);
      updateButtonPane.setVisible(false);
    }
  }

  @FXML
  private void handleUpdateStatus() {
    String newStatusStr = newStatusCombo.getValue();
    if (newStatusStr == null || newStatusStr.isEmpty()) {
      showError("Selecione um novo estado.");
      return;
    }

    try {
      OrderStatus newStatus = OrderStatus.valueOf(newStatusStr);
      
      UpdateOrderStatusRequest request = UpdateOrderStatusRequest.newBuilder()
          .setOrderId(currentOrderId)
          .setStatus(newStatus)
          .build();

      Order updated = getStub().updateOrderStatus(request);
      
      currentStatusField.setText(updated.getStatus().toString());
      showSuccess("Estado do pedido atualizado para: " + newStatus);
    } catch (Exception e) {
      showError("Erro ao atualizar estado: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancelOrder() {
    try {
      getStub().cancelOrder(GetByIdRequest.newBuilder().setId(currentOrderId).build());
      
      currentStatusField.setText("CANCELLED");
      showSuccess("Pedido cancelado com sucesso!");
      
      // Reset after a moment
      Thread.sleep(1500);
      orderIdField.clear();
      orderDetailsPane.setVisible(false);
      statusUpdatePane.setVisible(false);
      updateButtonPane.setVisible(false);
    } catch (Exception e) {
      showError("Erro ao cancelar pedido: " + e.getMessage());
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
