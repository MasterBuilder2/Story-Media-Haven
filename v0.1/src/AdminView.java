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


public class AdminView extends StackPane{
    private static final String NAVY = "#233044";
    private static final String BEIGE = "#F2F3ED";
    private static final String DARK_TEXT = "#333333";

    // Pending requests tab
    private final ListView<Media> pendingList = new ListView<>();
    private final Button approveButton = new Button("Approve and Submit");
    private final Button rejectButton = new Button("Reject");

    // Catalog tab
    private final ListView<Media> catalogList = new ListView<>();
    private final ListView<Review> reviewList = new ListView<>();
    private final Button deleteButton = new Button("Delete");
    private final Button removeReviewButton = new Button("Remove Review");

    // Add media tab
    private final ToggleButton bookToggle = new ToggleButton("Book");
    private final ToggleButton movieToggle = new ToggleButton("Movie");
    private final TextField titleField = new TextField();
    private final Label creatorLabel = new Label("Author");
    private final TextField creatorField = new TextField();
    private final TextField yearField = new TextField();
    private final TextArea synopsisArea = new TextArea();
    private final Button submitButton = new Button("Submit");

    // beige message box shared by all tabs
    private final HBox messageBox = new HBox(12);
    private final Label messageMark = new Label("!");
    private final Label messageHeading = new Label();
    private final Label messageDetail = new Label();

    private final TabPane tabs = new TabPane();

    public AdminView() {
        setStyle("-fx-background-color: white;");
        setPadding(new Insets(24));

        Label heading = new Label("Administrator panel");
        heading.setFont(Font.font("System", FontWeight.BOLD, 26));
        heading.setTextFill(Color.web(NAVY));

        buildMessageBox();

        tabs.getTabs().addAll(
                new Tab("Pending requests", buildPendingTab()),
                new Tab("Catalog", buildCatalogTab()),
                new Tab("Add media", buildAddMediaTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox page = new VBox(16, heading, messageBox, tabs);
        getChildren().add(page);

        // only administrators use this screen
        if (!(AccountSession.getSINGLETON().getCurrentAccount() instanceof Admin)) {
            showMessage("!", "Administrators only", "Log in with an administrator account to use this screen.");
            tabs.setDisable(true);
            return;
        }
        refreshLists();
    }

    //Pending requests tab (FR 3.1.7)

    private VBox buildPendingTab() {
        pendingList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                setText(empty || media == null ? null : describe(media));
            }
        });
        pendingList.setPlaceholder(new Label("No pending requests."));

        stylePrimary(approveButton);
        styleSecondary(rejectButton);
        approveButton.setOnAction(e -> handleApprove());
        rejectButton.setOnAction(e -> handleReject());

