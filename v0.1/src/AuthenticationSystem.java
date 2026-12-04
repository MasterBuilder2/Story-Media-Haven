import java.util.ArrayList;

public class AuthenticationSystem {
    private static final AuthenticationSystem SINGLETON = new AuthenticationSystem();
    private ArrayList<Account> accounts;
    private static final int MAX_PASSWORD_LENGTH = 72;
    private static final String EMAIL_FORMAT = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    static final String USERNAME_REQUIRED = "Username is required.";
    static final String INVALID_EMAIL = "Enter a valid email address.";
    static final String PASSWORD_REQUIRED = "Password is required.";
    static final String PASSWORD_TOO_LONG = "Password must be " + MAX_PASSWORD_LENGTH + " characters or fewer.";
    static final String PASSWORD_CHARACTERS = "Use standard English letters, numbers and symbols only.";
    static final String USERNAME_TAKEN = "That username is already taken.";

    private AuthenticationSystem(){
        this.accounts = new ArrayList<>();

    }

    public static AuthenticationSystem getSingleton(){return SINGLETON;}

    public boolean signUp(Account account){
        for(Account a: accounts){
           if(a.getUsername().equalsIgnoreCase(account.getUsername())){
               return false;
           }
        }
        accounts.add(account);
        return true;
    }

    // FR 3.1.5: checks sign-up details before an account is created
    public ArrayList <String> validateSignUp(String username, String email, String password){
        ArrayList<String> errors = new ArrayList<>();

        if (!MetadataValidator.isFilled(username)) {
            errors.add(USERNAME_REQUIRED);
        }
        if (email == null || !email.trim().matches(EMAIL_FORMAT)) {
            errors.add(INVALID_EMAIL);
        }
        if (password == null || password.isEmpty()) {
            errors.add(PASSWORD_REQUIRED);
        } else if (password.length() > MAX_PASSWORD_LENGTH) {
            errors.add(PASSWORD_TOO_LONG);
        } else if (!password.matches("[\\x20-\\x7E]+")) {
            errors.add(PASSWORD_CHARACTERS);   // only plain keyboard characters
        }
        return errors;
    }

    public Account login(String username, String password){
        for(Account a : accounts){
            if(a.checkLoginDetails(username, password)){
                return a;
            }
        }
        return null;                //check login as a user
    }


    public boolean isVerifiedPublisher(Account account){            //account exists === is it a publisher???
        if(account instanceof Publisher){
            Publisher p = (Publisher) account;
            return p.isVerified();
        }
        return false;
    }
}
