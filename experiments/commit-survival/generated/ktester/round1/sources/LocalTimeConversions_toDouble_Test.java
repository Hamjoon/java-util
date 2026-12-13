package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toDouble_Test {

    /**
     * A mock Converter – the implementation of {@code toDouble} does not use it,
     * but it is required by the method signature.
     */
    @Mock
    Converter mockConverter;

    /**
     * Holder class to expose the injected mock to the static context.
     */
    private static class LocalTimeConversions_toDouble_TestHolder {

        static final LocalTimeConversions_toDouble_Test INSTANCE = new LocalTimeConversions_toDouble_Test();
    }

    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(// Midnight – null converter
        Arguments.of(LocalTime.of(0, 0), null, 0.0, "Midnight should be converted to 0.0 seconds."), // Noon – null converter
        Arguments.of(LocalTime.NOON, null, 43200.0, "Noon (12:00) should be converted to 12 * 3600 = 43200.0 seconds."), // Arbitrary time with nanoseconds – null converter
        Arguments.of(LocalTime.of(13, 45, 30, 123_456_789), null, 13 * 3600.0 + 45 * 60.0 + 30.0 + 0.123456789, "Arbitrary time 13:45:30.123456789 should be converted to its exact second representation."), // Maximum LocalTime – null converter
        Arguments.of(LocalTime.MAX, null, 86_399.999_999_999, "The maximum LocalTime (23:59:59.999999999) should be converted to just under 86400 seconds."));
    }

    private static Stream<Arguments> edgeNanosecondProvider() {
        return Stream.of(// Smallest positive nanosecond
        Arguments.of(LocalTime.of(0, 0, 0, 1), null, 1e-9, "The smallest positive nanosecond (1 ns) should be represented as 1×10⁻⁹ seconds."), // One nanosecond less than maximum
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_998), null, 86_399.999_999_998, "One nanosecond less than the maximum time should be converted to just under 86400 seconds."), // Exact noon with zero nanos (duplicate of earlier case but explicit)
        Arguments.of(LocalTime.of(12, 0, 0, 0), null, 43_200.0, "Exact noon with zero nanoseconds should still yield 43200.0 seconds."));
    }

    private static Stream<Arguments> converterEffectProvider() {
        return Stream.of(// 01:00 with a non‑null converter (mock)
        Arguments.of(LocalTime.of(1, 0), /* non‑null */
        mockConverterStatic(), 3_600.0, "A non‑null Converter instance is ignored; result must still be 3600.0 seconds for 01:00."), // 05:30:15.250 with a non‑null converter (mock)
        Arguments.of(LocalTime.of(5, 30, 15, 250_000_000), mockConverterStatic(), 19_815.25, "Even with a custom Converter, the conversion should return 5 h 30 m 15.250 s = 19815.25 seconds."));
    }

    /**
     * Provides a static mock {@link Converter} instance for the {@code converterEffectProvider}.
     * Using a static method avoids the need for a field reference inside the static stream builder.
     */
    private static Converter mockConverterStatic() {
        // The test class is already annotated with {@code @ExtendWith(MockitoExtension.class)},
        // so Mockito will inject a mock into the instance field {@code mockConverter}.
        // Here we simply return that mock via a temporary instance.
        // This helper will be called after the test class instance is created,
        // therefore {@code mockConverter} is already initialised.
        return LocalTimeConversions_toDouble_TestHolder.INSTANCE.mockConverter;
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Null `from`
        Arguments.of(null, null, NullPointerException.class, "Passing a null `from` should cause a NullPointerException because the method casts the argument to LocalTime."), // String instead of LocalTime
        Arguments.of("12:34", null, ClassCastException.class, "Passing a String that is not a LocalTime instance should result in a ClassCastException."), // Integer instead of LocalTime
        Arguments.of(123, null, ClassCastException.class, "Passing an unrelated object type (Integer) should also cause a ClassCastException."));
    }

    @Test
    void toDouble_ofMidnight_isZero() {
        // given
        // 00:00:00.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        double result = LocalTimeConversions.toDouble(midnight, mockConverter);
        // then
        assertEquals(0.0, result, 1e-12, "Midnight should convert to 0.0 seconds");
    }

    @Test
    void toDouble_ofArbitraryTime_matchesNanoConversion() {
        // given
        // 1h30m15s123456789ns
        LocalTime time = LocalTime.of(1, 30, 15, 123_456_789);
        // conversion performed by the method under test
        double expected = time.toNanoOfDay() / 1.0E9;
        // when
        double result = LocalTimeConversions.toDouble(time, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, "Conversion should equal nanoseconds‑of‑day divided by 1e9");
    }

    @Test
    void toDouble_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toDouble(nullObj, mockConverter), "Passing null should result in NPE");
    }

    @Test
    void toDouble_wrongType_throwsClassCastException() {
        // given
        Object notATime = "12:34:56";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toDouble(notATime, mockConverter), "Passing a non‑LocalTime object should cause a ClassCastException");
    }

    /**
     * Group: Valid LocalTime conversions (including Noon and an arbitrary time).
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validLocalTimeProvider")
    void toDouble_validLocalTimeConversions(LocalTime from, Converter converter, double expected, String description) {
        double result = LocalTimeConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /**
     * Group: Edge nanosecond values (very small and very large nanosecond parts).
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeNanosecondProvider")
    void toDouble_edgeNanosecondValues(LocalTime from, Converter converter, double expected, String description) {
        double result = LocalTimeConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /**
     * Group: Converter parameter effect – the converter is ignored, result must be unchanged.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterEffectProvider")
    void toDouble_converterParameterEffect(LocalTime from, Converter converter, double expected, String description) {
        double result = LocalTimeConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-12, description);
    }

    /**
     * Group: Invalid inputs – null `from` or wrong type should raise the appropriate exception.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toDouble_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalTimeConversions.toDouble(from, converter), description);
    }
}
