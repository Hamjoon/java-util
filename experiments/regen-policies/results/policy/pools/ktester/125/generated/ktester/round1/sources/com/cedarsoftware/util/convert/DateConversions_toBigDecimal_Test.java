package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DateConversions_toBigDecimal_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * A reusable Date instance for the “zero epoch” test.
     */
    private static Date epochZeroDate;

    /**
     * Shared {@link Converter} instance – most tests pass {@code null}
     *  because the method does not use the converter.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // Initialise a Date representing the Unix epoch (0 milliseconds).
        epochZeroDate = new Date(0L);
        // Keep a second instance for tests that explicitly need a non‑null Converter.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references (helps the GC when many test classes are loaded).
        converter = null;
        epochZeroDate = null;
        sharedConverter = null;
    }

    private static Stream<Arguments> validDateConversionProvider() {
        return Stream.of(// epoch zero – the method should return 0.000000000
        Arguments.of(new Date(0L), null, "0.000000000"), // a regular positive timestamp
        Arguments.of(new Date(1234L), null, "1.234000000"), // maximum long value – no overflow, proper scaling
        Arguments.of(new Date(Long.MAX_VALUE), null, "9223372036854775.807000000"));
    }

    private static Stream<Arguments> fractionalAndWholeSecondProvider() {
        return Stream.of(Arguments.of(new Date(1L), "0.001000000"), Arguments.of(new Date(999L), "0.999000000"), Arguments.of(new Date(1000L), "1.000000000"), Arguments.of(new Date(2000L), "2.000000000"), Arguments.of(new Date(-1L), "-0.001000000"), Arguments.of(new Date(-2001L), "-2.001000000"));
    }

    /**
     * Verify that a Date representing the Unix epoch (0 ms) is converted to a
     * BigDecimal of value 0.0 with the expected scale.
     */
    @Test
    void toBigDecimal_epochZero() {
        BigDecimal expected = new BigDecimal(epochZeroDate.getTime()).divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        BigDecimal actual = DateConversions.toBigDecimal(epochZeroDate, converter);
        // compareTo returns 0 when values are numerically equal (ignores scale differences).
        assertEquals(0, expected.compareTo(actual), "Conversion of epoch‑zero Date should produce the expected BigDecimal");
    }

    /**
     * Verify conversion for a non‑zero timestamp.
     */
    @Test
    void toBigDecimal_nonZeroDate() {
        // Choose an arbitrary instant – e.g. 2020‑09‑13T12:26:40Z (milliseconds since epoch).
        long millis = 1_600_000_000_000L;
        Date date = new Date(millis);
        BigDecimal expected = new BigDecimal(millis).divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        BigDecimal actual = DateConversions.toBigDecimal(date, converter);
        assertEquals(0, expected.compareTo(actual), "Conversion of a regular Date should match the manually calculated BigDecimal");
    }

    /**
     * Verify that a subclass of {@link Date} (e.g. {@link java.sql.Timestamp})
     * works because the method only casts to {@code Date}.
     */
    @Test
    void toBigDecimal_timestampSubclass() {
        long millis = 1_234_567_890L;
        java.sql.Timestamp timestamp = new java.sql.Timestamp(millis);
        BigDecimal expected = new BigDecimal(millis).divide(BigDecimalConversions.GRAND, 9, RoundingMode.DOWN);
        BigDecimal actual = DateConversions.toBigDecimal(timestamp, converter);
        assertEquals(0, expected.compareTo(actual), "Conversion should accept subclasses of Date such as Timestamp");
    }

    /* -------------------------------------------------------------
     *  Valid Date conversion (including epoch‑zero, positive value,
     *  and Long.MAX_VALUE)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, expected={2}")
    @MethodSource("validDateConversionProvider")
    void toBigDecimal_validDateConversion(Date from, Converter converter, String expectedString) {
        BigDecimal expected = new BigDecimal(expectedString);
        // The method under test ignores the converter argument, so we can pass the
        // supplied (possibly null) converter directly.
        BigDecimal actual = DateConversions.toBigDecimal(from, converter);
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }

    /* -------------------------------------------------------------
     *  Fractional and whole‑second conversion
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] millis={0}")
    @MethodSource("fractionalAndWholeSecondProvider")
    void toBigDecimal_fractionalAndWholeSecond(Date from, String expectedString) {
        BigDecimal expected = new BigDecimal(expectedString);
        BigDecimal actual = DateConversions.toBigDecimal(from, null);
        assertEquals(0, expected.compareTo(actual), () -> "For input " + from.getTime() + " expected " + expected + " but got " + actual);
    }

    /* -------------------------------------------------------------
     *  Extreme long values (Long.MIN_VALUE)
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_extremeLongMinValue() {
        Date minDate = new Date(Long.MIN_VALUE);
        BigDecimal expected = new BigDecimal("-9223372036854775.808000000");
        BigDecimal actual = DateConversions.toBigDecimal(minDate, null);
        assertEquals(0, expected.compareTo(actual), "Conversion of Long.MIN_VALUE should match the expected scaled value");
    }

    /* -------------------------------------------------------------
     *  Non‑null converter ignored – ensure the method does NOT touch it
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_nonNullConverterIgnored() {
        // Create a mock that would explode if any method is invoked.
        Converter naughtyConverter = mock(Converter.class);
        doThrow(new RuntimeException("Converter should not be used")).when(naughtyConverter).convert(any(), any());
        Date date = new Date(5_000L);
        BigDecimal expected = new BigDecimal("5.000000000");
        BigDecimal actual = DateConversions.toBigDecimal(date, naughtyConverter);
        assertEquals(0, expected.compareTo(actual), "Conversion must succeed even when a non‑null Converter is supplied");
        // Verify that no interaction with the mock occurred.
        verifyNoInteractions(naughtyConverter);
    }

    /* -------------------------------------------------------------
     *  Invalid input handling – null source and wrong type
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> DateConversions.toBigDecimal(null, null), "Passing null as the source object should raise NullPointerException");
    }

    @Test
    void toBigDecimal_wrongType_throwsClassCastException() {
        Integer notADate = Integer.valueOf(42);
        assertThrows(ClassCastException.class, () -> DateConversions.toBigDecimal(notADate, null), "Passing an object that is not a Date should raise ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Date subclass that throws from getTime() – exception propagation
     * ------------------------------------------------------------- */
    @Test
    void toBigDecimal_subclassExceptionPropagation() {
        Date explodingDate = new Date() {

            @Override
            public long getTime() {
                throw new RuntimeException("boom");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toBigDecimal(explodingDate, null), "Exception from overridden getTime() must propagate");
        assertEquals("boom", ex.getMessage());
    }
}