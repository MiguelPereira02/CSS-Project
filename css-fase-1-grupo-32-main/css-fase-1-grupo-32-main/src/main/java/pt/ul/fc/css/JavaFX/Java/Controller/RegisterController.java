package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.tascaeats.grpc.UserType;
import pt.ul.fc.css.tascaeats.grpc.UserResponse;

public class RegisterController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;

    @FXML private TextField tfUser;
    @FXML private PasswordField pf;
    @FXML private ComboBox<UserType> cbUserType;
    @FXML private Button btnRegister;
    @FXML private Button btnDelete;
    @FXML private Button btnBack;
    @FXML private Label status;

    @FXML
    public void initialize() {
        cbUserType.setItems(FXCollections.observableArrayList(UserType.COURIER, UserType.ADMIN));
        cbUserType.setValue(UserType.COURIER);
        status.setText("");
    }

    @FXML
    public void register(ActionEvent event) {
        String name = tfUser.getText().trim();
        String pass = pf.getText().trim();

        if (name.isEmpty() || pass.isEmpty()) {
            status.setText("Name and password are required");
            return;
        }

        if (model.getCurrentUser() != null) {
            // Edit Mode
            try {
                ApiClient.updateUser(model.getCurrentUser().getId(), name, pass);
                model.getCurrentUser().setName(name);
                model.getCurrentUser().setPassword(pass);
                status.setText("Profile updated successfully!");
            } catch (Exception e) {
                status.setText("Update failed: " + e.getMessage());
            }
        } else {
            // Register Mode
            UserType type = cbUserType.getValue();
            status.setText("Registering...");
            try {
                UserResponse resp = ApiClient.registerUser(name, pass, type);
                status.setText("Registered " + type + " id=" + resp.getId() + ". You can now login.");
            } catch (Exception e) {
                status.setText("Register failed: " + e.getMessage());
            }
        }
    }

    @FXML
    public void deleteAccount(ActionEvent event) {
        if (model.getCurrentUser() != null) {
            try {
                ApiClient.deleteUser(model.getCurrentUser().getId());
                model.logout();
                UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/init.fxml", "TascaEats Login", model);
            } catch (Exception e) {
                status.setText("Delete failed: " + e.getMessage());
            }
        }
    }

    @FXML
    public void goBack(ActionEvent event) {
        if (model.getCurrentUser() != null) {
            String view = switch (model.getCurrentUser().getClass().getSimpleName()) {
                case "Client" -> "/pt/ul/fc/css/JavaFX/View/client.fxml";
                case "Courier" -> "/pt/ul/fc/css/JavaFX/View/courier.fxml";
                case "Admin" -> "/pt/ul/fc/css/JavaFX/View/admin.fxml";
                default -> "/pt/ul/fc/css/JavaFX/View/init.fxml";
            };
            UtilController.switchScene(stage, view, "TascaEats", model);
        } else {
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/init.fxml", "TascaEats Login", model);
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
        if (model.getCurrentUser() != null) {
            tfUser.setText(model.getCurrentUser().getName());
            pf.setText(model.getCurrentUser().getPassword());
            cbUserType.setVisible(false);
            btnDelete.setVisible(true);
            btnRegister.setText("Guardar Alterações");
        }
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}
