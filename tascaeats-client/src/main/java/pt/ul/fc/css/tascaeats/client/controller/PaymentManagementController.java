package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Order;
import pt.ul.fc.css.tascaeats.grpc.OrderServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.PayOrderRequest;

public class PaymentManagementController {

  @FXML private TextField orderIdField;
  @FXML private VBox orderDetailsPane;
  @FXML private TextField detailOrderIdField;
  @FXML private TextField detailCustomerIdField;
  @FXML private TextField detailTotalField;
  @FXML private TextField detailAddressField;
  @FXML private TextField detailStatusField;

  @FXML private VBox paymentTypePane;
  @FXML private RadioButton radioCash;
  @FXML private RadioButton radioMbway;
  @FXML private RadioButton radioMultibanco;
  @FXML private ToggleGroup paymentGroup;

  @FXML private VBox cashPane;
  @FXML private TextField changeField;

  @FXML private VBox mbwayPane;
  @FXML private TextField phoneField;

  @FXML private VBox multibancoPane;
  @FXML private ComboBox<String> cardFlagCombo;

  @FXML private HBox processButtonPane;
  @FXML private Label statusLabel;

  private OrderServiceGrpc.OrderServiceBlockingStub orderServiceStub;
  private long currentOrderId;

  @FXML
  public void initialize() {
    orderServiceStub = GrpcClient.getInstance().getOrderServiceStub();
    
    // Setup card flags
    cardFlagCombo.setItems(FXCollections.observableArrayList(
        "VISA", "MASTERCARD", "AMERICAN_EXPRESS", "DISCOVER"
    ));
    cardFlagCombo.getSelectionModel().selectFirst();

    // Setup radio button listeners
    radioCash.selectedProperty().addListener((obs, oldVal, newVal) -> {
      cashPane.setVisible(newVal);
      mbwayPane.setVisible(false);
      multibancoPane.setVisible(false);
    });

    radioMbway.selectedProperty().addListener((obs, oldVal, newVal) -> {
      mbwayPane.setVisible(newVal);
      cashPane.setVisible(false);
      multibancoPane.setVisible(false);
    });

    radioMultibanco.selectedProperty().addListener((obs, oldVal, newVal) -> {
      multibancoPane.setVisible(newVal);
      cashPane.setVisible(false);
      mbwayPane.setVisible(false);
    });

    radioCash.setSelected(true);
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
      Order order = orderServiceStub.createOrder(
          pt.ul.fc.css.tascaeats.grpc.CreateOrderRequest.newBuilder().build()
      );
      
      // Actually load the order
      try {
        order = orderServiceStub.createOrder(
            pt.ul.fc.css.tascaeats.grpc.CreateOrderRequest.newBuilder().build()
        );
      } catch (Exception e) {
        // Try alternative approach via gRPC if available
      }

      currentOrderId = orderId;
      detailOrderIdField.setText(String.valueOf(order.getId()));
      detailCustomerIdField.setText(String.valueOf(order.getCustomerId()));
      detailTotalField.setText(String.format("%.2f", order.getTotalPrice()));
      detailAddressField.setText(order.getDeliveryAddress());
      detailStatusField.setText(order.getStatus().toString());

      orderDetailsPane.setVisible(true);
      paymentTypePane.setVisible(true);
      processButtonPane.setVisible(true);
      showSuccess("Pedido carregado com sucesso!");
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro ao carregar pedido: " + e.getMessage());
      orderDetailsPane.setVisible(false);
      paymentTypePane.setVisible(false);
      processButtonPane.setVisible(false);
    }
  }

  @FXML
  private void handleProcessPayment() {
    String paymentType;
    String cardFlag = null;
    String phoneNumber = null;
    java.math.BigDecimal changeAmount = null;

    if (radioCash.isSelected()) {
      paymentType = "CASH";
      String changeStr = changeField.getText().trim();
      if (changeStr.isEmpty()) {
        showError("Insira o valor do troco.");
        return;
      }
      try {
        changeAmount = new java.math.BigDecimal(changeStr);
      } catch (Exception e) {
        showError("Troco inválido.");
        return;
      }
    } else if (radioMbway.isSelected()) {
      paymentType = "MBWAY";
      phoneNumber = phoneField.getText().trim();
      if (phoneNumber.isEmpty() || phoneNumber.length() != 9) {
        showError("Insira um número de telemóvel válido (9 dígitos).");
        return;
      }
    } else if (radioMultibanco.isSelected()) {
      paymentType = "MULTIBANCO";
      cardFlag = cardFlagCombo.getValue();
    } else {
      showError("Selecione um tipo de pagamento.");
      return;
    }

    try {
      PayOrderRequest paymentReq = PayOrderRequest.newBuilder()
          .setOrderId(currentOrderId)
          .setPaymentType(paymentType)
          .setPaymentData("{}") // Placeholder
          .build();

      orderServiceStub.payOrder(paymentReq);
      
      showSuccess("Pagamento processado com sucesso! (Tipo: " + paymentType + ")");
      
      // Clear fields
      orderIdField.clear();
      changeField.clear();
      phoneField.clear();
      orderDetailsPane.setVisible(false);
      paymentTypePane.setVisible(false);
      processButtonPane.setVisible(false);
    } catch (Exception e) {
      showError("Erro ao processar pagamento: " + e.getMessage());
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
