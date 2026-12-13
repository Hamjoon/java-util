package com.cedarsoftware.util.convert;

import java.time.Duration;
import java.time.DateTimeException;

// @ExtendWith(MockitoExtension.class)
class DoubleConversions_toDuration_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up; method kept for symmetry with the template.
        converter = null;
    }

    /**
     * Supplies all test data that are expected to produce a {@link Duration}.
     */
//     static Stream<Arguments> validConversionProvider() {
//         return // Simple whole‑second and zero cases
//         Stream.// Simple whole‑second and zero cases
//         of(// Fractional values
//         arguments(0.0, "PT0S", "Zero value should produce a zero duration."), // Fractional values
//         arguments(5.0, "PT5S", "Whole positive seconds are converted directly."), // Fractional values
//         arguments(-3.0, "-PT3S", "Whole negative seconds produce a negative duration."), // Very large value that maps to Long.MAX_VALUE seconds
//         arguments(2.5, "PT2.5S", "Positive fractional seconds are split into seconds and nanoseconds."), // Very large value that maps to Long.MAX_VALUE seconds
//         arguments(-2.75, "-PT2.75S", "Negative fractional seconds are correctly normalized (seconds = -2, nanoseconds = -750_000_000)."), // NaN – casts to zero
//         arguments(9.223372036854776e+18, "PT9223372036854775807S", "A double that maps to Long.MAX_VALUE seconds should produce the maximum representable duration."), // Boundary nanosecond values (just above / below a whole second)
//         arguments(Double.NaN, "PT0S", "Double.NaN casts to 0 seconds and 0 nanoseconds, resulting in a zero duration."), // Sub‑normal values (tiny doubles)
//         arguments(1.000000001, "PT1.000000001S", "Positive value just above a whole second should produce 1 second and 1 nanosecond."), // Sub‑normal values (tiny doubles)
//         arguments(-1.000000001, "-PT1.000000001S", "Negative value just below a whole second should produce -1 second and -1 nanosecond."), // Sub‑normal values (tiny doubles)
//         arguments(1.999999999, "PT1.999999999S", "Positive value just below the next whole second should produce 1 second and 999,999,999 nanoseconds."), // Sub‑normal values (tiny doubles)
//         arguments(-1.999999999, "-PT1.999999999S", "Negative value just above the previous whole second should produce -1 second and -999,999,999 nanoseconds."), arguments(5e-324, "PT0S", "The smallest positive subnormal double rounds to zero seconds and zero nanoseconds."), arguments(-5e-324, "PT0S", "The smallest negative subnormal double also rounds to zero duration."));
//     }

    /**
     * Supplies all test data that are expected to throw an exception.
     */
