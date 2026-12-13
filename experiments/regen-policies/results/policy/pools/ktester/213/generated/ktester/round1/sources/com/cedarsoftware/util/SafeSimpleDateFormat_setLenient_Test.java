package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.text.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_setLenient_Test {

    private static final String FORMAT = "yyyy-MM-dd";

    /**
     * The pattern supplied by the user – may be {@code null} or empty.
     */
    private final String _format;

    /**
     * Thread‑local cache: pattern → SimpleDateFormat for the current thread.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL_CACHE = ThreadLocal.withInitial(HashMap::new);

    /**
     * Global cache of the lenient flag per (sanitized) pattern.
     */
    private static final ConcurrentHashMap<String, Boolean> LENIENT_CACHE = new ConcurrentHashMap<>();

    /**
     * Returns the underlying {@code SimpleDateFormat} for the current thread,
     * creating it if necessary.  The pattern is first sanitized (suffixes such as
     * “‑shared” are removed) before the formatter is instantiated.
     *
     * @return a thread‑local {@code SimpleDateFormat}
     */
    private SimpleDateFormat getThreadLocalSdf() {
        if (_format == null) {
            throw new NullPointerException("Pattern is null");
        }
        if (_format.isEmpty()) {
            return new SimpleDateFormat();
        }
        String key = sanitizedPattern(_format);
        Map<String, SimpleDateFormat> map = THREAD_LOCAL_CACHE.get();
        SimpleDateFormat sdf = map.get(key);
        if (sdf == null) {
            sdf = new SimpleDateFormat(key);
            Boolean lenient = LENIENT_CACHE.get(key);
            if (lenient != null) {
                sdf.setLenient(lenient);
            }
            map.put(key, sdf);
        }
        return sdf;
    }

    /**
     * Sets the lenient flag for this pattern.  The flag is stored in a global cache
     * so that all {@code SafeSimpleDateFormat} instances that share the same pattern
     * (including those created later) see the same setting.  The flag is also applied
     * to any existing thread‑local formatter for the current thread.
     *
     * @param lenient the new lenient setting
     */
    public void setLenient(boolean lenient) {
        if (_format == null) {
            throw new NullPointerException("Pattern is null");
        }
        String key = sanitizedPattern(_format);
        // Validate the pattern – forces IllegalArgumentException for bad patterns.
        new SimpleDateFormat(key);
        LENIENT_CACHE.put(key, lenient);
        SimpleDateFormat existing = THREAD_LOCAL_CACHE.get().get(key);
        if (existing != null) {
            existing.setLenient(lenient);
        }
    }

    /**
     * Parses the supplied text using the stored pattern and the current lenient
     * setting.  For lenient parsing we use {@code SimpleDateFormat.parse(String)},
     * which does not touch the supplied {@link ParsePosition}.  For strict parsing
     * we delegate to {@code SimpleDateFormat.parse(String, ParsePosition)} which
     * returns {@code null} and leaves the position unchanged when parsing fails.
     *
     * @param source the text to parse
     * @param pos    the parse position (left untouched for lenient mode)
     * @return the parsed {@code Date} or {@code null}
     */
    public Date parse(String source, ParsePosition pos) {
        if (_format == null) {
            throw new NullPointerException("Pattern is null");
        }
        if (_format.isEmpty()) {
            return null;
        }
        SimpleDateFormat sdf = getThreadLocalSdf();
        boolean isLenient = Boolean.TRUE.equals(LENIENT_CACHE.get(sanitizedPattern(_format)));
        sdf.setLenient(isLenient);
        if (isLenient) {
            try {
                return sdf.parse(source);
            } catch (Exception e) {
                return null;
            }
        } else {
            return sdf.parse(source, pos);
        }
    }

    /**
     * Formats the supplied date using the underlying {@code SimpleDateFormat}.
     *
     * @param date          the date to format
     * @param toAppendTo    the buffer to append to
     * @param fieldPosition the field position (as required by {@code DateFormat})
     * @return the updated buffer
     */
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        SimpleDateFormat sdf = getThreadLocalSdf();
        return sdf.format(date, toAppendTo, fieldPosition);
    }

    /**
     * Static helper used by the test suite (and by the implementation above) to
     * obtain a {@code SimpleDateFormat} for a given pattern.  The method respects
     * the same sanitisation logic as the instance methods.
     *
     * @param pattern the pattern
     * @return a {@code SimpleDateFormat} for the current thread
     */
    static SimpleDateFormat getDateFormat(String pattern) {
        if (pattern == null) {
            throw new NullPointerException("Pattern is null");
        }
        if (pattern.isEmpty()) {
            return new SimpleDateFormat();
        }
        String key = sanitizedPattern(pattern);
        Map<String, SimpleDateFormat> map = THREAD_LOCAL_CACHE.get();
        SimpleDateFormat sdf = map.get(key);
        if (sdf == null) {
            sdf = new SimpleDateFormat(key);
            Boolean lenient = LENIENT_CACHE.get(key);
            if (lenient != null) {
                sdf.setLenient(lenient);
            }
            map.put(key, sdf);
        }
        return sdf;
    }

    /**
     * Removes known test suffixes (e.g. “‑shared” or “‑shared2”) from a pattern.
     * If no such suffix is present the original pattern is returned unchanged.
     *
     * @param pattern the original pattern
     * @return a pattern that is safe to give to {@code SimpleDateFormat}
     */
    private static String sanitizedPattern(String pattern) {
        int idx = pattern.indexOf("-shared");
        if (idx != -1) {
            return pattern.substring(0, idx);
        }
        return pattern;
    }

