import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SearchTest {

    @org.junit.jupiter.api.Test
    void addMediaANDgetDatabase(){ //checks if media is added to the Search class and whether getDatabase correctly retrieves the stored media.
        //
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        Media m2 = new Media("Title 2", new Date(),"Synopsis 2");
        Search.getSINGLETON().addMedia(m1); //only m1 is added
        assertEquals(true,Search.getSINGLETON().getCatelogDatabase().contains(m1)); //if correctly retrieved should be true
        assertEquals(false,Search.getSINGLETON().getCatelogDatabase().contains(m2)); //if correctly retrieved should be false
    }

    @org.junit.jupiter.api.Test
    void searchByTitle(){ // Used by FR1
        Media m1 = new Media("Search Test Unique Title", new Date(),"Synopsis 1");
        Media m2 = new Media("Title 2", new Date(),"Synopsis 2");
        Search.getSINGLETON().addMedia(m1);
        Search.getSINGLETON().addMedia(m2);

        ArrayList<Media> testList = new ArrayList<Media>();
        testList.add(m1);

        assertEquals(testList, Search.getSINGLETON().searchByTitle("Search Test Unique Title"));
    }
}
