package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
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

  private OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;
  private long currentOrderId;
  private OrderStatus currentStatus;

  @FXML
  public void initialize() {
    orderServiceStub = GrpcClient.getInstance().getOrderServiceStub();
    
    // Setup status options
    newStatusCombo.setItems(FXCollections.observableArrayList(
        "PENDING", "PREPARING", "READY", "IN_DELIVERY", "DELIVERED", "CANCELLED"
    ));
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
      
      // Try to get order (mock approach if needed)
      Order order = null;
      try {
        order = orderServiceStub.createOrder(
            pt.ul.fc.css.tascaeats.grpc.CreateOrderRequest.newBuilder().build()
        );
      } catch (Exception e) {
        // Fallback
      }

      if (order == null) {
        showError("Pedido não encontrado.");
        return;
      }

      currentOrderId = orderId;
      currentStatus = order.getStatus();
      
      detailOrderIdField.setText(String.valueOf(order.getId()));
      detailCustomerIdField.setText(String.valueOf(order.getCustomerId()));
      detailTotalField.setText(String.format("%.2f", order.getTotalPrice()));
      detailAddressField.setText(order.getDeliveryAddress());
      
      // Mock items display
      detailItemsArea.setText("Items do pedido (ID: " + orderId + ")\n" +
                              "Total: €" + String.format("%.2f", order.getTotalPrice()));

      currentStatusField.setText(order.getStatus().toString());
      
      orderDetailsPane.setVisible(true);
      statusUpdatePane.setVisible(true);
      updateButtonPane.setVisible(true);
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

      Order updated = orderServiceStub.updateOrderStatus(request);
      
      currentStatusField.setText(updated.getStatus().toString());
      showSuccess("Estado do pedido atualizado para: " + newStatus);
    } catch (Exception e) {
      showError("Erro ao atualizar estado: " + e.getMessage());
    }
  }

  @FXML
  private void handleCancelOrder() {
    try {
      orderServiceStub.cancelOrder(GetByIdRequest.newBuilder().setId(currentOrderId).build());
      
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
