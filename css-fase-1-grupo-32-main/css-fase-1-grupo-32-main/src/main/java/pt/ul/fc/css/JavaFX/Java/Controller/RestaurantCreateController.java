package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.CuisineType;

public class RestaurantCreateController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;

    @FXML private TextField txtName;
    @FXML private TextField txtNif;
    @FXML private TextField txtStreet;
    @FXML private TextField txtCity;
    @FXML private ComboBox<CuisineType> cmbCuisine;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        java.util.List<CuisineType> validTypes = java.util.Arrays.stream(CuisineType.values())
                .filter(t -> t != CuisineType.CUISINE_TYPE_UNSPECIFIED && t != CuisineType.UNRECOGNIZED)
                .toList();
        cmbCuisine.getItems().setAll(validTypes);
        if (!validTypes.isEmpty()) {
            cmbCuisine.getSelectionModel().select(0);
        }
    }

    @FXML
    public void create(ActionEvent event) {
        String name = txtName.getText().trim();
        String nif = txtNif.getText().trim();
        String street = txtStreet.getText().trim();
        String city = txtCity.getText().trim();
        CuisineType cuisine = cmbCuisine.getValue();

        if (name.isEmpty() || nif.isEmpty() || street.isEmpty() || city.isEmpty() || cuisine == CuisineType.CUISINE_TYPE_UNSPECIFIED) {
            errorLabel.setText("Por favor preencha todos os campos e selecione um tipo de cozinha.");
            return;
        }

        try {
            long adminId = model.getCurrentUser().getId();
            ApiClient.createRestaurant(name, nif, street, city, adminId, cuisine);
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/admin.fxml", "Admin Dashboard", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao criar restaurante: " + e.getMessage());
        }
    }

    @FXML
    public void cancel(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/admin.fxml", "Admin Dashboard", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
    }

    @Override
    public Stage getStage() {
        return stage;
    }

    @Override
    public void setStage(Stage stage) {
        this.stage = stage;
    }
}
