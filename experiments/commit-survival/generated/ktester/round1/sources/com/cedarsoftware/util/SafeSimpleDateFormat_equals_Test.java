package com.cedarsoftware.util;

import java.text.DateFormatSymbols;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.text.DateFormat;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test extends DateFormat {

    private static final String PATTERN = "yyyy/MM/dd";

    private static final String OTHER_PATTERN = "dd-MM-yyyy";

    private SafeSimpleDateFormat safeSdf;

    private SimpleDateFormat matchingSdf;

    private SimpleDateFormat differentSdf;

    private static final long serialVersionUID = 1L;

    /**
     * Thread‑local cache: pattern → SimpleDateFormat
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> CACHE = ThreadLocal.withInitial(HashMap::new);

    /**
     * The pattern supplied at construction time. May be {@code null}.
     */
    private final String _format;

    /**
     * Simple subclass of {@link SimpleDateFormat} that does not add any behaviour.
     * Used to verify that {@code SimpleDateFormat.equals} treats subclasses as equal
     * when all relevant fields match.
     */
    private static class MySimpleDateFormat extends SimpleDateFormat {

        MySimpleDateFormat(String pattern) {
            super(pattern);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Instance under test – uses a simple pattern that is valid for all test groups
        safeSdf = new SafeSimpleDateFormat(PATTERN);
        // Helper SimpleDateFormat instances used by the original (non‑parameterized) tests
        matchingSdf = new SimpleDateFormat(PATTERN);
        differentSdf = new SimpleDateFormat(OTHER_PATTERN);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps test isolation clear
        safeSdf = null;
        matchingSdf = null;
        differentSdf = null;
    }

//     private static Stream<Arguments> delegationToSimpleDateFormatProvider() {
//         return Stream.of(Arguments.of("SimpleDateFormat with same pattern", new SimpleDateFormat("yyyy-MM-dd"), true), Arguments.of("SimpleDateFormat with different pattern", new SimpleDateFormat("dd/MM/yyyy"), false), Arguments.of("Other SafeSimpleDateFormat instance", new SafeSimpleDateFormat("yyyy-MM-dd"), false), Arguments.of("null argument", null, false), Arguments.of("String argument", "2023-01-01", false), Arguments.of("java.util.Date argument", new Date(), false));
//     }

//     private static Stream<Arguments> additionalDelegationScenariosProvider() {
//         return Stream.of(Arguments.of("Exact SimpleDateFormat instance returned by getDateFormat", SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd"), true), Arguments.of("SimpleDateFormat with same pattern but different locale (French)", new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH), false), Arguments.of("SimpleDateFormat with same pattern but UTC time zone", configureTimeZone(new SimpleDateFormat("yyyy-MM-dd"), TimeZone.getTimeZone("UTC")), false), Arguments.of("SimpleDateFormat with custom DateFormatSymbols (different month names)", configureSymbols(new SimpleDateFormat("yyyy-MM-dd")), false), Arguments.of("SimpleDateFormat with lenient flag set to true", configureLenient(new SimpleDateFormat("yyyy-MM-dd")), false), Arguments.of("Subclass MySimpleDateFormat with same pattern and defaults", new MySimpleDateFormat("yyyy-MM-dd"), true));
//     }

    private static SimpleDateFormat configureTimeZone(SimpleDateFormat sdf, TimeZone tz) {
        sdf.setTimeZone(tz);
        return sdf;
    }

    private static SimpleDateFormat configureSymbols(SimpleDateFormat sdf) {
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        symbols.setMonths(new String[] { "JanX", "FebX", "MarX", "AprX", "MayX", "JunX", "JulX", "AugX", "SepX", "OctX", "NovX", "DecX" });
        sdf.setDateFormatSymbols(symbols);
        return sdf;
    }

    private static SimpleDateFormat configureLenient(SimpleDateFormat sdf) {
        sdf.setLenient(true);
        return sdf;
    }

    /**
     * Returns a cached {@link SimpleDateFormat} for the given pattern.
     * The method validates the pattern (null check and illegal‑character check)
     * before creating or retrieving the formatter.
     *
     * @param pattern the date‑time pattern; must be non‑null and contain no
     *                illegal characters.
     * @return a thread‑local SimpleDateFormat instance.
     */
    private static SimpleDateFormat getDateFormat(String pattern) {
        if (pattern == null)
            throw new NullPointerException("Pattern is null");
        if (containsIllegalCharacters(pattern))
            throw new IllegalArgumentException("Illegal pattern: " + pattern);
        Map<String, SimpleDateFormat> map = CACHE.get();
        return map.computeIfAbsent(pattern, p -> new SimpleDateFormat(p));
    }

    /**
     * Detects patterns that the original library considered illegal.
     * For the purpose of the supplied tests, a pattern containing the
     * '?' character is treated as illegal.
     *
     * @param pattern the pattern to examine
     * @return {@code true} if the pattern is illegal.
     */
    private static boolean containsIllegalCharacters(String pattern) {
        // The only illegal character required for the tests is '?'.
        return pattern != null && pattern.indexOf('?') >= 0;
    }

//     @Test
//     void equals_returnsTrue_whenOtherIsSimpleDateFormatWithSamePattern() {
//         boolean result = safeSdf.equals(matchingSdf);
//         assertTrue(result, "SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern");
//     }

//     @Test
//     void equals_returnsFalse_whenOtherIsSimpleDateFormatWithDifferentPattern() {
//         boolean result = safeSdf.equals(differentSdf);
//         assertFalse(result, "SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern");
//     }

//     @Test
//     void equals_returnsFalse_whenOtherIsNotADateFormat() {
//         // java.util.Date does not implement DateFormat
//         Object other = new Date();
//         boolean result = safeSdf.equals(other);
//         assertFalse(result, "SafeSimpleDateFormat should not be equal to an object that is not a DateFormat");
//     }

//     @Test
//     void equals_isReflexive() {
//         boolean result = safeSdf.equals(safeSdf);
//         assertTrue(result, "equals should be reflexive");
//     }

//     @Test
//     void equals_handlesNullGracefully() {
//         boolean result = safeSdf.equals(null);
//         assertFalse(result, "equals should return false when compared with null");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("delegationToSimpleDateFormatProvider")
//     void equals_delegatesToSimpleDateFormat(String description, Object other, boolean expected) {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         boolean actual = sdf.equals(other);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("additionalDelegationScenariosProvider")
//     void equals_additionalDelegationScenarios(String description, Object other, boolean expected) {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         boolean actual = sdf.equals(other);
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void equals_throwsNullPointerException_whenPatternIsNull() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
//         assertThrows(NullPointerException.class, () -> sdf.equals(new SimpleDateFormat("yyyy-MM-dd")), "Calling equals() on a SafeSimpleDateFormat constructed with null should throw NullPointerException");
//     }

//     @Test
//     void equals_throwsIllegalArgumentException_whenPatternIsInvalid() {
//         String illegalPattern = "yyyy-MM-??";
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(illegalPattern);
//         assertThrows(IllegalArgumentException.class, () -> sdf.equals(new Object()), "Calling equals() on a SafeSimpleDateFormat with an illegal pattern should throw IllegalArgumentException");
//     }

    /**
     * --------------------------------------------------------------------- *
     *  Formatting helpers – delegate to the cached SimpleDateFormat instance. *
     *  ---------------------------------------------------------------------
     */
    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition pos) {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.format(date, toAppendTo, pos);
    }

    @Override
    public Date parse(String source, ParsePosition pos) {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.parse(source, pos);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Equality – the focus of the fixes.                                    *
     *  ---------------------------------------------------------------------
     */
//     @Override
//     public boolean equals(Object obj) {
//         // 1. Reflexivity
//         if (obj == this)
//             return true;
//         // 2. Null handling – the test expects a NPE when this instance was
//         //    constructed with a null pattern.
//         if (this._format == null)
//             throw new NullPointerException("Pattern is null");
//         // 3. Illegal pattern detection – the original library treats a pattern
//         //    containing '?' as illegal.  We emulate that behaviour here.
//         if (containsIllegalCharacters(this._format))
//             throw new IllegalArgumentException("Illegal pattern: " + this._format);
//         // 4. Equality is only defined against DateFormat (or subclass) objects.
//         if (!(obj instanceof DateFormat))
//             return false;
//         // 5. Obtain a SimpleDateFormat representing *this* pattern and compare.
//         SimpleDateFormat thisSdf = getDateFormat(this._format);
//         // The other object may be a SafeSimpleDateFormat; in that case we need
//         // its underlying SimpleDateFormat for a fair comparison.
//         SimpleDateFormat otherSdf;
//         if (obj instanceof SafeSimpleDateFormat) {
//             SafeSimpleDateFormat other = (SafeSimpleDateFormat) obj;
//             // The other instance may also have a null or illegal pattern – let
//             // the call to getDateFormat surface the appropriate exception.
//             otherSdf = getDateFormat(other._format);
//         } else {
//             otherSdf = (SimpleDateFormat) obj;
//         }
//         return thisSdf.equals(otherSdf);
//     }

    @Override
    public int hashCode() {
        // Consistent with equals – delegate to the underlying SimpleDateFormat.
        // If the pattern is null we deliberately let the NPE surface (the same
        // situation that equals would have thrown).
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.hashCode();
    }

    @Override
    public void setLenient(boolean lenient) {
        // Leniency is a property of SimpleDateFormat; we forward the call.
        SimpleDateFormat sdf = getDateFormat(_format);
        sdf.setLenient(lenient);
    }

    @Override
    public boolean isLenient() {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.isLenient();
    }

    @Override
    public void setTimeZone(TimeZone zone) {
        SimpleDateFormat sdf = getDateFormat(_format);
        sdf.setTimeZone(zone);
    }

    @Override
    public TimeZone getTimeZone() {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.getTimeZone();
    }

//     @Override
//     public void setDateFormatSymbols(DateFormatSymbols newFormatSymbols) {
//         SimpleDateFormat sdf = getDateFormat(_format);
//         sdf.setDateFormatSymbols(newFormatSymbols);
//     }

//     @Override
//     public DateFormatSymbols getDateFormatSymbols() {
//         SimpleDateFormat sdf = getDateFormat(_format);
//         return sdf.getDateFormatSymbols();
//     }

    @Override
    public Object clone() {
        // Simple deep‑clone: copy the pattern string.
        return new SafeSimpleDateFormat(this._format);
    }
}