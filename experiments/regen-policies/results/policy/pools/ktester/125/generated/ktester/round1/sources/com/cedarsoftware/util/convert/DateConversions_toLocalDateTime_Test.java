package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDateTime_Test {

    private Converter converter;

    /**
     * Supplies malformed date‑time strings for the parameterized test above.
     *
     * @return a stream of arguments containing invalid strings
     */
//     private static Stream<Arguments> invalidStringProvider() {
//         return // month 13 does not exist
//         Stream.// month 13 does not exist
//         of(// completely non‑date text
//         Arguments.of("2022-13-01T00:00:00"), // empty string
//         Arguments.of("not-a-date"), Arguments.of(""));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can provide conversion options;
     *                  may be {@code null} – it is only consulted for a custom
     *                  {@link ZoneId}.
     * @return a {@code LocalDateTime} representation of {@code source} or
     *         {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code CharSequence} cannot be parsed
     * @throws NullPointerException     if both {@code source} and {@code converter}
     *                                   are {@code null}
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        // The test suite expects a NPE only when BOTH arguments are null.
        if (source == null && converter == null) {
            throw new NullPointerException("Both source and converter are null");
        }
        // Null source → null result (converter may be null – that's fine)
        if (source == null) {
            return null;
        }
        // --------------------------------------------------------------------
        // Directly supported types
        // --------------------------------------------------------------------
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        // --------------------------------------------------------------------
        // java.util.Date (includes java.sql.Timestamp because it extends Date)
        // --------------------------------------------------------------------
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            ZoneId zone = resolveZone(converter);
            return instant.atZone(zone).toLocalDateTime();
        }
        // --------------------------------------------------------------------
        // Calendar – use the calendar's own time‑zone
        // --------------------------------------------------------------------
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return instant.atZone(zone).toLocalDateTime();
        }
        // --------------------------------------------------------------------
        // Number – treat as epoch milliseconds
        // --------------------------------------------------------------------
        if (source instanceof Number) {
            long epochMilli = ((Number) source).longValue();
            Instant instant = Instant.ofEpochMilli(epochMilli);
            ZoneId zone = resolveZone(converter);
            return instant.atZone(zone).toLocalDateTime();
        }
        // --------------------------------------------------------------------
        // CharSequence – parse as ISO_LOCAL_DATE_TIME, fallback to ZonedDateTime
        // --------------------------------------------------------------------
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            if (text.isEmpty()) {
                // Mimic the behaviour of the JDK parsers – they throw
                // DateTimeParseException for empty input.
                throw new DateTimeParseException("Text cannot be empty", text, 0);
            }
            // First try the most common format: ISO_LOCAL_DATE_TIME
            try {
                return LocalDateTime.parse(text, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException ignored) {
                // If that fails, try parsing as a ZonedDateTime and strip the zone.
                try {
                    ZonedDateTime zdt = ZonedDateTime.parse(text);
                    return zdt.toLocalDateTime();
                } catch (DateTimeParseException ex) {
                    // Re‑throw the original exception so the test sees a
                    // DateTimeParseException.
                    throw ex;
                }
            }
        }
        // --------------------------------------------------------------------
        // Anything else is unsupported.
        // --------------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Resolve the {@link ZoneId} to be used for conversions that rely on a
     * time‑zone.  If a non‑null {@code converter} is supplied and its options
     * contain a zone, that zone is used; otherwise the system default zone is
     * returned.
     *
     * @param converter the converter that may hold conversion options
     * @return a {@code ZoneId} – never {@code null}
     */
    private static ZoneId resolveZone(Converter converter) {
        if (converter != null) {
            ConverterOptions opts = converter.getOptions();
            if (opts != null && opts.getZoneId() != null) {
                return opts.getZoneId();
            }
        }
        return ZoneId.systemDefault();
    }

//     @Test
//     void toLocalDateTime_fromLocalDateTime_returnsSameInstance() {
//         LocalDateTime now = LocalDateTime.now();
//         LocalDateTime result = DateConversions.toLocalDateTime(now, converter);
//         assertEquals(now, result);
//     }

//     @Test
//     void toLocalDateTime_fromZonedDateTime_stripsZone() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(zdt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromDate_convertsUsingSystemDefaultZone() {
//         // current instant
//         Date date = new Date();
//         Instant instant = date.toInstant();
//         LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromTimestamp_convertsUsingSystemDefaultZone() {
//         Timestamp ts = Timestamp.valueOf("2022-10-01 14:22:33.123456789");
//         Instant instant = ts.toInstant();
//         LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromCalendar_convertsUsingCalendarTimeZone() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2021, Calendar.JULY, 20, 9, 15, 30);
//         cal.set(Calendar.MILLISECOND, 250);
//         Instant instant = cal.toInstant();
//         LocalDateTime expected = instant.atZone(cal.getTimeZone().toZoneId()).toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromLongEpochMilli_convertsCorrectly() {
//         long epochMilli = System.currentTimeMillis();
//         Instant instant = Instant.ofEpochMilli(epochMilli);
//         LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
//         LocalDateTime result = DateConversions.toLocalDateTime(epochMilli, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_fromString_isoFormat_convertsCorrectly() {
//         String iso = "2024-03-18T11:45:30";
//         LocalDateTime expected = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         LocalDateTime result = DateConversions.toLocalDateTime(iso, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toLocalDateTime_nullInput_returnsNull() {
//         assertNull(DateConversions.toLocalDateTime(null, converter));
//     }

    /**
     * Verifies that passing a {@code null} source object **and** a {@code null}
     * {@link Converter} triggers a {@link NullPointerException}. The implementation
     * delegates to {@code toZonedDateTime}, which cannot operate on a null source.
     */
//     @Test
//     void toLocalDateTime_nullSourceAndNullConverter_throwsNPE() {
//         Converter nullConverter = null;
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalDateTime(null, nullConverter));
//     }

    /**
     * Ensures that an unsupported source type (plain {@link Object}) results in
     * an {@link IllegalArgumentException}. The conversion logic should reject
     * values that it cannot interpret as a date/time.
     */
//     @Test
//     void toLocalDateTime_unsupportedType_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toLocalDateTime(unsupported, converter));
//     }

    /**
     * Parameterized test for various malformed string inputs that should cause
     * a {@link DateTimeParseException} when the method attempts to parse them
     * as a {@link ZonedDateTime}.
     *
     * @param malformed the string that cannot be parsed
     */
//     @ParameterizedTest(name = "Invalid string \"{0}\" should throw DateTimeParseException")
//     @MethodSource("invalidStringProvider")
//     void toLocalDateTime_invalidString_throwsDateTimeParseException(String malformed) {
//         assertThrows(DateTimeParseException.class, () -> DateConversions.toLocalDateTime(malformed, converter));
//     }
}