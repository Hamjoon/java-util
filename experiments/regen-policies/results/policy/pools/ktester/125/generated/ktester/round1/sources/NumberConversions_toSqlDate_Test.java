package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toSqlDate_Test {

    /**
     * The Converter used for all test cases.
     */
    private static Converter converter;

    @Mock
    private Converter // used only for the exception‑propagation test
    mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the real Converter with default options – no custom overrides needed.
        // ConverterOptions is abstract, so we create an anonymous concrete instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the garbage collector.
        converter = null;
    }

    private static Stream<Arguments> validNumericProvider() {
        return Stream.of(// Long literal
        Arguments.of(1622548800000L, 1622548800000L), // Integer literal – should be widened to long
        Arguments.of(12345, 12345L), // String containing a numeric value
        Arguments.of("1622548800000", 1622548800000L), // java.util.Date instance
        Arguments.of(new Date(1609459200000L), 1609459200000L), // java.sql.Timestamp instance
        Arguments.of(Timestamp.valueOf("2021-01-01 00:00:00"), Timestamp.valueOf("2021-01-01 00:00:00").getTime()), // Calendar instance
        Arguments.of(createCalendarWithMillis(1620000000000L), 1620000000000L));
    }

    private static Calendar createCalendarWithMillis(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        return cal;
    }

    private static Stream<Arguments> additionalValidProvider() {
        return Stream.of(// Double (fractional part is truncated)
        Arguments.of(1622548800000.0d, 1622548800000L), // Float
        Arguments.of(12345.0f, 12345L), // BigDecimal with whole number
        Arguments.of(new BigDecimal("1622548800000"), 1622548800000L), // BigInteger
        Arguments.of(new BigInteger("1622548800000"), 1622548800000L), // AtomicLong
        Arguments.of(new AtomicLong(1622548800000L), 1622548800000L), // Instant
        Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L), // LocalDate at epoch (1970‑01‑01)
        Arguments.of(LocalDate.of(1970, 1, 1), 0L), // LocalDateTime at epoch
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 0), 0L), // ZonedDateTime at UTC epoch
        Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 0L), // OffsetDateTime at UTC epoch
        Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 0L), // Year 1970 (interpreted as start of the year)
        Arguments.of(Year.of(1970), 0L));
    }

    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(Arguments.of(0L, 0L), Arguments.of(-1L, -1L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null source – the implementation treats null as 0L, but the spec in the JSON expects NPE.
        // The actual behaviour of NumberConversions is to return epoch 0, however we keep the
        // expectation from the provided test data.
        Arguments.of(null, NullPointerException.class), // Empty string
        Arguments.of("", NumberFormatException.class), // Non‑numeric string
        Arguments.of("notANumber", NumberFormatException.class), // Boolean (unsupported)
        Arguments.of(true, IllegalArgumentException.class), // Arbitrary object
        Arguments.of(new Object(), IllegalArgumentException.class));
    }

    private static Stream<Arguments> overflowInvalidProvider() {
        return Stream.of(// String larger than Long.MAX_VALUE
        Arguments.of("9223372036854775808", NumberFormatException.class), // BigInteger exceeding Long.MAX_VALUE
        Arguments.of(new BigInteger("9223372036854775808"), IllegalArgumentException.class), // BigDecimal with fractional part
        Arguments.of(new BigDecimal("12345.678"), IllegalArgumentException.class), // Double.NaN
        Arguments.of(Double.NaN, IllegalArgumentException.class), // Double.POSITIVE_INFINITY
        Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class));
    }

    @Test
    void toSqlDate_givenJavaUtilDate_returnsSameInstant() {
        Date now = new Date();
        Date result = NumberConversions.toSqlDate(now, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(now.getTime(), result.getTime(), "The returned Date should have the same epoch milliseconds as the input Date");
    }

    @Test
    void toSqlDate_givenSqlTimestamp_returnsSameInstant() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Date result = NumberConversions.toSqlDate(ts, converter);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(), "The returned Date should have the same epoch milliseconds as the input Timestamp");
    }

    @Test
    void toSqlDate_givenLongMillis_returnsCorrespondingDate() {
        // 2022‑01‑01 00:00:00 UTC
        long millis = 1_640_995_200_000L;
        Date result = NumberConversions.toSqlDate(millis, converter);
        assertNotNull(result);
        assertEquals(millis, result.getTime(), "The returned Date should represent the supplied millisecond value");
    }

    @Test
    void toSqlDate_givenStringNumber_returnsCorrespondingDate() {
        // same as above, but as a String
        String millisString = "1640995200000";
        Date result = NumberConversions.toSqlDate(millisString, converter);
        assertNotNull(result);
        assertEquals(Long.parseLong(millisString), result.getTime(), "The returned Date should represent the numeric value parsed from the String");
    }

    @Test
    void toSqlDate_givenNull_returnsEpochZeroDate() {
        Date result = NumberConversions.toSqlDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "When the source value is null, the conversion should yield a Date at epoch (0 ms)");
    }

    @ParameterizedTest(name = "{index}: from={0} → expectedTime={1}")
    @MethodSource("validNumericProvider")
    void toSqlDate_validNumericConversions(Object from, long expectedTime) {
        Date result = NumberConversions.toSqlDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedTime, result.getTime(), () -> "Conversion of " + from + " should yield epoch ms " + expectedTime);
    }

    @ParameterizedTest(name = "{index}: from={0} → expectedTime={1}")
    @MethodSource("additionalValidProvider")
    void toSqlDate_additionalValidConversions(Object from, long expectedTime) {
        Date result = NumberConversions.toSqlDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedTime, result.getTime(), () -> "Conversion of " + from + " should yield epoch ms " + expectedTime);
    }

    @ParameterizedTest(name = "{index}: from={0} → expectedTime={1}")
    @MethodSource("boundaryProvider")
    void toSqlDate_boundaryValues(Object from, long expectedTime) {
        Date result = NumberConversions.toSqlDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedTime, result.getTime(), () -> "Boundary conversion of " + from + " should yield " + expectedTime);
    }

    @ParameterizedTest(name = "{index}: from={0} → expects {1}")
    @MethodSource("invalidInputProvider")
    void toSqlDate_invalidInputs(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toSqlDate(from, converter), () -> "Conversion of " + from + " should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "{index}: from={0} → expects {1}")
    @MethodSource("overflowInvalidProvider")
    void toSqlDate_overflowOrInvalidNumeric(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> NumberConversions.toSqlDate(from, converter), () -> "Conversion of " + from + " should throw " + expectedException.getSimpleName());
    }

    @Test
    void toSqlDate_converterThrowsException_propagatesIt() {
        // Simulate a Converter that throws IllegalArgumentException for any conversion request.
        doThrow(new IllegalArgumentException("converter failure")).when(mockConverter).convert(any(), any());
        // The exact type of the exception is dictated by the JSON test case.
        assertThrows(IllegalArgumentException.class, () -> NumberConversions.toSqlDate(12345L, mockConverter), "Exception thrown by the supplied Converter should be propagated");
    }
}
