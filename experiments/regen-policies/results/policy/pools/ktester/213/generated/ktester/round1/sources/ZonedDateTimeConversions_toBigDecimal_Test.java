package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toBigDecimal_Test {

    // real instance – not mocked, but its behaviour is not exercised directly
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance
//         converter = new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> validTemporalProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), "1672531200", "ZonedDateTime in UTC should be converted to epoch seconds"), Arguments.of(OffsetDateTime.of(2023, 1, 1, 12, 30, 15, 123_000_000, ZoneOffset.ofHours(2)), "1672571415.123", "OffsetDateTime with +02:00 offset normalized to UTC"), Arguments.of(LocalDateTime.of(2023, 1, 1, 0, 0, 0, 0), "1672531200", "LocalDateTime interpreted in UTC"), Arguments.of(Instant.ofEpochSecond(1672531200, 456_000_000), "1672531200.456", "Instant with nanosecond part reflected as fractional part"), Arguments.of(Date.from(Instant.ofEpochSecond(1672531200)), "1672531200", "java.util.Date converted to whole‑second BigDecimal"), Arguments.of(createUtcCalendar(1672531200000L), "1672531200", "Calendar instance in UTC yields same epoch seconds"), Arguments.of(ZonedDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), "1672549200", "ZonedDateTime in non‑UTC zone normalized to UTC"), Arguments.of(LocalDate.of(2023, 1, 1), "1672531200", "LocalDate interpreted as start of day UTC"), Arguments.of(YearMonth.of(2023, 1), "1672531200", "YearMonth treated as first day of month UTC"), Arguments.of(Year.of(2023), "1672531200", "Year converted to start of year UTC"), Arguments.of(createTimestamp(1672531200000L, 123_456_789), "1672531200.123456789", "Timestamp containing both ms and ns parts"));
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> validNumericStringProvider() {
        return Stream.of(Arguments.of(Long.valueOf(1672531200000L), "1672531200", "Long representing milliseconds converted to seconds"), Arguments.of("1672531200.789", "1672531200.789", "String containing a decimal number parsed correctly"), Arguments.of(new BigDecimal("12345.678"), "12345.678", "BigDecimal passed directly should be unchanged"), Arguments.of("1.6725312E9", "1672531200", "Scientific notation parsed correctly"), Arguments.of(" 1672531200.5 ", "1672531200.5", "Whitespace‑trimmed string parsed correctly"), Arguments.of("+1672531200", "1672531200", "String with plus sign parsed as positive number"), Arguments.of(new AtomicLong(1672531200000L), "1672531200", "AtomicLong representing milliseconds converted to seconds"), Arguments.of(new BigInteger("1672531200000"), "1672531200", "BigInteger interpreted as milliseconds converted to seconds"), Arguments.of(Double.valueOf(1672531200.456), "1672531200.456", "Double value taken as seconds with fraction"));
    }

    // -----------------------------------------------------------------------
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Unsupported Boolean should cause IllegalArgumentException"), Arguments.of("not-a-number", NumberFormatException.class, "Unparseable numeric string should trigger NumberFormatException"), Arguments.of(MonthDay.of(2, 29), IllegalArgumentException.class, "MonthDay lacks year component – should raise IllegalArgumentException"), Arguments.of("", NumberFormatException.class, "Empty string cannot be parsed as a number"), Arguments.of("   ", NumberFormatException.class, "Whitespace‑only string should trigger NumberFormatException"), Arguments.of("1.2e", NumberFormatException.class, "Malformed scientific notation should trigger NumberFormatException"), Arguments.of(new UUID(0L, 0L), IllegalArgumentException.class, "UUID is not a supported source type"), Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object instance should cause IllegalArgumentException"), Arguments.of(Double.NaN, IllegalArgumentException.class, "NaN cannot be interpreted as a valid epoch second"), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Infinite double value is not a valid timestamp"));
    }

    // -----------------------------------------------------------------------
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Timestamp createTimestamp(long epochMilli, int nanos) {
        Timestamp ts = new Timestamp(epochMilli);
        ts.setNanos(nanos);
        return ts;
    }

    /**
     * Verify that {@code ZonedDateTimeConversions.toBigDecimal(Object, Converter)} delegates to
     * {@code ZonedDateTimeConversions.toInstant(...)} and then to {@code InstantConversions.toBigDecimal(...)}.
     * The static methods are mocked so that the test is isolated from the actual conversion logic.
     */
    @Test
    void testToBigDecimal_DelegatesCorrectly() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.parse("2023-01-01T12:34:56.123456789Z");
        Instant mockedInstant = Instant.parse("2023-01-01T12:34:56.123456789Z");
        BigDecimal expected = new BigDecimal("12345.6789");
        // Mock the static methods of the two conversion helper classes
        try (MockedStatic<ZonedDateTimeConversions> zdtMock = mockStatic(ZonedDateTimeConversions.class);
            MockedStatic<InstantConversions> instantMock = mockStatic(InstantConversions.class)) {
            // WHEN the internal toInstant is called, return the mocked instant
            zdtMock.when(() -> ZonedDateTimeConversions.toInstant(source, converter)).thenReturn(mockedInstant);
            // WHEN the Instant conversion to BigDecimal is called, return the expected value
            instantMock.when(() -> InstantConversions.toBigDecimal(mockedInstant, converter)).thenReturn(expected);
            // WHEN
            BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(source, converter);
            // THEN
            assertEquals(expected, actual, "The returned BigDecimal should be the one supplied by the mocked Instant conversion.");
            // Verify that the static helpers were invoked exactly once with the correct arguments
            zdtMock.verify(() -> ZonedDateTimeConversions.toInstant(source, converter), times(1));
            instantMock.verify(() -> InstantConversions.toBigDecimal(mockedInstant, converter), times(1));
        }
    }

    /**
     * Verify the behaviour when the source object is {@code null}.
     * The contract of the conversion chain is that a {@code null} source results in {@code null}
     * for the final BigDecimal.
     */
    @Test
    void testToBigDecimal_NullSourceReturnsNull() {
        // GIVEN
        Object source = null;
        // Mock the static methods to return null for a null source
        try (MockedStatic<ZonedDateTimeConversions> zdtMock = mockStatic(ZonedDateTimeConversions.class);
            MockedStatic<InstantConversions> instantMock = mockStatic(InstantConversions.class)) {
            zdtMock.when(() -> ZonedDateTimeConversions.toInstant(source, converter)).thenReturn(null);
            instantMock.when(() -> InstantConversions.toBigDecimal(null, converter)).thenReturn(null);
            // WHEN
            BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(source, converter);
            // THEN
            assertNull(actual, "Converting a null source should yield a null BigDecimal.");
            // Verify the delegation chain was still exercised
            zdtMock.verify(() -> ZonedDateTimeConversions.toInstant(source, converter), times(1));
            instantMock.verify(() -> InstantConversions.toBigDecimal(null, converter), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validTemporalProvider")
    void testToBigDecimal_ValidTemporal(Object from, String expectedStr, String description) {
        BigDecimal expected = new BigDecimal(expectedStr);
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
        assertEquals(0, expected.compareTo(actual), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validNumericStringProvider")
    void testToBigDecimal_ValidNumericOrString(Object from, String expectedStr, String description) {
        BigDecimal expected = new BigDecimal(expectedStr);
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(from, converter);
        assertEquals(0, expected.compareTo(actual), description);
    }

    // -----------------------------------------------------------------------
    @Test
    void testToBigDecimal_NullInputReturnsNull() {
        assertNull(ZonedDateTimeConversions.toBigDecimal(null, converter), "Null input should result in a null return value.");
    }

    @Test
    void testToBigDecimal_NullConverterThrowsNPE() {
        // The method is expected to throw NPE when the converter argument is null
        assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toBigDecimal(Instant.ofEpochSecond(0), null), "Passing a null Converter should throw NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void testToBigDecimal_UnsupportedOrMalformed(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> ZonedDateTimeConversions.toBigDecimal(from, converter), description);
    }
}