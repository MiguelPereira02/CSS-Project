package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.MenuResponse;

public class MenuCreateController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long restaurantId;

    @FXML private TextField txtMenuName;
    @FXML private Label errorLabel;

    @FXML
    public void create(ActionEvent event) {
        String name = txtMenuName.getText().trim();
        if (name.isEmpty()) {
            errorLabel.setText("Por favor introduza um nome para o menu.");
            return;
        }

        try {
            MenuResponse created = ApiClient.createMenu(name, restaurantId);
            ApiClient.attachMenuToRestaurant(created.getId(), restaurantId);
            model.setCurrentMenuId(created.getId());
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Menu Products", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao criar menu: " + e.getMessage());
        }
    }

    @FXML
    public void cancel(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_detail.fxml", "Restaurant Details", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
        this.restaurantId = model.getCurrentRestaurantId();
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
