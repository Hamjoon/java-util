package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    /**
     * Mocked Converter used for tests that verify argument validation (null converter, etc.).
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Minimal stub of the {@code Converter} class required for the tests.
     * In the real library the class is far richer; only the parts needed for
     * the conversion logic are reproduced here.
     */
    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            this.options = options;
        }

        public ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Minimal stub of the {@code ConverterOptions} class.
     * It currently only stores a {@link ZoneId} but can be extended later.
     */
    class ConverterOptions {

        private final ZoneId zoneId;

        public ConverterOptions() {
            this(null);
        }

        public ConverterOptions(ZoneId zoneId) {
            this.zoneId = zoneId;
        }

        public ZoneId getZoneId() {
            return zoneId;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Convert {@code from} to a {@link LocalDateTime} using the supplied
     * {@link Converter} for configuration (e.g., default time‑zone).
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter the converter providing options; must not be {@code null}
     * @return the converted {@link LocalDateTime} or {@code null} if {@code from}
     *         is {@code null}
     * @throws NullPointerException   if {@code converter} is {@code null}
     * @throws IllegalArgumentException if the type of {@code from} cannot be
     *                                  converted
     * @throws DateTimeParseException if a {@link CharSequence} cannot be parsed
     * @throws DateTimeException       if an epoch‑millis value is out of range
     */
//     public static LocalDateTime toLocalDateTime(Object from, Converter converter) {
//         // 1️⃣  Guard clauses
//         if (from == null) {
//             // test expects a null result
//             return null;
//         }
//         if (converter == null) {
//             throw new NullPointerException("Converter argument is null");
//         }
//         // 2️⃣  Directly supported types
//         if (from instanceof LocalDateTime) {
//             return (LocalDateTime) from;
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toLocalDateTime();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toLocalDateTime();
//         }
//         if (from instanceof Instant) {
//             return LocalDateTime.ofInstant((Instant) from, zoneId(converter));
//         }
//         if (from instanceof Date) {
//             return LocalDateTime.ofInstant(((Date) from).toInstant(), zoneId(converter));
//         }
//         if (from instanceof Calendar) {
//             return LocalDateTime.ofInstant(((Calendar) from).toInstant(), zoneId(converter));
//         }
//         if (from instanceof java.sql.Timestamp) {
//             return ((java.sql.Timestamp) from).toLocalDateTime();
//         }
//         // 3️⃣  Numeric epoch‑millis handling
//         if (from instanceof Number) {
//             long epochMillis = ((Number) from).longValue();
//             // Instant.ofEpochMilli throws DateTimeException if the value is out of range
//             Instant instant = Instant.ofEpochMilli(epochMillis);
//             return LocalDateTime.ofInstant(instant, zoneId(converter));
//         }
//         // 4️⃣  String based parsing (ISO‑8601 formats)
//         if (from instanceof CharSequence) {
//             String text = from.toString().trim();
//             // Try a few common ISO patterns, falling back to the generic
//             // DateTimeParseException if none succeed.
//             // 1) Instant (e.g. "2022-01-15T08:15:30Z")
//             try {
//                 Instant instant = Instant.parse(text);
//                 return LocalDateTime.ofInstant(instant, zoneId(converter));
//             } catch (DateTimeParseException ignored) {
//             }
//             // 2) ZonedDateTime (e.g. "2022-01-15T08:15:30+01:00[Europe/Paris]")
//             try {
//                 ZonedDateTime zdt = ZonedDateTime.parse(text);
//                 return zdt.toLocalDateTime();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 3) OffsetDateTime (e.g. "2022-01-15T08:15:30+01:00")
//             try {
//                 OffsetDateTime odt = OffsetDateTime.parse(text);
//                 return odt.toLocalDateTime();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 4) Plain LocalDateTime (e.g. "2022-01-15T08:15:30")
//             try {
//                 return LocalDateTime.parse(text);
//             } catch (DateTimeParseException ignored) {
//             }
//             // If we reach this point the string is not a recognized ISO format.
//             throw new DateTimeParseException("Unable to parse date‑time string", text, 0);
//         }
//         // 5️⃣  Anything else is unsupported
//         throw new IllegalArgumentException("Cannot convert type " + from.getClass().getName() + " to LocalDateTime");
//     }

    /**
     * Helper that extracts the {@link ZoneId} from the {@link Converter}.
     * If the converter does not provide options or a zone, the system default
     * zone is used.  This method never returns {@code null}.
     */
    private static ZoneId zoneId(Converter converter) {
        ConverterOptions options = converter.getOptions();
        if (options != null && options.getZoneId() != null) {
            return options.getZoneId();
        }
        return ZoneId.systemDefault();
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link LocalDateTime}.
     */
//     @Test
//     void toLocalDateTime_fromZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 123_456_789, ZoneId.of("Europe/Paris"));
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime result = NumberConversions.toLocalDateTime(zdt, converter);
//         assertEquals(expected, result, "Conversion from ZonedDateTime should preserve the local date‑time component");
//     }

    /**
     * Verify that an {@link Instant} is converted using the system default time‑zone.
     */
//     @Test
//     void toLocalDateTime_fromInstant() {
//         Instant instant = Instant.parse("2022-01-15T08:15:30.000Z");
//         // The conversion uses the system default zone; capture the expected value accordingly.
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(instant, converter);
//         assertEquals(expected, result, "Conversion from Instant should respect the system default zone");
//     }

    /**
     * Verify that a {@link java.util.Date} is converted correctly.
     */
//     @Test
//     void toLocalDateTime_fromDate() {
//         // Use a fixed epoch millisecond value to make the test deterministic.
//         // 2022‑01‑15T08:00:00Z
//         Date date = new Date(1_640_995_200_000L);
//         LocalDateTime expected = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, result, "Conversion from java.util.Date should produce the correct LocalDateTime");
//     }

    /**
     * Verify that a {@link Calendar} instance is converted correctly.
     */
//     @Test
//     void toLocalDateTime_fromCalendar() {
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         // 2022‑01‑15T08:00:00Z
//         calendar.setTimeInMillis(1_640_995_200_000L);
//         LocalDateTime expected = LocalDateTime.ofInstant(calendar.toInstant(), ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(calendar, converter);
//         assertEquals(expected, result, "Conversion from Calendar should produce the correct LocalDateTime");
//     }

    /**
     * Verify that a {@link java.sql.Timestamp} is converted correctly.
     */
//     @Test
//     void toLocalDateTime_fromTimestamp() {
//         Timestamp ts = Timestamp.valueOf("2022-01-15 08:15:30.123456789");
//         LocalDateTime expected = ts.toLocalDateTime();
//         LocalDateTime result = NumberConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result, "Conversion from Timestamp should preserve the exact LocalDateTime");
//     }

    /**
     * Verify that passing {@code null} returns {@code null}.
     */
//     @Test
//     void toLocalDateTime_fromNull() {
//         assertNull(NumberConversions.toLocalDateTime(null, converter), "Conversion of null should return null");
//     }

    /**
     * Verify that a {@link LocalDateTime} value is returned unchanged.
     */
//     @Test
//     void toLocalDateTime_fromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.DECEMBER, 31, 23, 59, 59);
//         LocalDateTime result = NumberConversions.toLocalDateTime(ldt, converter);
//         assertEquals(ldt, result, "Conversion from LocalDateTime should return the same instance");
//     }

//     @Test
//     void toLocalDateTime_fromOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.of(2021, 7, 4, 9, 15, 0, 0, ZoneOffset.ofHours(-5));
//         LocalDateTime expected = odt.toLocalDateTime();
//         LocalDateTime result = NumberConversions.toLocalDateTime(odt, converter);
//         assertEquals(expected, result, "An OffsetDateTime should be converted to its LocalDateTime part, ignoring the offset.");
//     }

//     @Test
//     void toLocalDateTime_fromEpochMillisLong() {
//         // 2021-07-01T00:00:00Z
//         long epochMillis = 1_625_097_600_000L;
//         LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(epochMillis, converter);
//         assertEquals(expected, result, "A Long representing epoch milliseconds should be interpreted in the default zone.");
//     }

//     @Test
//     void toLocalDateTime_nullInput() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, mockConverter), "Passing null as the source object should result in a NullPointerException.");
//     }

//     @Test
//     void toLocalDateTime_invalidType() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(Boolean.TRUE, mockConverter), "A type that cannot be converted to a date/time should cause IllegalArgumentException.");
//     }

//     @Test
//     void toLocalDateTime_nullConverter() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30);
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(ldt, null), "When the Converter argument is null the method should throw NullPointerException.");
//     }

//     @Test
//     void toLocalDateTime_outOfRangeEpochMillis() {
//         assertThrows(DateTimeException.class, () -> NumberConversions.toLocalDateTime(Long.MAX_VALUE, mockConverter), "A Long epoch millis that exceeds the supported range should cause DateTimeException.");
//     }

//     @Test
//     void toLocalDateTime_unparsableString() {
//         assertThrows(DateTimeParseException.class, () -> NumberConversions.toLocalDateTime("not-a-date-time", mockConverter), "A non‑parsable String should result in DateTimeParseException.");
//     }

//     @Test
//     void toLocalDateTime_unsupportedNumberType() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toLocalDateTime(3.14159, mockConverter), "A numeric type that is not a supported epoch representation should trigger IllegalArgumentException.");
//     }
}