package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AtomicIntegerConversions_toLocalTime_Test {

    /**
     * Test data for the *Valid conversions* group.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// AtomicInteger value 0 → LocalTime.MIDNIGHT
        Arguments.of(new AtomicInteger(0), LocalTime.MIDNIGHT, "AtomicInteger value 0 should be converted to LocalTime representing midnight (epoch second 0)."), // 3,600,000 ms → 01:00:00
        Arguments.of(new AtomicInteger(3_600_000), LocalTime.of(1, 0, 0), "AtomicInteger holds 3,600,000 (milliseconds) which corresponds to 01:00:00."), // -1,000 ms → 23:59:59 (previous day)
        Arguments.of(new AtomicInteger(-1_000), LocalTime.of(23, 59, 59, 0), "Negative millisecond value should wrap to the previous day (23:59:59)."), // Integer.MAX_VALUE forwarded to LongConversions (result mocked)
        Arguments.of(new AtomicInteger(Integer.MAX_VALUE), LocalTime.of(12, 34, 56), "Large positive value tests that the long cast does not overflow and the result matches LongConversions directly."), // Integer.MIN_VALUE forwarded to LongConversions (result mocked)
        Arguments.of(new AtomicInteger(Integer.MIN_VALUE), LocalTime.of(6, 45, 12), "Integer.MIN_VALUE (-2,147,483,648) milliseconds should be correctly cast to long and processed by LongConversions without overflow."), // Exactly one day (86,400,000 ms) → MIDNIGHT
        Arguments.of(new AtomicInteger(86_400_000), LocalTime.MIDNIGHT, "Exactly one day should wrap around to midnight (00:00)."), // One millisecond past a full day → mocked result
        Arguments.of(new AtomicInteger(86_400_001), LocalTime.of(0, 0, 0, 1_000_000), "One millisecond past a full day should result in 00:00:00.001 (or equivalent)."), // Negative one full day → MIDNIGHT
        Arguments.of(new AtomicInteger(-86_400_000), LocalTime.MIDNIGHT, "Negative one full day should also wrap to midnight."));
    }

    /**
     * Test data for the *Invalid inputs* group.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// null source → NullPointerException
        Arguments.of(null, NullPointerException.class, "Passing a null 'from' argument should cause a NullPointerException before any conversion logic is executed."), // null converter → NullPointerException
        Arguments.of(new AtomicInteger(123), NullPointerException.class, "A null Converter should trigger a NullPointerException when LongConversions.toLocalTime attempts to use it."), // wrong type → ClassCastException
        Arguments.of("not an atomic integer", ClassCastException.class, "Providing an object of an incompatible type (String) should result in a ClassCastException."));
    }

    /**
     * Test data for the *Custom converter behaviour* group – the mock of LongConversions throws.
     */
    private static Stream<Arguments> converterExceptionProvider() {
        return Stream.of(// IllegalArgumentException propagation
        Arguments.of(new AtomicInteger(5_000), IllegalArgumentException.class, "If the supplied Converter throws an IllegalArgumentException, the exception must propagate out of toLocalTime."), // UnsupportedOperationException propagation
        Arguments.of(new AtomicInteger(1000), UnsupportedOperationException.class, "When the supplied Converter throws an UnsupportedOperationException, the exception must propagate out of toLocalTime."), // RuntimeException propagation
        Arguments.of(new AtomicInteger(2000), RuntimeException.class, "A Converter that throws a generic RuntimeException should have its exception propagated by toLocalTime."));
    }

    @Test
    void toLocalTime_returnsConvertedLocalTime() {
        // given
        AtomicInteger source = new AtomicInteger(12345);
        Converter converter = mock(Converter.class);
        LocalTime expected = LocalTime.of(12, 34, 56);
        try (MockedStatic<LongConversions> mockedLong = mockStatic(LongConversions.class)) {
            mockedLong.when(() -> LongConversions.toLocalTime(12345L, converter)).thenReturn(expected);
            // when
            LocalTime actual = AtomicIntegerConversions.toLocalTime(source, converter);
            // then
            assertEquals(expected, actual, "The converted LocalTime should be returned unchanged");
            mockedLong.verify(() -> LongConversions.toLocalTime(12345L, converter), times(1));
        }
    }

    @Test
    void toLocalTime_invalidSource_throwsClassCastException() {
        // given
        Object notAnAtomicInteger = "not an atomic integer";
        Converter converter = mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toLocalTime(notAnAtomicInteger, converter), "Passing a non‑AtomicInteger source should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(AtomicInteger source, LocalTime expected, String description) {
        // Arrange
        Converter converter = mock(Converter.class);
        long longValue = source.get();
        try (MockedStatic<LongConversions> mockedLong = mockStatic(LongConversions.class)) {
            mockedLong.when(() -> LongConversions.toLocalTime(longValue, converter)).thenReturn(expected);
            // Act
            LocalTime actual = AtomicIntegerConversions.toLocalTime(source, converter);
            // Assert
            assertEquals(expected, actual, () -> "Conversion result should match the mocked LongConversions output.");
            mockedLong.verify(() -> LongConversions.toLocalTime(longValue, converter), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputProvider")
    void toLocalTime_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        // Arrange: always create a mock Converter; it will be replaced with null when required.
        Converter mockConverter = mock(Converter.class);
        Converter converterToPass = (expectedException == NullPointerException.class && from instanceof AtomicInteger) ? null : mockConverter;
        // Act & Assert
        assertThrows(expectedException, () -> AtomicIntegerConversions.toLocalTime(from, converterToPass), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("converterExceptionProvider")
    void toLocalTime_converterExceptionPropagation(AtomicInteger source, Class<? extends RuntimeException> exceptionClass, String description) {
        // Arrange
        Converter converter = mock(Converter.class);
        long longValue = source.get();
        try (MockedStatic<LongConversions> mockedLong = mockStatic(LongConversions.class)) {
            // Simulate the LongConversions method throwing the desired exception.
            mockedLong.when(() -> LongConversions.toLocalTime(longValue, converter)).thenThrow(exceptionClass);
            // Act & Assert
            assertThrows(exceptionClass, () -> AtomicIntegerConversions.toLocalTime(source, converter), description);
            mockedLong.verify(() -> LongConversions.toLocalTime(longValue, converter), times(1));
        }
    }
}
