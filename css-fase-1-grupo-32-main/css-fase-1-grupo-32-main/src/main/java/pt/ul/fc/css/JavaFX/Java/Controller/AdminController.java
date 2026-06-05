package pt.ul.fc.css.JavaFX.Java.Controller;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.Models.Courier;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.RestaurantListResponse;
import pt.ul.fc.css.tascaeats.grpc.RestaurantResponse;

public class AdminController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long adminId;
    private final List<RestaurantResponse> restaurants = new ArrayList<>();
    private final List<Courier> couriers = new ArrayList<>();

    @FXML
    private TableView<RestaurantResponse> restTable;
    @FXML
    private TableColumn<RestaurantResponse, String> colName;
    @FXML
    private TableColumn<RestaurantResponse, String> colMenu;
    @FXML
    private TableColumn<RestaurantResponse, Boolean> colOpen;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private Button btnRefresh;
    @FXML
    private Button btnViewMenu;
    @FXML
    private Button btnCreateRestaurant;
    @FXML
    private Button btnAssignAdmin;
    @FXML
    private Button btnDeleteRestaurant;
    @FXML
    private TableView<Courier> courierTable;
    @FXML
    private TableColumn<Courier, String> colCourierId;
    @FXML
    private TableColumn<Courier, String> colCourierName;
    @FXML
    private TextField tfCourierName;
    @FXML
    private TextField tfMinDeliveries;
    @FXML
    private TextField tfMaxDeliveries;

    @FXML
    public void initialize() {
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        colMenu.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().hasMenuName() ? data.getValue().getMenuName() : "sem menu"));
        colOpen.setCellValueFactory(data -> new SimpleBooleanProperty(data.getValue().getOpen()).asObject());
        colCourierId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colCourierName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        restTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1 || event.getClickCount() == 2) {
                RestaurantResponse selected = restTable.getSelectionModel().getSelectedItem();
                if (selected != null && event.getClickCount() == 2) {
                    openSelectedRestaurant(null);
                }
            }
        });
    }

    @FXML
    public void refresh(ActionEvent event) {
        doRefreshRestaurants();
        doRefreshCouriers();
    }

    @FXML
    public void refreshCouriers(ActionEvent event) {
        courierTable.setItems(FXCollections.observableArrayList());
        doRefreshCouriers();
    }

    @FXML
    public void refreshAvailableCouriers(ActionEvent event) {
        try {
            List<Courier> availableCouriers = ApiClient.getAvailableCouriers();
            loadCouriers(availableCouriers);
            if (availableCouriers.isEmpty()) {
                showCourierInfo("Não existe nenhum entregador disponível.");
            } else {
                showCourierSuccess("Entregadores disponíveis carregados.");
            }
        } catch (Exception e) {
            showCourierError(e.getMessage());
        }
    }

    @FXML
    public void searchCouriersByName(ActionEvent event) {
        String name = tfCourierName.getText() == null ? "" : tfCourierName.getText().trim();
        if (name.isEmpty()) {
            doRefreshCouriers();
            return;
        }
        try {
            // clear table immediately to avoid showing stale data while fetching
            courierTable.setItems(FXCollections.observableArrayList());
            List<Courier> foundCouriers = ApiClient.searchCouriersByName(name);
            loadCouriers(foundCouriers);
            if (foundCouriers.isEmpty()) {
                showCourierInfo("Não existe nenhum entregador com esse nome.");
            } else {
                showCourierSuccess("Pesquisa por nome concluída.");
            }
        } catch (Exception e) {
            // clear table on error to avoid stale entries
            courierTable.setItems(FXCollections.observableArrayList());
            showCourierError(e.getMessage());
        }
    }

    @FXML
    public void searchCouriersByDeliveries(ActionEvent event) {
        try {
            int minDeliveries = parseIntOrDefault(tfMinDeliveries.getText(), 0);
            int maxDeliveries = parseIntOrDefault(tfMaxDeliveries.getText(), 99999);
            // clear table before fetching to prevent stale display
            courierTable.setItems(FXCollections.observableArrayList());
            List<Courier> foundCouriers = ApiClient.searchCouriersByDeliveryCount(minDeliveries, maxDeliveries);
            loadCouriers(foundCouriers);
            if (foundCouriers.isEmpty()) {
                showCourierInfo("Não existe nenhum entregador com esse número de entregas.");
            } else {
                showCourierSuccess("Filtro por entregas aplicado.");
            }
        } catch (NumberFormatException e) {
            showCourierError("Min e Max devem ser números inteiros válidos.");
        } catch (Exception e) {
            // clear table on error
            courierTable.setItems(FXCollections.observableArrayList());
            showCourierError(e.getMessage());
        }
    }

    private void doRefreshRestaurants() {
        try {
            restaurants.clear();
            RestaurantListResponse resp = ApiClient.getAdminRestaurants(adminId);
            restaurants.addAll(resp.getRestaurantsList());
            restTable.setItems(FXCollections.observableArrayList(restaurants));
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Error refreshing list: " + e.getMessage());
        }
    }

    private void doRefreshCouriers() {
        try {
            List<Courier> allCouriers = ApiClient.getAllCouriers();
            loadCouriers(allCouriers);
            if (allCouriers.isEmpty()) {
                showCourierInfo("Não existe nenhum entregador.");
            } else {
                errorLabel.setText("");
            }
        } catch (Exception e) {
            showCourierError(e.getMessage());
        }
    }

    private void loadCouriers(List<Courier> courierList) {
        couriers.clear();
        couriers.addAll(courierList);
        courierTable.setItems(FXCollections.observableArrayList(couriers));
    }

    private void showCourierSuccess(String message) {
        errorLabel.setStyle("-fx-text-fill: green;");
        errorLabel.setText(message);
    }

    private void showCourierInfo(String message) {
        errorLabel.setStyle("-fx-text-fill: #8a6d3b;");
        errorLabel.setText(message);
    }

    private void showCourierError(String message) {
        errorLabel.setStyle("-fx-text-fill: red;");
        errorLabel.setText(message == null || message.isBlank() ? "Erro ao obter entregadores." : message);
    }

    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return Integer.parseInt(value.trim());
    }


    @FXML
    public void openSelectedRestaurant(ActionEvent event) {
        RestaurantResponse selected = getSelectedRestaurant();
        if (selected == null)
            return;
        model.setCurrentRestaurantId(selected.getId());
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_detail.fxml", "Restaurant Details",
                    model);
        } catch (Exception ex) {
        }
    }

    @FXML
    public void createRestaurant(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_create.fxml", "Add Restaurant", model);
        } catch (Exception ex) {
            errorLabel.setText("Error switching to create form: " + ex.getMessage());
        }
    }

    @FXML
    public void logout(ActionEvent event) {
        System.out.println("Logout button clicked in AdminController");
        try {
            model.logout();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/login.fxml", "Login", model);
        } catch (Exception ex) {
            System.err.println("Error logging out: " + ex.getMessage());
            errorLabel.setText("Error logging out: " + ex.getMessage());
        }
    }

    @FXML
    public void editProfile(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/register.fxml", "Editar Perfil", model);
        } catch (Exception ex) {
            errorLabel.setText("Error switching to edit profile: " + ex.getMessage());
        }
    }


    private RestaurantResponse getSelectedRestaurant() {
        return restTable.getSelectionModel().getSelectedItem();
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        if (this.model != null)
            throw new IllegalStateException("Model can only be initialized once");
        this.stage = stage;
        this.model = model;
        this.adminId = model.getCurrentUser().getId();
        welcomeLabel.setText("Bem-vindo, " + model.getCurrentUser().getName() + " (Admin)");
        doRefreshRestaurants();
        doRefreshCouriers();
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
