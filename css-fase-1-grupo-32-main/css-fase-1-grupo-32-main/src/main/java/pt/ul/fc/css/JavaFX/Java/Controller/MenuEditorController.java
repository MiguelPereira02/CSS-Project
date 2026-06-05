package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.MenuResponse;

public class MenuEditorController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long restaurantId;

    @FXML private ListView<String> menusList;
    @FXML private Button btnRefresh;
    @FXML private Button btnCreateMenu;
    @FXML private Button btnEditMenuName;
    @FXML private Button btnSwitchMenu;
    @FXML private Button btnRemoveMenu;

    @FXML
    public void initialize() {
        menusList.setOnMouseClicked(ev -> {
            if (ev.getClickCount() == 2) {
                openProducts(ev);
            }
        });
    }

    @FXML
    public void refresh(ActionEvent event) { 
        doRefresh(); 
    }

    private void doRefresh() {
        try {
            MenuResponse menu = ApiClient.getRestaurantMenu(restaurantId);
            var items = menu.getId() > 0
                    ? java.util.List.of(String.format("id=%d | %s", menu.getId(), menu.getName()))
                    : java.util.List.of("Sem menu associado");
            menusList.setItems(FXCollections.observableArrayList(items));
        } catch (Exception e) {
            menusList.setItems(FXCollections.observableArrayList("Error: " + e.getMessage()));
        }
    }

    @FXML
    public void createMenu(ActionEvent event) {
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText("New menu name");
        d.showAndWait().ifPresent(name -> {
            if (name.trim().isEmpty()) {
                return;
            }
            try {
                var created = ApiClient.createMenu(name, restaurantId);
                ApiClient.attachMenuToRestaurant(created.getId(), restaurantId);
                model.setCurrentMenuId(created.getId());
                doRefresh();
            } catch (Exception ex) {
                menusList.setItems(FXCollections.observableArrayList("Error: " + ex.getMessage()));
            }
        });
    }

    @FXML
    public void editMenuName(ActionEvent event) {
        String sel = menusList.getSelectionModel().getSelectedItem();
        if (sel == null || sel.equals("Sem menu associado")) return;
        
        long menuId = parseId(sel);
        String currentName = sel.substring(sel.indexOf('|') + 1).trim();

        TextInputDialog d = new TextInputDialog(currentName);
        d.setHeaderText("Edit menu name");
        d.showAndWait().ifPresent(newName -> {
            if (newName.trim().isEmpty()) return;
            try {
                ApiClient.updateMenuName(menuId, newName.trim());
                doRefresh();
            } catch (Exception ex) {
                menusList.setItems(FXCollections.observableArrayList("Error: " + ex.getMessage()));
            }
        });
    }

    @FXML
    public void switchMenu(ActionEvent event) {
        TextInputDialog d = new TextInputDialog("");
        d.setHeaderText("Menu ID para associar ao restaurante");
        d.showAndWait().ifPresent(menuText -> {
            try {
                long menuId = Long.parseLong(menuText.trim());
                ApiClient.attachMenuToRestaurant(menuId, restaurantId);
                model.setCurrentMenuId(menuId);
                doRefresh();
            } catch (Exception ex) {
                menusList.setItems(FXCollections.observableArrayList("Error: " + ex.getMessage()));
            }
        });
    }

    @FXML
    public void removeMenu(ActionEvent event) {
        String sel = menusList.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        long menuId = parseId(sel);
        try {
            ApiClient.detachMenuFromRestaurant(menuId, restaurantId);
            doRefresh();
        } catch (Exception ex) {
            menusList.setItems(FXCollections.observableArrayList("Error: " + ex.getMessage()));
        }
    }

    @FXML
    public void openProducts(MouseEvent ev) {
        if (ev.getClickCount() == 2) {
            String sel = menusList.getSelectionModel().getSelectedItem(); 
            if (sel == null) return; 
            long menuId = parseId(sel);
            model.setCurrentMenuId(menuId);
            try {
                UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Products", model);
            } catch (Exception ex) {}
        }
    }

    private long parseId(String s) { 
        try { 
            var p = s.split("\\|"); 
            var idPart = p[0].trim(); 
            return Long.parseLong(idPart.substring(idPart.indexOf('=') + 1)); 
        } catch (Exception e) { 
            return -1; 
        } 
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        if (this.model != null) throw new IllegalStateException("Model can only be initialized once");
        this.stage = stage; 
        this.model = model;
        this.restaurantId = model.getCurrentRestaurantId();
        doRefresh();
    }

    @Override 
    public Stage getStage() { return stage; }
    
    @Override 
    public void setStage(Stage stage) { this.stage = stage; }
}

