package pt.ul.fc.css.tascaeats.client.controller;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import pt.ul.fc.css.tascaeats.grpc.RegisterUserRequest;
import pt.ul.fc.css.tascaeats.grpc.UserRole;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;

public class RegisterUserController {

  @FXML private TextField nameField;
  @FXML private TextField emailField;
  @FXML private TextField addressField;
  @FXML private TextField cityField;
  @FXML private ComboBox<String> roleCombo;
  @FXML private Label statusLabel;

  private UserServiceGrpc.UserServiceBlockingStub userServiceStub;

  @FXML
  public void initialize() {
    roleCombo.setItems(
        FXCollections.observableArrayList("Administrador Restaurante", "Entregador"));
    roleCombo.getSelectionModel().selectFirst();

    // Conecta ao servidor gRPC na porta 9090 (padrão do starter)
    ManagedChannel channel =
        ManagedChannelBuilder.forAddress("localhost", 9090).usePlaintext().build();
    userServiceStub = UserServiceGrpc.newBlockingStub(channel);
  }

  @FXML
  private void handleRegister() {
    String name = nameField.getText().trim();
    String email = emailField.getText().trim();
    String address = addressField.getText().trim();
    String city = cityField.getText().trim();

    if (name.isEmpty() || email.isEmpty() || address.isEmpty() || city.isEmpty()) {
      statusLabel.setText("Por favor, preencha todos os campos.");
      statusLabel.setStyle("-fx-text-fill: #F44336;");
      return;
    }

    try {
      UserRole role =
          roleCombo.getValue().contains("Administrador")
              ? UserRole.RESTAURANT_ADMIN
              : UserRole.COURIER;

      RegisterUserRequest request =
          RegisterUserRequest.newBuilder()
              .setName(name)
              .setEmail(email)
              .setAddress(address)
              .setCity(city)
              .setRole(role)
              .build();

      var response = userServiceStub.registerAdminOrCourier(request);
      statusLabel.setText("Sucesso! " + role + " criado com ID: " + response.getId());
      statusLabel.setStyle("-fx-text-fill: #4CAF50;");

      // Limpa campos
      nameField.clear();
      emailField.clear();
      addressField.clear();
      cityField.clear();
    } catch (Exception e) {
      statusLabel.setText("Erro na comunicação gRPC: " + e.getMessage());
      statusLabel.setStyle("-fx-text-fill: #F44336;");
    }
  }

  @FXML
  private void handleGoToManagement() {
    try {
      javafx.fxml.FXMLLoader loader =
          new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/user_management.fxml"));
      javafx.scene.Parent root = loader.load();
      javafx.stage.Stage stage = (javafx.stage.Stage) statusLabel.getScene().getWindow();
      stage.getScene().setRoot(root);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
