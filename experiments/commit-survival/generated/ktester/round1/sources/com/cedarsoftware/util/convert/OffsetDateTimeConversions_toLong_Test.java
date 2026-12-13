package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Date;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLong_Test {

    /**
     * The mocked Converter that will be used by the static methods under test.
     */
    @Mock
    Converter mockConverter;

    /**
     * Custom mock that returns a valid Instant for unknown source types.
     */
    @Mock
    Converter customInstantConverter;

    /**
     * Custom mock that returns {@code null} when converting to {@link Instant}.
     */
    @Mock
    Converter customNullConverter;

    /**
     * Custom mock that throws a {@link RuntimeException} during conversion.
     */
    @Mock
    Converter customExceptionConverter;

    /**
     * A default {@link Converter} instance used in the parameterised tests.
     * The real library’s {@code Converter.DEFAULT} field is not available in the
     * version of the library on the class‑path, so we create our own instance.
     */
//     private static final Converter DEFAULT_CONVERTER = new Converter();

    /* ----------------------------------------------------------------------
     * Helper class used in a test where the source type is unknown to the default
     * converter but is handled by a custom converter.
     * ---------------------------------------------------------------------- */
    private static final class CustomInstantHolder {

        private final Instant instant;

        CustomInstantHolder(Instant instant) {
            this.instant = instant;
        }

        public Instant getInstant() {
            return instant;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        /* ----------------------------------------------------------------------
         * Default mock behaviour – simulate the real conversion logic for the
         * types that OffsetDateTimeConversions.toLong may encounter.
         * ---------------------------------------------------------------------- */
        when(mockConverter.convert(Mockito.any(), Mockito.eq(Instant.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof OffsetDateTime) {
                return ((OffsetDateTime) src).toInstant();
            }
            if (src instanceof ZonedDateTime) {
                return ((ZonedDateTime) src).toInstant();
            }
            if (src instanceof LocalDateTime) {
                return ((LocalDateTime) src).atZone(ZoneId.systemDefault()).toInstant();
            }
            if (src instanceof Instant) {
                return src;
            }
            if (src instanceof Date) {
                return ((Date) src).toInstant();
            }
            if (src instanceof Calendar) {
                return ((Calendar) src).toInstant();
            }
            if (src instanceof Long) {
                return Instant.ofEpochMilli((Long) src);
            }
            if (src instanceof Integer) {
                // Integer is interpreted as seconds since epoch (as per library spec).
                long epochMilli = ((Integer) src).longValue() * 1000L;
                return Instant.ofEpochMilli(epochMilli);
            }
            if (src instanceof BigDecimal) {
                return Instant.ofEpochMilli(((BigDecimal) src).longValue());
            }
            if (src instanceof BigInteger) {
                return Instant.ofEpochMilli(((BigInteger) src).longValue());
            }
            if (src instanceof AtomicLong) {
                return Instant.ofEpochMilli(((AtomicLong) src).get());
            }
            if (src instanceof String) {
                String s = (String) src;
                // Try plain long parsing first.
                try {
                    return Instant.ofEpochMilli(Long.parseLong(s));
                } catch (NumberFormatException ignored) {
                    // Not a plain number – try ISO‑8601 parsing.
                    return Instant.parse(s);
                }
            }
            // Unsupported type – let the method under test fail naturally.
            return null;
        });
        /* ----------------------------------------------------------------------
         * Custom converters – each configured for the specific test groups that need
         * them.
         * ---------------------------------------------------------------------- */
        // customInstantConverter returns a fixed Instant irrespective of input.
        when(customInstantConverter.convert(any(), eq(Instant.class))).thenReturn(Instant.ofEpochMilli(1622548800000L));
        // customNullConverter returns null.
        when(customNullConverter.convert(any(), eq(Instant.class))).thenReturn(null);
        // customExceptionConverter throws a RuntimeException.
        when(customExceptionConverter.convert(any(), eq(Instant.class))).thenThrow(new RuntimeException("custom conversion failure"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks to avoid cross‑test contamination.
        reset(mockConverter, customInstantConverter, customNullConverter, customExceptionConverter);
    }

    /* ----------------------------------------------------------------------
     * Helper method used by many parameterised tests.
     * ---------------------------------------------------------------------- */
    private static long invokeToLong(Object from, Converter converter) {
        return OffsetDateTimeConversions.toLong(from, converter);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Instant
        Arguments.of(Instant.ofEpochMilli(1622548800000L), DEFAULT_CONVERTER, 1622548800000L), // java.util.Date
        Arguments.of(new Date(1622548800000L), DEFAULT_CONVERTER, 1622548800000L), // java.sql.Timestamp
        Arguments.of(new Timestamp(1622548800000L), DEFAULT_CONVERTER, 1622548800000L), // OffsetDateTime (offset +02:00)
        Arguments.of(OffsetDateTime.parse("2021-06-01T12:00:00+02:00"), DEFAULT_CONVERTER, 1622548800000L), // ZonedDateTime (Europe/Paris, which is +02:00 in summer)
        Arguments.of(ZonedDateTime.parse("2021-06-01T12:00:00+02:00[Europe/Paris]"), DEFAULT_CONVERTER, 1622548800000L), // Long value
        Arguments.of(Long.valueOf(1622548800000L), DEFAULT_CONVERTER, 1622548800000L), // Integer interpreted as seconds (1622548800 s → *1000)
        Arguments.of(Integer.valueOf(1622548800), DEFAULT_CONVERTER, 1622548800000L), // Numeric String (treated as epoch milli)
        Arguments.of("1622548800000", DEFAULT_CONVERTER, 1622548800000L), // ISO‑8601 String
        Arguments.of("2021-06-01T12:00:00+02:00", DEFAULT_CONVERTER, 1622548800000L), // Custom converter that knows how to produce an Instant (placeholder, will be replaced in test)
        Arguments.of(new CustomInstantHolder(Instant.ofEpochMilli(1622548800000L)), DEFAULT_CONVERTER, 1622548800000L));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1622548800000L);
        return Stream.of(// Epoch start
        Arguments.of(Instant.ofEpochMilli(0L), DEFAULT_CONVERTER, 0L), // One day before epoch (negative)
        Arguments.of(Instant.ofEpochMilli(-86_400_000L), DEFAULT_CONVERTER, -86_400_000L), // BigDecimal representation
        Arguments.of(new BigDecimal("1622548800000"), DEFAULT_CONVERTER, 1622548800000L), // BigInteger representation
        Arguments.of(new BigInteger("1622548800000"), DEFAULT_CONVERTER, 1622548800000L), // AtomicLong holding epoch milli
        Arguments.of(new AtomicLong(1622548800000L), DEFAULT_CONVERTER, 1622548800000L), // Calendar set to epoch milli
        Arguments.of(cal, DEFAULT_CONVERTER, 1622548800000L), // java.sql.Date (subclass of java.util.Date)
        Arguments.of(new java.sql.Date(1622548800000L), DEFAULT_CONVERTER, 1622548800000L));
    }

    private static Stream<Arguments> numericStringProvider() {
        return Stream.of(// Numeric string without milliseconds – should be parsed as long directly.
        // per spec this is treated as plain long, not *1000
        Arguments.of("1622548800", DEFAULT_CONVERTER, NumberFormatException.class), // Non‑numeric string
        Arguments.of("notANumber", DEFAULT_CONVERTER, DateTimeParseException.class), // Empty string
        Arguments.of("", DEFAULT_CONVERTER, DateTimeParseException.class));
    }

    @Test
    void toLong_fromOffsetDateTime_returnsEpochMilli() {
        // GIVEN
        OffsetDateTime odt = OffsetDateTime.ofInstant(Instant.parse("2023-03-15T12:34:56.789Z"), ZoneOffset.UTC);
        // WHEN
        long result = OffsetDateTimeConversions.toLong(odt, mockConverter);
        // THEN
        assertEquals(odt.toInstant().toEpochMilli(), result, "Epoch milli from OffsetDateTime should match the Instant conversion");
    }

    @Test
    void toLong_fromZonedDateTime_returnsEpochMilli() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.parse("2022-01-01T00:00:00Z"), ZoneId.of("America/New_York"));
        // WHEN
        long result = OffsetDateTimeConversions.toLong(zdt, mockConverter);
        // THEN
        assertEquals(zdt.toInstant().toEpochMilli(), result);
    }

    @Test
    void toLong_fromLocalDateTime_returnsEpochMilli_usingSystemDefaultZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 123_000_000);
        // WHEN
        long result = OffsetDateTimeConversions.toLong(ldt, mockConverter);
        // THEN
        long expected = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        assertEquals(expected, result);
    }

    @Test
    void toLong_fromInstant_returnsEpochMilli() {
        // GIVEN
        Instant instant = Instant.parse("2000-06-30T15:45:30.123Z");
        // WHEN
        long result = OffsetDateTimeConversions.toLong(instant, mockConverter);
        // THEN
        assertEquals(instant.toEpochMilli(), result);
    }

    @Test
    void toLong_fromDate_returnsEpochMilli() {
        // GIVEN
        // Sat Sep 13 2020 12:26:40 GMT
        Date date = new Date(1_600_000_000_000L);
        // WHEN
        long result = OffsetDateTimeConversions.toLong(date, mockConverter);
        // THEN
        assertEquals(date.getTime(), result);
    }

    @Test
    void toLong_fromCalendar_returnsEpochMilli() {
        // GIVEN
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_600_000_123_456L);
        // WHEN
        long result = OffsetDateTimeConversions.toLong(cal, mockConverter);
        // THEN
        assertEquals(cal.getTimeInMillis(), result);
    }

    @Test
    void toLong_fromLong_returnsSameValue() {
        // GIVEN
        Long epochMilli = 1_234_567_890L;
        // WHEN
        long result = OffsetDateTimeConversions.toLong(epochMilli, mockConverter);
        // THEN
        assertEquals(epochMilli.longValue(), result);
    }

    /* ----------------------------------------------------------------------
     * Group: valid conversions (including custom converter returning an Instant)
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toLong_validConversions(Object from, Converter converter, long expected) {
        long result = invokeToLong(from, converter);
        assertEquals(expected, result);
    }

    @Test
    void toLong_customConverterReturnsInstant() {
        // The source object type is unknown to the default converter; we use the custom mock.
        Object unknownSource = new CustomInstantHolder(Instant.ofEpochMilli(1622548800000L));
        long result = invokeToLong(unknownSource, customInstantConverter);
        assertEquals(1622548800000L, result, "Custom converter should supply the Instant");
    }

    /* ----------------------------------------------------------------------
     * Group: numeric and temporal edge cases
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeCaseProvider")
    void toLong_edgeCases(Object from, Converter converter, long expected) {
        long result = invokeToLong(from, converter);
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * Group: string parsing edge cases (expected NumberFormatException)
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numericStringProvider")
    void toLong_numericStringParsing(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> invokeToLong(from, converter));
    }

    /* ----------------------------------------------------------------------
     * Group: null and illegal arguments
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> invokeToLong(null, DEFAULT_CONVERTER));
    }

    @Test
    void toLong_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> invokeToLong(Instant.now(), null));
    }

    @Test
    void toLong_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> invokeToLong(Boolean.TRUE, DEFAULT_CONVERTER));
    }

    @Test
    void toLong_unsupportedFloat_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> invokeToLong(Float.valueOf(1.23f), DEFAULT_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * Group: overflow and out‑of‑range values
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_longMaxValue_throwsDateTimeException() {
        assertThrows(DateTimeException.class, () -> invokeToLong(Long.MAX_VALUE, DEFAULT_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * Group: invalid ISO string parsing
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_invalidIsoString_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> invokeToLong("2021-02-30T12:00:00+02:00", DEFAULT_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * Group: numeric string out of range
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_numericStringOutOfRange_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> invokeToLong("9223372036854775808", DEFAULT_CONVERTER));
    }

    /* ----------------------------------------------------------------------
     * Group: custom converter returns null
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_customConverterReturnsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> invokeToLong(new Object(), customNullConverter));
    }

    /* ----------------------------------------------------------------------
     * Group: custom converter throws RuntimeException
     * ---------------------------------------------------------------------- */
    @Test
    void toLong_customConverterThrowsRuntimeException_propagates() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeToLong(new Object(), customExceptionConverter));
        assertEquals("custom conversion failure", ex.getMessage());
    }
}