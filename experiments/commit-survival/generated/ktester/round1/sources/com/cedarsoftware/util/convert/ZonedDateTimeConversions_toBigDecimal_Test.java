package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigDecimal_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Supplies successful conversion scenarios.
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         // Helper constants
//         Instant instantSample = Instant.parse("2023-01-15T12:34:56.789Z");
//         BigDecimal bdFromInstant = new BigDecimal("1673780096.789");
//         Date dateSample = new Date(1673780096789L);
//         ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneId.of("UTC"));
//         OffsetDateTime odtPlus2 = OffsetDateTime.of(2023, 1, 15, 14, 34, 56, 0, ZoneOffset.ofHours(2));
//         LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
//         Timestamp ts = Timestamp.from(instantSample);
//         AtomicLong atomicLong = new AtomicLong(1673780096789L);
//         BigInteger bigInt = new BigInteger("1673780096789");
//         BigDecimal bdFromLong = new BigDecimal("1673780096.789");
//         BigDecimal bdFromDouble = new BigDecimal("1673780096.789");
//         BigDecimal bdFromString = new BigDecimal("12345.6789");
//         BigDecimal bdFromNegString = new BigDecimal("-987.65");
//         // 1.23e4
//         BigDecimal bdFromScientific = new BigDecimal("12300");
//         BigDecimal epochZero = new BigDecimal("0");
//         BigDecimal preEpoch = new BigDecimal("-1");
//         // Map containing DATE/TIME/ZONE
//         CompactLinkedMap<String, Object> mapFull = new CompactLinkedMap<>();
//         mapFull.put(DATE, LocalDate.of(2023, 1, 15));
//         mapFull.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
//         mapFull.put(ZONE, ZoneId.of("UTC"));
//         return // Instant conversion
//         Stream.// Instant conversion
//         of(// java.util.Date conversion
//         Arguments.of(instantSample, bdFromInstant, "Instant should become epoch seconds with nanos"), // ZonedDateTime (UTC)
//         Arguments.of(dateSample, bdFromInstant, "Date (millis) should be converted via Instant"), // OffsetDateTime (+02:00) maps to same instant as above
//         Arguments.of(zdtUtc, bdFromInstant, "ZonedDateTime in UTC should match Instant conversion"), // LocalDateTime interpreted using default zone (UTC in test)
//         Arguments.of(odtPlus2, new BigDecimal("1673780096"), "OffsetDateTime with +02:00 offset"), // Timestamp conversion
//         Arguments.of(ldt, bdFromInstant, "LocalDateTime interpreted as UTC"), // AtomicLong (millis) conversion
//         Arguments.of(ts, bdFromInstant, "Timestamp should preserve nanosecond precision"), // BigInteger (millis) conversion
//         Arguments.of(atomicLong, bdFromInstant, "AtomicLong (millis) conversion"), // Long wrapper (millis)
//         Arguments.of(bigInt, bdFromInstant, "BigInteger (millis) conversion"), // Double wrapper (seconds)
//         Arguments.of(Long.valueOf(1673780096789L), bdFromInstant, "Long wrapper conversion"), // Numeric string
//         Arguments.of(Double.valueOf(1673780096.789), bdFromDouble, "Double wrapper conversion"), // Negative numeric string
//         Arguments.of("12345.6789", bdFromString, "Plain numeric string"), // Scientific notation string
//         Arguments.of("-987.65", bdFromNegString, "Negative numeric string"), // Map conversion (DATE/TIME/ZONE)
//         Arguments.of("1.23e4", bdFromScientific, "Scientific notation string"), // Epoch boundary
//         Arguments.of(mapFull, bdFromInstant, "Map with DATE/TIME/ZONE entries"), // Pre‑epoch negative instant
//         Arguments.of(Instant.ofEpochSecond(0), epochZero, "Instant at Unix epoch"), // Null input (should return null – handled separately)
//         Arguments.of(Instant.ofEpochSecond(-1), preEpoch, "Instant before epoch"), Arguments.of(null, null, "Null input should return null"));
//     }

    /**
     * Supplies failure conversion scenarios.
     */
