package com.example.ItogEntity.server;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class EntitiesController {

    @FXML private TableView<Entities> tableView;
    @FXML private TableColumn<Entities, UUID> idColumn;
    @FXML private TableColumn<Entities, String> nameColumn;
    @FXML private TableColumn<Entities, String> descriptionColumn;
    @FXML private TableColumn<Entities, LocalDateTime> createdAtColumn;
    @FXML private TableColumn<Entities, LocalDateTime> updatedAtColumn;

    @FXML private TextField searchField;
    @FXML private Label pageLabel;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private ComboBox<String> filterCombo;

    private final EntitiesRepository entitiesRepository;
    private final ApplicationContext applicationContext;
    private final ObservableList<Entities> items = FXCollections.observableArrayList();

    private int currentPage = 0;
    private final int pageSize = 10;
    private int totalPages = 0;
    private String currentSearch = "";
    private String currentFilter = "Все";

    public EntitiesController(EntitiesRepository entitiesRepository,
                              ApplicationContext applicationContext) {
        this.entitiesRepository = entitiesRepository;
        this.applicationContext = applicationContext;
    }

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        updatedAtColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAt"));

        tableView.setItems(items);

        // Фильтр
        filterCombo.setItems(FXCollections.observableArrayList("Все", "С описанием", "Без описания"));
        filterCombo.setValue("Все");
        filterCombo.setOnAction(e -> {
            currentFilter = filterCombo.getValue();
            currentPage = 0;
            loadPage();
        });

        // Поиск (с задержкой, чтобы не дёргать БД на каждый символ)
        searchField.textProperty().addListener((obs, oldV, newV) -> {
            currentSearch = newV == null ? "" : newV.trim();
            currentPage = 0;
            loadPage();
        });

        // Сортировка по клику на колонку
        tableView.getSortOrder().addListener((javafx.collections.ListChangeListener<TableColumn<Entities, ?>>) c -> {
            currentPage = 0;
            loadPage();
        });

        loadPage();
    }

    @FXML
    private void onPrevPage() {
        if (currentPage > 0) {
            currentPage--;
            loadPage();
        }
    }

    @FXML
    private void onNextPage() {
        if (currentPage < totalPages - 1) {
            currentPage++;
            loadPage();
        }
    }

    @FXML
    private void onRefresh() {
        loadPage();
    }

    @FXML
    private void onCreate() {
        openForm(null);
    }

    @FXML
    private void onEdit() {
        Entities selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите запись для изменения");
            return;
        }
        Entities fresh = entitiesRepository.findById(selected.getId()).orElse(selected);
        openForm(fresh);
    }

    @FXML
    private void onDelete() {
        Entities selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Выберите запись для удаления");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Удаление");
        confirm.setHeaderText(null);
        confirm.setContentText("Удалить запись «" + selected.getName() + "»?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        try {
            entitiesRepository.deleteById(selected.getId());
            loadPage();
        } catch (Exception e) {
            showWarning("Не удалось удалить: " + e.getMessage());
        }
    }

    private void openForm(Entities entity) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/entity-form.fxml"));
            loader.setControllerFactory(applicationContext::getBean);
            Parent root = loader.load();
            EntityFormController formController = loader.getController();
            formController.initData(entity);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(entity == null ? "Создание записи" : "Изменение записи");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (formController.isSaved()) {
                loadPage();
            }
        } catch (IOException e) {
            showWarning("Не удалось открыть форму: " + e.getMessage());
        }
    }

    /** Загружает текущую страницу с учётом поиска, фильтра и сортировки */
    private void loadPage() {
        Pageable pageable = PageRequest.of(currentPage, pageSize, buildSort());
        Page<Entities> page;

        if (currentSearch.isEmpty()) {
            page = entitiesRepository.findAll(pageable);
        } else {
            page = entitiesRepository.search(currentSearch, pageable);
        }

        // Фильтр по описанию — применяем к результату
        List<Entities> filtered = page.getContent().stream()
                .filter(e -> switch (currentFilter) {
                    case "С описанием" -> e.getDescription() != null && !e.getDescription().isBlank();
                    case "Без описания" -> e.getDescription() == null || e.getDescription().isBlank();
                    default -> true;
                })
                .toList();

        items.setAll(filtered);
        totalPages = page.getTotalPages();
        updatePageControls();
    }

    private Sort buildSort() {
        if (tableView.getSortOrder().isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        TableColumn<Entities, ?> col = tableView.getSortOrder().get(0);
        String property = col.getId().replace("Column", "");
        Sort.Direction dir = col.getSortType() == TableColumn.SortType.DESCENDING
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        return Sort.by(dir, property);
    }

    private void updatePageControls() {
        pageLabel.setText("Страница " + (currentPage + 1) + " из " + Math.max(totalPages, 1));
        prevButton.setDisable(currentPage == 0);
        nextButton.setDisable(currentPage >= totalPages - 1);
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Внимание");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}