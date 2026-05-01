package pt.ul.fc.css.tascaeats.client.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.tascaeats.client.GrpcClient;
import pt.ul.fc.css.tascaeats.grpc.GetByIdRequest;
import pt.ul.fc.css.tascaeats.grpc.User;
import pt.ul.fc.css.tascaeats.grpc.UserRole;
import pt.ul.fc.css.tascaeats.grpc.UserServiceGrpc;
import pt.ul.fc.css.tascaeats.grpc.SearchUsersRequest;
import pt.ul.fc.css.tascaeats.grpc.UserList;
import pt.ul.fc.css.tascaeats.client.Session;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    @FXML
    void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty()) {
            errorLabel.setText("Por favor, introduza o nome de utilizador.");
            return;
        }

        try {
            UserServiceGrpc.UserServiceBlockingStub userService = GrpcClient.getInstance().getUserServiceStub();
            
            SearchUsersRequest request = SearchUsersRequest.newBuilder()
                    .setName(username)
                    .setRole(UserRole.RESTAURANT_ADMIN)
                    .build();
            
            UserList userList = userService.searchUsers(request);
            
            if (userList.getUsersCount() > 0) {
                User user = userList.getUsers(0);
                // Mock authentication: any password accepted
                Session.getInstance().setLoggedUser(user);
                loadMainMenu();
            } else {
                errorLabel.setText("Administrador não encontrado ou sem permissões.");
            }

        } catch (Exception e) {
            errorLabel.setText("Erro ao comunicar com o servidor.");
            e.printStackTrace();
        }
    }

    private void loadMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main_menu.fxml"));
            Parent root = loader.load();
            
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 650, 600));
            stage.setTitle("TascaEats — Painel de Gestão (Nativo)");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Erro ao carregar o menu principal.");
            e.printStackTrace();
        }
    }
}
