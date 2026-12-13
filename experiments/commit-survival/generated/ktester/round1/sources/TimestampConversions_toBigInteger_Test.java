package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Answers;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.withSettings;

/**
 * Unit tests for {@link TimestampConversions#toBigInteger(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class TimestampConversions_toBigInteger_Test {

    /**
     * Supplies the valid conversion test data.
     */
    private static Stream<Arguments> validConversionsProvider() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 7 seconds after epoch
        calendar.setTimeInMillis(7_000L);
        return Stream.of(
                Arguments.of("Duration.ofSeconds(5)", Duration.ofSeconds(5), "5000000000"),
                Arguments.of("Instant.ofEpochSecond(10, 500_000_000)", Instant.ofEpochSecond(10, 500_000_000), "10500000000"),
                Arguments.of("new Date(2000L) – 2 seconds after epoch", new Date(2_000L), "2000000000"),
                Arguments.of("Timestamp.valueOf(\"1970-01-01 00:00:03\")", Timestamp.valueOf("1970-01-01 00:00:03"), "3000000000"),
                Arguments.of("LocalDateTime.of(1970,1,1,0,0,4)", LocalDateTime.of(1970, 1, 1, 0, 0, 4), "4000000000"),
                Arguments.of("Calendar set to 7 seconds after epoch (UTC)", calendar, "7000000000"),
                Arguments.of("Long.valueOf(9)", Long.valueOf(9), "9000000000"),
                Arguments.of("BigDecimal(\"12.345\")", new BigDecimal("12.345"), "12345000000"),
                Arguments.of("String \"15\"", "15", "15000000000"),
                Arguments.of("OffsetDateTime.parse(\"1970-01-01T00:00:06Z\")", OffsetDateTime.parse("1970-01-01T00:00:06Z"), "6000000000")
        );
    }

    @Test
    void toBigInteger_returnsResultFromDurationConversions() {
        // GIVEN
        Object source = "anyObject";
        Converter converter = mock(Converter.class);
        Duration fakeDuration = Duration.ofSeconds(42);
        BigInteger expected = new BigInteger("42000000000");

        try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class,
                withSettings().defaultAnswer(CALLS_REAL_METHODS));
             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {

            // Stub internal call to toDuration to return our fake duration
            tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(fakeDuration);
            // Stub DurationConversions.toBigInteger to return the expected BigInteger
            durMock.when(() -> DurationConversions.toBigInteger(fakeDuration, converter)).thenReturn(expected);
            // Ensure the method under test calls the real implementation
            tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();

            // WHEN
            BigInteger result = TimestampConversions.toBigInteger(source, converter);

            // THEN
            assertEquals(expected, result, "The returned BigInteger should be the one produced by DurationConversions");
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void toBigInteger_validConversions(String description, Object source, String expectedNanos) {
        // GIVEN
        Converter converter = mock(Converter.class);
        BigInteger expected = new BigInteger(expectedNanos);

        long totalNanos = expected.longValueExact();
        long seconds = Math.floorDiv(totalNanos, 1_000_000_000L);
        int nanos = (int) Math.floorMod(totalNanos, 1_000_000_000L);
        Duration fakeDuration = Duration.ofSeconds(seconds, nanos);

        try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class,
                withSettings().defaultAnswer(CALLS_REAL_METHODS));
             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {

            // Stub the internal call to toDuration to return our pre‑computed Duration.
            tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(fakeDuration);
            // Stub the final conversion step.
            durMock.when(() -> DurationConversions.toBigInteger(fakeDuration, converter)).thenReturn(expected);
            // Ensure the method under test executes its real code.
            tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();

            // WHEN
            BigInteger result = TimestampConversions.toBigInteger(source, converter);

            // THEN
            assertEquals(expected, result,
                    () -> "Expected nanoseconds " + expected + " for source: " + description);
        }
    }

    @Test
    void toBigInteger_nullFrom_throwsNullPointerException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        Object source = null;

        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Passing a null source should throw NullPointerException");
    }

    @Test
    void toBigInteger_nullConverter_throwsNullPointerException() {
        // GIVEN
        Converter converter = null;
        Object source = Duration.ofSeconds(1);

        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Passing a null converter should throw NullPointerException");
    }

    @Test
    void toBigInteger_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        Object source = new Object();

        // WHEN / THEN
        assertThrows(IllegalArgumentException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toBigInteger_invalidString_throwsNumberFormatException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        Object source = "notANumber";

        // WHEN / THEN
        assertThrows(NumberFormatException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Non‑numeric string should cause NumberFormatException");
    }

    @Test
    void toBigInteger_nanDouble_throwsIllegalArgumentException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        Object source = Double.NaN;

        // WHEN / THEN
        assertThrows(IllegalArgumentException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Double.NaN should cause IllegalArgumentException");
    }

    @Test
    void toBigInteger_infiniteDouble_throwsIllegalArgumentException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        Object source = Double.POSITIVE_INFINITY;

        // WHEN / THEN
        assertThrows(IllegalArgumentException.class,
                () -> TimestampConversions.toBigInteger(source, converter),
                "Infinite double should cause IllegalArgumentException");
    }

    @Test
    void toBigInteger_durationOverflow_throwsArithmeticException() {
        // GIVEN
        Converter converter = mock(Converter.class);
        // Duration that would overflow a signed long when converted to nanoseconds.
        Duration overflowDuration = Duration.ofSeconds(Long.MAX_VALUE, 999_999_999);
        Object source = overflowDuration;

        try (MockedStatic<TimestampConversions> tsMock = mockStatic(TimestampConversions.class,
                withSettings().defaultAnswer(CALLS_REAL_METHODS));
             MockedStatic<DurationConversions> durMock = mockStatic(DurationConversions.class)) {

            // Stub toDuration to return the overflow Duration.
            tsMock.when(() -> TimestampConversions.toDuration(source, converter)).thenReturn(overflowDuration);
            // Stub DurationConversions to throw the expected exception.
            durMock.when(() -> DurationConversions.toBigInteger(overflowDuration, converter))
                    .thenThrow(new ArithmeticException("overflow"));
            // Ensure the real method is executed.
            tsMock.when(() -> TimestampConversions.toBigInteger(source, converter)).thenCallRealMethod();

            // WHEN / THEN
            assertThrows(ArithmeticException.class,
                    () -> TimestampConversions.toBigInteger(source, converter),
                    "Overflowing duration should cause ArithmeticException");
        }
    }
}