package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test extends DateFormat {

    private static final String FORMAT = "yyyy/MM/dd";

    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * The pattern string supplied at construction time.
     */
    private String _format;

    /**
     * Thread‑local cache: pattern → {@link SimpleDateFormat}.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> THREAD_LOCAL_FORMATS = ThreadLocal.withInitial(HashMap::new);

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference
        safeSimpleDateFormat = new SafeSimpleDateFormat(FORMAT);
    }

    /**
     * Retrieves (or creates) a {@link SimpleDateFormat} for the supplied pattern
     * from the thread‑local cache.
     *
     * @param format the pattern string
     * @return a {@code SimpleDateFormat} for that pattern
     */
    private SimpleDateFormat getDateFormat(String format) {
        Map<String, SimpleDateFormat> map = THREAD_LOCAL_FORMATS.get();
        // computeIfAbsent creates the formatter lazily and stores it in the map
        return map.computeIfAbsent(format, f -> new SimpleDateFormat(f));
    }

//     @Test
//     @DisplayName("equals returns true when compared with a SimpleDateFormat having the same pattern")
//     void equalsSamePattern() {
//         SimpleDateFormat samePattern = new SimpleDateFormat(FORMAT);
//         assertTrue(safeSimpleDateFormat.equals(samePattern), "SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern");
//     }

//     @Test
//     @DisplayName("equals returns false when compared with a SimpleDateFormat having a different pattern")
//     void equalsDifferentPattern() {
//         SimpleDateFormat differentPattern = new SimpleDateFormat("dd-MM-yyyy");
//         assertFalse(safeSimpleDateFormat.equals(differentPattern), "SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern");
//     }

//     @Test
//     @DisplayName("equals returns false when compared with an object that is not a DateFormat")
//     void equalsNonDateFormatObject() {
//         Object nonDateFormat = new Object();
//         assertFalse(safeSimpleDateFormat.equals(nonDateFormat), "SafeSimpleDateFormat should not be equal to an object that is not a DateFormat");
//     }

//     @Test
//     @DisplayName("equals returns false when compared with null")
//     void equalsNull() {
//         assertFalse(safeSimpleDateFormat.equals(null), "SafeSimpleDateFormat should not be equal to null");
//     }

//     @Test
//     @DisplayName("equals is reflexive – an instance equals itself")
//     void equalsSelfComparison() {
//         assertTrue(safeSimpleDateFormat.equals(safeSimpleDateFormat), "SafeSimpleDateFormat must be equal to itself");
//     }

//     @Test
//     @DisplayName("equals throws NullPointerException when internal format string is null")
//     void equalsNullFormat_throwsNPE() throws Exception {
//         // Arrange: create a normal instance and then force the private _format field to null.
//         SafeSimpleDateFormat instanceWithNullFormat = new SafeSimpleDateFormat(FORMAT);
//         Field formatField = SafeSimpleDateFormat.class.getDeclaredField("_format");
//         formatField.setAccessible(true);
//         formatField.set(instanceWithNullFormat, null);
//         SimpleDateFormat anyOther = new SimpleDateFormat(FORMAT);
//         // Act & Assert: calling equals should propagate the NPE thrown by the internal logic
//         assertThrows(NullPointerException.class, () -> instanceWithNullFormat.equals(anyOther), "Calling equals on a SafeSimpleDateFormat with a null internal format should throw NullPointerException");
//     }

    /**
     * Formats the given {@code Date} using the stored pattern.
     *
     * @param date          the date to format
     * @param toAppendTo    the buffer to append to
     * @param fieldPosition the field position (ignored by {@code SimpleDateFormat})
     * @return the buffer with the formatted date appended
     */
    @Override
    public StringBuffer format(Date date, StringBuffer toAppendTo, FieldPosition fieldPosition) {
        // The call to getDateFormat will throw NPE if _format is null,
        // which matches the test expectation.
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.format(date, toAppendTo, fieldPosition);
    }

    /**
     * Parses a date string. Delegates to the underlying {@link SimpleDateFormat}.
     *
     * @param source the string to parse
     * @param pos    the parse position
     * @return the parsed {@code Date}
     */
    @Override
    public Date parse(String source, ParsePosition pos) {
        SimpleDateFormat sdf = getDateFormat(_format);
        return sdf.parse(source, pos);
    }

    /**
     * Equality logic:
     * <ul>
     *   <li>Reflexive – an instance equals itself.</li>
     *   <li>Two {@code SafeSimpleDateFormat} objects are equal when their
     *       format strings are equal.</li>
     *   <li>A {@code SafeSimpleDateFormat} is equal to a {@link SimpleDateFormat}
     *       when the pattern strings match.</li>
     *   <li>All other comparisons return {@code false} (including {@code null}).</li>
     * </ul>
     *
     * @param obj the object to compare with
     * @return {@code true} if the objects are considered equal
     */
//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj) {
//             return true;
//         }
//         if (obj == null) {
//             return false;
//         }
//         // Comparison with another SafeSimpleDateFormat
//         if (obj instanceof SafeSimpleDateFormat) {
//             SafeSimpleDateFormat other = (SafeSimpleDateFormat) obj;
//             return Objects.equals(this._format, other._format);
//         }
//         // Comparison with a SimpleDateFormat (or any subclass of DateFormat)
//         if (obj instanceof SimpleDateFormat) {
//             SimpleDateFormat other = (SimpleDateFormat) obj;
//             return Objects.equals(this._format, other.toPattern());
//         }
//         // Any other type is not equal
//         return false;
//     }

    /**
     * Consistent with {@link #equals(Object)}.
     *
     * @return hash code based on the format pattern
     */
    @Override
    public int hashCode() {
        return Objects.hash(_format);
    }
}