package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;

public class CourierController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long courierId;
    private Timeline autoRefreshTimeline;

    @FXML
    private TableView<pt.ul.fc.css.tascaeats.grpc.OrderResponse> ordersTable;
    @FXML
    private TableColumn<pt.ul.fc.css.tascaeats.grpc.OrderResponse, String> colId;
    @FXML
    private TableColumn<pt.ul.fc.css.tascaeats.grpc.OrderResponse, String> colDate;
    @FXML
    private TableColumn<pt.ul.fc.css.tascaeats.grpc.OrderResponse, String> colTotal;
    @FXML
    private TableColumn<pt.ul.fc.css.tascaeats.grpc.OrderResponse, String> colStatus;
    @FXML
    private CheckBox cbAvailable;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label errorLabel;
    @FXML
    private Button btnRefresh;
    @FXML
    private Button btnMarkDelivered;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDate()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f €", data.getValue().getTotal())));
        colStatus.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getState().name()));
    }

    @FXML
    public void toggleAvailable(ActionEvent event) {
        try {
            ApiClient.updateCourierAvailability(courierId, cbAvailable.isSelected());
            errorLabel.setText("Disponibilidade alterada: " + cbAvailable.isSelected());
        } catch (Exception e) {
            errorLabel.setText("Erro ao alterar disponibilidade: " + e.getMessage());
        }
    }

    private void stopTimeline() {
        if (autoRefreshTimeline != null) {
            autoRefreshTimeline.stop();
        }
    }

    @FXML
    public void logout(ActionEvent event) {
        try {
            stopTimeline();
            model.logout();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/login.fxml", "Login", model);
        } catch (Exception ex) {
            errorLabel.setText("Error logging out: " + ex.getMessage());
        }
    }

    @FXML
    public void editProfile(ActionEvent event) {
        try {
            stopTimeline();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/register.fxml", "Editar Perfil", model);
        } catch (Exception ex) {
            errorLabel.setText("Error switching to edit profile: " + ex.getMessage());
        }
    }

    @FXML
    public void refresh(ActionEvent event) {
        doRefresh();
    }

    @FXML
    public void markDelivered(ActionEvent event) {
        pt.ul.fc.css.tascaeats.grpc.OrderResponse selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Selecione um pedido da tabela.");
            return;
        }
        if (selected.getState() != pt.ul.fc.css.tascaeats.grpc.OrderStatus.DELIVERING) {
            errorLabel.setText("Só pode marcar como entregue pedidos em estado DELIVERING.");
            return;
        }
        try {
            ApiClient.updateOrderStatus(selected.getId(), pt.ul.fc.css.tascaeats.grpc.OrderStatus.DELIVERED);
            errorLabel.setText("Pedido #" + selected.getId() + " marcado como entregue!");
            errorLabel.setStyle("-fx-text-fill: green;");
            doRefresh();
        } catch (Exception e) {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText("Erro ao marcar como entregue: " + e.getMessage());
        }
    }

    private void doRefresh() {
        try {
            var resp = ApiClient.getCourierOrders(courierId);
            ordersTable.setItems(FXCollections.observableArrayList(resp.getOrdersList()));
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Erro ao atualizar lista: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        if (this.model != null)
            throw new IllegalStateException("Model can only be initialized once");
        this.stage = stage;
        this.model = model;
        this.courierId = model.getCurrentUser().getId();
        welcomeLabel.setText("Bem-vindo, " + model.getCurrentUser().getName() + " (Estafeta)");
        
        cbAvailable.setSelected(true);
        try {
            ApiClient.updateCourierAvailability(courierId, true);
        } catch (Exception e) {
            System.err.println("Failed to set availability on login: " + e.getMessage());
        }

        doRefresh();

        autoRefreshTimeline = new Timeline(
            new KeyFrame(Duration.seconds(3), event -> doRefresh())
        );
        autoRefreshTimeline.setCycleCount(Timeline.INDEFINITE);
        autoRefreshTimeline.play();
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
