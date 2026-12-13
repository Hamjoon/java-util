package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalTime;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toDouble_Test {

    private static ConverterOptions options;

    private static Converter converter;

    private static Converter realConverter;

    // a mock that does nothing special
    private static Converter dummyConverter;

    // a mock that throws if used
    private static Converter throwingConverter;

    /**
     * A minimal concrete Converter – does nothing special.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A Converter that throws if any of its conversion methods are invoked.
     * The {@code toDouble} implementation never touches the converter,
     * so this class validates that behaviour.
     */
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new RuntimeException("Converter should not be used by toDouble");
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Normal mock converters – the toDouble implementation does not call them,
        // but they are required as non‑null arguments.
        converter = mock(Converter.class);
        realConverter = mock(Converter.class);
        dummyConverter = mock(Converter.class);
        throwingConverter = mock(Converter.class);
        // Configure the throwing mock to fail if its convert method is ever invoked.
        doThrow(new RuntimeException("Converter should not be used by toDouble"))
                .when(throwingConverter).convert(any(), any());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        realConverter = null;
        dummyConverter = null;
        throwingConverter = null;
    }

    private static Stream<Arguments> conversionArguments() {
        return Stream.of(
                // group: LocalTimeConversions.toDouble conversion tests
                Arguments.of("Midnight (00:00:00.000000000) → 0.0 seconds",
                        LocalTime.of(0, 0, 0, 0), realConverter, 0.0),
                Arguments.of("Noon (12:00:00.000000000) → 43200.0 seconds",
                        LocalTime.of(12, 0, 0, 0), realConverter, 43200.0),
                Arguments.of("One nanosecond before midnight → 86399.999999999 seconds",
                        LocalTime.of(23, 59, 59, 999_999_999), realConverter, 86399.999999999),
                Arguments.of("Mixed hour/minute/second with nanosecond precision (01:23:45.123456789) → 5025.123456789 seconds",
                        LocalTime.of(1, 23, 45, 123_456_789), realConverter, 5025.123456789),
                // group: LocalTimeConversions.toDouble additional tests
                Arguments.of("Single nanosecond after midnight → 1e-9 seconds",
                        LocalTime.of(0, 0, 0, 1), realConverter, 1e-9),
                Arguments.of("Exactly one second after midnight → 1.0 seconds",
                        LocalTime.of(0, 0, 1, 0), realConverter, 1.0),
                Arguments.of("One hundred million nanoseconds (0.1 s) after midnight → 0.1 seconds",
                        LocalTime.of(0, 0, 0, 100_000_000), realConverter, 0.1),
                Arguments.of("Complex time 22:30:15.5 → 81015.5 seconds",
                        LocalTime.of(22, 30, 15, 500_000_000), realConverter, 81015.5),
                Arguments.of("Parsed string with fractional seconds → 49530.25 seconds",
                        LocalTime.parse("13:45:30.250"), realConverter, 49530.25),
                Arguments.of("LocalTime.ofSecondOfDay(12345) → 12345.0 seconds",
                        LocalTime.ofSecondOfDay(12345), realConverter, 12345.0),
                Arguments.of("Method ignores a non‑null dummy converter → 18000.0 seconds",
                        LocalTime.of(5, 0, 0, 0), dummyConverter, 18000.0),
                Arguments.of("Method ignores a throwing converter → 0.0 seconds",
                        LocalTime.of(0, 0, 0, 0), throwingConverter, 0.0)
        );
    }

    @Test
    void toDouble_midnight_returnsZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        double result = LocalTimeConversions.toDouble(midnight, converter);
        // then
        assertEquals(0.0, result, 1e-12, "Midnight should convert to 0.0 seconds");
    }

    @Test
    void toDouble_noon_returns43200() {
        // given
        LocalTime noon = LocalTime.NOON;
        // when
        double result = LocalTimeConversions.toDouble(noon, converter);
        // then
        assertEquals(43_200.0, result, 1e-12, "Noon should convert to 43,200 seconds");
    }

    @Test
    void toDouble_arbitraryTime_returnsCorrectSeconds() {
        // given
        LocalTime time = LocalTime.of(1, 23, 45, 123_456_789);
        double expected = 1 * 3600 + 23 * 60 + 45 + 0.123456789;
        // when
        double result = LocalTimeConversions.toDouble(time, converter);
        // then
        assertEquals(expected, result, 1e-12,
                "Conversion should match the exact number of seconds with nanosecond precision");
    }

    @Test
    void toDouble_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class,
                () -> LocalTimeConversions.toDouble(nullObj, converter),
                "Passing null should result in NullPointerException");
    }

    @Test
    void toDouble_wrongType_throwsClassCastException() {
        // given a String instead of a LocalTime
        Object notATime = "13:45";
        // when / then
        assertThrows(ClassCastException.class,
                () -> LocalTimeConversions.toDouble(notATime, realConverter),
                "Passing a non‑LocalTime object should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Parameterised conversion tests (normal, non‑exceptional cases)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("conversionArguments")
    void toDouble_conversions(String description, LocalTime from, Converter converter, double expected) {
        // when
        double result = LocalTimeConversions.toDouble(from, converter);
        // then
        assertEquals(expected, result, 1e-12, description);
    }

    /* -------------------------------------------------------------
     *  Exception tests (null input, wrong type)
     * ------------------------------------------------------------- */
    @Test
    void toDouble_nullFrom_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class,
                () -> LocalTimeConversions.toDouble(null, realConverter),
                "Passing null as 'from' should throw NullPointerException");
    }
}