        HBox buttons = new HBox(10, approveButton, rejectButton);
        VBox tab = new VBox(12, sectionLabel("Requests waiting for review"), pendingList, buttons);
        VBox.setVgrow(pendingList, Priority.ALWAYS);
        tab.setPadding(new Insets(16));
        return tab;
    }

    private void handleApprove() {
        hideMessage();
        Media selected = pendingList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("!", "Select a title first", "Choose a pending request from the list.");
            return;
        }
        if (AdminPanel.getSingleton().approveRequest(selected.getGlobal_ID())) {
            showMessage("✓", "Approved", "\"" + selected.getTitle() + "\" was added to the catalog and is now searchable.");
        } else {
            showMessage("!", "Couldn't approve", "This request is no longer in the queue.");
        }
        refreshLists();
    }

    private void handleReject() {
        hideMessage();
        Media selected = pendingList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("!", "Select a title first", "Choose a pending request from the list.");
            return;
        }
        if (AdminPanel.getSingleton().rejectRequest(selected.getGlobal_ID())) {
            showMessage("✓", "Rejected", "\"" + selected.getTitle() + "\" was removed from the queue.");
        } else {
            showMessage("!", "Couldn't reject", "This request is no longer in the queue.");
        }
        refreshLists();
    }

    // Catalog tab (FR 3.1.8 and FR 3.1.12)

    private VBox buildCatalogTab() {
        catalogList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Media media, boolean empty) {
                super.updateItem(media, empty);
                setText(empty || media == null ? null : describe(media));
            }
        });
        catalogList.setPlaceholder(new Label("The catalog is empty."));
        // show the selected title's reviews underneath
        catalogList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldMedia, newMedia) -> showReviewsOf(newMedia));

        reviewList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Review review, boolean empty) {
                super.updateItem(review, empty);
                setText(empty || review == null ? null : describe(review));
            }
        });
        reviewList.setPlaceholder(new Label("Select a title to see its reviews."));
        reviewList.setPrefHeight(160);

        styleSecondary(deleteButton);
        styleSecondary(removeReviewButton);
        deleteButton.setOnAction(e -> handleDelete());
        removeReviewButton.setOnAction(e -> handleRemoveReview());

        VBox tab = new VBox(12,
                sectionLabel("Titles in the catalog"), catalogList, deleteButton,
                sectionLabel("Reviews for the selected title"), reviewList, removeReviewButton);
        VBox.setVgrow(catalogList, Priority.ALWAYS);
        tab.setPadding(new Insets(16));
        return tab;
    }

    private void handleDelete() {
        hideMessage();
        Media selected = catalogList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("!", "Select a title first", "Choose a title from the catalog.");
            return;
        }
        // ask before deleting, because it can't be undone
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + selected.getTitle() + "\" from the catalog?");
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) {
            return;
        }
        if (AdminPanel.getSingleton().removeMedia(selected.getGlobal_ID())) {
            showMessage("✓", "Title deleted", "\"" + selected.getTitle() + "\" is no longer accessible to users.");
        } else {
            showMessage("!", "Couldn't delete", "This title is no longer in the catalog.");
        }
        refreshLists();
    }

    private void handleRemoveReview() {
        hideMessage();
        Media media = catalogList.getSelectionModel().getSelectedItem();
        Review review = reviewList.getSelectionModel().getSelectedItem();
        if (media == null || review == null) {
            showMessage("!", "Select a review first", "Choose a title, then one of its reviews.");
            return;
        }
        if (AdminPanel.getSingleton().removeReview(media, review)) {
            //FR 3.1.12 criterion 6: confirmation message
            showMessage("✓", "Review removed", "The review has been removed.");
        } else {
            showMessage("!", "Couldn't remove review", "This review no longer exists.");
        }
        showReviewsOf(media);
        catalogList.refresh();   // the average rating may have changed
    }

    private void showReviewsOf(Media media) {
        reviewList.getItems().clear();
        if (media != null) {
            reviewList.getItems().addAll(media.getReviewList());
        }
    }

    //Add media tab (FR 3.1.7)

    private VBox buildAddMediaTab() {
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

        titleField.setPromptText("Title");
        creatorField.setPromptText("Full name");
        yearField.setPromptText("YYYY");
        yearField.setMaxWidth(120);
        synopsisArea.setPromptText("100-500 characters");
        synopsisArea.setWrapText(true);
        synopsisArea.setPrefRowCount(5);
        styleFieldLabel(creatorLabel);

        stylePrimary(submitButton);
        submitButton.setOnAction(e -> handleAddMedia());

        VBox tab = new VBox(8,
                new HBox(bookToggle, movieToggle),
                fieldLabel("Title"), titleField,
                creatorLabel, creatorField,
                fieldLabel("Release year"), yearField,
                fieldLabel("Synopsis"), synopsisArea,
                submitButton);
        tab.setPadding(new Insets(16));
        tab.setMaxWidth(520);
        return tab;
    }

    private void handleAddMedia() {
        hideMessage();
        String title = titleField.getText();
        String creator = creatorField.getText();
        String year = yearField.getText();
        String synopsis = synopsisArea.getText();

        ArrayList<String> errors = MetadataValidator.validate(title, creator, year, synopsis);
        if (!errors.isEmpty()) {
            showMessage("!", "Invalid information", String.join("\n", errors));
            return;
        }
        if (!AdminPanel.getSingleton().validateUniqueTitle(title)) {
            showMessage("!", "This title already exists", SubmissionPortal.DUPLICATE_TITLE);
            return;
        }

        Date releaseDate = new Date(1, 1, Integer.parseInt(year.trim()));
        Media media;
        if (bookToggle.isSelected()) {
            media = new Book(title.trim(), releaseDate, synopsis.trim(), creator.trim(), "", 0);
        } else {
            media = new Movie(title.trim(), releaseDate, synopsis.trim(), creator.trim(), 0);
        }
        AdminPanel.getSingleton().addMedia(media);

        showMessage("✓", "Title added", "\"" + title.trim() + "\" is now in the catalog and searchable.");
        titleField.clear();
        creatorField.clear();
        yearField.clear();
        synopsisArea.clear();
        refreshLists();
    }

    //  helpers methods

    // reloads both lists from AdminPanel and Search
    private void refreshLists() {
        pendingList.getItems().setAll(AdminPanel.getSingleton().viewReviewQueue());
        catalogList.getItems().setAll(Search.getSINGLETON().getCatelogDatabase());
        reviewList.getItems().clear();
    }

    // one line of text for a title in a list
    private String describe(Media media) {
        String type = "Media";
        String creator = "";
        if (media instanceof Book book) {
            type = "Book";
            creator = " by " + book.getAuthor();
        } else if (media instanceof Movie movie) {
            type = "Movie";
            creator = " directed by " + movie.getDirector();
        }
        return media.getTitle() + "  (" + type + creator + ")  •  rating " + media.getAverageRating();
    }

    // one line of text for a review in a list
    private String describe(Review review) {
        return review.getOwner().getUsername() + "  •  " + review.getRating() + "/5  •  " + review.getComment();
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

    private void styleToggles() {
        for (ToggleButton toggle : new ToggleButton[]{bookToggle, movieToggle}) {
            if (toggle.isSelected()) {
                toggle.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white; -fx-pref-width: 90;");
            } else {
                toggle.setStyle("-fx-background-color: " + BEIGE + "; -fx-text-fill: " + DARK_TEXT + "; -fx-pref-width: 90;");
            }
        }
    }

    private void stylePrimary(Button button) {
        button.setStyle("-fx-background-color: " + NAVY + "; -fx-text-fill: white;"
                + " -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6;");
    }

    private void styleSecondary(Button button) {
        button.setStyle("-fx-background-color: " + BEIGE + "; -fx-text-fill: " + DARK_TEXT + ";"
                + " -fx-border-color: " + NAVY + "; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 16;");
    }

    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 15));
        label.setTextFill(Color.web(NAVY));
        return label;
    }

    private Label fieldLabel(String text) {
        Label label = new Label(text);
        styleFieldLabel(label);
        return label;
    }

    private void styleFieldLabel(Label label) {
        label.setFont(Font.font("System", FontWeight.BOLD, 13));
        label.setTextFill(Color.web(DARK_TEXT));
    }

    //temporary until Main is built: opens this screen with a fake admin and sample data
   /* public static void main(String[] args) {
        Application.launch(TestLauncher.class, args);
    }

    public static class TestLauncher extends Application {
        @Override
        public void start(Stage stage) {
            AccountSession.getSINGLETON().setCurrentAccount(
                    new Admin("admin", "admin@example.com", "password123"));

            String synopsis = "A sample synopsis used only for testing the administrator screen. "
                    + "It is long enough to pass the metadata validator's length check.";

            // two titles already in the catalog, one with reviews
            Book catalogBook = new Book("Sample Catalog Book", new Date(1, 1, 2015), synopsis, "Jane Writer", "", 0);
            User reviewer = new User("reader", "reader@example.com", "password123");
            catalogBook.addReview(new Review(5, "Loved it.", new Date(1, 6, 2024), reviewer, catalogBook));
            catalogBook.addReview(new Review(1, "Spam review with a link.", new Date(2, 6, 2024), reviewer, catalogBook));
            AdminPanel.getSingleton().addMedia(catalogBook);
            AdminPanel.getSingleton().addMedia(
                    new Movie("Sample Catalog Movie", new Date(1, 1, 2019), synopsis, "Sam Director", 0));

            // two requests waiting in the queue
            AdminPanel.getSingleton().addRequest(
                    new Book("Sample Pending Book", new Date(1, 1, 2023), synopsis, "New Author", "", 0));
            AdminPanel.getSingleton().addRequest(
                    new Movie("Sample Pending Movie", new Date(1, 1, 2024), synopsis, "New Director", 0));

            stage.setTitle("Story Media Haven - Administrator");
            stage.setScene(new Scene(new AdminView(), 900, 800));
            stage.show();
        }
    }*/
}
