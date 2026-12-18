package com.example.ItogEntity.server;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class EntityFormController {

    @FXML private TextField nameField;
    @FXML private TextArea descriptionField;
    @FXML private Label errorLabel;

    private final EntitiesRepository repository;
    private UUID editingId;
    private boolean saved = false;

    public EntityFormController(EntitiesRepository repository) {
        this.repository = repository;
    }

    public void initData(Entities entity) {
        if (entity == null) {
            editingId = null;
            nameField.clear();
            descriptionField.clear();
        } else {
            editingId = entity.getId();
            nameField.setText(entity.getName());
            descriptionField.setText(
                    entity.getDescription() == null ? "" : entity.getDescription());
        }
        errorLabel.setText("");
    }

    public boolean isSaved() { return saved; }

    /** Логика сохранения без UI — тестируется без JavaFX */
    boolean saveEntity() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String description = descriptionField.getText() == null
                ? "" : descriptionField.getText().trim();

        if (name.length() < 3 || name.length() > 50) {
            errorLabel.setText("Название: от 3 до 50 символов");
            return false;
        }
        if (description.length() > 255) {
            errorLabel.setText("Описание: не более 255 символов");
            return false;
        }

        Entities entity = (editingId == null)
                ? new Entities()
                : repository.findById(editingId)
                .orElseThrow(() -> new IllegalStateException(
                        "Запись не найдена: " + editingId));

        entity.setName(name);
        entity.setDescription(description.isEmpty() ? null : description);
        repository.save(entity);
        return true;
    }

    @FXML
    private void onSave() {
        if (saveEntity()) {
            saved = true;
            close();
        }
    }

    @FXML
    private void onCancel() {
        saved = false;
        close();
    }

    private void close() {
        ((Stage) nameField.getScene().getWindow()).close();
    }
}