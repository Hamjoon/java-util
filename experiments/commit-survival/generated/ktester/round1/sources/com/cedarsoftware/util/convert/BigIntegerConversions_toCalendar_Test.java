package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Minimal {@link Converter} implementation used in parameterised tests.
     * It simply returns a {@link SimpleConverterOptions} instance that holds
     * the supplied {@link TimeZone}.
     */
//     private static class SimpleConverter extends Converter {

        private final ConverterOptions options;

//         SimpleConverter(TimeZone tz) {
            this.options = new SimpleConverterOptions(tz);
        }

        @Override
        public ConverterOptions getOptions() {
            return options;
        }
        // The real Converter class contains many other methods; they are
        // irrelevant for the {@code toCalendar} tests, so we leave them unimplemented.
    }

    /**
     * Minimal {@link ConverterOptions} implementation exposing only
     * {@link #getTimeZone()}.
     */
    private static class SimpleConverterOptions implements ConverterOptions {

        private final TimeZone timeZone;

        SimpleConverterOptions(TimeZone tz) {
            this.timeZone = tz;
        }

        @Override
        public TimeZone getTimeZone() {
            return timeZone;
        }
        // Other methods of the real ConverterOptions are not needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy used by the method under test
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    /**
     * Provides arguments for {@link #testToCalendarVariousScenarios}.
     *
     * Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the {@code BigInteger} (or {@code null}) to pass as {@code from}</li>
     *   <li>a {@link Converter} instance (or {@code null})</li>
     *   <li>expected milliseconds after conversion (or {@code null} when an exception is expected)</li>
     *   <li>expected {@link TimeZone} id (or {@code null} when an exception is expected)</li>
     *   <li>the {@link Class} of the expected exception (or {@code null} for successful conversion)</li>
     * </ul>
     */
    private static Stream<Arguments> toCalendarArguments() {
        return Stream.of(// Standard positive epoch conversion
        Arguments.of(new BigInteger("1600000000000000000"), createConverter(TimeZone.getTimeZone("UTC")), new BigInteger("1600000000000000000").divide(BigInteger.valueOf(1_000_000L)).longValue(), "UTC", null), // Zero epoch conversion (America/New_York)
        Arguments.of(BigInteger.ZERO, createConverter(TimeZone.getTimeZone("America/New_York")), 0L, "America/New_York", null), // Negative epoch conversion (Europe/Paris)
        Arguments.of(BigInteger.valueOf(-5_000_000_000L), createConverter(TimeZone.getTimeZone("Europe/Paris")), BigInteger.valueOf(-5_000_000_000L).divide(BigInteger.valueOf(1_000_000L)).longValue(), "Europe/Paris", null), // Large value exceeding long range (truncation behavior)
        Arguments.of(new BigInteger("9223372036854775808"), createConverter(TimeZone.getTimeZone("UTC")), new BigInteger("9223372036854775808").divide(BigInteger.valueOf(1_000_000L)).longValue(), "UTC", null), // Custom Converter with non‑default TimeZone (Asia/Tokyo)
        Arguments.of(BigInteger.valueOf(123_456_789_012_345L), createConverter(TimeZone.getTimeZone("Asia/Tokyo")), BigInteger.valueOf(123_456_789_012_345L).divide(BigInteger.valueOf(1_000_000L)).longValue(), "Asia/Tokyo", null), // Sub‑millisecond positive conversion (truncates to zero)
        Arguments.of(BigInteger.valueOf(999_999L), createConverter(TimeZone.getTimeZone("UTC")), 0L, "UTC", null), // Sub‑millisecond negative conversion (truncates to zero)
        Arguments.of(BigInteger.valueOf(-999_999L), createConverter(TimeZone.getTimeZone("UTC")), 0L, "UTC", null), // Exact million division
        Arguments.of(BigInteger.valueOf(2_000_000_000L), createConverter(TimeZone.getTimeZone("UTC")), 2_000L, "UTC", null), // Large negative value exceeding Long.MIN_VALUE (truncation)
        Arguments.of(new BigInteger("-9223372036854775809"), createConverter(TimeZone.getTimeZone("UTC")), new BigInteger("-9223372036854775809").divide(BigInteger.valueOf(1_000_000L)).longValue(), "UTC", null), // Different time‑zone handling (Europe/London)
        Arguments.of(BigInteger.ZERO, createConverter(TimeZone.getTimeZone("Europe/London")), 0L, "Europe/London", null), // Maximum long milliseconds after division
        Arguments.of(BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000L)), createConverter(TimeZone.getTimeZone("UTC")), Long.MAX_VALUE, "UTC", null), // Minimum long milliseconds after division
        Arguments.of(BigInteger.valueOf(Long.MIN_VALUE).multiply(BigInteger.valueOf(1_000_000L)), createConverter(TimeZone.getTimeZone("UTC")), Long.MIN_VALUE, "UTC", null), // Single nanosecond conversion (rounds to zero)
        Arguments.of(BigInteger.ONE, createConverter(TimeZone.getTimeZone("UTC")), 0L, "UTC", null), // Null 'from' argument
        Arguments.of(null, createConverter(TimeZone.getTimeZone("UTC")), null, null, NullPointerException.class), // Non‑BigInteger 'from' argument
        Arguments.of("not a big integer", createConverter(TimeZone.getTimeZone("UTC")), null, null, ClassCastException.class), // Null converter argument
        Arguments.of(BigInteger.ONE, null, null, null, NullPointerException.class), // Converter with null options (time zone null)
        Arguments.of(BigInteger.valueOf(12345L), createConverter(null), null, null, NullPointerException.class), // Converter with null time zone (Calendar.getInstance(null) throws NPE)
        Arguments.of(BigInteger.valueOf(67890L), createConverter(null), null, null, NullPointerException.class));
    }

    /**
     * Factory method that creates a real {@link Converter} instance using the
     * minimal {@link SimpleConverterOptions}. The {@link Converter} class is
     * {@code final}, so we cannot subclass it; instead we instantiate it directly.
     */
    private static Converter createConverter(TimeZone tz) {
        return new Converter(new SimpleConverterOptions(tz));
    }

    @Test
    void testToCalendarConvertsNanosecondsToCalendar() {
        // GIVEN
        // 1_500_000_000_000 nanoseconds = 1_500_000 milliseconds
        BigInteger epochNanos = BigInteger.valueOf(1_500_000_000_000L);
        long expectedMillis = epochNanos.divide(BigInteger.valueOf(1_000_000L)).longValue();
        // WHEN
        Calendar result = BigIntegerConversions.toCalendar(epochNanos, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar must use the UTC time zone supplied by ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time in milliseconds must match epochNanos divided by 1_000_000");
        // Verify that the converter was queried exactly as expected
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @Test
    void testToCalendarWithZeroNanoseconds() {
        // GIVEN
        BigInteger epochNanos = BigInteger.ZERO;
        long expectedMillis = 0L;
        // WHEN
        Calendar result = BigIntegerConversions.toCalendar(epochNanos, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedMillis, result.getTimeInMillis());
        verify(mockConverter).getOptions();
        verify(mockOptions).getTimeZone();
    }

    @ParameterizedTest(name = "{index} => {4}")
    @MethodSource("toCalendarArguments")
    void testToCalendarVariousScenarios(Object from, Converter converter, Long expectedMillis, String expectedTimeZoneId, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Expect an exception – the exact type is asserted
            assertThrows(expectedException, () -> BigIntegerConversions.toCalendar(from, converter));
            return;
        }
        // Successful conversion – verify the Calendar content
        Calendar cal = BigIntegerConversions.toCalendar(from, converter);
        assertNotNull(cal, "Calendar should not be null");
        // Time zone check
        assertEquals(TimeZone.getTimeZone(expectedTimeZoneId), cal.getTimeZone(), "Calendar time zone must match the one supplied by the Converter");
        // Milliseconds check
        assertEquals(expectedMillis.longValue(), cal.getTimeInMillis(), "Calendar milliseconds must equal (epochNanos / 1_000_000)");
    }
}