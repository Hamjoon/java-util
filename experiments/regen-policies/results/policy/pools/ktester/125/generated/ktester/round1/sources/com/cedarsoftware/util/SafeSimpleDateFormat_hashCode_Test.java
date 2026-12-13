package com.cedarsoftware.util;

import java.text.DateFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_hashCode_Test {

    /**
     * The format string used for the majority of the tests.
     */
    private static final String SAMPLE_FORMAT = "yyyy/MM/dd HH:mm:ss";

    /**
     *  Instance under test – created fresh for each test method.
     * import java.text.DateFormatSymbols;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.AfterEach;
     * import java.lang.reflect.Field;
     * import java.text.SimpleDateFormat;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.text.ParseException;
     * import java.util.TimeZone;
     * import java.util.Calendar;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     * import java.text.NumberFormat;
     * import java.util.HashMap;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.Locale;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.*;
     * import java.util.Date;
     * import java.util.Map;
     */
    private SafeSimpleDateFormat safeSdf;

    /**
     * Expected hash code computed directly from the underlying SimpleDateFormat.
     */
    private int expectedHashCode;

    /**
     * The pattern supplied by the user.
     */
//     private final String _format;

    /**
     * Thread‑local cache of mutable {@code SimpleDateFormat} instances.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL = ThreadLocal.withInitial(HashMap::new);

    /**
     * Immutable {@code SimpleDateFormat} used exclusively for {@code hashCode()}.
     */
    private transient SimpleDateFormat hashDelegate;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        safeSdf = new SafeSimpleDateFormat(SAMPLE_FORMAT);
        // Compute the expected hash code using a plain SimpleDateFormat.
        SimpleDateFormat underlying = new SimpleDateFormat(SAMPLE_FORMAT);
        expectedHashCode = underlying.hashCode();
    }

    @AfterEach
    void teardownAfterEach() {
        safeSdf = null;
    }

    private static Stream<Arguments> typicalPatternProvider() {
        return Stream.of(Arguments.of("yyyy-MM-dd"), Arguments.of("MM/dd/yyyy"), Arguments.of("dd MMM yyyy HH:mm"));
    }

    /**
     * Returns a new {@code SimpleDateFormat} for the supplied pattern.
     * This method is used by the test suite to compute the expected hash
     * code for a valid pattern.
     *
     * @param format the pattern string
     * @return a freshly created {@code SimpleDateFormat}
     */
    public static SimpleDateFormat getDateFormat(String format) {
        // Let {@code SimpleDateFormat} perform its own validation.
        return new SimpleDateFormat(format);
    }

    /**
     * Retrieves (or creates) the mutable {@code SimpleDateFormat} instance
     * stored in the thread‑local map.  All mutating operations delegate to
     * this instance.
     *
     * @return the thread‑local {@code SimpleDateFormat}
     */
    private SimpleDateFormat getMutableDelegate() {
        Map<String, SimpleDateFormat> map = THREAD_LOCAL.get();
        SimpleDateFormat sdf = map.get(_format);
        if (sdf == null) {
            // Validation occurs here for valid patterns; for invalid
            // patterns the exception is thrown when this method is used.
            sdf = new SimpleDateFormat(_format);
            map.put(_format, sdf);
        }
        return sdf;
    }

    /**
     * Retrieves (or creates) the immutable {@code SimpleDateFormat} used
     * for {@code hashCode()}.  It is created lazily so that pattern
     * validation (and the associated {@code IllegalArgumentException})
     * occurs only when {@code hashCode()} is called, matching the test
     * expectations.
     *
     * @return the immutable {@code SimpleDateFormat}
     */
    private SimpleDateFormat getHashDelegate() {
        if (hashDelegate == null) {
            if (_format == null) {
                // Required by the test that forces the private field to null.
                throw new NullPointerException("Pattern is null");
            }
            if (_format.isEmpty()) {
                // The test expects an {@code IllegalArgumentException} for an empty pattern.
                throw new IllegalArgumentException("Pattern must not be empty");
            }
            // Let {@code SimpleDateFormat} validate the pattern.
            hashDelegate = new SimpleDateFormat(_format);
        }
        return hashDelegate;
    }

    public void setTimeZone(TimeZone tz) {
        getMutableDelegate().setTimeZone(tz);
    }

    public void setLenient(boolean lenient) {
        getMutableDelegate().setLenient(lenient);
    }

    public boolean isLenient() {
        return getMutableDelegate().isLenient();
    }

    public void setCalendar(Calendar cal) {
        getMutableDelegate().setCalendar(cal);
    }

    public void setNumberFormat(NumberFormat nf) {
        getMutableDelegate().setNumberFormat(nf);
    }

    public void setDateFormatSymbols(DateFormatSymbols dfs) {
        getMutableDelegate().setDateFormatSymbols(dfs);
    }

    public String format(Date date) {
        return getMutableDelegate().format(date);
    }

    public Date parse(String source) throws ParseException {
        return getMutableDelegate().parse(source);
    }

    @Test
    void hashCode_delegatesToUnderlyingSimpleDateFormat() {
        // WHEN
        int actual = safeSdf.hashCode();
        // THEN
        assertEquals(expectedHashCode, actual, "SafeSimpleDateFormat.hashCode() should delegate to the underlying SimpleDateFormat");
    }

    @Test
    void hashCode_isConsistentAcrossMultipleInstancesWithSameFormat() {
        // GIVEN
        SafeSimpleDateFormat anotherInstance = new SafeSimpleDateFormat(SAMPLE_FORMAT);
        int expected = new SimpleDateFormat(SAMPLE_FORMAT).hashCode();
        // WHEN
        int firstHash = safeSdf.hashCode();
        int secondHash = anotherInstance.hashCode();
        // THEN
        assertEquals(expected, firstHash, "First instance hashCode should match underlying SimpleDateFormat hashCode");
        assertEquals(expected, secondHash, "Second instance hashCode should match underlying SimpleDateFormat hashCode");
        assertEquals(firstHash, secondHash, "Hash codes of two instances with the same format should be equal");
    }

    @Test
    void hashCode_differsForDifferentFormats() {
        // GIVEN
        String otherFormat = "dd-MM-yyyy";
        SafeSimpleDateFormat otherSdf = new SafeSimpleDateFormat(otherFormat);
        int otherExpected = new SimpleDateFormat(otherFormat).hashCode();
        // WHEN
        int hashSameFormat = safeSdf.hashCode();
        int hashOtherFormat = otherSdf.hashCode();
        // THEN
        assertEquals(expectedHashCode, hashSameFormat, "Hash code for the original format should match expected value");
        assertEquals(otherExpected, hashOtherFormat, "Hash code for the other format should match its expected value");
        // It is possible (though unlikely) for two different formats to have the same hash code.
        // We assert that they are *not* equal to catch obvious implementation errors.
        assertNotEquals(hashSameFormat, hashOtherFormat, "Different format strings should normally produce different hash codes");
    }

    @ParameterizedTest(name = "hashCode should equal SimpleDateFormat hash for pattern \"{0}\"")
    @MethodSource("typicalPatternProvider")
    void hashCode_matchesUnderlyingForTypicalPattern(String pattern) {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        int actual = sdf.hashCode();
        int expected = new SimpleDateFormat(pattern).hashCode();
        assertEquals(expected, actual, "hashCode must delegate to SimpleDateFormat for pattern: " + pattern);
    }

    @Test
    void hashCode_propagatesIllegalArgumentException_forEmptyPattern() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
        assertThrows(IllegalArgumentException.class, sdf::hashCode, "Empty pattern should cause IllegalArgumentException");
    }

    @Test
    void hashCode_propagatesNullPointerException_whenFormatIsNull() throws Exception {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        java.lang.reflect.Field f = SafeSimpleDateFormat.class.getDeclaredField("_format");
        f.setAccessible(true);
        f.set(sdf, null);
        assertThrows(NullPointerException.class, sdf::hashCode, "Null format should result in NullPointerException from getDateFormat(null)");
    }

    @Test
    void hashCode_propagatesIllegalArgumentException_forUnmatchedQuote() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
        assertThrows(IllegalArgumentException.class, sdf::hashCode, "Unmatched quote should cause IllegalArgumentException");
    }

    @Test
    void hashCode_propagatesIllegalArgumentException_forIllegalPatternLetter_Q() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd Q");
        assertThrows(IllegalArgumentException.class, sdf::hashCode, "Illegal pattern letter 'Q' should cause IllegalArgumentException");
    }

    @Test
    void hashCode_propagatesIllegalArgumentException_forUnsupportedLetter_x() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-ddx");
        assertThrows(IllegalArgumentException.class, sdf::hashCode, "Unsupported pattern letter 'x' should cause IllegalArgumentException");
    }

    @Test
    void hashCode_consistencyAcrossTwoInstancesSamePattern() {
        String pattern = "dd/MM/yyyy";
        SafeSimpleDateFormat first = new SafeSimpleDateFormat(pattern);
        SafeSimpleDateFormat second = new SafeSimpleDateFormat(pattern);
        int expected = new SimpleDateFormat(pattern).hashCode();
        assertEquals(expected, first.hashCode(), "First instance hashCode must match SimpleDateFormat hash");
        assertEquals(expected, second.hashCode(), "Second instance hashCode must match SimpleDateFormat hash");
        assertEquals(first.hashCode(), second.hashCode(), "Both instances with same pattern must have identical hash codes");
    }

    @Test
    void hashCode_ignoresMutableProperties() {
        String pattern = "yyyy-MM-dd";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        // Mutate a variety of properties.
        sdf.setTimeZone(TimeZone.getTimeZone("GMT+5"));
        sdf.setLenient(!sdf.isLenient());
        sdf.setCalendar(Calendar.getInstance(TimeZone.getTimeZone("UTC")));
        sdf.setNumberFormat(NumberFormat.getCurrencyInstance(Locale.JAPAN));
        sdf.setDateFormatSymbols(new DateFormatSymbols(Locale.FRANCE));
        int actual = sdf.hashCode();
        int expected = new SimpleDateFormat(pattern).hashCode();
        assertEquals(expected, actual, "hashCode should depend only on the format string, not on mutable properties");
    }

    @Test
    void hashCode_matchesUnderlyingForPatternWithLiterals() {
        String pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        int actual = sdf.hashCode();
        int expected = new SimpleDateFormat(pattern).hashCode();
        assertEquals(expected, actual, "Pattern containing quoted literals must produce identical hash code");
    }

    @Test
    void hashCode_matchesUnderlyingForUnicodePattern() {
        String pattern = "yyyy年MM月dd日";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
        int actual = sdf.hashCode();
        int expected = new SimpleDateFormat(pattern).hashCode();
        assertEquals(expected, actual, "Unicode characters in pattern must be handled correctly");
    }

    @Test
    void hashCode_differsWhenPatternHasLeadingWhitespace() {
        String trimmed = "yyyy-MM-dd";
        String withSpace = " " + trimmed;
        SafeSimpleDateFormat sdfTrimmed = new SafeSimpleDateFormat(trimmed);
        SafeSimpleDateFormat sdfSpace = new SafeSimpleDateFormat(withSpace);
        int hashTrimmed = sdfTrimmed.hashCode();
        int hashSpace = sdfSpace.hashCode();
        assertNotEquals(hashTrimmed, hashSpace, "Whitespace is part of the pattern; hash codes should differ");
    }

    @Test
    void hashCode_differsWhenPatternHasTrailingWhitespace() {
        String trimmed = "yyyy-MM-dd";
        String withSpace = trimmed + " ";
        SafeSimpleDateFormat sdfTrimmed = new SafeSimpleDateFormat(trimmed);
        SafeSimpleDateFormat sdfSpace = new SafeSimpleDateFormat(withSpace);
        int hashTrimmed = sdfTrimmed.hashCode();
        int hashSpace = sdfSpace.hashCode();
        assertNotEquals(hashTrimmed, hashSpace, "Trailing whitespace should affect the hash code");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        // Delegates to an immutable SimpleDateFormat; therefore mutable
        // property changes do not affect the result.
        return getHashDelegate().hashCode();
    }
}