import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
public class AdminPanelTest {
    private final AdminPanel admin = AdminPanel.getSingleton();

    // Builds a simple test book with the test title
    private Book makeBook(String title) {
        return new Book(title, new Date(1, 1, 2020), "Test synopsis");
    }

    @Test
    void addRequestPutsMediaInQueue() {
        Book book = makeBook("Queue Test Book");
        admin.addRequest(book);
        assertTrue(admin.viewReviewQueue().contains(book));
    }

    @Test
    void addRequestIgnoresNull() {
        int sizeBefore = admin.viewReviewQueue().size();
        admin.addRequest(null);
        assertEquals(sizeBefore, admin.viewReviewQueue().size());
    }

    @Test
    void viewReviewQueueReturnsCopy() {
        Book book = makeBook("Copy Test Book");
        admin.addRequest(book);

        ArrayList<Media> copy = admin.viewReviewQueue();
        copy.clear();

        assertTrue(admin.viewReviewQueue().contains(book));
    }

    @Test
    void approveMovesToCatalog() {
        Book book = makeBook("Approve Test Book");
        admin.addRequest(book);

        assertTrue(admin.approveRequest(book.getGlobal_ID()));
        assertFalse(admin.viewReviewQueue().contains(book));
        assertTrue(Search.getSINGLETON().getCatelogDatabase().contains(book));
    }

    @Test
    void rejectRemovesFromQueue() {
        Book book = makeBook("Reject Test Book");
        admin.addRequest(book);

        assertTrue(admin.rejectRequest(book.getGlobal_ID()));
        assertFalse(admin.viewReviewQueue().contains(book));
        assertFalse(Search.getSINGLETON().getCatelogDatabase().contains(book));
    }

    @Test
    void approveUnknownIdReturnsFalse() {
        assertFalse(admin.approveRequest(-1));
    }

    @Test
    void rejectUnknownIdReturnsFalse() {
        assertFalse(admin.rejectRequest(-1));
    }

    @Test
    void uniqueTitleAccepted() {
        assertTrue(admin.validateUniqueTitle("Never Used Title 12345"));
    }

    @Test
    void duplicateInQueueRejected() {
        admin.addRequest(makeBook("Pending Duplicate Book"));
        assertFalse(admin.validateUniqueTitle("Pending Duplicate Book"));
    }

    @Test
    void duplicateInCatalogRejected() {
        admin.addMedia(makeBook("Catalog Duplicate Book"));
        assertFalse(admin.validateUniqueTitle("Catalog Duplicate Book"));
    }

    @Test
    void duplicateIgnoresCaseAndSpaces() {
        admin.addRequest(makeBook("Case Test Book"));
        assertFalse(admin.validateUniqueTitle("  cASE test BOOK  "));
    }

    @Test
    void blankTitleRejected() {
        assertFalse(admin.validateUniqueTitle("   "));
    }

    @Test
    void singletonReturnsSameInstance() {
        assertSame(AdminPanel.getSingleton(), AdminPanel.getSingleton());
    }
}
