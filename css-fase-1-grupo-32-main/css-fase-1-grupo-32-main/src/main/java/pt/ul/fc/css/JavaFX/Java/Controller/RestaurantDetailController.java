package pt.ul.fc.css.JavaFX.Java.Controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import pt.ul.fc.css.JavaFX.Java.Models.DataModel;
import pt.ul.fc.css.JavaFX.Java.api.ApiClient;
import pt.ul.fc.css.tascaeats.grpc.OrderStatus;
import pt.ul.fc.css.tascaeats.grpc.RestaurantResponse;
import pt.ul.fc.css.tascaeats.grpc.SubOrderResponse;

public class RestaurantDetailController implements ControllerWithModel {
    private Stage stage;
    private DataModel model;
    private long restaurantId;

    @FXML private Label lbName;
    @FXML private Label lbNif;
    @FXML private Label lbCity;
    @FXML private Label lbStreet;
    @FXML private Label lbState;
    @FXML private Label lbCuisine;
    @FXML private Label lbMenu;
    @FXML private Label lbMenuId;
    @FXML private Label lbAvgPrice;
    @FXML private Label errorLabel;

    @FXML private TableView<SubOrderResponse> subOrdersTable;
    @FXML private TableColumn<SubOrderResponse, String> colId;
    @FXML private TableColumn<SubOrderResponse, String> colClient;
    @FXML private TableColumn<SubOrderResponse, String> colPrice;
    @FXML private TableColumn<SubOrderResponse, String> colStatus;