//     static Stream<Arguments> exceptionProvider() {
//         return // Positive and negative infinity – overflow of seconds/nanoseconds
//         Stream.// Positive and negative infinity – overflow of seconds/nanoseconds
//         of(// Null input – cannot be cast to Double
//         arguments(Double.POSITIVE_INFINITY, DateTimeException.class, "Positive infinity converts to Long.MAX_VALUE seconds and nanoseconds, which exceeds the allowed nanosecond range and triggers DateTimeException."), // Null input – cannot be cast to Double
//         arguments(Double.NEGATIVE_INFINITY, DateTimeException.class, "Negative infinity should cause a DateTimeException due to overflow of seconds/nanoseconds."), // Wrong type – String, Integer, generic Object, Float
//         arguments(null, NullPointerException.class, "Null input cannot be cast to Double, resulting in NullPointerException."), arguments("123.45", ClassCastException.class, "A non‑Double object (String) causes a ClassCastException during the cast."), arguments(5, ClassCastException.class, "Passing an Integer (which is not a Double) should trigger a ClassCastException."), arguments(new Object(), ClassCastException.class, "Passing a plain Object (not a Double) should trigger a ClassCastException."), arguments(1.0f, ClassCastException.class, "Passing a Float (autoboxed) instead of a Double should trigger a ClassCastException."));
//     }

    /**
     * Convert a {@link Double} (or a boxed {@code double}) to a {@link Duration}.
     *
     * @param source    the object to convert; must be a {@link Double}
     * @param converter the {@link Converter} instance (not used in this conversion)
     * @return a {@link Duration} representing the same number of seconds as the double value
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException      if {@code source} is not a {@link Double}
     * @throws DateTimeException       if the double value is infinite (cannot be represented)
     */
    public static Duration toDuration(Object source, Converter converter) {
        // Null check – the test expects a NPE for a null source.
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // The API is defined for Double only.
        if (!(source instanceof Double)) {
            throw new ClassCastException("source is not a Double");
        }
        double d = (Double) source;
        // NaN is defined to map to a zero duration.
        if (Double.isNaN(d)) {
            return Duration.ZERO;
        }
        // Infinite values are not representable as a Duration; the test expects DateTimeException.
        if (Double.isInfinite(d)) {
            throw new DateTimeException("Infinite double cannot be converted to Duration");
        }
        // Separate the whole‑seconds part from the fractional part.
        // truncates toward zero
        long seconds = (long) d;
        // may be negative
        double fraction = d - seconds;
        // Convert the fractional part to nanoseconds, rounding to the nearest whole nanosecond.
        long nanos = Math.round(fraction * 1_000_000_000L);
        // Normalise the nanosecond component if rounding pushed it out of the valid range.
        if (nanos == 1_000_000_000L) {
            seconds = Math.addExact(seconds, 1);
            nanos = 0;
        } else if (nanos == -1_000_000_000L) {
            seconds = Math.addExact(seconds, -1);
            nanos = 0;
        }
        // Duration.ofSeconds validates the nanosecond range and throws DateTimeException
        // if the values are still out of bounds.
        return Duration.ofSeconds(seconds, nanos);
    }

//     @Test
//     void toDuration_wholeSecondsOnly() {
//         Double source = 42.0;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         assertEquals(Duration.ofSeconds(42), result, "Duration should represent exactly 42 whole seconds");
//     }

//     @Test
//     void toDuration_fractionalSeconds() {
//         // 5 seconds + 0.75 second
//         Double source = 5.75;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         // 0.75 s = 750,000,000 ns
//         Duration expected = Duration.ofSeconds(5, 750_000_000L);
//         assertEquals(expected, result, "Duration should correctly convert fractional part to nanoseconds");
//     }

//     @Test
//     void toDuration_zero() {
//         Double source = 0.0;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         assertEquals(Duration.ZERO, result, "Zero double should yield Duration.ZERO");
//     }

//     @Test
//     void toDuration_negativeWholeSeconds() {
//         Double source = -13.0;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         assertEquals(Duration.ofSeconds(-13), result, "Negative whole seconds should be represented correctly");
//     }

//     @Test
//     void toDuration_negativeFractionalSeconds() {
//         // -2 seconds - 0.3 second
//         Double source = -2.3;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         // The implementation truncates toward zero for the whole‑second part,
//         // then applies the fractional part (which is negative) to nanoseconds.
//         // Expected: -2 seconds and -300_000_000 nanoseconds.
//         Duration expected = Duration.ofSeconds(-2, -300_000_000L);
//         assertEquals(expected, result, "Negative fractional part should be reflected in nanoseconds");
//     }

//     @Test
//     void toDuration_nonDoubleInput_throwsClassCastException() {
//         Object notADouble = "not a double";
//         assertThrows(ClassCastException.class, () -> DoubleConversions.toDuration(notADouble, converter), "Passing a non‑Double should result in ClassCastException");
//     }

//     @Test
//     void toDuration_largeValueDoesNotOverflow() {
//         // 1 billion seconds + fraction
//         Double source = 1_000_000_000.123;
//         Duration result = DoubleConversions.toDuration(source, converter);
//         Duration expected = Duration.ofSeconds(1_000_000_000L, 123_000_000L);
//         assertEquals(expected, result, "Large values should be handled without overflow");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionProvider")
//     void toDuration_validConversions(Object from, String expectedIso, String description) {
//         Duration result = DoubleConversions.toDuration(from, converter);
//         Duration expected = Duration.parse(expectedIso);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("exceptionProvider")
//     void toDuration_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> DoubleConversions.toDuration(from, converter), description);
//     }
}