package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.CatalogServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.CreateProductRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Product;
import pt.ul.fc.css.tascaeats.grpc.UpdateProductRequest;

public class ProductManagementController {

  // -- Create tab --
  @FXML private TextField createNameField;
  @FXML private TextField createDescriptionField;
  @FXML private TextField createPriceField;
  @FXML private TextField createRestaurantIdField;

  // -- Manage tab --
  @FXML private TextField searchIdField;
  @FXML private ListView<Long> productListView;
  @FXML private GridPane detailsPane;
  @FXML private TextField detailNameField;
  @FXML private TextField detailDescriptionField;
  @FXML private TextField detailPriceField;
  @FXML private CheckBox detailAvailableCheck;

  // -- Panels & tabs --
  @FXML private VBox createPane;
  @FXML private VBox managePane;
  @FXML private Button tabCreate;
  @FXML private Button tabManage;
  @FXML private Label statusLabel;

  private long currentProductId;
  private javafx.collections.ObservableList<Long> allProductIds;

  @FXML
  public void initialize() {
    allProductIds = javafx.collections.FXCollections.observableArrayList();
    productListView.setItems(allProductIds);

    // Cell factory
    productListView.setCellFactory(param -> new javafx.scene.control.ListCell<Long>() {
      @Override
      protected void updateItem(Long productId, boolean empty) {
        super.updateItem(productId, empty);
        if (empty || productId == null) {
          setText(null);
        } else {
          try {
            Product p = getStub().getProduct(GetByIdRequest.newBuilder().setId(productId).build());
            setText("ID " + productId + " " + p.getName());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("ID " + productId);
          }
        }
      }
    });

    // Listener
    productListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadProductDetails(newVal);
      }
    });

    loadAllProducts();
  }

  private void loadAllProducts() {
    try {
      allProductIds.clear();
      pt.ul.fc.css.tascaeats.grpc.ProductList response = getStub()
          .listProducts(com.google.protobuf.Empty.newBuilder().build());
      for (Product p : response.getProductsList()) {
        allProductIds.add(p.getId());
      }
    } catch (Exception e) {
      showError("Erro ao carregar produtos: " + e.getMessage());
    }
  }

  private void loadProductDetails(long id) {
    try {
      Product product = getStub().getProduct(GetByIdRequest.newBuilder().setId(id).build());
      displayProduct(product);
    } catch (Exception e) {
      showError("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayProduct(Product product) {
    currentProductId = product.getId();
    detailNameField.setText(product.getName());
    detailDescriptionField.setText(product.getDescription());
    detailPriceField.setText(String.valueOf(product.getPrice()));
    detailAvailableCheck.setSelected(product.getAvailable());

    detailsPane.setVisible(true);
  }

  private CatalogServiceGrpc.CatalogServiceBlockingStub getStub() {
    return GrpcClient.getInstance().getCatalogServiceStub();
  }

  // ---------- Tab switching ----------

  private static final String ACTIVE_TAB = "-fx-background-color: #ff5722; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor:"
      + " hand; -fx-padding: 8 20;";
  private static final String INACTIVE_TAB = "-fx-background-color: #333; -fx-text-fill: white; -fx-cursor: hand; -fx-padding: 8 20;";

  @FXML
  private void showCreateTab() {
    createPane.setVisible(true);
    managePane.setVisible(false);
    tabCreate.setStyle(ACTIVE_TAB);
    tabManage.setStyle(INACTIVE_TAB);
    statusLabel.setText("");
  }

  @FXML
  private void showManageTab() {
    createPane.setVisible(false);
    managePane.setVisible(true);
    tabCreate.setStyle(INACTIVE_TAB);
    tabManage.setStyle(ACTIVE_TAB);
    statusLabel.setText("");
  }

  // ---------- Create Product ----------

  @FXML
  private void handleCreate() {
    String name = createNameField.getText().trim();
    String desc = createDescriptionField.getText().trim();
    String priceStr = createPriceField.getText().trim();
    String restIdStr = createRestaurantIdField.getText().trim();

    if (name.isEmpty() || priceStr.isEmpty() || restIdStr.isEmpty()) {
      showError("Preencha Nome, Preço e ID Restaurante.");
      return;
    }

    try {
      double price = Double.parseDouble(priceStr);
      long restaurantId = Long.parseLong(restIdStr);

      CreateProductRequest request = CreateProductRequest.newBuilder()
          .setName(name)
          .setDescription(desc)
          .setPrice(price)
          .setRestaurantId(restaurantId)
          .build();

      Product response = getStub().createProduct(request);
      showSuccess("Produto criado com ID: " + response.getId());

      createNameField.clear();
      createDescriptionField.clear();
      createPriceField.clear();
      createRestaurantIdField.clear();
    } catch (NumberFormatException e) {
      showError("Preço ou ID Restaurante inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  // ---------- Search Product ----------

  @FXML
  private void handleSearch() {
    String idStr = searchIdField.getText().trim();
    if (idStr.isEmpty())
      return;

    try {
      long id = Long.parseLong(idStr);
      Product product = getStub().getProduct(GetByIdRequest.newBuilder().setId(id).build());

      productListView.getSelectionModel().clearSelection();
      displayProduct(product);
      showSuccess("Produto encontrado.");
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
      detailsPane.setVisible(false);
    }
  }

  // ---------- Update Product ----------

  @FXML
  private void handleUpdate() {
    String name = detailNameField.getText().trim();
    String desc = detailDescriptionField.getText().trim();
    String priceStr = detailPriceField.getText().trim();

    if (name.isEmpty() || priceStr.isEmpty()) {
      showError("Nome e Preço são obrigatórios.");
      return;
    }

    try {
      double price = Double.parseDouble(priceStr);
      UpdateProductRequest request = UpdateProductRequest.newBuilder()
          .setId(currentProductId)
          .setName(name)
          .setDescription(desc)
          .setPrice(price)
          .setAvailable(detailAvailableCheck.isSelected())
          .build();

      getStub().updateProduct(request);
      showSuccess("Produto atualizado com sucesso!");
    } catch (NumberFormatException e) {
      showError("Preço inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  // ---------- Delete Product ----------

  @FXML
  private void handleDelete() {
    try {
      getStub().deleteProduct(GetByIdRequest.newBuilder().setId(currentProductId).build());
      showSuccess("Produto removido (soft-delete).");
      detailsPane.setVisible(false);
      searchIdField.clear();
    } catch (Exception e) {
      showError("Erro ao remover: " + e.getMessage());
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

  private void showError(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #F44336;");
  }

  private void showSuccess(String msg) {
    statusLabel.setText(msg);
    statusLabel.setStyle("-fx-text-fill: #4CAF50;");
  }
}
