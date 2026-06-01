package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.UpdateUserRequest;
import pt.ul.fc.css.tascaeats.grpc.User;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;

public class UserManagementController {

  @FXML private TextField searchIdField;
  @FXML private ListView<Long> userListView;
  @FXML private GridPane detailsPane;
  @FXML private HBox actionsPane;
  @FXML private TextField nameField;
  @FXML private TextField emailField;
  @FXML private TextField addressField;
  @FXML private TextField cityField;
  @FXML private TextField roleField;
  @FXML private CheckBox activeCheck;
  @FXML private Label statusLabel;

  private long currentUserId;
  private pt.ul.fc.css.tascaeats.grpc.UserRole currentUserRole;
  private javafx.collections.ObservableList<Long> allUserIds;

  @FXML
  public void initialize() {
    allUserIds = javafx.collections.FXCollections.observableArrayList();
    userListView.setItems(allUserIds);

    // Cell factory to show name
    userListView.setCellFactory(param -> new javafx.scene.control.ListCell<Long>() {
      @Override
      protected void updateItem(Long userId, boolean empty) {
        super.updateItem(userId, empty);
        if (empty || userId == null) {
          setText(null);
        } else {
          try {
            User user = getStub().getUser(GetByIdRequest.newBuilder().setId(userId).build());
            setText("ID " + userId + " " + user.getName() + " (" + user.getRole() + ")");
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("ID " + userId);
          }
        }
      }
    });

    // Listener
    userListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadUserDetails(newVal);
      }
    });

    loadAllUsers();
  }

  private void loadAllUsers() {
    try {
      allUserIds.clear();
      pt.ul.fc.css.tascaeats.grpc.UserList response = getStub()
          .listUsers(com.google.protobuf.Empty.newBuilder().build());
      for (User user : response.getUsersList()) {
        allUserIds.add(user.getId());
      }
    } catch (Exception e) {
      statusLabel.setText("Erro ao carregar utilizadores: " + e.getMessage());
    }
  }

  private void loadUserDetails(long id) {
    try {
      User user = getStub().getUser(GetByIdRequest.newBuilder().setId(id).build());
      displayUser(user);
    } catch (Exception e) {
      statusLabel.setText("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayUser(User user) {
    currentUserId = user.getId();
    currentUserRole = user.getRole();

    nameField.setText(user.getName());
    emailField.setText(user.getEmail());
    addressField.setText(user.getAddress());
    cityField.setText(user.getCity());
    roleField.setText(user.getRole().toString());
    activeCheck.setSelected(user.getActive());

    detailsPane.setVisible(true);
    actionsPane.setVisible(true);
  }

  private UserServiceGrpc.UserServiceBlockingStub getStub() {
    return GrpcClient.getInstance().getUserServiceStub();
  }

  @FXML
  private void handleSearch() {
    String idStr = searchIdField.getText().trim();
    if (idStr.isEmpty())
      return;

    try {
      long id = Long.parseLong(idStr);
      User user = getStub().getUser(GetByIdRequest.newBuilder().setId(id).build());

      userListView.getSelectionModel().clearSelection();
      displayUser(user);

      statusLabel.setText("Utilizador encontrado.");
      statusLabel.setStyle("-fx-text-fill: #4CAF50;");
    } catch (NumberFormatException e) {
      statusLabel.setText("ID inválido.");
      statusLabel.setStyle("-fx-text-fill: #F44336;");
    } catch (Exception e) {
      statusLabel.setText("Erro: " + e.getMessage());
      statusLabel.setStyle("-fx-text-fill: #F44336;");
      detailsPane.setVisible(false);
      actionsPane.setVisible(false);
    }
  }

  @FXML
  private void handleUpdate() {
    try {
      UpdateUserRequest request = UpdateUserRequest.newBuilder()
          .setId(currentUserId)
          .setName(nameField.getText())
          .setEmail(emailField.getText())
          .setAddress(addressField.getText())
          .setCity(cityField.getText())
          .setRole(currentUserRole)
          .build();

      getStub().updateUser(request);
      statusLabel.setText("Utilizador atualizado com sucesso!");
      statusLabel.setStyle("-fx-text-fill: #4CAF50;");
    } catch (Exception e) {
      statusLabel.setText("Erro ao atualizar: " + e.getMessage());
      statusLabel.setStyle("-fx-text-fill: #F44336;");
    }
  }

  @FXML
  private void handleDeactivate() {
    try {
      getStub().deactivateUser(GetByIdRequest.newBuilder().setId(currentUserId).build());
      statusLabel.setText("Utilizador desativado com sucesso!");
      statusLabel.setStyle("-fx-text-fill: #ff5722;");
      activeCheck.setSelected(false);
    } catch (Exception e) {
      statusLabel.setText("Erro ao desativar: " + e.getMessage());
      statusLabel.setStyle("-fx-text-fill: #F44336;");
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
}
