package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import pt.ul.fc.css.tascaeats.client.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.CreateRestaurantRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Restaurant;
import pt.ul.fc.css.tascaeats.grpc.RestaurantServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.UpdateStatusRequest;

public class RestaurantManagementController {

  // -- Create tab fields --
  @FXML private TextField createNameField;
  @FXML private TextField createNifField;
  @FXML private TextField createAddressField;
  @FXML private TextField createCityField;
  @FXML private TextField createAdminIdField;

  // -- Manage tab fields --
  @FXML private TextField searchIdField;
  @FXML private ListView<Long> restaurantListView;
  @FXML private GridPane detailsPane;
  @FXML private HBox statusActionsPane;
  @FXML private TextField detailIdField;
  @FXML private TextField detailNameField;
  @FXML private TextField detailNifField;
  @FXML private TextField detailAddressField;
  @FXML private TextField detailCityField;
  @FXML private Label detailStatusLabel;

  // -- Panels & tabs --
  @FXML private VBox createPane;
  @FXML private VBox managePane;
  @FXML private Button tabCreate;
  @FXML private Button tabManage;
  @FXML private Label statusLabel;

  private long currentRestaurantId;
  private javafx.collections.ObservableList<Long> allRestaurantIds;

  @FXML
  public void initialize() {
    allRestaurantIds = javafx.collections.FXCollections.observableArrayList();
    restaurantListView.setItems(allRestaurantIds);

    // Cell factory to show name
    restaurantListView.setCellFactory(param -> new javafx.scene.control.ListCell<Long>() {
      @Override
      protected void updateItem(Long restaurantId, boolean empty) {
        super.updateItem(restaurantId, empty);
        if (empty || restaurantId == null) {
          setText(null);
        } else {
          try {
            Restaurant r = getStub().getRestaurant(GetByIdRequest.newBuilder().setId(restaurantId).build());
            setText("ID " + restaurantId + " " + r.getName());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("ID " + restaurantId);
          }
        }
      }
    });

    // Listener
    restaurantListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadRestaurantDetails(newVal);
      }
    });

    loadAllRestaurants();
  }

  private void loadAllRestaurants() {
    try {
      allRestaurantIds.clear();
      pt.ul.fc.css.tascaeats.grpc.RestaurantList response = getStub()
          .listRestaurants(com.google.protobuf.Empty.newBuilder().build());
      for (Restaurant r : response.getRestaurantsList()) {
        allRestaurantIds.add(r.getId());
      }
    } catch (Exception e) {
      showError("Erro ao carregar restaurantes: " + e.getMessage());
    }
  }

  private void loadRestaurantDetails(long id) {
    try {
      Restaurant restaurant = getStub().getRestaurant(GetByIdRequest.newBuilder().setId(id).build());
      displayRestaurant(restaurant);
    } catch (Exception e) {
      showError("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayRestaurant(Restaurant restaurant) {
    currentRestaurantId = restaurant.getId();
    detailIdField.setText(String.valueOf(restaurant.getId()));
    detailNameField.setText(restaurant.getName());
    detailNifField.setText(restaurant.getNif());
    detailAddressField.setText(restaurant.getAddress());
    detailCityField.setText(restaurant.getCity());

    updateStatusDisplay(restaurant.getIsOpen());

    detailsPane.setVisible(true);
    statusActionsPane.setVisible(true);
  }

  private RestaurantServiceGrpc.RestaurantServiceBlockingStub getStub() {
    return GrpcClient.getInstance().getRestaurantServiceStub();
  }

  // ---------- Tab switching ----------

  @FXML
  private void showCreateTab() {
    createPane.setVisible(true);
    managePane.setVisible(false);
    tabCreate.setStyle(
        "-fx-background-color: #ff5722; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor:"
            + " hand; -fx-padding: 8 20;");
    tabManage.setStyle(
        "-fx-background-color: #333; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 20;");
    statusLabel.setText("");
    
    // Pre-fill admin ID from session if empty
    if (createAdminIdField.getText().isEmpty() && Session.getInstance().isLoggedIn()) {
      createAdminIdField.setText(String.valueOf(Session.getInstance().getLoggedUser().getId()));
    }
  }

  @FXML
  private void showManageTab() {
    createPane.setVisible(false);
    managePane.setVisible(true);
    tabManage.setStyle(
        "-fx-background-color: #ff5722; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor:"
            + " hand; -fx-padding: 8 20;");
    tabCreate.setStyle(
        "-fx-background-color: #333; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 20;");
    statusLabel.setText("");
  }

  // ---------- Create Restaurant ----------

  @FXML
  private void handleCreate() {
    String name = createNameField.getText().trim();
    String nif = createNifField.getText().trim();
    String address = createAddressField.getText().trim();
    String city = createCityField.getText().trim();
    String adminIdStr = createAdminIdField.getText().trim();

    if (name.isEmpty()
        || nif.isEmpty()
        || address.isEmpty()
        || city.isEmpty()
        || adminIdStr.isEmpty()) {
      showError("Por favor, preencha todos os campos.");
      return;
    }

    try {
      long adminId = Long.parseLong(adminIdStr);
      CreateRestaurantRequest request = CreateRestaurantRequest.newBuilder()
          .setName(name)
          .setNif(nif)
          .setAddress(address)
          .setCity(city)
          .setAdminId(adminId)
          .build();

      Restaurant response = getStub().createRestaurant(request);
      showSuccess("Restaurante criado com ID: " + response.getId());

      createNameField.clear();
      createNifField.clear();
      createAddressField.clear();
      createCityField.clear();
      createAdminIdField.clear();
    } catch (NumberFormatException e) {
      showError("ID do administrador inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  // ---------- Search Restaurant ----------

  @FXML
  private void handleSearch() {
    String idStr = searchIdField.getText().trim();
    if (idStr.isEmpty())
      return;

    try {
      long id = Long.parseLong(idStr);
      Restaurant restaurant = getStub().getRestaurant(GetByIdRequest.newBuilder().setId(id).build());

      restaurantListView.getSelectionModel().clearSelection();
      displayRestaurant(restaurant);
      showSuccess("Restaurante encontrado.");
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
      detailsPane.setVisible(false);
      statusActionsPane.setVisible(false);
    }
  }

  // ---------- Open / Close ----------

  @FXML
  private void handleOpen() {
    updateStatus(true);
  }

  @FXML
  private void handleClose() {
    updateStatus(false);
  }

  private void updateStatus(boolean open) {
    try {
      UpdateStatusRequest request = UpdateStatusRequest.newBuilder().setId(currentRestaurantId).setOpen(open).build();
      Restaurant updated = getStub().updateRestaurantStatus(request);
      updateStatusDisplay(updated.getIsOpen());
      showSuccess("Estado atualizado para: " + (open ? "ABERTO" : "FECHADO"));
    } catch (Exception e) {
      showError("Erro ao atualizar estado: " + e.getMessage());
    }
  }

  // ---------- Navigation ----------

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

  // ---------- Helpers ----------

  private void updateStatusDisplay(boolean isOpen) {
    if (isOpen) {
      detailStatusLabel.setText("🟢 ABERTO");
      detailStatusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold;");
    } else {
      detailStatusLabel.setText("🔴 FECHADO");
      detailStatusLabel.setStyle("-fx-text-fill: #F44336; -fx-font-weight: bold;");
    }
  }

  private void showError(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #F44336;");
  }

  private void showSuccess(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #4CAF50;");
  }
}