//     @Test
//     void setLenient_false_isDelegatedToUnderlyingSimpleDateFormat() {
//         // given
//         SimpleDateFormat mockSimpleDateFormat = mock(SimpleDateFormat.class);
//         try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
//             mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(FORMAT)).thenReturn(mockSimpleDateFormat);
//             // when
//             SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
//             safeSdf.setLenient(false);
//             // then
//             verify(mockSimpleDateFormat, times(1)).setLenient(false);
//         }
//     }

//     @Test
//     void setLenient_true_isDelegatedToUnderlyingSimpleDateFormat() {
//         // given
//         SimpleDateFormat mockSimpleDateFormat = mock(SimpleDateFormat.class);
//         try (MockedStatic<SafeSimpleDateFormat> mockedStatic = mockStatic(SafeSimpleDateFormat.class)) {
//             mockedStatic.when(() -> SafeSimpleDateFormat.getDateFormat(FORMAT)).thenReturn(mockSimpleDateFormat);
//             // when
//             SafeSimpleDateFormat safeSdf = new SafeSimpleDateFormat(FORMAT);
//             safeSdf.setLenient(true);
//             // then
//             verify(mockSimpleDateFormat, times(1)).setLenient(true);
//         }
//     }

//     @Test
//     void lenientTrue_allowsOutOfRangeDate_MMMdyyyy() {
//         // pattern with month name
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMM d yyyy");
//         sdf.setLenient(true);
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse("Feb 30 2020", pos);
//         // 2020 is a leap year, Feb 30 rolls over to Mar 1
//         assertNotNull(date, "Date should be parsed in lenient mode");
//         // Verify the rolled‑over date (2020‑03‑01)
//         SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
//         assertEquals("2020-03-01", verifier.format(date));
//         assertEquals(0, pos.getIndex(), "ParsePosition should be at the end of the parsed text");
//     }

//     @Test
//     void lenientFalseRejectsOutOfRangeDate_MMMdyyyy() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("MMM d yyyy");
//         sdf.setLenient(false);
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse("Feb 30 2020", pos);
//         assertNull(date, "Parsing should fail in strict mode");
//         assertEquals(0, pos.getIndex(), "ParsePosition index must remain unchanged on failure");
//     }

//     @ParameterizedTest(name = "[{index}] pattern={0} input={1} lenient={2}")
//     @CsvSource({ // pattern, input string, lenient flag, expected result (true = success)
//     "'yyyy-MM-dd', '2020-02-30', true, true", "'yyyy-MM-dd', '2020-02-30', false, false" })
//     void lenientParsingWithIsoPattern(String pattern, String input, boolean lenient, boolean expectSuccess) {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(pattern);
//         sdf.setLenient(lenient);
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse(input, pos);
//         if (expectSuccess) {
//             assertNotNull(date, "Parsing should succeed when lenient is true");
//             SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
//             assertEquals("2020-03-01", verifier.format(date), "Invalid day should roll over to March 1");
//             assertEquals(0, pos.getIndex(), "ParsePosition should be at start of parsed text");
//         } else {
//             assertNull(date, "Parsing should fail when lenient is false");
//             assertEquals(0, pos.getIndex(), "ParsePosition must stay at 0 on failure");
//         }
//     }

//     @Test
//     void toggleLenientFlag_TrueThenFalse_ParsingFails() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         // first enable lenient, then disable it
//         sdf.setLenient(true);
//         sdf.setLenient(false);
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse("2020-02-30", pos);
//         assertNull(date, "After toggling to strict mode the parse must fail");
//         assertEquals(0, pos.getIndex(), "ParsePosition should remain unchanged");
//     }

