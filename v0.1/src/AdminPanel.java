import java.util.*;
public class AdminPanel {
    private static final AdminPanel SINGLETON = new AdminPanel();
    private ArrayList<Media> pendingRequests;


    private AdminPanel(){pendingRequests = new ArrayList<>();}
    public static AdminPanel getSingleton(){
        return SINGLETON;
    }



    public ArrayList<Media> viewReviewQueue() {
        return new ArrayList<>(pendingRequests);
    }

    public void addRequest(Media media){
        if (media == null) {
            return;
        }
        pendingRequests.add(media);
    }

    public void addMedia (Media media){         // FR 3.1.7: admin adds a title straight into the catalog
        if (media == null) {
            return;
        }
        Search.getSINGLETON().addMedia(media);
    }

    public boolean removeMedia(int mediaID){
        return Search.getSINGLETON().removeMedia(mediaID);
    }

    // FR 3.1.12: admin removes a review from a title
    public boolean removeReview(Media media, Review review) {
        if (media == null) {
            return false;
        }
        return media.removeReview(review);
    }

    public boolean approveRequest(int mediaID){
        Media media = findPendingById(mediaID);
        if (media == null) {
            return false;
        }
        pendingRequests.remove(media);
        addMedia(media);
        return true;
    }

    public boolean rejectRequest(int mediaID){
        Media media = findPendingById(mediaID);
        if (media == null) {
            return false;
        }
        pendingRequests.remove(media);
        return true;
    }

    public boolean validateUniqueTitle(String title){
        if (!MetadataValidator.isFilled(title)) {
            return false;
        }
        String trimmed = title.trim();

        for (Media media : Search.getSINGLETON().getCatelogDatabase()) {
            if (media.getTitle().trim().equalsIgnoreCase(trimmed)) {
                return false;
            }
        }
        for (Media media : pendingRequests) {
            if (media.getTitle().trim().equalsIgnoreCase(trimmed)) {
                return false;
            }
        }
        return true;
    }



    // Finds a pending request by its ID, or returns null if there's no match
    private Media findPendingById(int mediaId) {
        for (Media media : pendingRequests) {
            if (media.getGlobal_ID() == mediaId) {
                return media;
            }
        }
        return null;
    }

}