    @FXML private ComboBox<OrderStatus> cmbNewStatus;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        colClient.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClientName()));
        colPrice.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f €", data.getValue().getPrice())));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().name()));

        cmbNewStatus.getItems().setAll(OrderStatus.values());
        cmbNewStatus.getSelectionModel().select(OrderStatus.ORDER_STATUS_UNSPECIFIED);
    }

    @FXML
    public void openMenuLabel(MouseEvent event) {
        openMenu(null);
    }

    @FXML
    public void openMenu(ActionEvent event) {
        try {
            RestaurantResponse restaurant = ApiClient.getAdminRestaurant(restaurantId);
            if (stage == null) stage = (Stage) lbName.getScene().getWindow();
            if (restaurant.hasMenuId() && restaurant.getMenuId() > 0) {
                model.setCurrentMenuId(restaurant.getMenuId());
                UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/products.fxml", "Menu Products", model);
            } else {
                UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/menu_create.fxml", "Create Menu", model);
            }
        } catch (Exception e) {
            errorLabel.setText("Erro ao navegar para o menu: " + e.getMessage());
        }
    }

    @FXML
    public void updateSubOrderStatus(ActionEvent event) {
        SubOrderResponse selected = subOrdersTable.getSelectionModel().getSelectedItem();
        OrderStatus newStatus = cmbNewStatus.getValue();

        if (selected == null) {
            errorLabel.setText("Selecione uma sub-encomenda da tabela.");
            return;
        }
        if (newStatus == OrderStatus.ORDER_STATUS_UNSPECIFIED) {
            errorLabel.setText("Selecione um estado válido.");
            return;
        }

        try {
            ApiClient.updateSubOrderStatus(selected.getId(), newStatus);
            refreshSubOrders(null);
            errorLabel.setText("Estado atualizado com sucesso!");
        } catch (Exception e) {
            errorLabel.setText("Erro ao atualizar estado: " + e.getMessage());
        }
    }

    @FXML
    public void refreshSubOrders(ActionEvent event) {
        try {
            var resp = ApiClient.getRestaurantSubOrders(restaurantId);
            subOrdersTable.setItems(FXCollections.observableArrayList(resp.getSubOrdersList()));
            errorLabel.setText("");
        } catch (Exception e) {
            errorLabel.setText("Erro ao atualizar sub-encomendas: " + e.getMessage());
        }
    }

    @FXML
    public void editRestaurant(ActionEvent event) {
        try {
            if (stage == null) stage = (Stage) lbName.getScene().getWindow();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/restaurant_edit.fxml", "Edit Restaurant", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao abrir edição: " + e.getMessage());
        }
    }

    @FXML
    public void deleteRestaurant(ActionEvent event) {
        try {
            ApiClient.deleteRestaurant(restaurantId);
            back(null);
        } catch (Exception e) {
            errorLabel.setText("Erro ao apagar restaurante: " + e.getMessage());
        }
    }

    @FXML
    public void assignMenuById(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Associar Menu por ID");
        dialog.setHeaderText("Introduza o ID do Menu que deseja associar:");
        dialog.setContentText("Menu ID:");

        dialog.showAndWait().ifPresent(idStr -> {
            try {
                long menuId = Long.parseLong(idStr);
                ApiClient.attachMenuToRestaurant(menuId, restaurantId);
                loadRestaurantData();
                errorLabel.setText("Menu associado com sucesso!");
            } catch (NumberFormatException e) {
                errorLabel.setText("O ID do menu deve ser um número.");
            } catch (Exception e) {
                errorLabel.setText("Erro ao associar menu: " + e.getMessage());
            }
        });
    }

    @FXML
    public void createNewMenu(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Criar Novo Menu");
        dialog.setHeaderText("Introduza o nome para o novo menu:");
        dialog.setContentText("Nome:");

        dialog.showAndWait().ifPresent(name -> {
            if (name.trim().isEmpty()) return;
            try {
                var menu = ApiClient.createMenu(name.trim(), restaurantId);
                ApiClient.attachMenuToRestaurant(menu.getId(), restaurantId);
                loadRestaurantData();
                errorLabel.setText("Menu criado e associado com sucesso!");
            } catch (Exception e) {
                errorLabel.setText("Erro ao criar menu: " + e.getMessage());
            }
        });
    }

    @FXML
    public void editMenuName(ActionEvent event) {
        try {
            RestaurantResponse r = ApiClient.getAdminRestaurant(restaurantId);
            if (!r.hasMenuId() || r.getMenuId() <= 0) {
                errorLabel.setText("Este restaurante não tem um menu associado.");
                return;
            }

            TextInputDialog dialog = new TextInputDialog(r.getMenuName());
            dialog.setTitle("Editar Nome do Menu");
            dialog.setHeaderText("Introduza o novo nome para o menu:");
            dialog.setContentText("Nome:");

            dialog.showAndWait().ifPresent(newName -> {
                if (newName.trim().isEmpty()) return;
                try {
                    ApiClient.updateMenuName(r.getMenuId(), newName.trim());
                    loadRestaurantData();
                    errorLabel.setText("Nome do menu atualizado!");
                } catch (Exception e) {
                    errorLabel.setText("Erro ao atualizar nome: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            errorLabel.setText("Erro ao obter dados do restaurante: " + e.getMessage());
        }
    }

    @FXML
    public void deleteMenu(ActionEvent event) {
        try {
            RestaurantResponse r = ApiClient.getAdminRestaurant(restaurantId);
            if (!r.hasMenuId() || r.getMenuId() <= 0) {
                errorLabel.setText("Este restaurante não tem um menu associado.");
                return;
            }

            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmar Eliminação");
            alert.setHeaderText("Tem a certeza que deseja apagar o menu: " + r.getMenuName() + "?");
            alert.setContentText("Esta ação não pode ser desfeita.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        ApiClient.deleteMenu(r.getMenuId());
                        loadRestaurantData();
                        errorLabel.setText("Menu apagado com sucesso!");
                    } catch (Exception e) {
                        errorLabel.setText("Erro ao apagar menu: " + e.getMessage());
                    }
                }
            });
        } catch (Exception e) {
            errorLabel.setText("Erro ao obter dados do restaurante: " + e.getMessage());
        }
    }

    @FXML
    public void back(ActionEvent event) {
        try {
            if (stage == null) stage = (Stage) lbName.getScene().getWindow();
            UtilController.switchScene(stage, "/pt/ul/fc/css/JavaFX/View/admin.fxml", "Admin Dashboard", model);
        } catch (Exception e) {
            errorLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    @Override
    public void initModel(Stage stage, DataModel model) {
        this.stage = stage;
        this.model = model;
        this.restaurantId = model.getCurrentRestaurantId();
        loadRestaurantData();
        refreshSubOrders(null);
    }

    private void loadRestaurantData() {
        try {
            RestaurantResponse r = ApiClient.getAdminRestaurant(restaurantId);
            lbName.setText(r.getName());
            lbNif.setText(r.getNif());
            lbCity.setText(r.getCity());
            lbStreet.setText(r.getStreet());
            lbState.setText(r.getOpen() ? "Aberto" : "Fechado");
            lbCuisine.setText(r.hasCuisineType() ? r.getCuisineType().name() : "N/A");
            
            if (r.hasMenuName() && !r.getMenuName().trim().isEmpty()) {
                lbMenu.setText(r.getMenuName());
            } else {
                lbMenu.setText("Sem Menu");
            }

            if (r.hasMenuId() && r.getMenuId() > 0) {
                lbMenuId.setText(String.valueOf(r.getMenuId()));
            } else {
                lbMenuId.setText("N/A");
            }
            
            lbAvgPrice.setText(String.format("%.2f €", r.getAveragePrice()));
        } catch (Exception e) {
            errorLabel.setText("Erro ao carregar dados: " + e.getMessage());
        }
    }

    @FXML
    public void manualRefresh(ActionEvent event) {
        loadRestaurantData();
        refreshSubOrders(null);
        errorLabel.setText("Dados atualizados.");
    }

    @Override
    public Stage getStage() { return stage; }

    @Override
    public void setStage(Stage stage) { this.stage = stage; }
}