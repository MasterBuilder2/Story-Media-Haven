import java.time.Year;
public class MetadataValidator {
    private static final int MIN_YEAR = 1850;
    private static final int MIN_SYNOPSIS_LENGTH = 100;
    private static final int MAX_SYNOPSIS_LENGTH = 1000;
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
}
