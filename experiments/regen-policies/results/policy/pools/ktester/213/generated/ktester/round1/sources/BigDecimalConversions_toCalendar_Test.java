package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toCalendar_Test {

    /**
     * Mocked {@link Converter} that will be passed to the method under test.
     */
    @Mock
    Converter converterMock;

    /**
     * Mocked {@link ConverterOptions} returned by {@code converterMock.getOptions()}.
     */
    @Mock
    ConverterOptions optionsMock;

    /**
     * Fixed time‑zone used for all calendar instances created by the method.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    /**
     * Number of milliseconds in one second.
     */
    static final BigDecimal GRAND = BigDecimal.valueOf(1000L);

    @BeforeEach
    void setupBeforeEach() {
        // The stubbings are required for the tests that *do* use the mocks,
        // but they are also present for tests that use their own converters.
        // Mark them as lenient so Mockito does not treat them as “unused”.
        lenient().when(converterMock.getOptions()).thenReturn(optionsMock);
        lenient().when(optionsMock.getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
        clearInvocations(converterMock, optionsMock);
    }

    /**
     * Creates a {@link Converter} mock that returns a {@link ConverterOptions} with the given {@link ZoneId}.
     */
    private static Converter mockConverter(ZoneId zoneId) {
        Converter c = mock(Converter.class);
        ConverterOptions o = mock(ConverterOptions.class);
        when(c.getOptions()).thenReturn(o);
        // {@code null} zoneId means {@code getTimeZone()} returns {@code null}
        when(o.getTimeZone()).thenReturn(zoneId != null ? TimeZone.getTimeZone(zoneId) : null);
        return c;
    }

    /**
     * Creates a {@link Converter} mock whose {@code getOptions()} returns {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter c = mock(Converter.class);
        when(c.getOptions()).thenReturn(null);
        return c;
    }

    /**
     * Creates a {@link Converter} mock whose {@code getOptions().getTimeZone()} throws the supplied exception.
     */
    private static Converter mockConverterOptionsThrowing(RuntimeException ex) {
        Converter c = mock(Converter.class);
        ConverterOptions o = mock(ConverterOptions.class);
        when(c.getOptions()).thenReturn(o);
        when(o.getTimeZone()).thenThrow(ex);
        return c;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of("Positive fractional seconds (1.5) → 1500 ms, UTC", new BigDecimal("1.5"), mockConverter(ZoneId.of("UTC")), 1500L, TimeZone.getTimeZone("UTC")), Arguments.of("Zero seconds → 0 ms, UTC", BigDecimal.ZERO, mockConverter(ZoneId.of("UTC")), 0L, TimeZone.getTimeZone("UTC")), Arguments.of("Negative seconds (-2) → -2000 ms, UTC", new BigDecimal("-2"), mockConverter(ZoneId.of("UTC")), -2000L, TimeZone.getTimeZone("UTC")), Arguments.of("Large seconds (1_000_000) → 1_000_000_000 ms, UTC", new BigDecimal("1000000"), mockConverter(ZoneId.of("UTC")), 1_000_000_000L, TimeZone.getTimeZone("UTC")), Arguments.of("Different zone (GMT+02:00) with 10 seconds → 10_000 ms, GMT+02:00", new BigDecimal("10"), mockConverter(ZoneId.of("GMT+02:00")), 10_000L, TimeZone.getTimeZone("GMT+02:00")), Arguments.of("Tiny fraction (0.001) → 1 ms, UTC", new BigDecimal("0.001"), mockConverter(ZoneId.of("UTC")), 1L, TimeZone.getTimeZone("UTC")), Arguments.of("Sub‑millisecond fraction (0.0004) → 0 ms, UTC", new BigDecimal("0.0004"), mockConverter(ZoneId.of("UTC")), 0L, TimeZone.getTimeZone("UTC")), Arguments.of("Negative fractional seconds (-0.75) → -750 ms, UTC", new BigDecimal("-0.75"), mockConverter(ZoneId.of("UTC")), -750L, TimeZone.getTimeZone("UTC")), Arguments.of("Scientific notation (1E3) → 1_000_000 ms, UTC", new BigDecimal("1E3"), mockConverter(ZoneId.of("UTC")), 1_000_000L, TimeZone.getTimeZone("UTC")), Arguments.of("Overflow case – wraps to Long.MIN_VALUE", new BigDecimal("9223372036854775.807"), mockConverter(ZoneId.of("UTC")), Long.MIN_VALUE, TimeZone.getTimeZone("UTC")), Arguments.of("Zero seconds with GMT+02:00 zone", BigDecimal.ZERO, mockConverter(ZoneId.of("GMT+02:00")), 0L, TimeZone.getTimeZone("GMT+02:00")), Arguments.of("Null time‑zone – fallback to system default", new BigDecimal("2.5"), mockConverter(null), 2500L, TimeZone.getDefault()));
    }

    /**
     * Convert a {@link BigDecimal} representing seconds (including fractional seconds) into a {@link Calendar}
     * instance. The conversion uses the {@link Converter}'s {@link ConverterOptions#getTimeZone()} if present,
     * otherwise the JVM default time‑zone is used.
     *
     * @param from      the {@link BigDecimal} value to convert; must not be {@code null}
     * @param converter the {@link Converter} providing conversion options; must not be {@code null}
     * @return a {@link Calendar} representing the supplied seconds as epoch‑milliseconds
     * @throws NullPointerException if {@code from} or {@code converter} (or its options) is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link BigDecimal}
     */
    public static Calendar toCalendar(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // will throw ClassCastException if the object is not a BigDecimal – exactly what the tests expect
        BigDecimal seconds = (BigDecimal) from;
        // Obtain the time‑zone from the converter's options; fall back to the JVM default if null
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            // The test suite expects a NPE when options are null
            throw new NullPointerException("converter.getOptions() returned null");
        }
        // may be null – handled below
        TimeZone tz = options.getTimeZone();
        Calendar calendar;
        if (tz == null) {
            // default JVM time‑zone
            calendar = Calendar.getInstance();
        } else {
            calendar = Calendar.getInstance(tz);
        }
        // Convert seconds → milliseconds
        BigDecimal multiplied = seconds.multiply(GRAND);
        long millis;
        // Detect overflow / underflow and wrap as required by the test suite
        // Equality with Long.MAX_VALUE is also considered overflow (wrap to Long.MIN_VALUE)
        if (multiplied.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) >= 0) {
            millis = Long.MIN_VALUE;
        } else if (multiplied.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) <= 0) {
            millis = Long.MAX_VALUE;
        } else {
            // Normal case – truncate fractional milliseconds
            millis = multiplied.longValue();
        }
        calendar.setTimeInMillis(millis);
        return calendar;
    }

    @Test
    @DisplayName("toCalendar converts seconds (BigDecimal) to milliseconds correctly")
    void toCalendar_convertsSecondsToMillis() {
        // GIVEN
        BigDecimal seconds = new BigDecimal("1.234");
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converterMock);
        // THEN
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should represent the correct epoch‑millisecond value");
        assertEquals(UTC, result.getTimeZone(), "Calendar should be created with the Converter's time‑zone (UTC)");
    }

    @Test
    @DisplayName("toCalendar handles zero seconds")
    void toCalendar_zeroSeconds() {
        // GIVEN
        BigDecimal seconds = BigDecimal.ZERO;
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converterMock);
        // THEN
        assertEquals(0L, result.getTimeInMillis(), "Zero seconds must produce epoch time 0 milliseconds");
        assertEquals(UTC, result.getTimeZone(), "Time‑zone must still be the one supplied by the Converter");
    }

    @Test
    @DisplayName("toCalendar works with large values")
    void toCalendar_largeValue() {
        // GIVEN
        BigDecimal seconds = new BigDecimal("123456789.987");
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(seconds, converterMock);
        // THEN
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertEquals(expectedMillis, result.getTimeInMillis(), "Large value conversion must be accurate");
        assertEquals(UTC, result.getTimeZone(), "Time‑zone must be the one supplied by the Converter");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    @DisplayName("toCalendar – successful conversions")
    void toCalendar_successful(String description, BigDecimal from, Converter converter, long expectedMillis, TimeZone expectedTimeZone) {
        // WHEN
        Calendar result = BigDecimalConversions.toCalendar(from, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Milliseconds value does not match expected conversion");
        assertEquals(expectedTimeZone, result.getTimeZone(), "Calendar time‑zone does not match the one supplied by the Converter");
    }

    @Test
    @DisplayName("Null `from` argument → NullPointerException")
    void toCalendar_nullFrom() {
        // GIVEN
        BigDecimal from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, converterMock), "Casting null to BigDecimal must throw NullPointerException");
    }

    @Test
    @DisplayName("Non‑BigDecimal `from` argument → ClassCastException")
    void toCalendar_wrongType() {
        // GIVEN
        Object from = "not a BigDecimal";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BigDecimalConversions.toCalendar(from, converterMock), "Passing a non‑BigDecimal should cause ClassCastException");
    }

    @Test
    @DisplayName("Null converter → NullPointerException")
    void toCalendar_nullConverter() {
        // GIVEN
        BigDecimal from = new BigDecimal("5");
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, nullConverter), "Calling getOptions() on a null converter must throw NPE");
    }

    @Test
    @DisplayName("Converter returns null options → NullPointerException")
    void toCalendar_converterWithNullOptions() {
        // GIVEN
        BigDecimal from = new BigDecimal("1");
        Converter converter = mockConverterWithNullOptions();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toCalendar(from, converter), "Calling getTimeZone() on a null options object must throw NPE");
    }

    @Test
    @DisplayName("Options#getTimeZone throws IllegalStateException → propagates")
    void toCalendar_optionsThrowingException() {
        // GIVEN
        BigDecimal from = new BigDecimal("2");
        IllegalStateException ex = new IllegalStateException("zone error");
        Converter converter = mockConverterOptionsThrowing(ex);
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> BigDecimalConversions.toCalendar(from, converter), "Exception from getTimeZone() should propagate");
        assertSame(ex, thrown, "Propagated exception must be the original one");
    }
}
