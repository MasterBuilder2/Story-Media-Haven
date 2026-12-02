import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

public class SubmissionPortalTest {
    private static final String YEAR = "2020";
    private static final String SYNOPSIS = "A young wizard discovers his true identity and attends a school of magic, where he uncovers a dark secret tied to his past.";


    @Test
    void validBookGoesToQueue() {
        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                verifiedPublisher(), true, "Portal Valid Book", "Test Author", YEAR, SYNOPSIS);

        assertTrue(errors.isEmpty());
        assertTrue(queueHasTitle("Portal Valid Book"));
    }

    @Test
    void validMovieGoesToQueue() {
        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                verifiedPublisher(), false, "Portal Valid Movie", "Test Director", YEAR, SYNOPSIS);

        assertTrue(errors.isEmpty());
        boolean foundMovie = false;
        for (Media media : AdminPanel.getSingleton().viewReviewQueue()) {
            if (media.getTitle().equals("Portal Valid Movie") && media instanceof Movie) {
                foundMovie = true;
            }
        }
        assertTrue(foundMovie);
    }

    @Test
    void unverifiedPublisherRejected() {
        Publisher unverified = new Publisher("unverifiedpub", "unverified@example.com", "password123", "Test Co");

        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                unverified, true, "Portal Unverified Book", "Test Author", YEAR, SYNOPSIS);

        assertTrue(errors.contains(SubmissionPortal.NOT_VERIFIED));
        assertFalse(queueHasTitle("Portal Unverified Book"));
    }

    @Test
    void nullPublisherRejected() {
        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                null, true, "Portal Null Publisher Book", "Test Author", YEAR, SYNOPSIS);

        assertTrue(errors.contains(SubmissionPortal.NOT_VERIFIED));
        assertFalse(queueHasTitle("Portal Null Publisher Book"));
    }

    @Test
    void verificationCheckedFirst() {
        Publisher unverified = new Publisher("firstcheckpub", "firstcheck@example.com", "password123", "Test Co");

        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                unverified, true, "", "Test Author", YEAR, SYNOPSIS);

        assertEquals(1, errors.size());
        assertEquals(SubmissionPortal.NOT_VERIFIED, errors.get(0));
    }

    @Test
    void invalidMetadataRejected() {
        int queueSizeBefore = AdminPanel.getSingleton().viewReviewQueue().size();

        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                verifiedPublisher(), true, "", "Test Author", YEAR, SYNOPSIS);

        assertTrue(errors.contains(MetadataValidator.TITLE_REQUIRED));
        assertEquals(queueSizeBefore, AdminPanel.getSingleton().viewReviewQueue().size());
    }

    @Test
    void invalidYearRejected() {
        ArrayList<String> errors = SubmissionPortal.getSingleton().submitRequest(
                verifiedPublisher(), true, "Portal Bad Year Book", "Test Author", "20x5", SYNOPSIS);

        assertTrue(errors.contains(MetadataValidator.INVALID_YEAR));
        assertFalse(queueHasTitle("Portal Bad Year Book"));
    }

    @Test
    void duplicateTitleRejected() {
        Publisher publisher = verifiedPublisher();

        ArrayList<String> first = SubmissionPortal.getSingleton().submitRequest(
                publisher, true, "Portal Duplicate Book", "Test Author", YEAR, SYNOPSIS);
        ArrayList<String> second = SubmissionPortal.getSingleton().submitRequest(
                publisher, true, "Portal Duplicate Book", "Test Author", YEAR, SYNOPSIS);

        assertTrue(first.isEmpty());
        assertTrue(second.contains(SubmissionPortal.DUPLICATE_TITLE));
    }

    @Test
    void publisherShortcutWorks() {
        ArrayList<String> errors = verifiedPublisher().submitMediaRequest(
                true, "Portal Shortcut Book", "Test Author", YEAR, SYNOPSIS);

        assertTrue(errors.isEmpty());
        assertTrue(queueHasTitle("Portal Shortcut Book"));
    }


    //helper boilerplate methods
    // Creates a publisher that has already been verified
    private Publisher verifiedPublisher() {
        Publisher publisher = new Publisher("testpub", "testpub@example.com", "password123", "Test Co");
        publisher.setVerificationStatus(true);
        return publisher;
    }

    // Checks whether a title is waiting in the admin review queue
    private boolean queueHasTitle(String title) {
        for (Media media : AdminPanel.getSingleton().viewReviewQueue()) {
            if (media.getTitle().equals(title)) {
                return true;
            }
        }
        return false;
    }
}
