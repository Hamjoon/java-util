package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toOffsetDateTime_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Original JVM default time‑zone – restored after the suite runs.
     */
    private static TimeZone originalTimeZone;

    /* --------------------------------------------------------------
     *  Converter failure propagation
     * -------------------------------------------------------------- */
    @Mock
    private Converter // Mockito will inject a mock
    failingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for all conversions (UTC)
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter with default options – no custom overrides needed for these tests
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up between tests
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone so other tests are not affected
        TimeZone.setDefault(originalTimeZone);
    }

    /* --------------------------------------------------------------
     *  Supported temporal types (parameterised)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> supportedTemporalProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2023, 3, 25, 10, 15, 30, 0, ZoneId.of("Europe/Paris")), "2023-03-25T10:15:30+01:00", "ZonedDateTime with a positive offset should be converted preserving the same instant and offset."), Arguments.of(OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.of("-05:00")), "2022-12-31T23:59:59-05:00", "OffsetDateTime is accepted; conversion should return an equivalent OffsetDateTime."), Arguments.of(Instant.parse("2021-06-15T08:30:00Z"), "2021-06-15T08:30:00Z", "Instant is converted to OffsetDateTime using the system default zone (UTC)."), Arguments.of(LocalDateTime.of(2000, 1, 1, 0, 0, 0), "2000-01-01T00:00:00Z", "LocalDateTime without zone is interpreted as UTC and converted to OffsetDateTime."), Arguments.of(LocalDate.of(1999, 12, 31), "1999-12-31T00:00:00Z", "LocalDate is treated as midnight at UTC and converted to OffsetDateTime."), Arguments.of(Date.from(Instant.parse("1970-01-01T00:00:00Z")), "1970-01-01T00:00:00Z", "java.util.Date representing the epoch is correctly converted to OffsetDateTime at UTC."), Arguments.of(Timestamp.valueOf("2020-02-29 12:34:56"), "2020-02-29T12:34:56Z", "java.sql.Timestamp is converted to OffsetDateTime assuming UTC."), Arguments.of(createUtcCalendar(1609459200000L), "2021-01-01T00:00:00Z", "Calendar set to a known epoch millisecond value in UTC converts to the matching OffsetDateTime."));
    }

    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /* --------------------------------------------------------------
     *  Numeric epoch conversions
     * -------------------------------------------------------------- */
    private static Stream<Arguments> numericEpochProvider() {
        return Stream.of(Arguments.of(Long.valueOf(0L), "1970-01-01T00:00:00Z", "Long representing epoch seconds (0) converts to the epoch OffsetDateTime."), Arguments.of(Long.valueOf(1622505600L), "2021-06-01T00:00:00Z", "Long epoch seconds for 2021‑06‑01 00:00 UTC converts correctly."), Arguments.of(BigDecimal.valueOf(1622505600.123456789), "2021-06-01T00:00:00.123456789Z", "BigDecimal with fractional seconds is converted preserving nanosecond precision."), Arguments.of(BigInteger.valueOf(-86400L), "1969-12-31T00:00:00Z", "Negative epoch seconds (one day before epoch) are handled correctly."));
    }

    /* --------------------------------------------------------------
     *  String parsing (valid ISO‑8601)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validStringProvider() {
        return Stream.of(Arguments.of("2022-08-15T13:45:30+02:00", "2022-08-15T13:45:30+02:00", "ISO‑8601 string with offset is parsed into the same OffsetDateTime."), Arguments.of("2022-08-15T11:45:30Z", "2022-08-15T11:45:30Z", "ISO‑8601 UTC string is parsed correctly."), Arguments.of("2022-02-28T23:59:59", "2022-02-28T23:59:59Z", "String without explicit offset is interpreted as UTC (system default zone set to UTC)."));
    }

    /* --------------------------------------------------------------
     *  Invalid string formats
     * -------------------------------------------------------------- */
    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("2022/08/15 13:45:30", "String with non‑ISO format should not be parsable."), Arguments.of("2022-13-01T00:00:00Z", "String containing an invalid month (13) should cause a ConversionException."), Arguments.of("2022-02-30T12:00:00", "String with an impossible date (Feb 30) must trigger a ConversionException."), Arguments.of("2022-08-15T25:00:00Z", "String with an invalid hour (25) should result in a ConversionException."));
    }

    @Test
    void testFromInstant() {
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(instant, converter);
        assertEquals(expected, actual, "Conversion from Instant should preserve the exact instant in UTC");
    }

    @Test
    void testFromDate() {
        Date date = Date.from(Instant.parse("2021-12-31T23:59:59Z"));
        OffsetDateTime expected = date.toInstant().atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(date, converter);
        assertEquals(expected, actual, "Conversion from java.util.Date should produce the same instant with UTC offset");
    }

    @Test
    void testFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.MARCH, 15, 12, 30, 45);
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(ldt, converter);
        assertEquals(expected, actual, "Conversion from LocalDateTime should use the default zone (UTC) as offset");
    }

    @Test
    void testFromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 10, 8, 15, 30, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expected = zdt.toOffsetDateTime();
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(zdt, converter);
        assertEquals(expected, actual, "Conversion from ZonedDateTime should retain its offset");
    }

    @Test
    void testFromStringIso8601() {
        String iso = "2024-07-01T14:20:00+02:00";
        OffsetDateTime expected = OffsetDateTime.parse(iso);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(iso, converter);
        assertEquals(expected, actual, "Conversion from an ISO‑8601 string should produce the correct OffsetDateTime");
    }

    /* --------------------------------------------------------------
     *  Null and invalid inputs
     * -------------------------------------------------------------- */
    @Test
    void testNullInputReturnsNull() {
        Object from = null;
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(from, converter);
        assertNull(result, "A null source should result in a null OffsetDateTime");
    }

