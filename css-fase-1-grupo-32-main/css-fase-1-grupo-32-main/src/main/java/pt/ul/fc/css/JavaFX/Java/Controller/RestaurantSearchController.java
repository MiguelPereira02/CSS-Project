package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.CuisineType;
import pt.ul.fc.css.tascaeats.grpc.RestaurantListResponse;
import pt.ul.fc.css.tascaeats.grpc.RestaurantResponse;

public class RestaurantSearchController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;

    @FXML private TextField txtName;
    @FXML private TextField txtCity;
    @FXML private ChoiceBox<CuisineType> cbCuisine;
    @FXML private ChoiceBox<Integer> cbStars;
    @FXML private ChoiceBox<String> cbOpen;
    @FXML private TextField txtMinOrders;
    @FXML private TextField txtMaxOrders;
    @FXML private TextField txtMinReviews;
    @FXML private TextField txtMaxReviews;
    @FXML private TextField txtMinPrice;
    @FXML private TextField txtMaxPrice;
    
    @FXML private TableView<RestaurantResponse> resultsTable;
    @FXML private TableColumn<RestaurantResponse, String> colName;
    @FXML private TableColumn<RestaurantResponse, String> colCuisine;
    @FXML private TableColumn<RestaurantResponse, String> colCity;
    @FXML private TableColumn<RestaurantResponse, String> colOpen;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        java.util.List<CuisineType> searchTypes = java.util.Arrays.stream(CuisineType.values())
                .filter(t -> t != CuisineType.UNRECOGNIZED)
                .toList();
        cbCuisine.setItems(FXCollections.observableArrayList(searchTypes));
        cbCuisine.getSelectionModel().select(CuisineType.CUISINE_TYPE_UNSPECIFIED);
        
        cbStars.setItems(FXCollections.observableArrayList(0, 1, 2, 3, 4, 5));
        cbStars.getSelectionModel().select(0);

        cbOpen.setItems(FXCollections.observableArrayList("Todos", "Aberto", "Fechado"));
        cbOpen.getSelectionModel().select(0);

        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colCuisine.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCuisineType().name()));
        colCity.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCity()));
        colOpen.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOpen() ? "Sim" : "Não"));
    }

    @FXML
    public void doSearch(ActionEvent event) {
        try {
            String name = parseString(txtName.getText());
            String city = parseString(txtCity.getText());
            CuisineType cuisine = cbCuisine.getValue() == CuisineType.CUISINE_TYPE_UNSPECIFIED ? null : cbCuisine.getValue();
            Integer stars = cbStars.getValue() == 0 ? null : cbStars.getValue();
            
            Integer minOrders = parseInteger(txtMinOrders.getText());
            Integer maxOrders = parseInteger(txtMaxOrders.getText());
            Integer minReviews = parseInteger(txtMinReviews.getText());
            Integer maxReviews = parseInteger(txtMaxReviews.getText());
            Double minPrice = parseDouble(txtMinPrice.getText());
            Double maxPrice = parseDouble(txtMaxPrice.getText());
            
            Boolean isOpen = null;
            if (cbOpen.getValue().equals("Aberto")) isOpen = true;
            else if (cbOpen.getValue().equals("Fechado")) isOpen = false;

            RestaurantListResponse resp = ApiClient.searchRestaurants(name, city, cuisine, stars, 
                    minOrders, maxOrders, minReviews, maxReviews, minPrice, maxPrice, isOpen);
            
            resultsTable.setItems(FXCollections.observableArrayList(resp.getRestaurantsList()));
            errorLabel.setText(resp.getRestaurantsCount() == 0 ? "Nenhum restaurante encontrado." : "");
        } catch (NumberFormatException e) {
            errorLabel.setText("Erro: Certifique-se que os campos numéricos são válidos.");
        } catch (Exception e) {
            errorLabel.setText("Erro na pesquisa: " + e.getMessage());
        }
    }

    private String parseString(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    private Integer parseInteger(String s) {
        String val = parseString(s);
        return val == null ? null : Integer.parseInt(val);
    }

    private Double parseDouble(String s) {
        String val = parseString(s);
        return val == null ? null : Double.parseDouble(val);
    }

    @FXML
    public void back(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/client.fxml", "As Minhas Encomendas", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    @FXML
    public void logout(ActionEvent event) {
        try {
            model.logout();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/login.fxml", "Login", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao sair: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
