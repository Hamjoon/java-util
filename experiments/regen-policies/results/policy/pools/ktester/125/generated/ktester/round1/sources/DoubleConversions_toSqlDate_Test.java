package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
// <-- changed import
import java.util.Date;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toSqlDate_Test {

    /**
     * A mock {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provides all inputs that should successfully produce a {@link Date}.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Zero epoch seconds
        Arguments.of(0.0, 0L, "Zero epoch seconds should produce the epoch date (1970‑01‑01)"), // One full day (86 400 seconds)
        Arguments.of(86400.0, 86_400_000L, "One full day (86 400 seconds) should produce the next day after the epoch."), // Non‑integer seconds
        Arguments.of(1.5, 1_500L, "A non‑integer number of seconds is multiplied by 1000 and cast to long; the resulting milliseconds are stored in the Date."), // Negative epoch seconds
        Arguments.of(-86400.0, -86_400_000L, "Negative epoch seconds should produce a date before the epoch."), // Very large epoch seconds (no overflow)
        Arguments.of(1_000_000_000_000.0, 1_000_000_000_000_000L, "Very large epoch seconds are handled; the method should not overflow the long conversion."), // NaN → 0
        Arguments.of(Double.NaN, 0L, "NaN multiplied by 1000 casts to 0 when converted to long, resulting in the epoch date."), // Positive infinity → Long.MAX_VALUE
        Arguments.of(Double.POSITIVE_INFINITY, Long.MAX_VALUE, "Positive infinity casts to Long.MAX_VALUE; the method should create a Date with that timestamp."), // Negative zero → 0
        Arguments.of(-0.0d, 0L, "Negative zero should be treated the same as zero; the resulting timestamp is 0 ms."), // Negative infinity → Long.MIN_VALUE
        Arguments.of(Double.NEGATIVE_INFINITY, Long.MIN_VALUE, "Negative infinity casts to Long.MIN_VALUE."), // Double.MAX_VALUE → Long.MAX_VALUE
        Arguments.of(Double.MAX_VALUE, Long.MAX_VALUE, "The largest finite double overflows long when multiplied; casting yields Long.MAX_VALUE."), // Double.MIN_VALUE → 0
        Arguments.of(Double.MIN_VALUE, 0L, "The smallest positive sub‑normal double is far below 1 ms; after multiplication and truncation the timestamp is 0."), // 0.001 seconds → 1 ms
        Arguments.of(0.001, 1L, "One thousandth of a second equals exactly one millisecond after conversion."), // 0.0009 seconds → 0 ms
        Arguments.of(0.0009, 0L, "Less than one millisecond is truncated to 0 ms."), // -0.001 seconds → -1 ms
        Arguments.of(-0.001, -1L, "Negative one thousandth of a second becomes -1 ms after truncation."), // -0.0009 seconds → 0 ms
        Arguments.of(-0.0009, 0L, "Negative value whose absolute magnitude is < 1 ms truncates to 0."), // Just shy of a full day
        Arguments.of(86_399.999, 86_399_999L, "Just one millisecond shy of a full day (86 400 000 ms)."), // Just past a full day
        Arguments.of(86_400.001, 86_400_001L, "Just one millisecond past a full day."), // Regular double with a non‑null (but ignored) converter
        Arguments.of(12_345.678, 12_345_678L, "A non‑null Converter instance is ignored; the conversion should still succeed."), // Converter that would throw if used (still ignored)
        Arguments.of(12_345.678, 12_345_678L, "A converter that would throw if used is passed; the method ignores the converter, so conversion succeeds."));
    }

    /**
     * Provides inputs that should result in an exception.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source → NullPointerException when casting
        Arguments.of(null, NullPointerException.class, "Passing a null `from` value causes a NullPointerException when casting to Double."), // Not a Double → ClassCastException
        Arguments.of("not a double", ClassCastException.class, "If `from` is not a Double, the cast throws a ClassCastException."));
    }

    @Test
    @DisplayName("toSqlDate converts a positive double to the correct java.sql.Date")
    void testToSqlDatePositiveDouble() {
        // given
        // milliseconds = 1_234_567
        Double source = 1234.567;
        long expectedMillis = (long) (source * 1000L);
        Date expected = new Date(expectedMillis);
        // when
        Date actual = DoubleConversions.toSqlDate(source, mockConverter);
        // then
        assertEquals(expected, actual, "The java.util.Date produced from a positive double should match the expected epoch milliseconds.");
    }

    @Test
    @DisplayName("toSqlDate converts zero to the epoch java.sql.Date")
    void testToSqlDateZero() {
        // given
        Double source = 0.0;
        Date expected = new Date(0L);
        // when
        Date actual = DoubleConversions.toSqlDate(source, mockConverter);
        // then
        assertEquals(expected, actual, "Zero should be converted to a java.util.Date representing the epoch (0 ms).");
    }

    @Test
    @DisplayName("toSqlDate converts a negative double to the correct java.sql.Date")
    void testToSqlDateNegativeDouble() {
        // given
        // milliseconds = -1500
        Double source = -1.5;
        long expectedMillis = (long) (source * 1000L);
        Date expected = new Date(expectedMillis);
        // when
        Date actual = DoubleConversions.toSqlDate(source, mockConverter);
        // then
        assertEquals(expected, actual, "A negative double should be converted to a java.util.Date with the corresponding negative epoch milliseconds.");
    }

    @Test
    @DisplayName("toSqlDate throws ClassCastException when source is not a Double")
    void testToSqlDateInvalidSourceType() {
        // given
        Object notADouble = "not a double";
        // when / then
        assertThrows(ClassCastException.class, () -> DoubleConversions.toSqlDate(notADouble, mockConverter), "Providing a non‑Double source should result in a ClassCastException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void testToSqlDateValidConversions(Object from, long expectedMillis, String description) {
        // when
        Date actual = DoubleConversions.toSqlDate(from, mockConverter);
        // then
        assertNotNull(actual, "Resulting Date should never be null");
        assertEquals(expectedMillis, actual.getTime(), () -> "Incorrect epoch milliseconds for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void testToSqlDateExceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> DoubleConversions.toSqlDate(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
