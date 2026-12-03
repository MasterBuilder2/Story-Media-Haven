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
import javafx.stage.Stage;
import java.util.*;

public class SubmitMediaPanel extends StackPane {
    // FR 3.1.9: screen where a verified publisher submits a book or movie for admin review
    private static final String NAVY = "#233044";
    private static final String BEIGE = "#F2F3ED";
    private static final String DARK_TEXT = "#333333";

    private final ToggleButton bookToggle = new ToggleButton("Book");
    private final ToggleButton movieToggle = new ToggleButton("Movie");
    private final TextField titleField = new TextField();
    private final Label creatorLabel = new Label("Author");
    private final TextField creatorField = new TextField();
    private final TextField yearField = new TextField();
    private final TextArea synopsisArea = new TextArea();
    private final Label synopsisCount = new Label("0 / 500");
    private final Button submitButton = new Button("Submit for review");

    // beige message box, used for errors and for the success message
    private final HBox messageBox = new HBox(12);
    private final Label messageMark = new Label("!");
    private final Label messageHeading = new Label();
    private final Label messageDetail = new Label();


    //constructor
    public SubmitMediaPanel() {
        setStyle("-fx-background-color: white;");
        setPadding(new Insets(32));

        VBox form = new VBox();
        form.setMaxWidth(460);
        form.setAlignment(Pos.TOP_LEFT);

        Label heading = new Label("Submit a title");
        heading.setFont(Font.font("System", FontWeight.BOLD, 26));
        heading.setTextFill(Color.web(NAVY));

        Label subheading = new Label("Your request goes to an admin for review before it appears in the catalog.");
        subheading.setWrapText(true);
        subheading.setTextFill(Color.web(DARK_TEXT));

        buildToggle();
        buildMessageBox();

        titleField.setPromptText("Title");
        creatorField.setPromptText("Full name");
        yearField.setPromptText("YYYY");
        yearField.setMaxWidth(120);
        synopsisArea.setPromptText("100-500 characters");
        synopsisArea.setWrapText(true);
        synopsisArea.setPrefRowCount(5);
        synopsisCount.setTextFill(Color.web(DARK_TEXT));
        styleFieldLabel(creatorLabel);

        // live character counter under the synopsis
        synopsisArea.textProperty().addListener((obs, oldText, newText) ->
                synopsisCount.setText(newText.trim().length() + " / 500"));

        submitButton.setMaxWidth(Double.MAX_VALUE);
        submitButton.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-padding: 10; -fx-background-radius: 6;");
        submitButton.setOnAction(e -> handleSubmit());

        form.getChildren().addAll(
                heading, spacer(4), subheading, spacer(20),
                new HBox(bookToggle, movieToggle), spacer(16),
                messageBox,
                fieldLabel("Title"), titleField, spacer(12),
                creatorLabel, creatorField, spacer(12),
                fieldLabel("Release year"), yearField, spacer(12),
                fieldLabel("Synopsis"), synopsisArea, synopsisCount, spacer(20),
                submitButton);

        getChildren().add(form);
    }

    private void handleSubmit() {
        hideMessage();
        Publisher publisher = AccountSession.getSINGLETON().getAsPublisher();

        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                publisher, bookToggle.isSelected(), titleField.getText(), creatorField.getText(),
                yearField.getText(), synopsisArea.getText());

        if (errors.isEmpty()) {
            //main flow
            showMessage("✓", "Request submitted", SubmissionPortal.SUBMITTED);
            clearForm();
            return;
        }
        if (errors.contains(SubmissionPortal.NOT_VERIFIED)) {
            //Alternative flow: publisher status verification fails
            showMessage("!", "We couldn't verify your publisher account",
                    "Log in again to keep submitting your title.");
            return;
        }
        if (errors.contains(SubmissionPortal.DUPLICATE_TITLE)) {
            //Alternative flow: duplicate title detected
            showMessage("!", "This title already exists", SubmissionPortal.DUPLICATE_TITLE);
            return;
        }
        //Alternative flow: invalid metadata
        showMessage("!", "Invalid information", String.join("\n", errors));
    }

    // Book/Movie switch; the creator label follows the selection
    private void buildToggle() {
        ToggleGroup group = new ToggleGroup();
        bookToggle.setToggleGroup(group);
        movieToggle.setToggleGroup(group);
        bookToggle.setSelected(true);

        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true);   // always keep one option selected
                return;
            }
            creatorLabel.setText(newToggle == bookToggle ? "Author" : "Director");
            styleToggles();
        });
        styleToggles();
    }

    private void styleToggles() {
        for (ToggleButton toggle : new ToggleButton[]{bookToggle, movieToggle}) {
            if (toggle.isSelected()) {
                toggle.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white; -fx-pref-width: 90;");
            } else {
                toggle.setStyle("-fx-background-color: " + BEIGE + "; -fx-text-fill: " + DARK_TEXT + "; -fx-pref-width: 90;");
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
        titleField.clear();
        creatorField.clear();
        yearField.clear();
        synopsisArea.clear();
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

    //temporary until Main is built: opens this screen with a fake verified publisher logged in
    /*public static void main(String[] args) {
        Application.launch(TestLauncher.class, args);
    }

    public static class TestLauncher extends Application {
        @Override
        public void start(Stage stage) {
            Publisher testPublisher = new Publisher("demo_publisher", "demo@example.com", "password123", "Demo Press");
            testPublisher.setVerificationStatus(true);
            AccountSession.getSINGLETON().setCurrentAccount(testPublisher);

            stage.setTitle("Story Media Haven - Submit a title");
            stage.setScene(new Scene(new SubmitMediaPanel(), 600, 800));
            stage.show();
        }
    }*/

}
