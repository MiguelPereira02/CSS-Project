package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.OrderListResponse;

public class ClientController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long clientId;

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
    private Button btnRefresh;
    @FXML
    private Button btnPay;
    @FXML
    private Button btnCancel;
    @FXML
    private ChoiceBox<pt.ul.fc.css.tascaeats.grpc.PaymentType> cbPayment;
    @FXML
    private TextField tfPaymentDetail;
    @FXML
    private Label welcomeLabel;
    @FXML
    private Label errorLabel;

    @FXML
    public void initialize() {
        cbPayment.setItems(FXCollections.observableArrayList(pt.ul.fc.css.tascaeats.grpc.PaymentType.MBWAY, pt.ul.fc.css.tascaeats.grpc.PaymentType.CARD, pt.ul.fc.css.tascaeats.grpc.PaymentType.CASH));
        cbPayment.getSelectionModel().selectFirst();

        colId.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDate()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f €", data.getValue().getTotal())));
        colStatus.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getState().name()));
    }

    @FXML
    public void refresh(ActionEvent event) {
        doRefresh();
    }

    private void doRefresh() {
        try {
            OrderListResponse resp = ApiClient.getAllClientOrders(clientId);
            ordersTable.setItems(FXCollections.observableArrayList(resp.getOrdersList()));
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Error refreshing orders: " + e.getMessage());
        }
    }

    @FXML
    public void paySelected(ActionEvent event) {
        pt.ul.fc.css.tascaeats.grpc.OrderResponse selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Please select an order first");
            return;
        }
        if (selected.getState() != pt.ul.fc.css.tascaeats.grpc.OrderStatus.CREATED) {
            errorLabel.setText("Only CREATED orders can be paid");
            return;
        }
        long id = selected.getId();
        pt.ul.fc.css.tascaeats.grpc.PaymentType payment = cbPayment.getValue();
        String detail = tfPaymentDetail.getText() == null ? "" : tfPaymentDetail.getText().trim();
        if (detail.isEmpty()) {
            errorLabel.setText("Os detalhes do pagamento são obrigatórios");
            return;
        }

        // Validações solicitadas pelo USER
        if (payment == pt.ul.fc.css.tascaeats.grpc.PaymentType.MBWAY) {
            if (!detail.matches("\\d{9}")) {
                errorLabel.setText("MBWAY requer exatamente 9 dígitos (número de telemóvel)");
                return;
            }
        } else if (payment == pt.ul.fc.css.tascaeats.grpc.PaymentType.CASH) {
            if (!detail.matches("\\d+")) {
                errorLabel.setText("Numerário requer apenas números (ex: valor da nota)");
                return;
            }
        } else if (payment == pt.ul.fc.css.tascaeats.grpc.PaymentType.CARD) {
            String upperDetail = detail.toUpperCase();
            if (!upperDetail.equals("VISA") && !upperDetail.equals("MASTERCARD") && !upperDetail.equals("AMERICAN EXPRESS")) {
                errorLabel.setText("Cartão deve ser: VISA, MASTERCARD ou AMERICAN EXPRESS");
                return;
            }
        }

        try {
            ApiClient.processPayment(id, payment, detail);
            errorLabel.setText("Order paid successfully!");
            doRefresh();
        } catch (Exception e) {
            errorLabel.setText("Error paying order: " + e.getMessage());
        }
    }

    @FXML
    public void cancelSelected(ActionEvent event) {
        pt.ul.fc.css.tascaeats.grpc.OrderResponse selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Please select an order first");
            return;
        }
        pt.ul.fc.css.tascaeats.grpc.OrderStatus state = selected.getState();
        if (state != pt.ul.fc.css.tascaeats.grpc.OrderStatus.CREATED
                && state != pt.ul.fc.css.tascaeats.grpc.OrderStatus.PAID) {
            errorLabel.setText("Only CREATED or PAID orders can be cancelled");
            return;
        }
        long id = selected.getId();
        try {
            ApiClient.cancelOrder(id);
            errorLabel.setText("Order cancelled successfully!");
            doRefresh();
        } catch (Exception e) {
            errorLabel.setText("Error cancelling order: " + e.getMessage());
        }
    }

    @FXML
    public void openSearch(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_search.fxml", "Search Restaurants", model);
        } catch (Exception e) {
            errorLabel.setText("Error opening search: " + e.getMessage());
        }
    }

    @FXML
    public void logout(ActionEvent event) {
        try {
            model.logout();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/login.fxml", "Login", model);
        } catch (Exception ex) {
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

    @Override
    public void initModel(Stage stage, DataModel model) {
        if (this.model != null)
            throw new IllegalStateException("Model can only be initialized once");
        this.stage = stage;
        this.model = model;
        this.clientId = model.getCurrentUser().getId();
        welcomeLabel.setText("Bem-vindo, " + model.getCurrentUser().getName());
        doRefresh();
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