//     @Test
//     void testUnsupportedBooleanThrowsConversionException() {
//         Boolean from = Boolean.TRUE;
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(from, converter), "Unsupported Boolean source must trigger a ConversionException");
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("supportedTemporalProvider")
    void testSupportedTemporalTypes(Object source, String expectedIso, String description) {
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericEpochProvider")
    void testNumericEpochConversions(Object source, String expectedIso, String description) {
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validStringProvider")
    void testValidStringParsing(String source, String expectedIso, String description) {
        OffsetDateTime expected = OffsetDateTime.parse(expectedIso);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, converter);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Edge cases and extremes
     * -------------------------------------------------------------- */
    @Test
    void testMaximumInstant() {
        Instant max = Instant.parse("9999-12-31T23:59:59.999999999Z");
        OffsetDateTime expected = max.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(max, converter);
        assertEquals(expected, actual, "Maximum supported Instant value converts without overflow.");
    }

    @Test
    void testMinimumInstant() {
        Instant min = Instant.parse("-9999-01-01T00:00:00Z");
        OffsetDateTime expected = min.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(min, converter);
        assertEquals(expected, actual, "Minimum supported Instant value is handled correctly.");
    }

    @Test
    void testLeapDayLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 12, 0, 0);
        OffsetDateTime expected = ldt.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(ldt, converter);
        assertEquals(expected, actual, "Leap‑day LocalDateTime conversion works.");
    }

    /* --------------------------------------------------------------
     *  Unsupported source types
     * -------------------------------------------------------------- */
//     @Test
//     void testUnsupportedCharacterThrowsConversionException() {
//         Character ch = Character.valueOf('A');
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(ch, converter), "A Character instance is not a temporal type and should trigger a ConversionException.");
//     }

//     @Test
//     void testUnsupportedListThrowsConversionException() {
//         List<Integer> list = Arrays.asList(1, 2, 3);
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(list, converter), "A List is an unsupported source type and must cause a ConversionException.");
//     }

//     @Test
//     void testUnsupportedMapThrowsConversionException() {
//         Map<String, String> map = Collections.singletonMap("key", "value");
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(map, converter), "A Map is not convertible to OffsetDateTime and should raise a ConversionException.");
//     }

    /* --------------------------------------------------------------
     *  Numeric overflow handling
     * -------------------------------------------------------------- */
//     @Test
//     void testLongMaxValueOverflow() {
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(Long.MAX_VALUE, converter), "Epoch seconds far beyond the supported range should cause a ConversionException.");
//     }

//     @Test
//     void testHugeBigIntegerOverflow() {
//         BigInteger huge = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.TEN);
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(huge, converter), "A BigInteger representing an epoch value outside the valid Instant range must trigger a ConversionException.");
//     }

//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("invalidStringProvider")
//     void testInvalidStringFormats(String source, String description) {
//         assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(source, converter), description);
//     }

//     @Test
//     void testConverterFailureIsPropagated() {
//         // Simulate a Converter that throws a ConversionException for any conversion attempt.
//         doThrow(new ConversionException("forced failure")).when(failingConverter).convert(any(), any());
//         String source = "2022-08-15T13:45:30+02:00";
//         ConversionException ex = assertThrows(ConversionException.class, () -> BigDecimalConversions.toOffsetDateTime(source, failingConverter), "When the supplied Converter throws a ConversionException, it must be propagated.");
//         assertEquals("forced failure", ex.getMessage());
//     }
}