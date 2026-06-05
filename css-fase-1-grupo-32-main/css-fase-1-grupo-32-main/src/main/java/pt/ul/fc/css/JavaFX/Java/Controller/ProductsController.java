package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.ProductResponse;

public class ProductsController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long menuId;

    @FXML private TableView<pt.ul.fc.css.tascaeats.grpc.ProductResponse> productsTable;
    @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.ProductResponse, String> colId;
    @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.ProductResponse, String> colName;
    @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.ProductResponse, String> colPrice;
    @FXML private TableColumn<pt.ul.fc.css.tascaeats.grpc.ProductResponse, String> colCategory;
    @FXML private Label errorLabel;
    @FXML private Label lbMenuId;
    @FXML private Button btnRefresh;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        colPrice.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f €", data.getValue().getPrice())));
        colCategory.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
    }

    @FXML
    public void refresh(ActionEvent event) {
        doRefresh();
    }

    private void doRefresh() {
        try {
            var menuResp = ApiClient.getMenu(menuId);
            lbMenuId.setText(String.format("%s (ID: %d)", menuResp.getName(), menuId));
            
            var resp = ApiClient.getMenuProducts(menuId);
            productsTable.setItems(FXCollections.observableArrayList(resp.getProductsList()));
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Erro ao atualizar lista: " + e.getMessage());
        }
    }

    @FXML
    public void createAndAddProduct(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/product_create.fxml", "Create Product", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao mudar de cena: " + e.getMessage());
        }
    }

    @FXML
    public void addProductById(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Adicionar Produto Existente");
        dialog.setHeaderText("Introduza o ID do produto para adicionar ao menu");
        dialog.setContentText("ID:");
        dialog.showAndWait().ifPresent(idStr -> {
            try {
                long productId = Long.parseLong(idStr.trim());
                ApiClient.addProductToMenu(menuId, productId);
                doRefresh();
                errorLabel.setText("Produto adicionado com sucesso!");
            } catch (NumberFormatException e) {
                errorLabel.setText("ID inválido.");
            } catch (Exception e) {
                errorLabel.setText("Erro ao adicionar produto: " + e.getMessage());
            }
        });
    }

    @FXML
    public void removeProduct(ActionEvent event) {
        ProductResponse selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Selecione um produto da lista primeiro.");
            return;
        }
        try {
            ApiClient.removeProductFromMenu(menuId, selected.getId());
            doRefresh();
            errorLabel.setText("Produto removido do menu.");
        } catch (Exception e) {
            errorLabel.setText("Erro ao remover: " + e.getMessage());
        }
    }

    @FXML
    public void editProduct(ActionEvent event) {
        pt.ul.fc.css.tascaeats.grpc.ProductResponse selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Selecione um produto para editar.");
            return;
        }
        try {
            model.setCurrentProductId(selected.getId());
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/product_edit.fxml", "Edit Product", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao abrir edição: " + e.getMessage());
        }
    }

    @FXML
    public void deleteProductFromDb(ActionEvent event) {
        ProductResponse selected = productsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Selecione um produto para apagar da base de dados.");
            return;
        }
        try {
            ApiClient.deleteProduct(selected.getId());
            doRefresh();
            errorLabel.setText("Produto apagado definitivamente da base de dados.");
        } catch (Exception e) {
            errorLabel.setText("Erro ao apagar: " + e.getMessage());
        }
    }

    @FXML
    public void back(ActionEvent event) {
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
        this.menuId = model.getCurrentMenuId();
        doRefresh();
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
