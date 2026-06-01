package pt.ul.fc.css.tascaeats.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;

public class MainMenuController {

  @FXML
  private Button goToRegisterUserBtn;

  @FXML
  private void goToRegisterUser() {
    RegisterUserController.isEditMode = false;
    navigateTo("/fxml/register_user.fxml");
  }

  @FXML
  private void goToUserManagement() {
    navigateTo("/fxml/user_management.fxml");
  }

  @FXML
  private void goToRestaurantManagement() {
    navigateTo("/fxml/restaurant_management.fxml");
  }

  @FXML
  private void goToMenuManagement() {
    navigateTo("/fxml/menu_management.fxml");
  }

  @FXML
  private void goToProductManagement() {
    navigateTo("/fxml/product_management.fxml");
  }

  @FXML
  private void goToPaymentManagement() {
    navigateTo("/fxml/payment_management.fxml");
  }

  @FXML
  private void goToOrderStatusManagement() {
    navigateTo("/fxml/order_status_management.fxml");
  }

  @FXML
  private void goToAssignCourierManagement() {
    navigateTo("/fxml/assign_courier_management.fxml");
  }

  @FXML
  private void goToAdvancedSearch() {
    navigateTo("/fxml/advanced_search.fxml");
  }

  @FXML
  private void goToProfile() {
    RegisterUserController.isEditMode = true;
    navigateTo("/fxml/register_user.fxml");
  }

  @FXML
  private void handleLogout() {
    pt.ul.fc.css.tascaeats.client.Session.getInstance().logout();
    try {
      Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
      Stage stage = (Stage) goToRegisterUserBtn.getScene().getWindow();
      stage.setScene(new javafx.scene.Scene(root, 400, 450));
      stage.setTitle("TascaEats -Login");
      stage.centerOnScreen();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  private void navigateTo(String fxmlPath) {
    try {
      Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
      Stage stage = (Stage) goToRegisterUserBtn.getScene().getWindow();
      stage.getScene().setRoot(root);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
