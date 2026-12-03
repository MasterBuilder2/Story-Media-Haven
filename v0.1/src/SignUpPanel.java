import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;import java.util.*;

// FR 3.1.5: screen where a new reader or publisher creates an account
public class SignUpPanel extends StackPane {
    private static final String NAVY = "#233044";
    private static final String BEIGE = "#F2F3ED";
    private static final String DARK_TEXT = "#333333";
    private static final String COMPANY_REQUIRED = "Company name is required.";

    private final ToggleButton readerToggle = new ToggleButton("Reader");
    private final ToggleButton publisherToggle = new ToggleButton("Publisher");
    private final TextField usernameField = new TextField();
    private final TextField emailField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label companyLabel = new Label("Company name");
    private final TextField companyField = new TextField();
    private final Button createButton = new Button("Create account");

    // beige message box, used for errors and for the success message
    private final HBox messageBox = new HBox(12);
    private final Label messageMark = new Label("!");
    private final Label messageHeading = new Label();
    private final Label messageDetail = new Label();

    public SignUpPanel() {
        setStyle("-fx-background-color: white;");
        setPadding(new Insets(32));

        VBox form = new VBox();
        form.setMaxWidth(420);
        form.setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("Create an account");
        heading.setFont(Font.font("System", FontWeight.BOLD, 26));
        heading.setTextFill(Color.web(NAVY));

        Label subheading = new Label("Readers rate and review titles. Publishers submit new titles for review.");
        subheading.setWrapText(true);
        subheading.setTextFill(Color.web(DARK_TEXT));

        buildToggle();
        buildMessageBox();

        usernameField.setPromptText("Username");
        emailField.setPromptText("name@example.com");
        passwordField.setPromptText("Up to 72 characters");
        companyField.setPromptText("Company or studio name");
        styleFieldLabel(companyLabel);
        showCompanyField(false);

        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;");
        createButton.setOnAction(e -> handleSignUp());
        passwordField.setOnAction(e -> handleSignUp());   // Enter in the password box also submits

        Hyperlink loginLink = new Hyperlink("Already have an account? Log in");
        loginLink.setOnAction(e -> Main.showLogin());

        form.getChildren().addAll(
                heading, spacer(4), subheading, spacer(20),
                new HBox(readerToggle, publisherToggle), spacer(16),
                messageBox,
                fieldLabel("Username"), usernameField, spacer(12),
                fieldLabel("Email"), emailField, spacer(12),
                fieldLabel("Password"), passwordField, spacer(12),
                companyLabel, companyField, spacer(20),
                createButton,loginLink);

        getChildren().add(form);
    }

    private void handleSignUp() {
        hideMessage();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        boolean isPublisher = publisherToggle.isSelected();

        AuthenticationSystem auth = AuthenticationSystem.getSingleton();
        ArrayList<String> errors = auth.validateSignUp(username, email, password);
        if (isPublisher && !MetadataValidator.isFilled(companyField.getText())) {
            errors.add(COMPANY_REQUIRED);
        }
        if (!errors.isEmpty()) {
            showMessage("!", "Invalid information", String.join("\n", errors));
            return;
        }

        Account account;
        if (isPublisher) {
            account = new Publisher(username, email, password, companyField.getText().trim());
        } else {
            account = new User(username, email, password);
        }

        if (!auth.signUp(account)) {
            showMessage("!", "Username taken", AuthenticationSystem.USERNAME_TAKEN);
            return;
        }

        if (isPublisher) {
            showMessage("✓", "Account created",
                    "You can now log in. An administrator must verify your publisher account before you can submit titles.");
        } else {
            showMessage("✓", "Account created", "You can now log in.");
        }
        clearForm();
    }

    // Reader/Publisher switch; the company field only shows for publishers
    private void buildToggle() {
        ToggleGroup group = new ToggleGroup();
        readerToggle.setToggleGroup(group);
        publisherToggle.setToggleGroup(group);
        readerToggle.setSelected(true);

        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);   // always keep one option selected
                return;
            }
            showCompanyField(newToggle == publisherToggle);
            styleToggles();
        });
        styleToggles();
    }

    private void showCompanyField(boolean show) {
        companyLabel.setVisible(show);
        companyLabel.setManaged(show);
        companyField.setVisible(show);
        companyField.setManaged(show);
    }

    private void styleToggles() {
        for (ToggleButton toggle : new ToggleButton[]{readerToggle, publisherToggle}) {
            if (toggle.isSelected()) {
                toggle.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white; -fx-pref-width: 100;");
            } else {
                toggle.setStyle("-fx-background-color: " + BEIGE + "; -fx-text-fill: " + DARK_TEXT + "; -fx-pref-width: 100;");
            }
        }
    }

    private void buildMessageBox() {
        Circle circle = new Circle(12, Color.web(NAVY));
        messageMark.setTextFill(Color.WHITE);
        messageMark.setFont(Font.font("System", FontWeight.BOLD, 14));
        StackPane icon = new StackPane(circle, messageMark);

        messageHeading.setFont(Font.font("System", FontWeight.BOLD, 14));
        messageHeading.setTextFill(Color.web(DARK_TEXT));
        messageDetail.setWrapText(true);
        messageDetail.setTextFill(Color.web(DARK_TEXT));

        VBox text = new VBox(2, messageHeading, messageDetail);
        HBox.setHgrow(text, Priority.ALWAYS);

        messageBox.getChildren().addAll(icon, text);
        messageBox.setAlignment(Pos.TOP_LEFT);
        messageBox.setPadding(new Insets(12));
        messageBox.setStyle("-fx-background-color: " + BEIGE + "; -fx-background-radius: 8;");
        VBox.setMargin(messageBox, new Insets(0, 0, 16, 0));
        hideMessage();
    }

    private void showMessage(String mark, String heading, String detail) {
        messageMark.setText(mark);
        messageHeading.setText(heading);
        messageDetail.setText(detail);
        messageBox.setVisible(true);
        messageBox.setManaged(true);
    }

    private void hideMessage() {
        messageBox.setVisible(false);
        messageBox.setManaged(false);
    }

    private void clearForm() {
        usernameField.clear();
        emailField.clear();
        passwordField.clear();
        companyField.clear();
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        styleFieldLabel(label);
        return label;
    }

    private void styleFieldLabel(Label label) {
        label.setFont(Font.font("System", FontWeight.BOLD, 13));
        label.setTextFill(Color.web(DARK_TEXT));
        label.setPadding(new Insets(0, 0, 4, 0));
    }

    private Region spacer(double height) {
        Region region = new Region();
        region.setMinHeight(height);
        region.setPrefHeight(height);
        return region;
    }

    //temporary until Main is built: opens this screen on its own
   /* public static void main(String[] args) {
        Application.launch(TestLauncher.class, args);
    }

    public static class TestLauncher extends Application {
        @Override
        public void start(Stage stage) {
            // an existing account, so the "username taken" message can be tested
            AuthenticationSystem.getSingleton().signUp(new User("reader", "reader@example.com", "password123"));

            stage.setTitle("Story Media Haven - Sign up");
            stage.setScene(new Scene(new SignUpPanel(), 600, 760));
            stage.show();
        }
    }*/

}
