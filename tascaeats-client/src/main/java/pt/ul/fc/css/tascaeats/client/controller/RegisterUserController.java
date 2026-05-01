package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import pt.ul.fc.css.tascaeats.grpc.User;
import pt.ul.fc.css.tascaeats.grpc.UserRole;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.client.Session;

public class RegisterUserController {

  @FXML private TextField nameField;
  @FXML private TextField emailField;
  @FXML private TextField addressField;
  @FXML private TextField cityField;
  @FXML private ComboBox<String> roleCombo;
  @FXML private Label statusLabel;
  @FXML private Button actionButton;
  @FXML private Label titleLabel;

  public static boolean isEditMode = false;



  @FXML
  public void initialize() {
    roleCombo.setItems(
        FXCollections.observableArrayList("Administrador Restaurante", "Entregador"));
    roleCombo.getSelectionModel().selectFirst();

    if (isEditMode) {
      User user = Session.getInstance().getLoggedUser();
      if (user != null) {
        titleLabel.setText("O Meu Perfil");
        nameField.setText(user.getName());
        emailField.setText(user.getEmail());
        addressField.setText(user.getAddress());
        cityField.setText(user.getCity());
        roleCombo.setValue(user.getRole() == UserRole.RESTAURANT_ADMIN ? "Administrador Restaurante" : "Entregador");
        roleCombo.setDisable(true); // Não permite mudar o próprio papel por segurança neste ecrã
        actionButton.setText("Atualizar Perfil");
      }
    } else {
        titleLabel.setText("Registo de Utilizador");
        actionButton.setText("Registar");
        roleCombo.setDisable(false);
    }
  }

  private UserServiceGrpc.UserServiceBlockingStub getStub() {
    return GrpcClient.getInstance().getUserServiceStub();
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

      if (isEditMode) {
          UpdateUserRequest request = UpdateUserRequest.newBuilder()
                  .setId(Session.getInstance().getLoggedUser().getId())
                  .setName(name)
                  .setEmail(email)
                  .setAddress(address)
                  .setCity(city)
                  .setRole(role)
                  .build();
          
          User updatedUser = getStub().updateUser(request);
          Session.getInstance().setLoggedUser(updatedUser);
          statusLabel.setText("Perfil atualizado com sucesso!");
          statusLabel.setStyle("-fx-text-fill: #4CAF50;");
      } else {
          pt.ul.fc.css.tascaeats.grpc.RegisterUserRequest request =
              pt.ul.fc.css.tascaeats.grpc.RegisterUserRequest.newBuilder()
                  .setName(name)
                  .setEmail(email)
                  .setAddress(address)
                  .setCity(city)
                  .setRole(role)
                  .build();

          var response = getStub().registerAdminOrCourier(request);
          statusLabel.setText("Sucesso! " + role + " criado com ID: " + response.getId());
          statusLabel.setStyle("-fx-text-fill: #4CAF50;");

          // Limpa campos
          nameField.clear();
          emailField.clear();
          addressField.clear();
          cityField.clear();
      }
    } catch (Exception e) {
      statusLabel.setText("Erro: " + e.getMessage());
      statusLabel.setStyle("-fx-text-fill: #F44336;");
    }
  }

  @FXML
  private void handleBack() {
    try {
      javafx.fxml.FXMLLoader loader =
          new javafx.fxml.FXMLLoader(getClass().getResource("/fxml/main_menu.fxml"));
      javafx.scene.Parent root = loader.load();
      javafx.stage.Stage stage = (javafx.stage.Stage) statusLabel.getScene().getWindow();
      stage.getScene().setRoot(root);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