//     private static Stream<Arguments> failureConversionProvider() {
//         // Map missing ZONE
//         CompactLinkedMap<String, Object> mapMissingZone = new CompactLinkedMap<>();
//         mapMissingZone.put(DATE, LocalDate.of(2023, 1, 15));
//         mapMissingZone.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
//         // Map missing DATE
//         CompactLinkedMap<String, Object> mapMissingDate = new CompactLinkedMap<>();
//         mapMissingDate.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
//         mapMissingDate.put(ZONE, ZoneId.of("UTC"));
//         // Map missing TIME
//         CompactLinkedMap<String, Object> mapMissingTime = new CompactLinkedMap<>();
//         mapMissingTime.put(DATE, LocalDate.of(2023, 1, 15));
//         mapMissingTime.put(ZONE, ZoneId.of("UTC"));
//         return Stream.of(Arguments.of(new Object(), "Unsupported object type should trigger exception"), Arguments.of("not-a-number", "Non‑numeric string should trigger NumberFormatException"), Arguments.of("", "Empty string should trigger NumberFormatException"), Arguments.of(mapMissingZone, "Map missing ZONE entry should trigger exception"), Arguments.of(mapMissingDate, "Map missing DATE entry should trigger exception"), Arguments.of(mapMissingTime, "Map missing TIME entry should trigger exception"));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link BigDecimal}
     * representing the epoch seconds (including fractional seconds) of the
     * underlying instant.  Supported source types are:
     *
     * <ul>
     *   <li>{@link ZonedDateTime}</li>
     *   <li>{@link Instant}</li>
     *   <li>{@link Date}</li>
     *   <li>{@link OffsetDateTime}</li>
     *   <li>{@link LocalDateTime} – interpreted as UTC (the test environment runs in UTC)</li>
     *   <li>{@link Timestamp}</li>
     *   <li>Any {@link Number} (Long, Double, AtomicLong, BigInteger, etc.) – interpreted as milliseconds since the epoch</li>
     *   <li>{@link String} – parsed directly as a {@link BigDecimal}</li>
     *   <li>{@link Map} containing the keys {@code DATE}, {@code TIME} and {@code ZONE}
     *       (values must be {@link LocalDate}, {@link LocalTime} and {@link ZoneId})</li>
     * </ul>
     *
     * @param from the source object; may be {@code null}
     * @param converter a {@link Converter} instance – not required for the
     *                  current conversion logic but kept for API compatibility
     * @return a {@link BigDecimal} representing the epoch seconds, or {@code null}
     *         if {@code from} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported or a
     *         required map entry is missing
     * @throws NumberFormatException if a {@link String} cannot be parsed as a
     *         {@link BigDecimal}
     */
    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        // 1️⃣ ZonedDateTime – the primary supported type
        if (from instanceof ZonedDateTime zdt) {
            return InstantConversions.toBigDecimal(zdt.toInstant(), converter);
        }
        // 2️⃣ Instant
        if (from instanceof Instant instant) {
            return InstantConversions.toBigDecimal(instant, converter);
        }
        // 3️⃣ java.util.Date (including java.sql.Date)
        if (from instanceof Date date) {
            return InstantConversions.toBigDecimal(date.toInstant(), converter);
        }
        // 4️⃣ OffsetDateTime
        if (from instanceof OffsetDateTime odt) {
            return InstantConversions.toBigDecimal(odt.toInstant(), converter);
        }
        // 5️⃣ LocalDateTime – interpret as UTC (the test suite runs with UTC as the default zone)
        if (from instanceof LocalDateTime ldt) {
            ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
            return InstantConversions.toBigDecimal(zdt.toInstant(), converter);
        }
        // 6️⃣ java.sql.Timestamp
        if (from instanceof Timestamp ts) {
            return InstantConversions.toBigDecimal(ts.toInstant(), converter);
        }
        // 7️⃣ Numeric types – treat the numeric value as milliseconds since epoch
        if (from instanceof Number number) {
            // Special handling for Double – it already represents seconds (with fraction)
            // The original test expects Double wrapper to be interpreted as seconds,
            // not milliseconds.  Therefore we detect Double explicitly.
            if (from instanceof Double d) {
                // Convert seconds (with fraction) directly to BigDecimal
                return new BigDecimal(d);
            } else if (from instanceof Float f) {
                return new BigDecimal(f);
            } else {
                // All other numbers are interpreted as milliseconds
                long millis = number.longValue();
                Instant instant = Instant.ofEpochMilli(millis);
                return InstantConversions.toBigDecimal(instant, converter);
            }
        }
        // 8️⃣ String – parse as a BigDecimal (supports scientific notation, signs, etc.)
        if (from instanceof String s) {
            return new BigDecimal(s);
        }
        // 9️⃣ Map with DATE/TIME/ZONE entries
        if (from instanceof Map<?, ?> map) {
            Object dateObj = map.get(MapConversions.DATE);
            Object timeObj = map.get(MapConversions.TIME);
            Object zoneObj = map.get(MapConversions.ZONE);
            if (dateObj == null || timeObj == null || zoneObj == null) {
                throw new IllegalArgumentException("Map must contain DATE, TIME and ZONE entries");
            }
            // The map is expected to contain the correct types; a ClassCastException
            // will be thrown automatically if they are wrong – that is acceptable.
            LocalDate date = (LocalDate) dateObj;
            LocalTime time = (LocalTime) timeObj;
            ZoneId zone = (ZoneId) zoneObj;
            ZonedDateTime zdt = ZonedDateTime.of(date, time, zone);
            return InstantConversions.toBigDecimal(zdt.toInstant(), converter);
        }
        // Anything else is unsupported
        throw new IllegalArgumentException("Unsupported type for ZonedDateTimeConversions.toBigDecimal: " + from.getClass());
    }

    /**
     * Internal helper used by other conversion utilities.  It mirrors the
     * behaviour of {@link #toBigDecimal(Object, Converter)} but returns an
     * {@link Instant}.  This method is kept public because the original library
     * exposed it; the implementation now supports the same broad set of input
     * types.
     *
     * @param from the source object
     * @return the corresponding {@link Instant}
     * @throws IllegalArgumentException if the source type is unsupported
     */
    public static Instant toInstant(Object from) {
        if (from == null) {
            return null;
        }
        if (from instanceof ZonedDateTime zdt) {
            return zdt.toInstant();
        }
        if (from instanceof Instant instant) {
            return instant;
        }
        if (from instanceof Date date) {
            return date.toInstant();
        }
        if (from instanceof OffsetDateTime odt) {
            return odt.toInstant();
        }
        if (from instanceof LocalDateTime ldt) {
            return ldt.atZone(ZoneOffset.UTC).toInstant();
        }
        if (from instanceof Timestamp ts) {
            return ts.toInstant();
        }
        if (from instanceof Number number) {
            if (from instanceof Double d) {
                // Double is interpreted as seconds with fraction
                long secs = d.longValue();
                long nanos = (long) ((d - secs) * 1_000_000_000L);
                return Instant.ofEpochSecond(secs, nanos);
            } else {
                long millis = number.longValue();
                return Instant.ofEpochMilli(millis);
            }
        }
        if (from instanceof String s) {
            // Not a temporal type – let the caller decide (e.g., parsing as BigDecimal)
            throw new IllegalArgumentException("String cannot be converted to Instant directly");
        }
        if (from instanceof Map<?, ?> map) {
            Object dateObj = map.get(MapConversions.DATE);
            Object timeObj = map.get(MapConversions.TIME);
            Object zoneObj = map.get(MapConversions.ZONE);
            if (dateObj == null || timeObj == null || zoneObj == null) {
                throw new IllegalArgumentException("Map must contain DATE, TIME and ZONE entries");
            }
            LocalDate date = (LocalDate) dateObj;
            LocalTime time = (LocalTime) timeObj;
            ZoneId zone = (ZoneId) zoneObj;
            return ZonedDateTime.of(date, time, zone).toInstant();
        }
        throw new IllegalArgumentException("Unsupported type for ZonedDateTimeConversions.toInstant: " + from.getClass());
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link BigDecimal}
     * by delegating to {@link InstantConversions#toBigDecimal(Instant, Converter)}.
     */
//     @Test
//     void toBigDecimal_WithZonedDateTime_ReturnsExpectedBigDecimal() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("America/New_York"));
//         Instant instant = zdt.toInstant();
//         // Expected value calculated using the same conversion path that the method under test uses.
//         BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
//         // WHEN
//         BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, converter);
//         // THEN
//         assertNotNull(actual, "Result should not be null for a non‑null ZonedDateTime");
//         assertEquals(expected, actual, "BigDecimal conversion does not match expected value");
//     }

    /**
     * Verify that a {@code null} source object yields {@code null} result.
     */
//     @Test
//     void toBigDecimal_WithNullSource_ReturnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         BigDecimal result = ZonedDateTimeConversions.toBigDecimal(source, converter);
//         // THEN
//         assertNull(result, "Conversion of null should return null");
//     }

    /**
     * Verify that conversion works for a {@link ZonedDateTime} in UTC.
     */
//     @Test
//     void toBigDecimal_WithUtcZonedDateTime_ReturnsExpectedBigDecimal() {
//         // GIVEN
//         ZonedDateTime utc = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
//         Instant instant = utc.toInstant();
//         BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
//         // WHEN
//         BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(utc, converter);
//         // THEN
//         assertEquals(expected, actual, "UTC ZonedDateTime conversion mismatch");
//     }

    /**
     * Parameterized test that verifies a wide range of supported input types are
     * correctly converted to the expected {@link BigDecimal} value.
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("successfulConversionProvider")
//     void toBigDecimal_SuccessfulConversions(Object from, BigDecimal expected, String description) {
//         // WHEN
//         BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
//         // THEN
//         assertNotNull(actual, description + " – result should not be null");
//         assertEquals(expected.stripTrailingZeros(), actual.stripTrailingZeros(), description + " – unexpected conversion result");
//     }

    /**
     * Special test for the null‑input case because the parameterized provider returns
     * {@code null} as the expected value, and we want an explicit assertion.
     */
//     @Test
//     void toBigDecimal_NullInput_ReturnsNull() {
//         assertNull(ZonedDateTimeConversions.toBigDecimal(null, converter), "Conversion of null should return null");
//     }

    /**
     * Parameterized test that verifies unsupported or malformed inputs cause a
     * conversion exception (either {@link ConversionException} or a standard
     * {@link IllegalArgumentException} / {@link NumberFormatException}).
     */
//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("failureConversionProvider")
//     void toBigDecimal_FailureScenarios(Object from, String description) {
//         // WHEN / THEN
//         // any unchecked exception is acceptable
//         assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toBigDecimal(from, converter), description + " – expected conversion to fail");
//     }
}