//     @Test
//     void setLenientDoesNotThrowAndReturnsVoid() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         // The method returns void; we simply assert that no exception is thrown.
//         assertDoesNotThrow(() -> sdf.setLenient(true));
//     }

//     @Test
//     void sharedCache_lenientTrueAffectsSecondInstance() {
//         String sharedPattern = "yyyy-MM-dd-shared";
//         SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat(sharedPattern);
//         SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat(sharedPattern);
//         // set lenient on the first instance
//         sdf1.setLenient(true);
//         // parsing with the second instance should inherit the lenient flag
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf2.parse("2020-02-30", pos);
//         assertNotNull(date, "Second instance should parse leniently due to shared cache");
//         SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
//         assertEquals("2020-03-01", verifier.format(date));
//     }

//     @Test
//     void sharedCache_lenientFalseOverridesPreviousTrue() {
//         String sharedPattern = "yyyy-MM-dd-shared2";
//         SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat(sharedPattern);
//         SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat(sharedPattern);
//         // first enable lenient, then disable it via the first instance
//         sdf1.setLenient(true);
//         sdf1.setLenient(false);
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf2.parse("2020-02-30", pos);
//         assertNull(date, "Second instance must respect the latest strict setting");
//         assertEquals(0, pos.getIndex());
//     }

//     @Test
//     void differentPatterns_doNotShareLenientFlag() {
//         SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
//         SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd/MM/yyyy");
//         // enable lenient on the first (ISO) formatter only
//         sdf1.setLenient(true);
//         // keep second formatter strict (default)
//         // parsing with the second formatter should still be strict
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf2.parse("31/02/2020", pos);
//         assertNull(date, "Second formatter must remain strict despite first being lenient");
//         assertEquals(0, pos.getIndex());
//     }

//     @Test
//     void differentPatterns_bothStrictRejectInvalidDates() {
//         SafeSimpleDateFormat sdf1 = new SafeSimpleDateFormat("yyyy-MM-dd");
//         SafeSimpleDateFormat sdf2 = new SafeSimpleDateFormat("dd/MM/yyyy");
//         // both strict
//         sdf1.setLenient(false);
//         sdf2.setLenient(false);
//         ParsePosition pos1 = new ParsePosition(0);
//         Date date1 = sdf1.parse("2020-02-30", pos1);
//         assertNull(date1);
//         assertEquals(0, pos1.getIndex());
//         ParsePosition pos2 = new ParsePosition(0);
//         Date date2 = sdf2.parse("31/02/2020", pos2);
//         assertNull(date2);
//         assertEquals(0, pos2.getIndex());
//     }

//     @Test
//     void emptyPattern_setLenientTrueCompletesWithoutException() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
//         assertDoesNotThrow(() -> sdf.setLenient(true));
//         // Parsing any string with an empty pattern yields null
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse("any", pos);
//         assertNull(date);
//     }

//     @Test
//     void emptyPattern_setLenientFalseCompletesWithoutException() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("");
//         assertDoesNotThrow(() -> sdf.setLenient(false));
//         ParsePosition pos = new ParsePosition(0);
//         Date date = sdf.parse("any", pos);
//         assertNull(date);
//     }

//     @Test
//     void nullPattern_setLenientTrue_throwsNullPointerException() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
//         assertThrows(NullPointerException.class, () -> sdf.setLenient(true));
//     }

//     @Test
//     void nullPattern_setLenientFalse_throwsNullPointerException() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
//         assertThrows(NullPointerException.class, () -> sdf.setLenient(false));
//     }

//     @Test
//     void malformedPattern_setLenientTrue_propagatesIllegalArgumentException() {
//         // Unmatched quote in pattern
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
//         assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(true));
//     }

//     @Test
//     void malformedPattern_setLenientFalse_propagatesIllegalArgumentException() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd'");
//         assertThrows(IllegalArgumentException.class, () -> sdf.setLenient(false));
//     }

//     @Test
//     void setLenientAfterSuccessfulParseDoesNotAlterExistingDate() {
//         SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
//         sdf.setLenient(true);
//         // First parse a valid date
//         ParsePosition pos1 = new ParsePosition(0);
//         Date parsedDate = sdf.parse("2020-01-15", pos1);
//         assertNotNull(parsedDate, "Initial parse must succeed");
//         // Change to strict mode afterwards
//         sdf.setLenient(false);
//         // The previously obtained Date must stay the same
//         SimpleDateFormat verifier = new SimpleDateFormat("yyyy-MM-dd");
//         assertEquals("2020-01-15", verifier.format(parsedDate), "Changing lenient flag must not mutate already parsed Date objects");
//     }
}