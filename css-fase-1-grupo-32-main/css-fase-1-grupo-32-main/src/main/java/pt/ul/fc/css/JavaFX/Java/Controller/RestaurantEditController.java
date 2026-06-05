package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.CuisineType;
import pt.ul.fc.css.tascaeats.grpc.RestaurantResponse;

public class RestaurantEditController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long restaurantId;

    @FXML private TextField txtName;
    @FXML private TextField txtNif;
    @FXML private TextField txtStreet;
    @FXML private TextField txtCity;
    @FXML private ComboBox<CuisineType> cmbCuisine;
    @FXML private CheckBox cbOpen;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        java.util.List<CuisineType> validTypes = java.util.Arrays.stream(CuisineType.values())
                .filter(t -> t != CuisineType.CUISINE_TYPE_UNSPECIFIED && t != CuisineType.UNRECOGNIZED)
                .toList();
        cmbCuisine.getItems().setAll(validTypes);
    }

    private void loadData() {
        try {
            RestaurantResponse res = ApiClient.getAdminRestaurant(restaurantId);
            txtName.setText(res.getName());
            txtNif.setText(res.getNif());
            txtStreet.setText(res.getStreet());
            txtCity.setText(res.getCity());
            cbOpen.setSelected(res.getOpen());
            if (res.hasCuisineType()) {
                cmbCuisine.getSelectionModel().select(res.getCuisineType());
            } else {
                cmbCuisine.getSelectionModel().select(CuisineType.CUISINE_TYPE_UNSPECIFIED);
            }
        } catch (Exception e) {
            errorLabel.setText("Erro ao carregar dados: " + e.getMessage());
        }
    }

    @FXML
    public void save(ActionEvent event) {
        String name = txtName.getText().trim();
        String nif = txtNif.getText().trim();
        String street = txtStreet.getText().trim();
        String city = txtCity.getText().trim();
        boolean open = cbOpen.isSelected();
        CuisineType cuisine = cmbCuisine.getValue();

        if (name.isEmpty() || nif.isEmpty() || street.isEmpty() || city.isEmpty() || cuisine == CuisineType.CUISINE_TYPE_UNSPECIFIED) {
            errorLabel.setText("Por favor preencha todos os campos.");
            return;
        }

        try {
            ApiClient.updateRestaurant(restaurantId, name, nif, street, city, open, cuisine);
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_detail.fxml", "Restaurant Details", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao guardar: " + e.getMessage());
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
        loadData();
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
