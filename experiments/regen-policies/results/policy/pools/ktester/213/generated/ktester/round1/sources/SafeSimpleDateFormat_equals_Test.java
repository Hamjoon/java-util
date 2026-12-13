package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.text.SimpleDateFormat;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.text.ParsePosition;
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test {

    private static final String PATTERN = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeDateFormat;

    private static final String DEFAULT_PATTERN = "yyyy/MM/dd";

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SafeSimpleDateFormat instance for each test.
        safeDateFormat = new SafeSimpleDateFormat(PATTERN);
    }

    @Test
    void equalsReturnsTrueWhenSameSimpleDateFormatInstance() {
        // Given: the SimpleDateFormat instance that SafeSimpleDateFormat uses internally.
        SimpleDateFormat internalSdf = SafeSimpleDateFormat.getDateFormat(DEFAULT_PATTERN);
        // When / Then: equals should return true because the same instance is supplied.
        assertTrue(safeDateFormat.equals(internalSdf), "SafeSimpleDateFormat.equals should return true for the identical SimpleDateFormat instance.");
    }

    @Test
    void equalsReturnsFalseForDifferentPatternSimpleDateFormat() {
        // Given: a SimpleDateFormat with a different pattern.
        SimpleDateFormat differentSdf = new SimpleDateFormat("dd-MM-yyyy");
        // When / Then: equals should return false.
        assertFalse(safeDateFormat.equals(differentSdf), "SafeSimpleDateFormat.equals should return false for a SimpleDateFormat with a different pattern.");
    }

    @Test
    void equalsReturnsFalseWhenArgumentIsNull() {
        // When / Then: equals should return false for null.
        assertFalse(safeDateFormat.equals(null), "SafeSimpleDateFormat.equals should return false when the argument is null.");
    }

    @Test
    void equalsReturnsFalseForUnrelatedObject() {
        // Given: an object of an unrelated type.
        Object unrelated = new Object();
        // When / Then: equals should return false.
        assertFalse(safeDateFormat.equals(unrelated), "SafeSimpleDateFormat.equals should return false for an object of an unrelated type.");
    }

    /**
     * Group: equalsSamePatternSimpleDateFormat
     *
     * Verifies that {@code SafeSimpleDateFormat.equals(Object)} returns {@code true}
     * when the supplied {@link SimpleDateFormat} has the same pattern, locale,
     * timezone and lenient flag as the one created internally.
     */
    @Test
    void equalsReturnsTrueWhenPatternMatchesSimpleDateFormat() {
        // Arrange: create a SafeSimpleDateFormat with a specific pattern.
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // The SimpleDateFormat we compare against – a fresh instance with the same pattern.
        SimpleDateFormat other = new SimpleDateFormat(pattern);
        // Act & Assert
        assertTrue(sdf.equals(other), "SafeSimpleDateFormat.equals should return true for a SimpleDateFormat with an identical pattern.");
    }

    /**
     * Group: equalsInvalidPatternThrowsIllegalArgumentException
     *
     * The constructor of {@link SimpleDateFormat} validates the pattern string.
     * When an invalid pattern is supplied to {@link SafeSimpleDateFormat},
     * the internal call to {@code getDateFormat(_format)} should throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void equalsThrowsIllegalArgumentExceptionForInvalidPattern() {
        // Arrange: an obviously invalid pattern (contains illegal characters).
        String invalidPattern = "yyyy-@@@-dd";
        // SafeSimpleDateFormat can be instantiated because the constructor does not validate
        // the pattern eagerly; the validation happens lazily in getDateFormat().
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(invalidPattern);
        // any valid SDF
        SimpleDateFormat other = new SimpleDateFormat("yyyy-MM-dd");
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> sdf.equals(other), "Calling equals on a SafeSimpleDateFormat with an invalid pattern should throw IllegalArgumentException.");
    }

    /**
     * Group: equalsNullPatternThrowsNullPointerException
     *
     * Passing {@code null} as the pattern to the {@link SafeSimpleDateFormat}
     * constructor leads to a {@link NullPointerException} when the underlying
     * {@link SimpleDateFormat} is created during the equals call.
     */
    @Test
    void equalsThrowsNullPointerExceptionWhenPatternIsNull() {
        // Arrange: create a SafeSimpleDateFormat with a null pattern.
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        // any valid SDF
        SimpleDateFormat other = new SimpleDateFormat("yyyy-MM-dd");
        // Act & Assert
        assertThrows(NullPointerException.class, () -> sdf.equals(other), "Calling equals on a SafeSimpleDateFormat constructed with a null pattern should throw NullPointerException.");
    }
}
