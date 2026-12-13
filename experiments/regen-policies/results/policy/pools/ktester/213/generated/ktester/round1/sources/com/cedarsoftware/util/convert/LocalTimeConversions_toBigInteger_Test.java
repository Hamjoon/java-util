package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toBigInteger_Test {

    /**
     * The mock Converter is injected only because the method signature requires it.
     *  The implementation of {@code toBigInteger} does not use the Converter, so a mock is sufficient.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Dummy converter – does nothing.
     */
//     static class DummyConverter extends Converter {
        // No overridden behaviour; the method under test never touches it.
    }

    /**
     * Converter that would throw if any of its methods were invoked.
     */
//     static class ThrowingConverter extends Converter {

        @Override
        public String toString() {
            throw new RuntimeException("Should never be called");
        }
    }

    /**
     * Supplies all test cases from the JSON description.
     */
    private static Stream<Arguments> provideTestCases() {
        // Create mock converters for the cases that need a non‑null converter.
        Converter dummyConverter = Mockito.mock(Converter.class);
        Converter throwingConverter = Mockito.mock(Converter.class);
        // The throwingConverter could be configured to throw on any method call,
        // but the method under test never invokes the converter, so a plain mock is fine.
        return Stream.of(/* ---------- Valid conversions ---------- */
        Arguments.of(LocalTime.MIDNIGHT, null, new BigInteger("0"), null, "Convert LocalTime.MIDNIGHT (00:00) to a BigInteger representing 0 nanoseconds of the day."), Arguments.of(LocalTime.of(12, 0, 0, 0), null, new BigInteger("43200000000000"), null, "Convert noon (12:00) to a BigInteger; 12 hours = 43 200 seconds = 43 200 000 000 000 nanoseconds."), Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), null, new BigInteger("86399999999999"), null, "Convert the maximum LocalTime (23:59:59.999999999) to a BigInteger; one nanosecond less than 24 h."), Arguments.of(LocalTime.of(0, 0, 0, 1), null, new BigInteger("1"), null, "Convert a LocalTime with a single nanosecond past midnight to a BigInteger value of 1."), /* ---------- Invalid inputs ---------- */
        Arguments.of(null, null, null, NullPointerException.class, "Passing a null `from` argument should cause a NullPointerException."), Arguments.of("10:15:30", null, null, ClassCastException.class, "Passing a String instead of a LocalTime should result in a ClassCastException."), Arguments.of(LocalTime.of(5, 30, 15, 250_000_000), null, new BigInteger("18915025000000"), null, "Even when the `converter` argument is null, the method should still correctly convert the LocalTime."), /* ---------- Valid conversions with custom converter ---------- */
        Arguments.of(LocalTime.of(1, 0, 0, 0), dummyConverter, new BigInteger("3600000000000"), null, "Convert 01:00:00.0 with a non‑null converter; 1 hour = 3 600 000 000 000 nanoseconds."), Arguments.of(LocalTime.of(13, 45, 30, 123_456_789), dummyConverter, new BigInteger("49530123456789"), null, "Convert 13:45:30.123456789 with a non‑null converter."), Arguments.of(LocalTime.of(23, 59, 59, 999_999_998), dummyConverter, new BigInteger("86399999999998"), null, "Convert the near‑maximum time with a custom converter."), /* ---------- Boundary nanosecond values ---------- */
        Arguments.of(LocalTime.of(0, 0, 0, 999_999_999), null, new BigInteger("999999999"), null, "Convert the smallest non‑zero nanosecond of the day."), Arguments.of(LocalTime.of(12, 34, 56, 789_123_456), null, new BigInteger("45296789123456"), null, "Convert a typical daytime value with mixed components."), /* ---------- Additional invalid inputs ---------- */
        Arguments.of(Integer.valueOf(5), null, null, ClassCastException.class, "Passing an Integer instead of a LocalTime should trigger a ClassCastException."), Arguments.of(new Object(), null, null, ClassCastException.class, "Passing a plain Object (not a LocalTime) should also result in a ClassCastException."), /* ---------- Converter side‑effect test ---------- */
        Arguments.of(LocalTime.of(2, 30, 0, 0), throwingConverter, new BigInteger("9000000000000"), null, "A non‑null converter that would throw if used; the method never calls the converter."));
    }

    @Test
    void convertsMidnightToZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        BigInteger result = LocalTimeConversions.toBigInteger(midnight, mockConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "Midnight should convert to 0 nanoseconds");
    }

    @Test
    void convertsTypicalTime() {
        // given
        LocalTime time = LocalTime.of(12, 34, 56, 123_456_789);
        // when
        BigInteger result = LocalTimeConversions.toBigInteger(time, mockConverter);
        // then
        long expectedNanos = time.toNanoOfDay();
        assertEquals(BigInteger.valueOf(expectedNanos), result, "The BigInteger should represent the nanoseconds of the day");
    }

    @Test
    void convertsMaximumTime() {
        // given
        LocalTime max = LocalTime.MAX;
        // when
        BigInteger result = LocalTimeConversions.toBigInteger(max, mockConverter);
        // then
        long expectedNanos = max.toNanoOfDay();
        assertEquals(BigInteger.valueOf(expectedNanos), result, "Maximum LocalTime should convert to its nanosecond representation");
    }

    @Test
    void throwsClassCastExceptionWhenSourceIsNotLocalTime() {
        // given
        Object notATime = "12:34:56";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toBigInteger(notATime, mockConverter), "Passing a non‑LocalTime object should result in a ClassCastException");
    }

    @Test
    void throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toBigInteger(nullObj, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("provideTestCases")
    void parameterisedTest(Object from, Converter converter, BigInteger expectedValue, Class<? extends Throwable> expectedException, String description) {
        if (expectedException != null) {
            // Expect an exception – the actual value is irrelevant.
            assertThrows(expectedException, () -> LocalTimeConversions.toBigInteger(from, converter), description);
        } else {
            // Normal conversion path.
            BigInteger result = LocalTimeConversions.toBigInteger(from, converter);
            assertEquals(expectedValue, result, () -> "Unexpected conversion result: " + description);
        }
    }
}