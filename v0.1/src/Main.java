import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class Main {
    private static Stage window;   // shared window view so any screen can call Main.showLogin() etc.

    public static void main (String[] args){
        Application.launch(App.class, args);
    }

    // JavaFX needs an Application class; keeping it inside Main avoids extra VM options
    public static class App extends Application {
        @Override
        public void start(Stage stage) {
            window = stage;
            loadSampleData();
            showLogin();
            stage.show();
        }
    }
    private static void loadSampleData(){
        //Creating Media
        Book b1 = new Book("Siddhartha",new Date(1,10,1922),
                "Hermann Hesse's philosophical novel Siddhartha tells the story of a young man" +
                        "in ancient India who abandons both asceticism and material wealth on a lifelong," +
                        "personal quest to find true spiritual enlightenment and self-realization.",
                "Hermann Hesse", "978-0-553-20884-9", 152);
        Book b2 = new Book("Siddhartha (Modern Edition)",new Date(17,10,2022),
                "Hermann Hesse's philosophical novel Siddhartha tells the story of a young man" +
                        "in ancient India who abandons both asceticism and material wealth on a lifelong," +
                        "personal quest to find true spiritual enlightenment and self-realization.",
                "Hermann Hesse", "978-0-553-20884-10", 155);
        Movie m1 = new Movie("Marvel's The Avengers",new Date(4,5,2012),"American Superhero film based on," +
                "the Marvel Comics superhero team the Avengers.","Joss Whedon",143);



        //Adding Media to the catalog database
        Search.getSINGLETON().addMedia(b1);
        Search.getSINGLETON().addMedia(b2);
        Search.getSINGLETON().addMedia(m1);

        //Example of Functional Requirement 1: Title Search
       /* Scanner input = new Scanner(System.in);
        String currentSearch;
        System.out.print("Search for media: ");
        currentSearch = input.nextLine();*/

        //Demo accounts (fake data, for the demo only)
        AuthenticationSystem auth = AuthenticationSystem.getSingleton();
        auth.signUp(new Admin("admin", "admin@example.com", "password123"));
        Publisher publisher = new Publisher("publisher", "publisher@example.com", "password123", "Demo Press");
        publisher.setVerificationStatus(true);
        auth.signUp(publisher);
        auth.signUp(new User("reader", "reader@example.com", "password123"));
        auth.signUp(new Publisher("newpublisher", "newpublisher@example.com", "password123", "New Press"));

        User random = new User("Random", "Random@example.com", "password123");
        random.submitReview(m1,5,"I really like this media.");
    }

    public static void showLogin() {
        window.setTitle("Story Media Haven - Log in");
        window.setScene(new Scene(new LoginPanel(), 1000, 700));
    }

    public static void showSignUp() {
        window.setTitle("Story Media Haven - Sign up");
        window.setScene(new Scene(new SignUpPanel(), 1000, 700));
    }

    // Opens the home screen for the logged-in account's role
    public static void showHome(Account account) {
        if (account instanceof Admin) {
            window.setTitle("Story Media Haven - Administrator");
            window.setScene(new Scene(new AdminView(), 1000, 800));
        } else if (account instanceof Publisher) {
            window.setTitle("Story Media Haven - Submit a title");
            window.setScene(new Scene(new SubmitMediaPanel(), 1000, 800));
        } else if (account instanceof User) {
            new TitleSearch().start(window);   // Pawel's screen builds its own scenes on this window
        }
    }

    public static void logout() {
        AccountSession.getSINGLETON().clearSession();
        showLogin();
    }






    }



