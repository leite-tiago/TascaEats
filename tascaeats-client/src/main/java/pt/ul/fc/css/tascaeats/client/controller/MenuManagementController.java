package pt.ul.fc.css.tascaeats.client.controller;

import pt.ul.fc.css.tascaeats.client.GrpcClient;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.grpc.AssociateMenuRequest;
import pt.ul.fc.css.tascaeats.grpc.CatalogServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.CreateMenuRequest;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.Menu;
import pt.ul.fc.css.tascaeats.grpc.MenuProductRequest;

public class MenuManagementController {

  // -- Create tab --
  @FXML private TextField createNameField;
  @FXML private TextField createProductIdsField;

  // -- Manage tab --
  @FXML private TextField searchIdField;
  @FXML private ListView<Long> menuListView;
  @FXML private VBox detailsPane;
  @FXML private Label menuNameLabel;
  @FXML private ListView<String> productsListView;
  @FXML private TextField addProductIdField;

  // -- Associate tab --
  @FXML private TextField assocRestaurantIdField;
  @FXML private TextField assocMenuIdField;

  // -- Panels & tabs --
  @FXML private VBox createPane;
  @FXML private VBox managePane;
  @FXML private VBox associatePane;
  @FXML private Button tabCreate;
  @FXML private Button tabManage;
  @FXML private Button tabAssociate;
  @FXML private Label statusLabel;

  private long currentMenuId;
  private javafx.collections.ObservableList<Long> allMenuIds;

