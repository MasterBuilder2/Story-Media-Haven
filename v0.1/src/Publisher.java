import java.util.*;
import java.util.ArrayList;
public class Publisher extends Account {
    private String companyName;
    private boolean verificationStatus;

    public Publisher(String username, String email, String password, String companyName){
        super(username,email,password);
        this.companyName = companyName;
        this.verificationStatus = false;      //publisher hasn't been verified yet
    }


    public ArrayList<String> submitMediaRequest(boolean isBook, String title, String creator,
                                                String year, String synopsis) {
        return SubmissionPortal.getSingleton().submitRequest(this, isBook, title, creator, year, synopsis);
    }

    public boolean isVerified(){
        return verificationStatus;
    }

    public String getCompanyName(){return this.companyName;}
    public boolean getVerification(){return this.verificationStatus;}

    public void setVerificationStatus(boolean verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

}
