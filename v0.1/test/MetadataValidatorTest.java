import org.junit.jupiter.api.Test;
import java.time.Year;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class MetadataValidatorTest {
    // Valid sample values; each test changes only the field it is checking
    private static final String TITLE = "Harry Potter";
    private static final String CREATOR = "JK Rowling";
    private static final String YEAR = "2011";
    private static final String SYNOPSIS = "A school of sorcerers unite together to face the threat of Voldemort, led by Harry potter and his friends";

    // whole form simulation (FR 3.1.9, main flow step 4)

    @Test
    void validMetadataHasNoErrors() {
        ArrayList<String> errors = MetadataValidator.validate(TITLE, CREATOR, YEAR, SYNOPSIS);
        assertTrue(errors.isEmpty());
    }

    @Test
    void twoInvalidFieldsGiveTwoErrors() {
        ArrayList<String> errors = MetadataValidator.validate("", CREATOR, "20255", SYNOPSIS);

        assertEquals(2, errors.size());
        assertTrue(errors.contains(MetadataValidator.TITLE_REQUIRED));
        assertTrue(errors.contains(MetadataValidator.INVALID_YEAR));
    }

    //required fields fill out (Alternative Flow 1)

    @Test
    void emptyTitleIsRejected() {
        ArrayList<String> errors = MetadataValidator.validate("", CREATOR, YEAR, SYNOPSIS);
        assertTrue(errors.contains(MetadataValidator.TITLE_REQUIRED));
    }

    @Test
    void creatorWithOnlySpacesIsRejected() {
        ArrayList<String> errors = MetadataValidator.validate(TITLE, "   ", YEAR, SYNOPSIS);
        assertTrue(errors.contains(MetadataValidator.CREATOR_REQUIRED));
    }

    @Test
    void nullTitleIsRejected() {
        ArrayList<String> errors = MetadataValidator.validate(null, CREATOR, YEAR, SYNOPSIS);
        assertTrue(errors.contains(MetadataValidator.TITLE_REQUIRED));
    }

    //YEAR

    @Test
    void yearWithFiveDigitsIsRejected() {
        assertFalse(MetadataValidator.isValidYear("20255"));
    }

    @Test
    void yearWithLettersIsRejected() {
        assertFalse(MetadataValidator.isValidYear("abcd"));
    }

    @Test
    void futureYearIsRejected() {
        String nextYear = String.valueOf(Year.now().getValue() + 1);
        assertFalse(MetadataValidator.isValidYear(nextYear));
    }

    @Test
    void yearBeforeMinimumIsRejected() {
        assertFalse(MetadataValidator.isValidYear("1849"));
    }

    @Test
    void boundaryYearsAreAccepted() {
        assertTrue(MetadataValidator.isValidYear("1850"));
        assertTrue(MetadataValidator.isValidYear(String.valueOf(Year.now().getValue())));
    }

    @Test
    void yearWithSurroundingSpacesIsAccepted() {
        assertTrue(MetadataValidator.isValidYear(" 2024 "));
    }

    // SYNOPSIS

    @Test
    void emptySynopsisSaysRequiredNotLength() {
        ArrayList<String> errors = MetadataValidator.validate(TITLE, CREATOR, YEAR, "");

        assertTrue(errors.contains(MetadataValidator.SYNOPSIS_REQUIRED));
        assertFalse(errors.contains(MetadataValidator.INVALID_SYNOPSIS_LENGTH));
    }

    @Test
    void tooShortSynopsisIsRejected() {
        ArrayList<String> errors = MetadataValidator.validate(TITLE, CREATOR, YEAR, "Too short.");
        assertTrue(errors.contains(MetadataValidator.INVALID_SYNOPSIS_LENGTH));
    }

    @Test
    void tooLongSynopsisIsRejected() {
        assertFalse(MetadataValidator.isValidSynopsisLength("a".repeat(1001)));
    }

    @Test
    void synopsisLengthLimitsAreInclusive() {
        assertTrue(MetadataValidator.isValidSynopsisLength("a".repeat(100)));
        assertTrue(MetadataValidator.isValidSynopsisLength("a".repeat(500)));
        assertFalse(MetadataValidator.isValidSynopsisLength("a".repeat(99)));
    }
}
