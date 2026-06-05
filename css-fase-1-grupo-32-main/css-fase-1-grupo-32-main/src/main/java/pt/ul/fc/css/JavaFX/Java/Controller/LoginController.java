package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.JavaFX.Java.Models.Admin;
import pt.ul.fc.css.JavaFX.Java.Models.Client;
import pt.ul.fc.css.JavaFX.Java.Models.Courier;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.Models.User;
import pt.ul.fc.css.tascaeats.grpc.LoginResponse;

public class LoginController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;

    @FXML
    private TextField tfUser;
    @FXML
    private PasswordField pf;
    @FXML
    private Button btnLogin;
    @FXML
    private Button btnRegister;
    @FXML
    private Label status;

    @FXML
    public void initialize() {
        status.setText("");
    }

    @FXML
    public void login(ActionEvent event) {
        String name = tfUser.getText().trim();
        String pass = pf.getText().trim();
        if (name.isEmpty() || pass.isEmpty()) {
            status.setText("Name and password are required");
            return;
        }
        status.setText("Logging in...");
        try {
            LoginResponse resp = ApiClient.login(name, pass);
            status.setText("Logged in as " + resp.getName());
            User user = switch (resp.getType()) {
                case CLIENT -> new Client(resp.getId(), resp.getName(), pass);
                case COURIER -> new Courier(resp.getId(), resp.getName(), pass, false);
                case ADMIN -> new Admin(resp.getId(), resp.getName(), pass);
                default -> new Client(resp.getId(), resp.getName(), pass);
            };
            model.setCurrentUser(user);
            switch (resp.getType()) {
                case CLIENT ->
                    UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/client.fxml", "Client", model);
                case COURIER ->
                    UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/courier.fxml", "Courier", model);
                case ADMIN -> UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/admin.fxml", "Admin", model);
                default -> status.setText("Unknown user type");
            }
        } catch (Exception e) {
            status.setText("Login failed: " + e.getMessage());
        }
    }

    @FXML
    public void register(ActionEvent event) {
        try {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/register.fxml", "Registar Novo Utilizador",
                    model);
        } catch (Exception e) {
            status.setText("Failed to load register view: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        if (this.model != null)
            throw new IllegalStateException("Model can only be initialized once");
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
