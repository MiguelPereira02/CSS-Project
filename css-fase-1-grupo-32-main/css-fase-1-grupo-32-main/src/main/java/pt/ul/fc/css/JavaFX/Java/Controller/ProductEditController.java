package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.ProductResponse;

public class ProductEditController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long productId;

    @FXML private TextField txtName;
    @FXML private TextArea txtDescription;
    @FXML private TextField txtPrice;
    @FXML private CheckBox cbAvailable;
    @FXML private Label errorLabel;

    @FXML
    public void save(ActionEvent event) {
        String name = txtName.getText().trim();
        String description = txtDescription.getText().trim();
        String priceText = txtPrice.getText().trim();
        boolean available = cbAvailable.isSelected();

        if (name.isEmpty() || priceText.isEmpty()) {
            errorLabel.setText("Nome e Preço são obrigatórios.");
            return;
        }

        try {
            float price = Float.parseFloat(priceText);
            ApiClient.updateProduct(productId, name, description, price, available);
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Menu Products", model);
        } catch (NumberFormatException e) {
            errorLabel.setText("Preço inválido.");
        } catch (Exception e) {
            errorLabel.setText("Erro ao guardar: " + e.getMessage());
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
        this.productId = model.getCurrentProductId();
        loadProductData();
    }

    private void loadProductData() {
        try {
            ProductResponse p = ApiClient.getProduct(productId);
            txtName.setText(p.getName());
            txtDescription.setText(p.getDescription());
            txtPrice.setText(String.valueOf(p.getPrice()));
            cbAvailable.setSelected(p.getAvailable());
        } catch (Exception e) {
            errorLabel.setText("Erro ao carregar produto: " + e.getMessage());
        }
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
