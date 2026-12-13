package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * A real {@link Converter} instance used for all tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Helper that creates a Calendar set to the given epoch‑millis using UTC.
     */
    private static Calendar calendarAtUtc(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Helper that creates a {@link Calendar} with the supplied epoch‑millis (used for a test case).
     */
    private static Calendar calendarWithMillis(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Test data for all *valid* conversions that should produce a Calendar with the expected epoch millis.
     */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Long
        Arguments.of(123456789L, 123456789L, "Convert a Long value representing epoch milliseconds directly to a Calendar."), // java.util.Date
        Arguments.of(new Date(1622548800000L), 1622548800000L, "Convert a java.util.Date instance to a Calendar; the resulting Calendar should reflect the same instant."), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(1609459200000L), 1609459200000L, "Convert a java.time.Instant to a Calendar; the epoch milli of the Instant should be used."), // ISO‑8601 String
        Arguments.of("2022-01-01T00:00:00Z", 1640995200000L, "Convert an ISO‑8601 UTC date‑time string to a Calendar; the string is parsed to epoch milliseconds."), // java.sql.Timestamp (subclass of java.util.Date)
        Arguments.of(new Timestamp(1583020800000L), 1583020800000L, "Convert a java.sql.Timestamp (which extends java.util.Date) to a Calendar."), // BigDecimal (integral)
        Arguments.of(new BigDecimal("1234567890"), 1234567890L, "Convert a BigDecimal representing epoch milliseconds to a Calendar."), // BigInteger
        Arguments.of(new BigInteger("987654321"), 987654321L, "Convert a BigInteger representing epoch milliseconds to a Calendar."), // AtomicLong
        Arguments.of(new AtomicLong(555555555L), 555555555L, "Convert an AtomicLong containing epoch milliseconds to a Calendar."), // ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneId.of("UTC")), 1609459200000L, "ZonedDateTime with UTC zone should be converted to the same epoch milliseconds."), // OffsetDateTime (UTC)
        Arguments.of(OffsetDateTime.ofInstant(Instant.ofEpochMilli(1609459200000L), ZoneOffset.UTC), 1609459200000L, "OffsetDateTime with zero offset must yield the identical epoch milliseconds."), // LocalDateTime (interpreted as UTC)
        Arguments.of(LocalDateTime.of(2021, 2, 1, 12, 30, 45), 1612201845000L, "LocalDateTime is interpreted as UTC; the calculated epoch millis correspond to 2021‑02‑01T12:30:45Z."), // LocalDate (midnight UTC)
        Arguments.of(LocalDate.of(2021, 2, 1), 1612156800000L, "LocalDate is interpreted as midnight UTC of the given date."), // Calendar instance (copy)
        Arguments.of(calendarWithMillis(123456789L), 123456789L, "A Calendar that already holds a specific instant should be copied unchanged."), // Map with a "time" key
        Arguments.of(mapWithTimeKey(1622548800000L), 1622548800000L, "Map containing a 'time' key should be converted to the appropriate Calendar."));
    }

    /**
     * Test data for boundary epoch values.
     */
    static Stream<Arguments> boundaryEpochProvider() {
        return Stream.of(Arguments.of(0L, 0L, "Zero epoch milliseconds should produce a Calendar whose time is exactly the Unix epoch."), Arguments.of(-123456789L, -123456789L, "Negative epoch milliseconds (pre‑1970) must be preserved in the resulting Calendar."), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be accepted and stored unchanged in the Calendar."));
    }

    /**
     * Test data for inputs that must result in an exception.
     */
    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source
        Arguments.of(null, NullPointerException.class, "Passing a null source object must result in a NullPointerException."), // Unsupported type
        Arguments.of(new Object(), IllegalArgumentException.class, "An object of an unsupported type should cause an IllegalArgumentException."), // Null converter (source can be any non‑Number, e.g., a String)
        Arguments.of("dummy", NullPointerException.class, "Passing a null Converter should cause an immediate NullPointerException before any conversion logic is executed."), // Invalid ISO‑8601 string (non‑numeric, non‑date)
        Arguments.of("not-a-date-or-number", IllegalArgumentException.class, "A string that cannot be parsed as an ISO‑8601 date‑time nor as a numeric value must trigger an IllegalArgumentException."), // Invalid month in ISO‑8601 string
        Arguments.of("2022-13-01T00:00:00Z", IllegalArgumentException.class, "A syntactically ISO‑8601 string with an invalid month should result in an IllegalArgumentException (date‑time parsing failure)."), // Empty string
        Arguments.of("", IllegalArgumentException.class, "An empty string cannot be interpreted as a date or number and must cause an IllegalArgumentException."), // Numeric overflow – BigDecimal > Long.MAX_VALUE
        Arguments.of(new BigDecimal("9223372036854775808"), IllegalArgumentException.class, "A BigDecimal whose value exceeds Long.MAX_VALUE cannot be represented as epoch milliseconds and should raise an IllegalArgumentException."), // Numeric overflow – BigInteger > Long.MAX_VALUE
        Arguments.of(new BigInteger("9223372036854775808"), IllegalArgumentException.class, "A BigInteger larger than Long.MAX_VALUE must cause an IllegalArgumentException during conversion to long."), // Fractional numeric value – BigDecimal
        Arguments.of(new BigDecimal("12345.678"), IllegalArgumentException.class, "A decimal number with a fractional part cannot be mapped to a whole millisecond epoch value and should raise an IllegalArgumentException."), // Fractional numeric value – String
        Arguments.of("12345.678", IllegalArgumentException.class, "A numeric string containing a decimal point must be rejected because epoch milliseconds must be integral."), // Unsupported temporal type – Duration
        Arguments.of(Duration.ofSeconds(10), IllegalArgumentException.class, "Temporal types that do not represent an instant (e.g., Duration) are unsupported and should cause an IllegalArgumentException."));
    }

    /**
     * Helper to create a Map with a single "time" entry.
     */
    private static Map<String, Object> mapWithTimeKey(long epochMillis) {
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        return map;
    }

    @Test
    void toCalendar_fromLong_returnsCorrectCalendar() {
        // 2021‑06‑01T12:00:00Z
        long epochMillis = 1_622_548_800_000L;
        Calendar result = InstantConversions.toCalendar(epochMillis, converter);
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the supplied long value");
    }

    @Test
    void toCalendar_fromDate_returnsCorrectCalendar() {
        long epochMillis = 1_622_548_800_000L;
        Date date = new Date(epochMillis);
        Calendar result = InstantConversions.toCalendar(date, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the Date's epoch millis");
    }

    @Test
    void toCalendar_fromInstant_returnsCorrectCalendar() {
        long epochMillis = 1_622_548_800_000L;
        Instant instant = Instant.ofEpochMilli(epochMillis);
        Calendar result = InstantConversions.toCalendar(instant, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTimeInMillis(), "Calendar time should match the Instant's epoch millis");
    }

    @Test
    void toCalendar_fromNull_returnsEpochZeroCalendar() {
        // According to Converter's null handling, a null source converted to a numeric primitive yields 0.
        Calendar result = InstantConversions.toCalendar(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTimeInMillis(), "Null source should be converted to a Calendar at epoch 0");
    }

    @Test
    void toCalendar_fromStringNumber_returnsCorrectCalendar() {
        // Converter can turn a numeric string into a long.
        String numericString = "1622548800000";
        Calendar result = InstantConversions.toCalendar(numericString, converter);
        assertNotNull(result);
        assertEquals(1_622_548_800_000L, result.getTimeInMillis(), "String containing a number should be parsed to the correct epoch millis");
    }

    @Test
    void toCalendar_fromMapWithTimeKey_returnsCorrectCalendar() {
        // A map with a "time" key is a supported conversion for date‑time types.
        long epochMillis = 1_622_548_800_000L;
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("time", epochMillis);
        Calendar result = InstantConversions.toCalendar(map, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTimeInMillis(), "Map containing a 'time' key should be converted to the appropriate Calendar");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toCalendar_validConversions(Object from, long expectedMillis, String description) {
        Calendar result = InstantConversions.toCalendar(from, converter);
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), () -> "Calendar time should match expected epoch millis for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryEpochProvider")
    void toCalendar_boundaryEpochValues(Long from, long expectedMillis, String description) {
        Calendar result = InstantConversions.toCalendar(from, converter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis(), () -> "Boundary test failed for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void toCalendar_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        // Determine whether this test case is the special “null converter” scenario.
        boolean useNullConverter = expectedException == NullPointerException.class && from != null && !(from instanceof Number) && description.toLowerCase().contains("null converter");
        Converter usedConverter = useNullConverter ? null : converter;
        assertThrows(expectedException, () -> InstantConversions.toCalendar(from, usedConverter), () -> "Expected exception for case: " + description);
    }
}