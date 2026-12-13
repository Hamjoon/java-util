package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DateConversions_toDouble_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A reusable {@link Date} instance for the successful conversion test.
     */
    private Date sampleDate;

    /**
     * Expected double value (seconds) for {@link #sampleDate}.
     */
    private double expectedSeconds;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required when not using the @ExtendWith(MockitoExtension.class) on fields)
        MockitoAnnotations.openMocks(this);
        // Create a deterministic Date (epoch milliseconds) and the expected double result.
        // 1,234,567,890 ms since epoch
        long epochMillis = 1_234_567_890L;
        sampleDate = new Date(epochMillis);
        expectedSeconds = epochMillis / 1000.0;
    }

    private static Stream<Arguments> provideValidConversionArguments() {
        return Stream.of(arguments(0L, 0.0, "Convert the epoch start (Date with 0 ms) to double seconds; expect 0.0."), arguments(1_625_097_600_123L, 1_625_097_600.123, "Convert a Date representing 2021‑07‑01T00:00:00.123Z; verify milliseconds are correctly turned into a fractional second."), arguments(-5_000L, -5.0, "Convert a Date before the epoch (‑5 seconds); ensure negative values are handled."), arguments(2_000L, 2.0, "Date with a time exactly on a whole second (2000 ms) should produce a clean integer double value."), arguments(-1_234L, -1.234, "Date with negative milliseconds not divisible by 1000 should yield a negative fractional double."));
    }

    private static Stream<Arguments> provideInvalidConversionArguments() {
        // A custom Date subclass whose getTime() throws IllegalStateException
        Date exceptionDate = new Date() {

            @Override
            public long getTime() {
                throw new IllegalStateException("forced");
            }
        };
        return Stream.of(arguments(null, NullPointerException.class, "Passing null should cause NullPointerException."), arguments("2021-07-01", ClassCastException.class, "Providing a String instead of a Date should cause ClassCastException."), arguments(12_345, ClassCastException.class, "Providing an Integer instead of a Date should cause ClassCastException."), arguments(exceptionDate, IllegalStateException.class, "A Date subclass whose getTime() throws IllegalStateException should propagate that exception."));
    }

    @Test
    void toDouble_returnsSecondsWhenGivenDate() {
        // GIVEN – a Date and a (mocked) Converter
        // WHEN
        double result = DateConversions.toDouble(sampleDate, mockConverter);
        // THEN
        assertEquals(expectedSeconds, result, 1e-12, "toDouble should return the epoch time in seconds (millis / 1000.0)");
        // Verify that the converter is not interacted with (method does not use it)
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_throwsNullPointerExceptionWhenFromIsNull() {
        // GIVEN a null source
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toDouble(null, mockConverter), "Passing null as the source should result in NPE because of the cast to Date");
    }

    @Test
    void toDouble_throwsClassCastExceptionWhenFromIsNotDate() {
        // GIVEN an object that is not a java.util.Date
        Object notADate = "2023-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toDouble(notADate, mockConverter), "Passing a non‑Date object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidConversionArguments")
    void toDouble_convertsVariousEpochMillisToSeconds(long epochMillis, double expected, String description) {
        Date date = new Date(epochMillis);
        double result = DateConversions.toDouble(date, mockConverter);
        assertEquals(expected, result, 1e-12, () -> "Failed conversion: " + description);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toDouble_handlesLongMaxValue() {
        Date date = new Date(Long.MAX_VALUE);
        double result = DateConversions.toDouble(date, mockConverter);
        // Expected value is Long.MAX_VALUE / 1000.0, but double loses the fraction.
        double expected = Long.MAX_VALUE / 1000.0;
        // tolerance of 1 second is sufficient for this magnitude
        assertEquals(// tolerance of 1 second is sufficient for this magnitude
        expected, // tolerance of 1 second is sufficient for this magnitude
        result, // tolerance of 1 second is sufficient for this magnitude
        1.0, "Conversion of Long.MAX_VALUE milliseconds should yield the largest positive double seconds (precision limited).");
    }

    @Test
    void toDouble_handlesLongMinValue() {
        Date date = new Date(Long.MIN_VALUE);
        double result = DateConversions.toDouble(date, mockConverter);
        double expected = Long.MIN_VALUE / 1000.0;
        assertEquals(expected, result, 1.0, "Conversion of Long.MIN_VALUE milliseconds should yield the largest negative double seconds (precision limited).");
    }

    @Test
    void toDouble_worksWithTimestampSubclass() {
        Timestamp ts = new Timestamp(1_234_567_890L);
        double result = DateConversions.toDouble(ts, mockConverter);
        assertEquals(1_234_567.89, result, 1e-12, "Timestamp extends Date; conversion should treat it identically.");
    }

    @Test
    void toDouble_ignoresNonNullConverter() {
        // Using the same mockConverter (non‑null) as the supplied converter.
        Date date = new Date(1_500L);
        double result = DateConversions.toDouble(date, mockConverter);
        assertEquals(1.5, result, 1e-12, "Result must be identical irrespective of the converter instance.");
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideInvalidConversionArguments")
    void toDouble_invalidInputs_throwExpectedException(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DateConversions.toDouble(from, mockConverter), description);
    }
}