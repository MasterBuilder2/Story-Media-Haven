import static org.junit.jupiter.api.Assertions.*;
public class ReviewTest {

    @org.junit.jupiter.api.Test
    public void getRating(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        assertEquals(5,r1.getRating());
    }

    @org.junit.jupiter.api.Test
    public void getComment(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        assertEquals("I like this media", r1.getComment());
    }

    @org.junit.jupiter.api.Test
    public void getReviewDate(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        assertEquals("11/30/2026",r1.getReviewDate().toString());
    }

    @org.junit.jupiter.api.Test
    public void getOwner(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        assertEquals(u1,r1.getOwner());
    }

    @org.junit.jupiter.api.Test
    public void getMedia(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        assertEquals(m1,r1.getMedia());
    }

    @org.junit.jupiter.api.Test
    public void setRating(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        //Initial rating is 5
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        //Set or change it to 4
        r1.setRating(4);

        assertEquals(4,r1.getRating());

    }

    @org.junit.jupiter.api.Test
    public void setComment(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        //Initial comment: I like this media
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        //Change the comment or set it to: "It's okay"
        r1.setComment("It's okay");

        assertEquals("It's okay", r1.getComment());
    }

    @org.junit.jupiter.api.Test
    public void confirmSubmission(){
        Media m1 = new Media("Title 1", new Date(),"Synopsis 1");
        User u1 = new User("User 1", "user1@gmail.com", "User'sPassword");
        Review r1 = new Review(5, "I like this media", new Date(30,11,2026), u1, m1);

        m1.addReview(r1);

        assertEquals(true,r1.confirmSubmission(m1));
    }

}
