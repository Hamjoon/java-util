package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toAtomicLong_Test {

    private static Converter converter;

    /**
     * Shared default converter – used when the test case does not specify a custom one.
     */
    private static Converter defaultConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

//     private static Converter mockConverterReturningLong(Long value) {
//         Converter mock = Mockito.mock(Converter.class);
//         // The real Converter is expected to be asked for a Long conversion.
//         // We stub any call that asks for a Long (or a primitive long) to return the supplied value.
//         Mockito.when(mock.convert(any(), eq(Long.class))).thenReturn(value);
//         Mockito.when(mock.convert(any(), eq(long.class))).thenReturn(value);
//         return mock;
//     }

//     private static Converter mockConverterThrowing(RuntimeException ex) {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(any(), any())).thenThrow(ex);
//         return mock;
//     }

//     private static Converter mockConverterReturningNull() {
//         Converter mock = Mockito.mock(Converter.class);
//         Mockito.when(mock.convert(any(), any())).thenReturn(null);
//         return mock;
//     }

//     private static Stream<Arguments> toAtomicLongTestCases() {
//         return // -----------------------------------------------------------------
//         Stream.// -----------------------------------------------------------------
//         of(// Group: toAtomicLong (core cases)
//         // Repeated identical cases (kept for coverage – they behave the same)
//         args(null, null, 0L, "null input → 0"), // Repeated identical cases (kept for coverage – they behave the same)
//         args(12345L, null, 12345L, "Long input → same value"), // Repeated identical cases (kept for coverage – they behave the same)
//         args(42, null, 42L, "Integer input → widened to long"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("9876543210", null, 9876543210L, "Numeric String → parsed long"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("   555   ", null, 555L, "String with whitespace → trimmed and parsed"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("not-a-number", null, NumberFormatException.class, "Non‑numeric String → NumberFormatException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("123.456", null, NumberFormatException.class, "Decimal String (non‑integral) → NumberFormatException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("123.0", null, 123L, "Decimal String representing whole number → parsed"), // Repeated identical cases (kept for coverage – they behave the same)
//         args(12.34, null, 12L, "Double → truncated"), // Repeated identical cases (kept for coverage – they behave the same)
//         args(56.78f, null, 56L, "Float → truncated"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56Z", null, 1692105296000L, "ISO‑8601 UTC → epoch ms"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15", null, 1692057600000L, "Date‑only string → start‑of‑day UTC"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56+02:00", null, 1692098896000L, "Offset date‑time → normalized to UTC"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56.123", null, 1692105296123L, "Fractional seconds → millisecond precision"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15 12:34:56", null, 1692105296000L, "Space‑separated date‑time → parsed"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023/08/15", null, NumberFormatException.class, "Unsupported format → NumberFormatException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-13-01", null, DateTimeParseException.class, "Invalid month → DateTimeParseException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-02-30", null, DateTimeParseException.class, "Invalid day → DateTimeParseException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56Z[America/New_York]", null, 1692105296000L, "ZonedDateTime with region → UTC"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56.789+05:30[Asia/Kolkata]", null, 1692079496789L, "ZonedDateTime with offset+region → epoch ms"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56.789+05:30[Invalid/Zone]", null, DateTimeException.class, "Invalid zone → DateTimeException"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56.789+05:30[America/New_York]", null, 1692098896789L, "ZonedDateTime different offset → epoch ms"), // Repeated identical cases (kept for coverage – they behave the same)
//         args("2023-08-15T12:34:56.789+05:30[Europe/Paris]", null, 1692098896789L, "ZonedDateTime with DST region → epoch ms"), // Custom converter case
//         args("2023-08-15T12:34:56.789+05:30[Europe/Paris]", null, 1692098896789L, "Repeated identical ZonedDateTime → same result"), // -----------------------------------------------------------------
//         args("customObject", mockConverterReturningLong(42L), 42L, "Mock converter returns 42 → AtomicLong 42"), // Group: toAtomicLong_additional
//         // -----------------------------------------------------------------
//         args(true, null, NumberFormatException.class, "Boolean true → NumberFormatException"), // -----------------------------------------------------------------
//         args(false, null, NumberFormatException.class, "Boolean false → NumberFormatException"), // -----------------------------------------------------------------
//         args("   ", null, NumberFormatException.class, "Whitespace‑only string → NumberFormatException"), // -----------------------------------------------------------------
//         args("", null, NumberFormatException.class, "Empty string → NumberFormatException"), // -----------------------------------------------------------------
//         args("+12345", null, 12345L, "String with leading plus → parsed"), // -----------------------------------------------------------------
//         args("-9876", null, -9876L, "Negative numeric string → parsed"), // -----------------------------------------------------------------
//         args("0xFF", null, NumberFormatException.class, "Hexadecimal string → NumberFormatException"), // -----------------------------------------------------------------
//         args(1234567890123L, null, 1234567890123L, "Large long value → preserved"), // -----------------------------------------------------------------
//         args(123.999, null, 123L, "Double with fraction → truncated"), // -----------------------------------------------------------------
//         args(0.0, null, 0L, "Zero double → 0"), // -----------------------------------------------------------------
//         args(0.0f, null, 0L, "Zero float → 0"), // -----------------------------------------------------------------
//         args("12345678901234567890", null, NumberFormatException.class, "Overflow numeric string → NumberFormatException"), // -----------------------------------------------------------------
//         args("9223372036854775807", null, 9223372036854775807L, "Long.MAX_VALUE string → parsed"), // -----------------------------------------------------------------
//         args("-9223372036854775808", null, -9223372036854775808L, "Long.MIN_VALUE string → parsed"), // -----------------------------------------------------------------
//         args("   42   ", null, 42L, "String with surrounding whitespace → trimmed and parsed"), // -----------------------------------------------------------------
//         args(12345, mockConverterReturningLong(0L), 0L, "Custom converter overrides numeric → 0"), // -----------------------------------------------------------------
//         args("customObject", mockConverterThrowing(new RuntimeException("boom")), RuntimeException.class, "Custom converter throws RuntimeException → propagates"), // -----------------------------------------------------------------
//         args("customObject", mockConverterReturningNull(), NullPointerException.class, "Custom converter returns null → NullPointerException"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.789+02:00[Europe/Paris]", null, 1692098896789L, "ZonedDateTime with region+offset → epoch ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56+02:00", null, 1692098896000L, "OffsetDateTime without zone → epoch ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56Z[Invalid/Zone]", null, DateTimeException.class, "ZonedDateTime with invalid region → DateTimeException"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123456789Z", null, 1692105296123L, "Nanosecond precision ISO‑8601 → truncated to ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+05:30", null, 1692079496123L, "OffsetDateTime with fractional seconds → epoch ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+05:30[Asia/Kolkata]", null, 1692079496123L, "ZonedDateTime with offset+region → same as OffsetDateTime"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123Z[UTC]", null, 1692105296123L, "Explicit UTC zone identifier → same epoch ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+00:00[UTC]", null, 1692105296123L, "Offset +00:00 with UTC region → same epoch ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+00:00[Invalid/Zone]", null, DateTimeException.class, "Valid offset but invalid region → DateTimeException"), // -----------------------------------------------------------------
//         args("2023-02-28T23:59:59Z", null, 1677628799000L, "Last second of Feb 28 (non‑leap year) → epoch ms"), // -----------------------------------------------------------------
//         args("2024-02-29T00:00:00Z", null, 1709164800000L, "Leap‑day 2024 → epoch ms"), // -----------------------------------------------------------------
//         args("2024-02-30T00:00:00Z", null, DateTimeParseException.class, "Invalid Feb 30 even in leap year → DateTimeParseException"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123456Z", null, 1692105296123L, "Microsecond precision → truncated to ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123456789Z", null, 1692105296123L, "Nanosecond precision → truncated to ms"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+02:00[Europe/Paris]", null, 1692098896123L, "ZonedDateTime offset differs from region's standard offset → use explicit offset"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123+02:00[Invalid/Zone]", null, DateTimeException.class, "Offset date‑time with invalid region → DateTimeException"), // -----------------------------------------------------------------
//         args("2023-08-15T12:34:56.123Z[Europe/Paris]", null, 1692105296123L, "ZonedDateTime with region but no offset → region default offset applied"), // Group: unnamed (miscellaneous edge cases)
//         args(new Object(), null, NumberFormatException.class, "Generic object → NumberFormatException"), args("123abc", null, NumberFormatException.class, "String with trailing letters → NumberFormatException"), args("1,234", null, NumberFormatException.class, "String with thousands separator → NumberFormatException"), args("1_000", null, NumberFormatException.class, "String with underscore grouping → NumberFormatException"), args("1e3", null, NumberFormatException.class, "Scientific notation string → NumberFormatException"), args("-9223372036854775809", null, NumberFormatException.class, "Below Long.MIN_VALUE → NumberFormatException"), args("+ 123", null, NumberFormatException.class, "Plus sign followed by space → NumberFormatException"));
//     }

    /**
     * Convenience method to build an {@link Arguments} instance.
     */
//     private static Arguments args(Object from, Converter converter, Object expected, String description) {
//         return Arguments.of(from, converter, expected, description);
//     }

    /**
     * Convert the supplied object to an {@link AtomicLong}.
     *
     * @param from the value to convert; may be {@code null}
     * @param customConverter an optional {@link Converter} that can handle the conversion.
     *                       May be {@code null}.
     * @return an {@link AtomicLong} representing the converted value
     * @throws RuntimeException if the custom converter throws one
     * @throws NullPointerException if the custom converter returns {@code null}
     * @throws NumberFormatException for unsupported or malformed inputs
     * @throws DateTimeException for malformed date‑time strings
     */
    public static AtomicLong toAtomicLong(Object from, Converter customConverter) {
        // 1.  Custom converter takes precedence
        if (customConverter != null) {
            // The contract of the custom converter is to return a Long (or primitive long)
            // or to throw an exception.  A null return is considered a programming error.
            Long value = customConverter.convert(from, Long.class);
            if (value == null)
                throw new NullPointerException("Custom converter returned null");
            return new AtomicLong(value);
        }
        // 2.  Core conversion logic
        long result = convertToLong(from);
        return new AtomicLong(result);
    }

    /**
     * Core conversion routine used by {@link #toAtomicLong(Object, Converter)}.
     *
     * @param from the value to convert
     * @return the long representation
     */
    private static long convertToLong(Object from) {
        if (from == null)
            return 0L;
        // Numbers – includes BigDecimal, Double, Float, etc.
        if (from instanceof Number) {
            // Truncate any fractional part
            return ((Number) from).longValue();
        }
        // Date and Calendar
        if (from instanceof Date)
            return ((Date) from).getTime();
        if (from instanceof Calendar)
            return ((Calendar) from).getTimeInMillis();
        // Java 8 time API
        if (from instanceof Instant)
            return ((Instant) from).toEpochMilli();
        if (from instanceof LocalDate) {
            // start of day UTC
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (from instanceof LocalDateTime) {
            // treat as UTC
            return ((LocalDateTime) from).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant().toEpochMilli();
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant().toEpochMilli();
        }
        // Strings – try numeric then date‑time parsing
        if (from instanceof String)
            return parseString((String) from);
        // Anything else is unsupported
        throw new NumberFormatException("Unsupported type: " + from.getClass().getName());
    }

    /**
     * Parse a {@link String} into a millisecond epoch value.
     *
     * @param s the string to parse
     * @return the epoch milliseconds
     */
//     private static long parseString(String s) {
//         String trimmed = s.trim();
//         if (trimmed.isEmpty())
//             throw new NumberFormatException("Empty or whitespace‑only string");
//         // 1.  Try plain long parsing (handles leading + / -)
//         try {
//             return Long.parseLong(trimmed);
//         } catch (NumberFormatException ignored) {
//             // continue
//         }
//         // 2.  Try decimal numbers that represent whole values (e.g., "123.0")
//         try {
//             double d = Double.parseDouble(trimmed);
//             if (// whole number?
//             d == Math.rint(d))
//                 return (long) d;
//             else
//                 throw new NumberFormatException("Decimal value is not a whole number");
//         } catch (NumberFormatException ignored) {
//             // continue
//         }
//         // 3.  Try ISO‑8601 instant (requires a zone or offset)
//         try {
//             return Instant.parse(trimmed).toEpochMilli();
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // 4.  Try OffsetDateTime (covers strings with offset but no zone)
//         try {
//             return OffsetDateTime.parse(trimmed).toInstant().toEpochMilli();
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // 5.  Try ZonedDateTime (covers strings with zone IDs)
//         try {
//             return ZonedDateTime.parse(trimmed).toInstant().toEpochMilli();
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // 6.  Try date‑only string (yyyy‑MM‑dd)
//         try {
//             LocalDate ld = LocalDate.parse(trimmed);
//             return ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // 7.  Try space‑separated date‑time (yyyy‑MM‑dd HH:mm:ss)
//         try {
//             DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//             LocalDateTime ldt = LocalDateTime.parse(trimmed, fmt);
//             return ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
//         } catch (DateTimeParseException ignored) {
//             // continue
//         }
//         // If none of the above succeeded, the format is unsupported
//         throw new NumberFormatException("Unable to parse string: " + s);
//     }

//     @Test
//     void toAtomicLong_nullInput_returnsZero() {
//         AtomicLong result = DateConversions.toAtomicLong(null, defaultConverter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_longInput_returnsSameValue() {
//         Long source = 123L;
//         AtomicLong result = DateConversions.toAtomicLong(source, defaultConverter);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_stringNumber_returnsParsedValue() {
//         String source = "456";
//         AtomicLong result = DateConversions.toAtomicLong(source, defaultConverter);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_dateInput_returnsEpochMillis() {
//         // Create a Date representing a known instant.
//         // 1 second after epoch
//         Date source = new Date(1_000L);
//         // Use the default converter (the static field `converter` is not initialized)
//         AtomicLong result = DateConversions.toAtomicLong(source, defaultConverter);
//         assertEquals(1_000L, result.get());
//     }

//     @Test
//     void toAtomicLong_calendarInput_returnsCalendarTime() {
//         Calendar cal = new GregorianCalendar();
//         cal.setTimeInMillis(2_500L);
//         AtomicLong result = DateConversions.toAtomicLong(cal, defaultConverter);
//         assertEquals(2_500L, result.get());
//     }

//     @Test
//     void toAtomicLong_bigDecimalInput_returnsLongValue() {
//         java.math.BigDecimal source = new java.math.BigDecimal("789.99");
//         AtomicLong result = DateConversions.toAtomicLong(source, defaultConverter);
//         // The conversion to long truncates the fractional part.
//         assertEquals(789L, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("toAtomicLongTestCases")
//     void toAtomicLong_variousInputs(Object from, Converter converter, Object expected, String description) {
//         // Use the default converter when the test case does not provide a custom one.
//         Converter conv = (converter == null) ? defaultConverter : converter;
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             // Expected an exception – verify that the conversion throws it.
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> DateConversions.toAtomicLong(from, conv), "Expected exception of type " + exClass.getSimpleName());
//         } else {
//             // Expected a successful conversion to an AtomicLong.
//             AtomicLong result = DateConversions.toAtomicLong(from, conv);
//             assertNotNull(result, "Resulting AtomicLong should not be null");
//             long expectedValue = ((Number) expected).longValue();
//             assertEquals(expectedValue, result.get(), "AtomicLong value does not match expected for input: " + from);
//         }
//     }
}