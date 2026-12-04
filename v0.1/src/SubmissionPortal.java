import java.util.*;
public class SubmissionPortal {
    private static final SubmissionPortal SINGLETON = new SubmissionPortal();
    static final String NOT_VERIFIED = "We couldn't verify your publisher account.";
    static final String DUPLICATE_TITLE = "A title with this name already exists or is waiting for review.";
    static final String SUBMITTED = "Your request has been submitted for review.";

    private SubmissionPortal() {}

    public static SubmissionPortal getSingleton() {
        return SINGLETON;
    }
    // FR 3.1.9: returns an empty list on success, or the error messages to show
    public ArrayList<String> submitRequest(Publisher publisher, boolean isBook, String title,
                                           String creator, String year, String synopsis) {
        ArrayList<String> errors = new ArrayList<>();

        // Alternative flow: publisher not verified
        if (!AuthenticationSystem.getSingleton().isVerifiedPublisher(publisher)) {
            errors.add(NOT_VERIFIED);
            return errors;
        }

        // Alternative flow: invalid metadata
        errors = MetadataValidator.validate(title, creator, year, synopsis);
        if (!errors.isEmpty()) {
            return errors;
        }

        // Alternative flow: duplicate title
        if (!AdminPanel.getSingleton().validateUniqueTitle(title)) {
            errors.add(DUPLICATE_TITLE);
            return errors;
        }

        // Main flow: build the media and send it to the admin review queue
        Date releaseDate = new Date(1, 1, Integer.parseInt(year.trim()));
        Media media;
        if (isBook) {
            media = new Book(title.trim(), releaseDate, synopsis.trim(), creator.trim(), "", 0);
        } else {
            media = new Movie(title.trim(), releaseDate, synopsis.trim(), creator.trim(), 0);
        }
        AdminPanel.getSingleton().addRequest(media);
        return errors;   // empty = success, the UI shows SUBMITTED
    }
}
