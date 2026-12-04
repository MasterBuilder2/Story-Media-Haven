import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.*;

public class NFRTest {
    private static final int CATALOG_SIZE = 10000;

    // NFR 3.2.1 Performance: search results load in 5 seconds or less
    @Test
    void searchOnLargeCatalogTakesUnderFiveSeconds() {
        for (int i = 0; i < CATALOG_SIZE; i++) {
            Search.getSINGLETON().addMedia(new Media("NFR Performance Title " + i, new Date(1, 1, 2020), "Synopsis"));
        }

        long start = System.nanoTime();
        ArrayList<Media> results = Search.getSINGLETON().searchByTitle("NFR Performance Title 9999");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("NFR 3.2.1: searched " + Search.getSINGLETON().getCatelogDatabase().size()
                + " titles in " + elapsedMs + " ms");

        assertFalse(results.isEmpty());
        assertTrue(elapsedMs < 5000);
    }

    // NFR 3.2.5 Reliability: a search for missing media is handled without crashing or changing the catalog
    @Test
    void searchForMissingTitleReturnsEmptyListWithoutChangingCatalog() {
        int sizeBefore = Search.getSINGLETON().getCatelogDatabase().size();

        ArrayList<Media> results = Search.getSINGLETON().searchByTitle("Title That Does Not Exist 12345");

        assertTrue(results.isEmpty());
        assertEquals(sizeBefore, Search.getSINGLETON().getCatelogDatabase().size());
    }

    // NFR 3.2.6 Scalability: the catalog grows automatically as media is added
    @Test
    void catalogGrowsWithoutManualResizing() {
        int sizeBefore = Search.getSINGLETON().getCatelogDatabase().size();

        for (int i = 0; i < 1000; i++) {
            AdminPanel.getSingleton().addMedia(new Book("NFR Scalability Book " + i, new Date(1, 1, 2021), "Synopsis"));
        }

        assertEquals(sizeBefore + 1000, Search.getSINGLETON().getCatelogDatabase().size());
    }
}
