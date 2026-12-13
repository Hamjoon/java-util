package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toDate_Test {

    /**
     * The Converter used by all test cases.
     */
    private static Converter converter;

    /**
     * The real Converter used for the standard conversion tests.
     */
    private static Converter realConverter;

    @Mock
    Converter // injected by MockitoExtension
    mockConverter;

    static class CustomType {

        final long epoch;

        CustomType(long epoch) {
            this.epoch = epoch;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter – it contains the built‑in conversion rules
        // required for the static conversion helpers in OffsetDateTimeConversions.
        // The no‑arg constructor was removed; we must supply a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // use the same fully‑initialised instance for the tests
        realConverter = converter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter references.
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// java.util.Date – should be returned unchanged (same epoch millis)
        Arguments.of(new Date(1622505600000L), 1622505600000L, "java.util.Date"), // java.sql.Timestamp – epoch millis from the timestamp
        Arguments.of(Timestamp.valueOf("2021-06-01 12:34:56.789"), Timestamp.valueOf("2021-06-01 12:34:56.789").getTime(), "java.sql.Timestamp"), // Long – interpreted as epoch millis directly
        Arguments.of(Long.valueOf(1609459200000L), 1609459200000L, "Long"), // Integer – numeric epoch value, widened to long
        Arguments.of(Integer.valueOf(123456789), 123456789L, "Integer"), // Numeric String – parsed as long
        Arguments.of("1609459200000", 1609459200000L, "String (numeric)"), // LocalDateTime – converted using the system default zone
        Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0), LocalDateTime.of(2021, 1, 1, 0, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), "LocalDateTime (system default zone)"), // OffsetDateTime – instant is used directly
        Arguments.of(OffsetDateTime.parse("2021-01-01T00:00:00+02:00"), OffsetDateTime.parse("2021-01-01T00:00:00+02:00").toInstant().toEpochMilli(), "OffsetDateTime"), // ZonedDateTime – instant is used directly
        Arguments.of(ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("Europe/Paris")), ZonedDateTime.of(2021, 6, 1, 12, 34, 56, 0, ZoneId.of("Europe/Paris")).toInstant().toEpochMilli(), "ZonedDateTime"), // Double – fractional part truncated
        Arguments.of(Double.valueOf(12345.987), 12345L, "Double (truncated)"), // BigDecimal – exact long conversion
        Arguments.of(new BigDecimal("1609459200000"), 1609459200000L, "BigDecimal"), // BigInteger – exact long conversion
        Arguments.of(new BigInteger("1609459200000"), 1609459200000L, "BigInteger"), // AtomicLong – value taken directly
        Arguments.of(new AtomicLong(1609459200000L), 1609459200000L, "AtomicLong"), // Calendar (UTC) – time in millis taken directly
        Arguments.of(createUtcCalendar(1622505600000L), 1622505600000L, "Calendar (UTC)"), // Instant – epoch millis directly
        Arguments.of(Instant.ofEpochMilli(1622505600000L), 1622505600000L, "Instant"), // java.sql.Date – underlying millis preserved
        Arguments.of(java.sql.Date.valueOf("2021-06-01"), java.sql.Date.valueOf("2021-06-01").getTime(), "java.sql.Date"));
    }

    private static Stream<Arguments> edgeEpochProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE), Arguments.of(0L, 0L));
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the supplied epoch milliseconds.
     */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toDate_givenJavaUtilDate_returnsSameInstant() {
        Date now = new Date();
        Date result = OffsetDateTimeConversions.toDate(now, converter);
        assertEquals(now, result, "Date should be unchanged when source is already a java.util.Date");
    }

    @Test
    void toDate_givenOffsetDateTime_convertsToCorrectDate() {
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.ofHoursMinutes(2, 30));
        long expectedMillis = odt.toInstant().toEpochMilli();
        Date result = OffsetDateTimeConversions.toDate(odt, converter);
        assertEquals(expectedMillis, result.getTime(), "Date created from OffsetDateTime must match the epoch milliseconds of the OffsetDateTime");
    }

    @Test
    void toDate_givenZonedDateTime_convertsToCorrectDate() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 999_000_000, ZoneId.of("America/New_York"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        Date result = OffsetDateTimeConversions.toDate(zdt, converter);
        assertEquals(expectedMillis, result.getTime(), "Date created from ZonedDateTime must match the epoch milliseconds of the ZonedDateTime");
    }

    @Test
    void toDate_givenLongEpochMillis_returnsCorrespondingDate() {
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Date result = OffsetDateTimeConversions.toDate(epochMillis, converter);
        assertEquals(epochMillis, result.getTime(), "Date created from a Long epoch‑millis value must contain the same millisecond value");
    }

    @Test
    void toDate_givenNull_returnsDateAtEpochZero() {
        // According to Converter's null‑handling contract, converting a null source to a
        // numeric primitive (or its wrapper) yields 0. Hence toLong(null, …) should be 0.
        Date result = OffsetDateTimeConversions.toDate(null, converter);
        assertNotNull(result, "Resulting Date should never be null");
        assertEquals(0L, result.getTime(), "When the source is null the conversion should produce a Date representing the epoch start (0 ms)");
    }

    @ParameterizedTest(name = "[{index}] Valid conversion – {2}")
    @MethodSource("validConversionProvider")
    void toDate_validConversions(Object source, long expectedMillis, String description) {
        Date result = OffsetDateTimeConversions.toDate(source, realConverter);
        assertNotNull(result, description + ": result must not be null");
        assertEquals(expectedMillis, result.getTime(), description + ": epoch milliseconds should match expected value");
    }

    @Test
    void toDate_givenNullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDate(null, realConverter), "Converting a null source should throw NullPointerException");
    }

    @Test
    void toDate_givenNonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toDate("not-a-number", realConverter), "Non‑numeric string should cause NumberFormatException");
    }

    @ParameterizedTest(name = "[{index}] Unsupported type – {0}")
    // placeholder, we'll convert to Boolean in the test body
    @ValueSource(strings = { "true", "false" })
    void toDate_givenUnsupportedType_throwsIllegalArgumentException(String dummy) {
        // Boolean.TRUE is not convertible to a Date by the built‑in rules.
        Boolean source = Boolean.TRUE;
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(source, realConverter), "Boolean source should cause IllegalArgumentException");
    }

    @Test
    void toDate_givenOffsetTime_throwsIllegalArgumentException() {
        OffsetTime ot = OffsetTime.parse("12:34:56+02:00");
        assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toDate(ot, realConverter), "OffsetTime (no date component) should cause IllegalArgumentException");
    }

    @Test
    void toDate_givenStringOverflow_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        String overflow = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toDate(overflow, realConverter), "String value exceeding Long.MAX_VALUE should cause NumberFormatException");
    }

    @Test
    void toDate_givenBigDecimalOverflow_throwsArithmeticException() {
        BigDecimal overflow = new BigDecimal("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> OffsetDateTimeConversions.toDate(overflow, realConverter), "BigDecimal exceeding long range should cause ArithmeticException");
    }

    @Test
    void toDate_givenBigIntegerOverflow_throwsArithmeticException() {
        BigInteger overflow = new BigInteger("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> OffsetDateTimeConversions.toDate(overflow, realConverter), "BigInteger exceeding long range should cause ArithmeticException");
    }

    @ParameterizedTest(name = "[{index}] Edge epoch – {0}")
    @MethodSource("edgeEpochProvider")
    void toDate_givenEdgeEpochValues(Long source, long expected) {
        Date result = OffsetDateTimeConversions.toDate(source, realConverter);
        assertEquals(expected, result.getTime(), "Edge epoch value should be represented exactly");
    }

    @Test
    void toDate_givenCustomTypeWithUserConverter_returnsExpectedDate() {
        // Arrange: a custom source object
        CustomType custom = new CustomType(1622505600000L);
        // Stub the mock converter to return the epoch value when asked for a Long.
        when(mockConverter.convert(eq(custom), eq(Long.class))).thenReturn(1622505600000L);
        // Act
        Date result = OffsetDateTimeConversions.toDate(custom, mockConverter);
        // Assert
        assertEquals(1622505600000L, result.getTime(), "Custom converter should supply the epoch value for the Date");
        verify(mockConverter, times(1)).convert(eq(custom), eq(Long.class));
    }

    @Test
    void toDate_givenNull_throwsNullPointerException() {
        // According to the library contract, a null source is not convertible to a Date.
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toDate(null, converter), "Converting a null source should throw NullPointerException");
    }
}