package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.DATE;
import static com.cedarsoftware.util.convert.MapConversions.TIME;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import com.cedarsoftware.util.CompactLinkedMap;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigDecimal_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Supplies successful conversion scenarios.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        // Helper constants
        Instant instantSample = Instant.parse("2023-01-15T12:34:56.789Z");
        BigDecimal bdFromInstant = new BigDecimal("1673780096.789");
        Date dateSample = new Date(1673780096789L);
        ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000, ZoneId.of("UTC"));
        OffsetDateTime odtPlus2 = OffsetDateTime.of(2023, 1, 15, 14, 34, 56, 0, ZoneOffset.ofHours(2));
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 15, 12, 34, 56, 789_000_000);
        Timestamp ts = Timestamp.from(instantSample);
        AtomicLong atomicLong = new AtomicLong(1673780096789L);
        BigInteger bigInt = new BigInteger("1673780096789");
        BigDecimal bdFromLong = new BigDecimal("1673780096.789");
        BigDecimal bdFromDouble = new BigDecimal("1673780096.789");
        BigDecimal bdFromString = new BigDecimal("12345.6789");
        BigDecimal bdFromNegString = new BigDecimal("-987.65");
        // 1.23e4
        BigDecimal bdFromScientific = new BigDecimal("12300");
        BigDecimal epochZero = new BigDecimal("0");
        BigDecimal preEpoch = new BigDecimal("-1");
        // Map containing DATE/TIME/ZONE
        CompactLinkedMap<String, Object> mapFull = new CompactLinkedMap<>();
        mapFull.put(DATE, LocalDate.of(2023, 1, 15));
        mapFull.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
        mapFull.put(ZONE, ZoneId.of("UTC"));
        return Stream.of(// Instant conversion
        Arguments.of(instantSample, bdFromInstant, "Instant should become epoch seconds with nanos"), // java.util.Date conversion
        Arguments.of(dateSample, bdFromInstant, "Date (millis) should be converted via Instant"), // ZonedDateTime (UTC)
        Arguments.of(zdtUtc, bdFromInstant, "ZonedDateTime in UTC should match Instant conversion"), // OffsetDateTime (+02:00) maps to same instant as above
        Arguments.of(odtPlus2, new BigDecimal("1673780096"), "OffsetDateTime with +02:00 offset"), // LocalDateTime interpreted using default zone (UTC in test)
        Arguments.of(ldt, bdFromInstant, "LocalDateTime interpreted as UTC"), // Timestamp conversion
        Arguments.of(ts, bdFromInstant, "Timestamp should preserve nanosecond precision"), // AtomicLong (millis) conversion
        Arguments.of(atomicLong, bdFromInstant, "AtomicLong (millis) conversion"), // BigInteger (millis) conversion
        Arguments.of(bigInt, bdFromInstant, "BigInteger (millis) conversion"), // Long wrapper (millis)
        Arguments.of(Long.valueOf(1673780096789L), bdFromInstant, "Long wrapper conversion"), // Double wrapper (seconds)
        Arguments.of(Double.valueOf(1673780096.789), bdFromDouble, "Double wrapper conversion"), // Numeric string
        Arguments.of("12345.6789", bdFromString, "Plain numeric string"), // Negative numeric string
        Arguments.of("-987.65", bdFromNegString, "Negative numeric string"), // Scientific notation string
        Arguments.of("1.23e4", bdFromScientific, "Scientific notation string"), // Map conversion (DATE/TIME/ZONE)
        Arguments.of(mapFull, bdFromInstant, "Map with DATE/TIME/ZONE entries"), // Epoch boundary
        Arguments.of(Instant.ofEpochSecond(0), epochZero, "Instant at Unix epoch"), // Pre‑epoch negative instant
        Arguments.of(Instant.ofEpochSecond(-1), preEpoch, "Instant before epoch"), // Null input (should return null – handled separately)
        Arguments.of(null, null, "Null input should return null"));
    }

    /**
     * Supplies failure conversion scenarios.
     */
    private static Stream<Arguments> failureConversionProvider() {
        // Map missing ZONE
        CompactLinkedMap<String, Object> mapMissingZone = new CompactLinkedMap<>();
        mapMissingZone.put(DATE, LocalDate.of(2023, 1, 15));
        mapMissingZone.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
        // Map missing DATE
        CompactLinkedMap<String, Object> mapMissingDate = new CompactLinkedMap<>();
        mapMissingDate.put(TIME, LocalTime.of(12, 34, 56, 789_000_000));
        mapMissingDate.put(ZONE, ZoneId.of("UTC"));
        // Map missing TIME
        CompactLinkedMap<String, Object> mapMissingTime = new CompactLinkedMap<>();
        mapMissingTime.put(DATE, LocalDate.of(2023, 1, 15));
        mapMissingTime.put(ZONE, ZoneId.of("UTC"));
        return Stream.of(Arguments.of(new Object(), "Unsupported object type should trigger exception"), Arguments.of("not-a-number", "Non‑numeric string should trigger NumberFormatException"), Arguments.of("", "Empty string should trigger NumberFormatException"), Arguments.of(mapMissingZone, "Map missing ZONE entry should trigger exception"), Arguments.of(mapMissingDate, "Map missing DATE entry should trigger exception"), Arguments.of(mapMissingTime, "Map missing TIME entry should trigger exception"));
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to a {@link BigDecimal}
     * by delegating to {@link InstantConversions#toBigDecimal(Instant, Converter)}.
     */
    @Test
    void toBigDecimal_WithZonedDateTime_ReturnsExpectedBigDecimal() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 123_456_789, ZoneId.of("America/New_York"));
        Instant instant = zdt.toInstant();
        // Expected value calculated using the same conversion path that the method under test uses.
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        // WHEN
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, converter);
        // THEN
        assertNotNull(actual, "Result should not be null for a non‑null ZonedDateTime");
        assertEquals(expected, actual, "BigDecimal conversion does not match expected value");
    }

    /**
     * Verify that a {@code null} source object yields {@code null} result.
     */
    @Test
    void toBigDecimal_WithNullSource_ReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(source, converter);
        // THEN
        assertNull(result, "Conversion of null should return null");
    }

    /**
     * Verify that conversion works for a {@link ZonedDateTime} in UTC.
     */
    @Test
    void toBigDecimal_WithUtcZonedDateTime_ReturnsExpectedBigDecimal() {
        // GIVEN
        ZonedDateTime utc = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Instant instant = utc.toInstant();
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        // WHEN
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(utc, converter);
        // THEN
        assertEquals(expected, actual, "UTC ZonedDateTime conversion mismatch");
    }

    /**
     * Parameterized test that verifies a wide range of supported input types are
     * correctly converted to the expected {@link BigDecimal} value.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_SuccessfulConversions(Object from, BigDecimal expected, String description) {
        // WHEN
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
        // THEN
        assertNotNull(actual, description + " – result should not be null");
        assertEquals(expected.stripTrailingZeros(), actual.stripTrailingZeros(), description + " – unexpected conversion result");
    }

    /**
     * Special test for the null‑input case because the parameterized provider returns
     * {@code null} as the expected value, and we want an explicit assertion.
     */
    @Test
    void toBigDecimal_NullInput_ReturnsNull() {
        assertNull(ZonedDateTimeConversions.toBigDecimal(null, converter), "Conversion of null should return null");
    }

    /**
     * Parameterized test that verifies unsupported or malformed inputs cause a
     * conversion exception (either {@link ConversionException} or a standard
     * {@link IllegalArgumentException} / {@link NumberFormatException}).
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("failureConversionProvider")
    void toBigDecimal_FailureScenarios(Object from, String description) {
        // WHEN / THEN
        // any unchecked exception is acceptable
        assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toBigDecimal(from, converter), description + " – expected conversion to fail");
    }
}