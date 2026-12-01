import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
public class UserTest {

    @org.junit.jupiter.api.Test
    void getBookmarksAndAddBookmarks_RemovingBookmarks(){ //FR4 - Saving Favorites
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        ArrayList<Media> emptyList = new ArrayList<Media>();

        assertEquals(emptyList,u1.getBookmarks()); // currently no bookmarks

        Media media1 = new Media("Title 1", new Date(),"Synopsis 1");
        Media media2 = new Media("Title 2", new Date(),"Synopsis 2");
        ArrayList<Media> twoMedias = new ArrayList<Media>();
        twoMedias.add(media1);
        twoMedias.add(media2);

        //user bookmarks both medias
        u1.addBookmark(media1);
        u1.addBookmark(media2);

        assertEquals(twoMedias,u1.getBookmarks());

        u1.removeBookmark(media1);
        u1.removeBookmark(media2);

        assertEquals(emptyList,u1.getBookmarks()); //bookmarks removed
    }

    @org.junit.jupiter.api.Test
    void getReviews_submitReview(){ // submitReview -> FR2 and FR3, getReviews -> FR10 and FR12
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        ArrayList<Review> emptyList = new ArrayList<Review>();

        assertEquals(emptyList,u1.getReviews()); // currently no reviews
        Media media1 = new Media("Title 1", new Date(),"Synopsis 1");

        //User adds two reviews
        u1.submitReview(media1,5,"I like this media"); //uses addToReviewList behind the scenes.
        //Therefore, addToReviewList is another method that is used for FR2, FR3, FR10, and FR12
        u1.submitReview(media1,0,"I don't like this media");

        //Should be equal to this ArrayList
        ArrayList<Review> reviews = new ArrayList<Review>();
        Review r1 = new Review(5, "I like this media", new Date(), u1, media1);
        Review r2 = new Review(0, "I don't like this media", new Date(), u1, media1);
        reviews.add(r1);
        reviews.add(r2);

        assertEquals(reviews,u1.getReviews()); //if passed: addToReviewList also passes

    }
}
