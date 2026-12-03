import javax.swing.plaf.basic.BasicInternalFrameTitlePane;

import static org.junit.jupiter.api.Assertions.*;

class MediaTest {

    @org.junit.jupiter.api.Test
    void getTitle(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        assertEquals("Title 1",m1.getTitle());
    }

    @org.junit.jupiter.api.Test
    void getReleaseDate(){
        Media m1 = new Media("Title 1", new Date(20,2,2016),"Synopsis 1");
        assertEquals("2/20/2016",m1.getReleaseDate().toString()); //checks toString() in Date indirectly
    }

    @org.junit.jupiter.api.Test
    void getSynopsis(){
        Media m1 = new Media("Title 1", new Date(20,2,2016),"Synopsis 1");
        assertEquals("Synopsis 1",m1.getSynopsis());
    }

    @org.junit.jupiter.api.Test
    void getAverageRating(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(), u1, m1);
        m1.addReview(r1);

        assertEquals(5,m1.getAverageRating());
    }

    @org.junit.jupiter.api.Test
    void getGlobal_ID() { //Checks to see whether the global ID is updating properly
        Media media1 = new Media("Title 1", new Date(),"Synopsis 1");
        Media media2 = new Media("Title 2", new Date(),"Synopsis 2");
        Media media3 = new Media("Title 3", new Date(),"Synopsis 3");
        Book b1 = new Book("Title 4", new Date(),"Synopsis 4");
        Movie m1 = new Movie("Title 5", new Date(),"Synopsis 5");
        int firstID = media1.getGlobal_ID();
        assertEquals(firstID+0,media1.getGlobal_ID());
        assertEquals(firstID+1,media2.getGlobal_ID());
        assertEquals(firstID+2,media3.getGlobal_ID());
        assertEquals(firstID+3,b1.getGlobal_ID());
        assertEquals(firstID+4,m1.getGlobal_ID());
    }

    @org.junit.jupiter.api.Test
    void updateRating(){ // FR2, FR10, FR12, also used when adding a Review
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        User u2 = new User("User 2", "user2@gmail.com", "User'sPassword2");

        Review r1 = new Review(5, "I like this media", new Date(), u1, m1);
        Review r2 = new Review(4, "I like this media", new Date(), u2, m1);

        m1.addReview(r1);
        m1.addReview(r2);
        m1.updateRating();

        assertEquals(4.5,m1.getAverageRating());
    }

    @org.junit.jupiter.api.Test
    void getReviewList(){ // FR10 - Review Display, and used in favorites tab
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        Media m2 = new Media("Title 2", new Date(),"Synopsis 2");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(), u1, m1);
        m1.addReview(r1);

        assertEquals(false, m1.getReviewList().isEmpty());
        assertEquals(true,m2.getReviewList().isEmpty());
    }

    @org.junit.jupiter.api.Test
    void addReview(){ // submitReview() method in User class uses this method. FR3 & FR4
       Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
       User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
       Review r1 = new Review(5, "I like this media", new Date(), u1, m1);
       m1.addReview(r1);

       assertEquals(true,m1.getReviewList().contains(r1));
    }

    @org.junit.jupiter.api.Test
    void MediaToString(){
        Media m1 = new Media("Title 1", new Date(30,11,2026),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(), u1, m1);
        m1.addReview(r1);
        assertEquals("Title 1, 11/30/2026, 5.0",m1.toString());
    }





}