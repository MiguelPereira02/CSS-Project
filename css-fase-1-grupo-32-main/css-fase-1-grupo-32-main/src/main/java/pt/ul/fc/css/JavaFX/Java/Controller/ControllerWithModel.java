package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.stage.Stage;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;

public interface ControllerWithModel {
    void initModel(Stage stage, DataModel model);
    Stage getStage();
    void setStage(Stage stage);
}
