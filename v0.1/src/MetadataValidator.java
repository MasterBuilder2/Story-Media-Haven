import java.time.Year;
import java.util.ArrayList;

public class MetadataValidator {
    private static final int MIN_YEAR = 1850;
    private static final int MIN_SYNOPSIS_LENGTH = 100;
    private static final int MAX_SYNOPSIS_LENGTH = 500;

    // Error messages, shared with the tests so we dont copy them in every class
    static final String TITLE_REQUIRED = "Title is required.";
    static final String CREATOR_REQUIRED = "Author/Director is required.";
    static final String INVALID_YEAR = "Enter a 4-digit year between " + MIN_YEAR + " and this year.";
    static final String SYNOPSIS_REQUIRED = "Synopsis is required.";
    static final String INVALID_SYNOPSIS_LENGTH =
            "Synopsis must be between " + MIN_SYNOPSIS_LENGTH + " and " + MAX_SYNOPSIS_LENGTH + " characters.";

    private MetadataValidator(){}   //static class == no objects == private constructor

    public static boolean isFilled(String value){
        return value != null && !value.isBlank();
    }

    public static boolean isValidYear(String year){
        if(year == null){return false;}
        String trimmed = year.trim();
        //no white spaces
        if (!trimmed.matches("\\d{4}")) {      // exactly 4 digits YYYY regex format, invalid otherwise
            return false;
        }
        int value = Integer.parseInt(trimmed);
        return value >= MIN_YEAR && value <= Year.now().getValue(); // not before MIN_YEAR==1850, not in the future
    }

    public static boolean isValidSynopsisLength(String synopsis){
        //if null or less than 100 chars or more than 500 chars == false
        if (synopsis == null) {
            return false;
        }
        int length = synopsis.trim().length();
        return length >= MIN_SYNOPSIS_LENGTH && length <= MAX_SYNOPSIS_LENGTH;
    }


    // checks every field and returns one message per problem; an empty list means everything is valid
    public static ArrayList<String> validate(String title, String creator, String year, String synopsis) {
        ArrayList<String> errors = new ArrayList<>();

        if (!isFilled(title)) {
            errors.add(TITLE_REQUIRED);
        }
        if (!isFilled(creator)) {
            errors.add(CREATOR_REQUIRED);
        }
        if (!isValidYear(year)) {
            errors.add(INVALID_YEAR);
        }
        if (!isFilled(synopsis)) {
            errors.add(SYNOPSIS_REQUIRED);            // empty synopsis: "required", not a length message
        } else if (!isValidSynopsisLength(synopsis)) {
            errors.add(INVALID_SYNOPSIS_LENGTH);
        }
        return errors;
    }


}
