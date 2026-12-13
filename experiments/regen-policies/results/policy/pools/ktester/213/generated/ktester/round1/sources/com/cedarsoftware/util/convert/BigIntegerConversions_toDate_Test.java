package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.Date;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Explicitly release the reference – not strictly required but keeps the pattern consistent.
        sharedConverter = null;
    }

    /**
     * Convert an arbitrary source object to a {@link java.util.Date}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} instance (not used by this
     *                  implementation but kept for API compatibility)
     * @return a {@link Date} representing the same instant as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static Date toDate(Object source, Converter converter) {
        Instant instant = toInstant(source, converter);
        return instant == null ? null : Date.from(instant);
    }

    /**
     * Convert an arbitrary source object to an {@link java.time.Instant}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter the {@link Converter} instance (not used by this
     *                  implementation but kept for API compatibility)
     * @return an {@link Instant} representing the same point in time as {@code source},
     *         or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (source == null)
            return null;
        // -----------------------------------------------------------------
        // Direct mappings for the most common types
        // -----------------------------------------------------------------
        if (source instanceof Date)
            return ((Date) source).toInstant();
        if (source instanceof Instant)
            return (Instant) source;
        if (source instanceof Long)
            return Instant.ofEpochMilli((Long) source);
        if (source instanceof Integer)
            return Instant.ofEpochMilli(((Integer) source).longValue());
        if (source instanceof BigInteger)
            return Instant.ofEpochMilli(((BigInteger) source).longValue());
        // -----------------------------------------------------------------
        // String handling – numeric strings are parsed as epoch millis,
        // otherwise we fall back to the flexible DateUtilities parser.
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            try {
                long millis = Long.parseLong(s);
                return Instant.ofEpochMilli(millis);
            } catch (NumberFormatException ignored) {
                // Try to parse as a date string (ISO‑8601, RFC‑1123, etc.).
                // DateUtilities.parseDate returns null for null/empty strings
                // and throws IllegalArgumentException for unparsable content.
                java.util.Date d = com.cedarsoftware.util.DateUtilities.parseDate(s);
                if (d != null)
                    return d.toInstant();
                throw new IllegalArgumentException("Cannot parse String to a date: " + s);
            }
        }
        // -----------------------------------------------------------------
        // Java 8+ temporal types
        // -----------------------------------------------------------------
        if (source instanceof LocalDate) {
            LocalDate ld = (LocalDate) source;
            return ld.atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) source;
            return ldt.atZone(ZoneOffset.UTC).toInstant();
        }
        if (source instanceof ZonedDateTime)
            return ((ZonedDateTime) source).toInstant();
        if (source instanceof OffsetDateTime)
            return ((OffsetDateTime) source).toInstant();
        // -----------------------------------------------------------------
        // Calendar and Timestamp – both expose the epoch milliseconds directly.
        // -----------------------------------------------------------------
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            return Instant.ofEpochMilli(cal.getTimeInMillis());
        }
        if (source instanceof Timestamp)
            return ((Timestamp) source).toInstant();
        // -----------------------------------------------------------------
        // Types that are explicitly unsupported.
        // -----------------------------------------------------------------
        if (source instanceof OffsetTime)
            throw new IllegalArgumentException("OffsetTime cannot be converted to a Date/Instant because it lacks a date component.");
        // -----------------------------------------------------------------
        // Anything else is considered unsupported.
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    /**
     * Verify that a {@link BigInteger} representing epoch milliseconds is correctly converted
     * to a {@link Date}.
     */
//     @Test
//     void toDate_convertsBigIntegerEpochMillis_toDate() {
//         // given
//         // 2021‑06‑01T00:00:00Z
//         long epochMillis = 1_622_548_800_000L;
//         BigInteger bigInt = BigInteger.valueOf(epochMillis);
//         Date expected = Date.from(Instant.ofEpochMilli(epochMillis));
//         // when
//         Date actual = BigIntegerConversions.toDate(bigInt, sharedConverter);
//         // then
//         assertEquals(expected, actual, "BigInteger epoch millis should be converted to the correct Date");
//     }

    /**
     * Verify that negative epoch milliseconds (dates before 1970‑01‑01) are handled correctly.
     */
//     @Test
//     void toDate_convertsNegativeBigIntegerEpochMillis_toDate() {
//         // given
//         // 1969‑12‑31T00:00:00Z (one day before epoch)
//         long epochMillis = -86_400_000L;
//         BigInteger bigInt = BigInteger.valueOf(epochMillis);
//         Date expected = Date.from(Instant.ofEpochMilli(epochMillis));
//         // when
//         Date actual = BigIntegerConversions.toDate(bigInt, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Negative epoch millis should be converted to the correct Date");
//     }

    /**
     * Verify that passing {@code null} as the source value results in {@code null}
     * (the behaviour of {@link Converter} for null sources).
     */
//     @Test
//     void toDate_nullSource_returnsNull() {
//         // given
//         Object source = null;
//         // when
//         Date result = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertNull(result, "Converting a null source should return null");
//     }

    /**
     * Verify that an unsupported source type (e.g., a plain {@link String}) triggers the
     * expected {@link IllegalArgumentException} from the underlying {@code toInstant} conversion.
     */
//     @Test
//     void toDate_unsupportedSource_throwsException() {
//         // given
//         String unsupported = "not-a-number";
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toDate(unsupported, sharedConverter), "Converting an unsupported source type should throw IllegalArgumentException");
//     }

    /**
     * Conversion from a {@link java.util.Date} should return a {@link Date}
     * representing the same instant.
     */
//     @Test
//     void toDate_fromDate_returnsSameInstant() {
//         // given
//         // 2021‑10‑01T12:00:00Z
//         Date source = new Date(1_633_072_800_000L);
//         // Date is immutable for the instant it stores
//         Date expected = source;
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Date source should be returned unchanged");
//     }

    /**
     * Conversion from a {@link Long} representing epoch milliseconds.
     */
