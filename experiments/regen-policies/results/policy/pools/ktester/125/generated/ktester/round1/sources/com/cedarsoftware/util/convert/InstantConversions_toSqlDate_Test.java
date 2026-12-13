package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.provider.Arguments;
import java.util.TimeZone;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toSqlDate_Test {

    /**
     * Shared {@code Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared real Converter used by most test cases.
     */
    private static Converter defaultConverter;

    /**
     * Mocked Converter for the custom‑converter test.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Use the library‑provided default options instead of trying to instantiate the abstract class.
//         ConverterOptions defaultOptions = ConverterOptions.defaultOptions();
        converter = new Converter(defaultOptions);
        defaultConverter = new Converter(defaultOptions);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Provides numeric inputs that should be converted to the same epoch millis.
     */
    private static Stream<Arguments> numericInputs() {
        // 2021‑07‑01T00:00:00Z
        long epoch = 1_625_097_600_000L;
        return Stream.of(// Long
        Arguments.of(epoch, epoch), // BigDecimal
        Arguments.of(new BigDecimal(epoch), epoch), // BigInteger
        Arguments.of(new BigInteger(Long.toString(epoch)), epoch));
    }

    /**
     * Provides date‑time objects that should resolve to the same epoch millis.
     */
    private static Stream<Arguments> dateTimeInputs() {
        // 2021‑07‑01T00:00:00Z
        long epoch = 1_625_097_600_000L;
        ZoneId zone = ZoneId.systemDefault();
        // LocalDate / LocalDateTime are interpreted as start‑of‑day in the default zone.
        long expectedFromLocalDate = LocalDate.of(2021, 7, 1).atStartOfDay(zone).toInstant().toEpochMilli();
        long expectedFromLocalDateTime = LocalDateTime.of(2021, 7, 1, 0, 0, 0).atZone(zone).toInstant().toEpochMilli();
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.setTimeInMillis(epoch);
        return Stream.of(// java.util.Date
        Arguments.of(new Date(epoch), epoch), // Instant
        Arguments.of(Instant.ofEpochMilli(epoch), epoch), // LocalDate
        Arguments.of(LocalDate.of(2021, 7, 1), expectedFromLocalDate), // LocalDateTime
        Arguments.of(LocalDateTime.of(2021, 7, 1, 0, 0, 0), expectedFromLocalDateTime), // Timestamp
        Arguments.of(Timestamp.valueOf("2021-07-01 00:00:00"), epoch), // Calendar (UTC)
        Arguments.of(utcCal, epoch));
    }

    /**
     * Verify that a {@link Long} value is converted to a {@link java.util.Date}
     * with the same epoch milliseconds.
     */
    @Test
    void toSqlDate_givenLong_returnsDateWithSameEpoch() {
        // GIVEN
        // 2021‑06‑01T12:00:00Z
        long epochMillis = 1_622_548_800_000L;
        // boxed Long
        Long source = epochMillis;
        // WHEN
        java.util.Date result = InstantConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(), "Date epoch milliseconds should match the supplied Long value");
    }

    /**
     * Verify that a {@link java.util.Date} instance is converted back to an equivalent
     * {@link java.util.Date}.  The conversion path goes through {@code toLong},
     * which should extract the same millisecond value.
     */
    @Test
    void toSqlDate_givenDate_returnsEqualDate() {
        // GIVEN
        java.util.Date original = new java.util.Date(1_622_548_800_000L);
        // WHEN
        java.util.Date result = InstantConversions.toSqlDate(original, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(original.getTime(), result.getTime(), "Resulting Date should have the same epoch as the original Date");
    }

    /**
     * Verify null handling – when {@code from} is {@code null} the conversion
     * should follow the {@code Converter} contract and return {@code 0L},
     * which translates to the epoch start (1970‑01‑01T00:00:00Z).
     */
    @Test
    void toSqlDate_givenNull_returnsEpochStartDate() {
        // GIVEN
        Object source = null;
        // WHEN
        java.util.Date result = InstantConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null even for null input");
        assertEquals(0L, result.getTime(), "Null input should be converted to epoch start (0 milliseconds)");
    }

    /**
     * Verify that a {@link String} representing a numeric epoch value is correctly
     * interpreted.  The {@code Converter} can turn a numeric string into a {@code Long},
     * which {@code toLong} then uses.
     */
    @Test
    void toSqlDate_givenStringNumber_returnsCorrespondingDate() {
        // GIVEN
        String source = "1622548800000";
        // WHEN
        java.util.Date result = InstantConversions.toSqlDate(source, converter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(1_622_548_800_000L, result.getTime(), "String numeric value should be converted to the correct epoch milliseconds");
    }

    @ParameterizedTest(name = "[{index}] numeric input {0} should produce Date with epoch {1}")
    @MethodSource("numericInputs")
    void toSqlDate_numericTypes(Object input, long expectedEpoch) {
        // WHEN
        Date result = InstantConversions.toSqlDate(input, defaultConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpoch, result.getTime(), () -> "Epoch millis mismatch for input: " + input);
    }

    @ParameterizedTest(name = "[{index}] {0} should be converted to Date with epoch {1}")
    @MethodSource("dateTimeInputs")
    void toSqlDate_dateTimeObjects(Object input, long expectedEpoch) {
        // WHEN
        Date result = InstantConversions.toSqlDate(input, defaultConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpoch, result.getTime(), () -> "Epoch millis mismatch for input type: " + input.getClass().getSimpleName());
    }

    @Test
    void toSqlDate_usingCustomConverter_parsesIsoDateString() {
        // GIVEN – a simple ISO‑date string
        String isoDate = "2021-07-01";
        // The mock is programmed to return the expected epoch when asked to convert the
        // string to a Long. The actual library delegates to Converter.convert(...).
        long expectedEpoch = 1_625_097_600_000L;
        when(mockConverter.convert(eq(isoDate), eq(Long.class))).thenReturn(expectedEpoch);
        // WHEN
        Date result = InstantConversions.toSqlDate(isoDate, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpoch, result.getTime(), "Custom converter should produce the epoch derived from the ISO string");
    }

    @Test
    void toSqlDate_unsupportedObject_throwsIllegalArgumentException() {
        // GIVEN – an object that InstantConversions.toLong cannot handle
        Object unsupported = new Object();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> InstantConversions.toSqlDate(unsupported, defaultConverter), "Unsupported source type should trigger IllegalArgumentException");
    }

    @Test
    void toSqlDate_nonNumericString_throwsNumberFormatException() {
        // GIVEN – a string that cannot be parsed as a number
        String badNumber = "not-a-number";
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> InstantConversions.toSqlDate(badNumber, defaultConverter), "Non‑numeric string should result in NumberFormatException");
    }

    @Test
    void toSqlDate_nullInput_withoutConverter_throwsNullPointerException() {
        // GIVEN – null source and a null converter (simulating a missing converter)
        Object source = null;
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toSqlDate(source, nullConverter), "Null source with null converter should throw NullPointerException");
    }

    @Test
    void toSqlDate_nullInput_withDefaultConverter_returnsEpochStart() {
        // GIVEN – null source but a valid default converter (the library treats null as 0L)
        Object source = null;
        // WHEN
        Date result = InstantConversions.toSqlDate(source, defaultConverter);
        // THEN
        assertNotNull(result, "Result must not be null even for null input");
        assertEquals(0L, result.getTime(), "Null input with a valid Converter should be interpreted as epoch start (0 ms)");
    }
}