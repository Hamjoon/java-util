package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Simple stub converters used only to differentiate behaviour in the mock.
     */
//     static final class EpochMilliConverter extends Converter {

        EpochMilliConverter() {
//             super(new ConverterOptions());
        }
    }

//     static final class SecondsWithNanosConverter extends Converter {

        SecondsWithNanosConverter() {
//             super(new ConverterOptions());
        }
    }

//     static final class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * Simple data holder for the parameterised tests.
     */
    static final class TestScenario {

        final OffsetDateTime from;

        final Converter converter;

        // either BigDecimal or Class<? extends Throwable>
        final Object expected;

        final String description;

        TestScenario(OffsetDateTime from, Converter converter, Object expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a generic mock converter – the actual behaviour is supplied by the static mock of InstantConversions
        converter = Mockito.mock(Converter.class);
    }

    /**
     * Supplies all scenarios defined in the JSON document.
     */
    private static Stream<Arguments> provideToBigDecimalScenarios() {
        // distinct mock converters for the scenarios that need a non‑null converter
        Converter epochMilliConverter = Mockito.mock(Converter.class);
        Converter secondsWithNanosConverter = Mockito.mock(Converter.class);
        Converter throwingConverter = Mockito.mock(Converter.class);
        return Stream.of(// 1. epoch start, converter returns epoch‑millis as BigDecimal (0)
        Arguments.of(new TestScenario(OffsetDateTime.parse("1970-01-01T00:00:00Z"), epochMilliConverter, BigDecimal.valueOf(0), "Convert the epoch start instant (UTC) to BigDecimal using a converter that returns the epoch milliseconds as a BigDecimal. The result must be 0.")), // 2. positive offset +02:00, converter returns epoch‑millis as BigDecimal
        Arguments.of(new TestScenario(OffsetDateTime.parse("2023-03-25T12:30:45+02:00"), epochMilliConverter, BigDecimal.valueOf(Instant.parse("2023-03-25T10:30:45Z").toEpochMilli()), "OffsetDateTime with a positive +02:00 offset. The method should first convert it to the equivalent UTC instant (2023‑03‑25T10:30:45Z) and then the converter returns the epoch‑millisecond representation as a BigDecimal.")), // 3. negative offset -05:00, converter returns epoch‑millis as BigDecimal
        Arguments.of(new TestScenario(OffsetDateTime.parse("2023-03-25T12:30:45-05:00"), epochMilliConverter, BigDecimal.valueOf(Instant.parse("2023-03-25T17:30:45Z").toEpochMilli()), "OffsetDateTime with a negative -05:00 offset. The method must translate it to UTC (2023‑03‑25T17:30:45Z) before delegating to the converter.")), // 4. nanosecond precision, custom converter builds seconds + fractional part
        Arguments.of(new TestScenario(OffsetDateTime.parse("2023-03-25T12:30:45.123456789Z"), secondsWithNanosConverter, // seconds + nanos/1_000_000_000 as a BigDecimal
        BigDecimal.valueOf(Instant.parse("2023-03-25T12:30:45.123456789Z").getEpochSecond()).add(BigDecimal.valueOf(Instant.parse("2023-03-25T12:30:45.123456789Z").getNano(), 9)), "OffsetDateTime with nanosecond precision. The custom converter returns seconds plus a fractional part derived from the nanoseconds, so the expected BigDecimal reflects the exact instant.")), // 5. null source -> NullPointerException
        Arguments.of(new TestScenario(null, epochMilliConverter, NullPointerException.class, "Passing a null reference for the source object should cause a NullPointerException when the method attempts the cast to OffsetDateTime.")), // 6. wrong type (String) -> ClassCastException
        Arguments.of(new TestScenario(// actual value will be supplied inside the test as a plain String
        null, epochMilliConverter, ClassCastException.class, "Providing an object that is not an OffsetDateTime (a plain String) must result in a ClassCastException because the method casts the argument directly.")), // 7. null converter -> NullPointerException (thrown by mocked InstantConversions)
        Arguments.of(new TestScenario(OffsetDateTime.parse("2023-01-01T00:00:00Z"), null, NullPointerException.class, "The converter argument is null. The method forwards this null to InstantConversions.toBigDecimal, which attempts to invoke a method on the converter, resulting in a NullPointerException.")), // 8. converter that throws IllegalArgumentException
        Arguments.of(new TestScenario(OffsetDateTime.parse("2023-01-01T00:00:00Z"), throwingConverter, IllegalArgumentException.class, "A custom Converter implementation (ThrowingConverter) throws an IllegalArgumentException when its conversion method is called. The exception should propagate out of toBigDecimal without being caught.")));
    }

    @Test
    void toBigDecimal_convertsOffsetDateTimeToBigDecimal() {
        // GIVEN
        OffsetDateTime offsetDateTime = OffsetDateTime.now();
        Instant instant = offsetDateTime.toInstant();
        // WHEN
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, converter);
        // THEN
        BigDecimal expected = InstantConversions.toBigDecimal(instant, converter);
        assertEquals(expected, actual, "The BigDecimal produced should match the conversion of the underlying Instant");
    }

    @Test
    void toBigDecimal_invalidSource_throwsClassCastException() {
        // GIVEN
        Object notAnOffsetDateTime = "2023-01-01T12:00:00Z";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toBigDecimal(notAnOffsetDateTime, converter), "Passing a non‑OffsetDateTime object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("provideToBigDecimalScenarios")
    void toBigDecimal_variousScenarios(TestScenario scenario) {
        try (MockedStatic<InstantConversions> mocked = Mockito.mockStatic(InstantConversions.class)) {
            // Successful conversion – mock returns the expected BigDecimal.
            if (scenario.expected instanceof BigDecimal) {
                Instant expectedInstant = scenario.from.toInstant();
                mocked.when(() -> InstantConversions.toBigDecimal(Mockito.eq(expectedInstant), Mockito.eq(scenario.converter))).thenReturn((BigDecimal) scenario.expected);
            } else if (scenario.converter == null && scenario.expected == NullPointerException.class) {
                // Null converter – mock throws NPE.
                mocked.when(() -> InstantConversions.toBigDecimal(Mockito.any(Instant.class), Mockito.isNull())).thenThrow(new NullPointerException("Converter is null"));
            } else if (scenario.converter != null && scenario.expected == IllegalArgumentException.class) {
                // Throwing converter – mock throws IllegalArgumentException.
                mocked.when(() -> InstantConversions.toBigDecimal(Mockito.any(Instant.class), Mockito.eq(scenario.converter))).thenThrow(new IllegalArgumentException("Converter forced failure"));
            }
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            if (scenario.expected instanceof Class<?>) {
                // Cases that should raise an exception.
                Class<?> rawClass = (Class<?>) scenario.expected;
                @SuppressWarnings("unchecked")
                Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) rawClass;
                if (exceptionClass == NullPointerException.class && scenario.from == null) {
                    // Null source – casting null results in NPE in our implementation.
                    assertThrows(exceptionClass, () -> OffsetDateTimeConversions.toBigDecimal(scenario.from, scenario.converter), scenario.description);
                } else if (exceptionClass == ClassCastException.class) {
                    // Wrong type – we pass a plain String.
                    Object wrongType = "2023-03-25T12:30:45Z";
                    assertThrows(exceptionClass, () -> OffsetDateTimeConversions.toBigDecimal(wrongType, scenario.converter), scenario.description);
                } else {
                    // Any other exception that originates from the mocked static call.
                    assertThrows(exceptionClass, () -> OffsetDateTimeConversions.toBigDecimal(scenario.from, scenario.converter), scenario.description);
                }
            } else {
                // Successful conversion – verify the returned BigDecimal matches expectation.
                BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(scenario.from, scenario.converter);
                assertEquals(scenario.expected, actual, scenario.description);
            }
        }
    }
}