//     @Test
//     void toDate_fromLong_zeroEpoch() {
//         // given
//         Long source = 0L;
//         Date expected = Date.from(Instant.ofEpochMilli(0L));
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Long epoch 0 should map to Unix epoch Date");
//     }

//     @Test
//     void toDate_fromLong_specificInstant() {
//         // given
//         Long source = 1_633_072_800_000L;
//         Date expected = Date.from(Instant.ofEpochMilli(source));
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Long epoch millis should be converted correctly");
//     }

    /**
     * Conversion from a {@link BigInteger} containing epoch milliseconds.
     */
//     @Test
//     void toDate_fromBigInteger_epochMillis() {
//         // given
//         // 2021‑06‑01T00:00:00Z
//         BigInteger source = new BigInteger("1622505600000");
//         Date expected = Date.from(Instant.ofEpochMilli(1622505600000L));
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "BigInteger epoch millis should be converted correctly");
//     }

    /**
     * Conversion from a numeric {@link String} representing epoch milliseconds.
     */
//     @Test
//     void toDate_fromString_numericEpochMillis() {
//         // given
//         String source = "1633072800000";
//         Date expected = Date.from(Instant.ofEpochMilli(1633072800000L));
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "String containing numeric epoch millis should be parsed correctly");
//     }

    /**
     * Conversion from an {@link Instant}.
     */
//     @Test
//     void toDate_fromInstant_preservesInstant() {
//         // given
//         Instant source = Instant.ofEpochMilli(1_633_072_800_000L);
//         Date expected = Date.from(source);
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Instant should be wrapped in a Date preserving the instant");
//     }

    /**
     * Conversion from a {@link LocalDate}. The conversion is defined to use the start of day
     * at UTC.
     */
//     @Test
//     void toDate_fromLocalDate_startOfDayUtc() {
//         // given
//         LocalDate source = LocalDate.of(2021, 10, 1);
//         Instant expectedInstant = source.atStartOfDay(ZoneOffset.UTC).toInstant();
//         Date expected = Date.from(expectedInstant);
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "LocalDate should be interpreted as start of day UTC");
//     }

    /**
     * Conversion from a {@link LocalDateTime}. The conversion assumes UTC zone.
     */
//     @Test
//     void toDate_fromLocalDateTime_assumeUtc() {
//         // given
//         LocalDateTime source = LocalDateTime.of(2021, 10, 1, 12, 30);
//         Instant expectedInstant = source.atZone(ZoneOffset.UTC).toInstant();
//         Date expected = Date.from(expectedInstant);
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "LocalDateTime should be interpreted as UTC");
//     }

    /**
     * Conversion from a {@link ZonedDateTime} with a non‑UTC zone.
     */
//     @Test
//     void toDate_fromZonedDateTime_withZone() {
//         // given
//         ZonedDateTime source = ZonedDateTime.of(2021, 10, 1, 12, 30, 0, 0, ZoneId.of("America/New_York"));
//         // already in UTC
//         Instant expectedInstant = source.toInstant();
//         Date expected = Date.from(expectedInstant);
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "ZonedDateTime should be converted to its UTC instant");
//     }

    /**
     * Conversion from a {@link java.sql.Timestamp}.
     */
//     @Test
//     void toDate_fromTimestamp_preservesInstant() {
//         // given
//         Timestamp source = new Timestamp(1_633_072_800_000L);
//         Date expected = new Date(source.getTime());
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Timestamp should be converted to Date with same epoch milli");
//     }

    /**
     * Conversion from a {@link Calendar} set to UTC.
     */
//     @Test
//     void toDate_fromCalendar_utc() {
//         // given
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1_633_072_800_000L);
//         Date expected = new Date(1_633_072_800_000L);
//         // when
//         Date actual = BigIntegerConversions.toDate(calendar, sharedConverter);
//         // then
//         assertEquals(expected, actual, "Calendar set to UTC should produce matching Date");
//     }

    /**
     * Conversion from an {@link OffsetDateTime}.
     */
//     @Test
//     void toDate_fromOffsetDateTime_withOffset() {
//         // given
//         OffsetDateTime source = OffsetDateTime.of(2021, 10, 1, 12, 30, 0, 0, ZoneOffset.ofHours(-5));
//         Instant expectedInstant = source.toInstant();
//         Date expected = Date.from(expectedInstant);
//         // when
//         Date actual = BigIntegerConversions.toDate(source, sharedConverter);
//         // then
//         assertEquals(expected, actual, "OffsetDateTime should be converted to its UTC instant");
//     }

    /**
     * Conversion from an {@link OffsetTime} is unsupported and must throw
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void toDate_fromOffsetTime_unsupported() {
//         // given
//         OffsetTime source = OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2));
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toDate(source, sharedConverter), "OffsetTime lacks a date component and should cause IllegalArgumentException");
//     }

    /**
     * Conversion from an unsupported type (e.g., {@link Boolean}) must throw
     * {@link IllegalArgumentException}.
     */
//     @Test
//     void toDate_fromBoolean_unsupported() {
//         // given
//         Boolean source = Boolean.TRUE;
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> BigIntegerConversions.toDate(source, sharedConverter), "Boolean source should be rejected with IllegalArgumentException");
//     }

    /**
     * Conversion from {@code null} source should return {@code null}.
     * (Duplicate of earlier test but kept for completeness with JSON spec.)
     */
//     @Test
//     void toDate_fromNull_returnsNull() {
//         // when
//         Date result = BigIntegerConversions.toDate(null, sharedConverter);
//         // then
//         assertNull(result, "Null source should result in null Date");
//     }
}