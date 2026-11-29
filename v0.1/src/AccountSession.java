public class AccountSession {
    private static final AccountSession SINGLETON = new AccountSession();
    private Account currentAccount;
    private AccountSession(){
        this.currentAccount = null;
    }
    public static AccountSession getSINGLETON() {return SINGLETON;}

    public void setCurrentAccount(Account currentAccount) {this.currentAccount = currentAccount;}
    public Account getCurrentAccount() {return currentAccount;}
    public void clearSession() {currentAccount = null;} // logging out

    public boolean isUser(){
        return AccountSession.getSINGLETON().getCurrentAccount() instanceof User;
    }
    public boolean isPublisher(){
        return AccountSession.getSINGLETON().getCurrentAccount() instanceof Publisher;
    }

    public User getAsUser()
    {
        if(AccountSession.getSINGLETON().isUser())
        {
            return (User) AccountSession.getSINGLETON().getCurrentAccount();
        }
        else{
            return null;
        }
    }

    public Publisher getAsPublisher(){
        if(AccountSession.getSINGLETON().isPublisher())
        {
            return (Publisher) AccountSession.getSINGLETON().getCurrentAccount();
        }
        else{
            return null;
        }
    }
}
