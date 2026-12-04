package com.campushub.presentation.controllers;

import com.campushub.presentation.navigation.AppContext;
import com.campushub.presentation.util.AppIcons;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Login screen. Credentials are checked against the {@code users} table (PBKDF2 password hashes); suspended
 * accounts are refused.
 */
public class LoginController {

    private final AppContext ctx;

    @FXML private TextField idField;
    @FXML private PasswordField passwordField;
    @FXML private CheckBox rememberCheck;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    @FXML private Label idError;
    @FXML private Label passwordError;
    @FXML private Label forgotLabel;
    @FXML private javafx.scene.layout.StackPane brandMark;

    public LoginController(AppContext ctx) {
        this.ctx = ctx;
    }

    @FXML
    private void initialize() {
        brandMark.getChildren().setAll(AppIcons.logoLight(52));
        idField.setText(ctx.rememberedId());
        rememberCheck.setSelected(!ctx.rememberedId().isEmpty());
        loginButton.setOnAction(e -> attemptLogin());
        forgotLabel.setOnMouseClicked(e -> {
            errorLabel.setText("To reset your password, please ask a CampusHub administrator.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        });
        forgotLabel.setCursor(javafx.scene.Cursor.HAND);
        idField.textProperty().addListener((obs, o, n) -> hide(idError, idField));
        passwordField.textProperty().addListener((obs, o, n) -> hide(passwordError, passwordField));
    }

    private void attemptLogin() {
        boolean ok = true;
        if (idField.getText() == null || idField.getText().isBlank()) {
            show(idError, idField, "Please enter your email or university ID.");
            ok = false;
        }
        if (passwordField.getText() == null || passwordField.getText().isEmpty()) {
            show(passwordError, passwordField, "Please enter your password.");
            ok = false;
        }
        if (!ok) {
            errorLabel.setText("Please correct the highlighted fields.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            return;
        }
        var result = ctx.login(idField.getText(), passwordField.getText());
        if (!result.isOk()) {
            errorLabel.setText(result.error());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            passwordField.clear();
            return;
        }
        ctx.setRememberedId(rememberCheck.isSelected() ? idField.getText().trim() : "");
    }

    private void show(Label label, javafx.scene.Node input, String message) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (!input.getStyleClass().contains("input-error")) {
            input.getStyleClass().add("input-error");
        }
    }

    private void hide(Label label, javafx.scene.Node input) {
        label.setVisible(false);
        label.setManaged(false);
        input.getStyleClass().remove("input-error");
        if (!idError.isVisible() && !passwordError.isVisible()) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }
}
