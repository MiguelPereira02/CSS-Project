package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;

public class ProductCreateController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long menuId;
    private long restaurantId;

    @FXML
    private TextField txtName;
    @FXML
    private TextArea txtDescription;
    @FXML
    private TextField txtPrice;
    @FXML
    private ChoiceBox<String> cbCategory;
    @FXML
    private CheckBox cbAvailable;
    @FXML
    private Label errorLabel;

    @FXML
    public void initialize() {
        cbCategory.setItems(javafx.collections.FXCollections.observableArrayList(
                "PRATO_PRINCIPAL", "SOBREMESA", "BEBIDA", "ENTRADA"));
        cbCategory.getSelectionModel().selectFirst();
    }

    @FXML
    public void create(ActionEvent event) {
        String name = txtName.getText().trim();
        String description = txtDescription.getText().trim();
        String priceText = txtPrice.getText().trim();
        String category = cbCategory.getValue();
        boolean available = cbAvailable.isSelected();

        if (name.isEmpty() || priceText.isEmpty()) {
            errorLabel.setText("Por favor preencha os campos obrigatórios (Nome, Preço).");
            return;
        }

        try {
            float price = Float.parseFloat(priceText);
            ApiClient.createProduct(name, description, available, price, category, menuId, restaurantId);
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Menu Products", model);
        } catch (NumberFormatException e) {
            errorLabel.setText("Preço inválido. Use o formato 0.00");
        } catch (Exception e) {
            errorLabel.setText("Erro ao criar produto: " + e.getMessage());
        }
    }

    @FXML
    public void cancel(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Menu Products", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
        this.menuId = model.getCurrentMenuId();
        this.restaurantId = model.getCurrentRestaurantId();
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
