package pt.ul.fc.css.tascaeats.client.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.client.GrpcClient;
import pt.ul.fc.css.tascaeats.grpc.*;

public class AdvancedSearchController {

  // Users Tab
  @FXML private TextField userNameField;
  @FXML private ComboBox<UserRole> userRoleCombo;
  @FXML private TextField userMinOrdersField;
  @FXML private TextField userMinDeliveriesField;
  @FXML private TableView<User> userTable;
  @FXML private TableColumn<User, Long> colUserId;
  @FXML private TableColumn<User, String> colUserName;
  @FXML private TableColumn<User, String> colUserEmail;
  @FXML private TableColumn<User, UserRole> colUserRole;

  // Restaurants Tab
  @FXML private TextField restNameField;
  @FXML private TextField restCuisineField;
  @FXML private TextField restMaxPriceField;
  @FXML private CheckBox restOpenCheck;
  @FXML private TableView<Restaurant> restTable;
  @FXML private TableColumn<Restaurant, Long> colRestId;
  @FXML private TableColumn<Restaurant, String> colRestName;
  @FXML private TableColumn<Restaurant, String> colRestCity;
  @FXML private TableColumn<Restaurant, String> colRestCuisine;
  @FXML private TableColumn<Restaurant, Boolean> colRestOpen;

  // Products Tab
  @FXML private TextField prodNameField;
  @FXML private TextField prodMinPriceField;
  @FXML private TextField prodMaxPriceField;
  @FXML private TextField prodMinOrdersField;
  @FXML private TableView<Product> prodTable;
  @FXML private TableColumn<Product, Long> colProdId;
  @FXML private TableColumn<Product, String> colProdName;
  @FXML private TableColumn<Product, Double> colProdPrice;
  @FXML private TableColumn<Product, Boolean> colProdAvailable;

  // Menus Tab
  @FXML private TextField menuNameField;
  @FXML private TextField menuMinProductsField;
  @FXML private TextField menuMaxAvgPriceField;
  @FXML private TableView<pt.ul.fc.css.tascaeats.grpc.Menu> menuTable;
  @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.Menu, Long> colMenuId;
  @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.Menu, String> colMenuName;
  @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.Menu, Integer> colMenuProducts;

  @FXML private Label statusLabel;

  private GrpcClient grpcClient;

  @FXML
  public void initialize() {
    grpcClient = GrpcClient.getInstance();

    // Setup Users table
    colUserId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colUserName.setCellValueFactory(new PropertyValueFactory<>("name"));
    colUserEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    colUserRole.setCellValueFactory(new PropertyValueFactory<>("role"));

    userRoleCombo.setItems(FXCollections.observableArrayList(UserRole.values()));

    // Setup Restaurants table
    colRestId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colRestName.setCellValueFactory(new PropertyValueFactory<>("name"));
    colRestCity.setCellValueFactory(new PropertyValueFactory<>("city"));
    colRestCuisine.setCellValueFactory(new PropertyValueFactory<>("cuisineType"));
    colRestOpen.setCellValueFactory(new PropertyValueFactory<>("isOpen"));

    // Setup Products table
    colProdId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colProdName.setCellValueFactory(new PropertyValueFactory<>("name"));
    colProdPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
    colProdAvailable.setCellValueFactory(new PropertyValueFactory<>("available"));

    // Setup Menus table
    colMenuId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colMenuName.setCellValueFactory(new PropertyValueFactory<>("name"));
    colMenuProducts.setCellValueFactory(
        cellData ->
            new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getProductsCount())
                .asObject());
  }

  @FXML
  private void searchUsers() {
    try {
      SearchUsersRequest.Builder builder = SearchUsersRequest.newBuilder();
      if (!userNameField.getText().isEmpty()) builder.setName(userNameField.getText());
      if (userRoleCombo.getValue() != null) builder.setRole(userRoleCombo.getValue());
      if (!userMinOrdersField.getText().isEmpty())
        builder.setMinOrders(Integer.parseInt(userMinOrdersField.getText()));
      if (!userMinDeliveriesField.getText().isEmpty())
        builder.setMinDeliveries(Integer.parseInt(userMinDeliveriesField.getText()));

      UserList response = grpcClient.getUserServiceStub().searchUsers(builder.build());
      userTable.setItems(FXCollections.observableArrayList(response.getUsersList()));
      showSuccess("Utilizadores encontrados: " + response.getUsersCount());
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  @FXML
  private void searchRestaurants() {
    try {
      SearchRestaurantsRequest.Builder builder = SearchRestaurantsRequest.newBuilder();
      if (!restNameField.getText().isEmpty()) builder.setName(restNameField.getText());
      if (!restCuisineField.getText().isEmpty()) builder.setCuisineType(restCuisineField.getText());
      if (restOpenCheck.isSelected()) builder.setOpen(true);
      if (!restMaxPriceField.getText().isEmpty())
        builder.setMaxAvgPrice(Double.parseDouble(restMaxPriceField.getText()));

      RestaurantList response =
          grpcClient.getRestaurantServiceStub().searchRestaurants(builder.build());
      restTable.setItems(FXCollections.observableArrayList(response.getRestaurantsList()));
      showSuccess("Restaurantes encontrados: " + response.getRestaurantsCount());
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  @FXML
  private void searchProducts() {
    try {
      SearchProductsRequest.Builder builder = SearchProductsRequest.newBuilder();
      if (!prodNameField.getText().isEmpty()) builder.setName(prodNameField.getText());
      if (!prodMinPriceField.getText().isEmpty())
        builder.setMinPrice(Double.parseDouble(prodMinPriceField.getText()));
      if (!prodMaxPriceField.getText().isEmpty())
        builder.setMaxPrice(Double.parseDouble(prodMaxPriceField.getText()));
      if (!prodMinOrdersField.getText().isEmpty())
        builder.setMinOrders(Integer.parseInt(prodMinOrdersField.getText()));

      ProductList response = grpcClient.getCatalogServiceStub().searchProducts(builder.build());
      prodTable.setItems(FXCollections.observableArrayList(response.getProductsList()));
      showSuccess("Produtos encontrados: " + response.getProductsCount());
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  @FXML
  private void searchMenus() {
    try {
      SearchMenusRequest.Builder builder = SearchMenusRequest.newBuilder();
      if (!menuNameField.getText().isEmpty()) builder.setName(menuNameField.getText());
      if (!menuMinProductsField.getText().isEmpty())
        builder.setMinProducts(Integer.parseInt(menuMinProductsField.getText()));
      if (!menuMaxAvgPriceField.getText().isEmpty())
        builder.setMaxAvgPrice(Double.parseDouble(menuMaxAvgPriceField.getText()));

      MenuList response = grpcClient.getCatalogServiceStub().searchMenus(builder.build());
      menuTable.setItems(FXCollections.observableArrayList(response.getMenusList()));
      showSuccess("Menus encontrados: " + response.getMenusCount());
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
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

  private void showError(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #F44336;");
  }

  private void showSuccess(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #4CAF50;");
  }
}