  @FXML
  public void initialize() {
    allMenuIds = javafx.collections.FXCollections.observableArrayList();
    menuListView.setItems(allMenuIds);

    // Cell factory
    menuListView.setCellFactory(param -> new javafx.scene.control.ListCell<Long>() {
      @Override
      protected void updateItem(Long menuId, boolean empty) {
        super.updateItem(menuId, empty);
        if (empty || menuId == null) {
          setText(null);
        } else {
          try {
            Menu m = getStub().getMenu(GetByIdRequest.newBuilder().setId(menuId).build());
            setText("ID " + menuId + " " + m.getName());
            setStyle("-fx-text-fill: white;");
          } catch (Exception e) {
            setText("ID " + menuId);
          }
        }
      }
    });

    // Listener
    menuListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
      if (newVal != null) {
        loadMenuDetails(newVal);
      }
    });

    loadAllMenus();
  }

  private void loadAllMenus() {
    try {
      allMenuIds.clear();
      pt.ul.fc.css.tascaeats.grpc.MenuList response = getStub()
          .listMenus(com.google.protobuf.Empty.newBuilder().build());
      for (Menu m : response.getMenusList()) {
        allMenuIds.add(m.getId());
      }
    } catch (Exception e) {
      showError("Erro ao carregar menus: " + e.getMessage());
    }
  }

  private void loadMenuDetails(long id) {
    try {
      Menu menu = getStub().getMenu(GetByIdRequest.newBuilder().setId(id).build());
      displayMenu(menu);
    } catch (Exception e) {
      showError("Erro ao carregar detalhes: " + e.getMessage());
    }
  }

  private void displayMenu(Menu menu) {
    currentMenuId = menu.getId();
    menuNameLabel.setText("Menu: " + menu.getName() + " (ID: " + menu.getId() + ")");

    List<String> items = menu.getProductsList().stream()
        .map(p -> "ID " + p.getId() + " " + p.getName() + " (" + p.getPrice() + "€)")
        .collect(Collectors.toList());

    if (items.isEmpty()) {
      items = Collections.singletonList("(sem produtos)");
    }

    productsListView.setItems(FXCollections.observableArrayList(items));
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
    associatePane.setVisible(false);
    tabCreate.setStyle(ACTIVE_TAB);
    tabManage.setStyle(INACTIVE_TAB);
    tabAssociate.setStyle(INACTIVE_TAB);
    statusLabel.setText("");
  }

  @FXML
  private void showManageTab() {
    createPane.setVisible(false);
    managePane.setVisible(true);
    associatePane.setVisible(false);
    tabCreate.setStyle(INACTIVE_TAB);
    tabManage.setStyle(ACTIVE_TAB);
    tabAssociate.setStyle(INACTIVE_TAB);
    statusLabel.setText("");
  }

  @FXML
  private void showAssociateTab() {
    createPane.setVisible(false);
    managePane.setVisible(false);
    associatePane.setVisible(true);
    tabCreate.setStyle(INACTIVE_TAB);
    tabManage.setStyle(INACTIVE_TAB);
    tabAssociate.setStyle(ACTIVE_TAB);
    statusLabel.setText("");
  }

  // ---------- Create Menu ----------

  @FXML
  private void handleCreate() {
    String name = createNameField.getText().trim();
    if (name.isEmpty()) {
      showError("Por favor, insira o nome do menu.");
      return;
    }

    try {
      List<Long> productIds = parseIds(createProductIdsField.getText().trim());

      CreateMenuRequest.Builder builder = CreateMenuRequest.newBuilder().setName(name);
      productIds.forEach(builder::addProductIds);

      Menu response = getStub().createMenu(builder.build());
      showSuccess(
          "Menu criado com ID: "
              + response.getId()
              + " ("
              + response.getProductsCount()
              + " produtos)");

      createNameField.clear();
      createProductIdsField.clear();
    } catch (NumberFormatException e) {
      showError("IDs dos produtos inválidos. Use formato: 1,2,3");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  // ---------- Search / View Menu ----------

  @FXML
  private void handleSearch() {
    String idStr = searchIdField.getText().trim();
    if (idStr.isEmpty())
      return;

    try {
      long id = Long.parseLong(idStr);
      Menu menu = getStub().getMenu(GetByIdRequest.newBuilder().setId(id).build());

      menuListView.getSelectionModel().clearSelection();
      displayMenu(menu);
      showSuccess("Menu encontrado com " + menu.getProductsCount() + " produto(s).");
    } catch (NumberFormatException e) {
      showError("ID inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
      detailsPane.setVisible(false);
    }
  }

  // ---------- Add Product to Menu ----------

  @FXML
  private void handleAddProduct() {
    String pidStr = addProductIdField.getText().trim();
    if (pidStr.isEmpty()) {
      showError("Insira o ID do produto a adicionar.");
      return;
    }

    try {
      long productId = Long.parseLong(pidStr);
      MenuProductRequest request = MenuProductRequest.newBuilder().setMenuId(currentMenuId).setProductId(productId)
          .build();

      Menu updated = getStub().addProductToMenu(request);
      showSuccess(
          "Produto adicionado! O menu tem agora " + updated.getProductsCount() + " produto(s).");

      // Refresh the list
      List<String> items = updated.getProductsList().stream()
          .map(p -> "ID " + p.getId() + " " + p.getName() + " (" + p.getPrice() + "€)")
          .collect(Collectors.toList());
      productsListView.setItems(FXCollections.observableArrayList(items));
      addProductIdField.clear();
    } catch (NumberFormatException e) {
      showError("ID do produto inválido.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
    }
  }

  // ---------- Associate Menu to Restaurant ----------

  @FXML
  private void handleAssociate() {
    String restIdStr = assocRestaurantIdField.getText().trim();
    String menuIdStr = assocMenuIdField.getText().trim();

    if (restIdStr.isEmpty() || menuIdStr.isEmpty()) {
      showError("Preencha ambos os campos.");
      return;
    }

    try {
      long restaurantId = Long.parseLong(restIdStr);
      long menuId = Long.parseLong(menuIdStr);

      AssociateMenuRequest request = AssociateMenuRequest.newBuilder().setRestaurantId(restaurantId).setMenuId(menuId)
          .build();

      getStub().associateMenuToRestaurant(request);
      showSuccess("Menu #" + menuId + " associado ao restaurante #" + restaurantId + "!");
      assocRestaurantIdField.clear();
      assocMenuIdField.clear();
    } catch (NumberFormatException e) {
      showError("IDs inválidos.");
    } catch (Exception e) {
      showError("Erro: " + e.getMessage());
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

  private List<Long> parseIds(String text) {
    if (text == null || text.isEmpty())
      return Collections.emptyList();
    return Arrays.stream(text.split(","))
        .map(String::trim)
        .filter(s -> !s.isEmpty())
        .map(Long::parseLong)
        .collect(Collectors.toList());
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
