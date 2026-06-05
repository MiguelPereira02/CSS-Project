package pt.ul.fc.css.JavaFX;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Controller.ControllerWithModel;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;

public class Main extends Application {
    private DataModel model;

    @Override
    public void start(Stage Stage) throws Exception {
        Stage primaryStage = Stage;

        String prefix = "/pt/ul/fc/css/JavaFX/View/";
        BorderPane root = new BorderPane();

        FXMLLoader initLoader = new FXMLLoader(getClass().getResource(prefix + "init.fxml"));
        root.setCenter(initLoader.load());
        ControllerWithModel initController = (ControllerWithModel) initLoader.getController();

        model = new DataModel();
        initController.initModel(primaryStage, model);

        Scene scene = new Scene(root, 900, 140);
        primaryStage.setScene(scene);
        primaryStage.setTitle("TascaEats");
        primaryStage.show();
    }

    @Override
    public void stop() throws Exception {
        ApiClient.shutdown();
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
