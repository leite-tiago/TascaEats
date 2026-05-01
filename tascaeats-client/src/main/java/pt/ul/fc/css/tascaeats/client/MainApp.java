package pt.ul.fc.css.tascaeats.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

  @Override
  public void start(Stage primaryStage) throws Exception {
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
    Parent root = loader.load();

    primaryStage.setTitle("TascaEats — Login");
    primaryStage.setScene(new Scene(root, 400, 450));
    primaryStage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void stop() throws Exception {
    GrpcClient.getInstance().shutdown();
    super.stop();
  }
}
