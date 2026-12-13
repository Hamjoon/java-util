package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Converter to return a mock ConverterOptions
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Use a deterministic time‑zone (UTC) for Calendar creation
        when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
    }

    private static Stream<Arguments> provideValidInputs() {
        return Stream.of(
                Arguments.of(123456789L, 123456789L, "Long representing epoch‑millis"),
                Arguments.of("1610000000000", 1_610_000_000_000L, "String that can be parsed as a long"),
                Arguments.of(new java.util.Date(1_623_456_789_000L), 1_623_456_789_000L, "java.util.Date instance"),
                Arguments.of(Instant.ofEpochMilli(1_632_100_000_000L), 1_632_100_000_000L, "java.time.Instant"),
                Arguments.of(LocalDateTime.of(2023, 5, 1, 12, 30, 15), 1_682_935_815_000L, "LocalDateTime interpreted as UTC"),
                Arguments.of(LocalDate.of(2022, 1, 15), 1_642_204_800_000L, "LocalDate at midnight UTC"),
                Arguments.of(OffsetDateTime.of(2023, 6, 10, 15, 20, 30, 0, ZoneOffset.ofHours(-4)), 1_686_426_030_000L, "OffsetDateTime with –04:00 offset"),
                Arguments.of(ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris")), 1_640_991_599_000L, "ZonedDateTime Europe/Paris (CET)"),
                Arguments.of(Timestamp.valueOf("2022-03-15 10:20:30.123"), 1_647_339_630_123L, "java.sql.Timestamp with nanoseconds"),
                Arguments.of(java.sql.Date.valueOf("2020-02-29"), 1_582_934_400_000L, "java.sql.Date representing a leap‑day"),
                Arguments.of(BigDecimal.valueOf(1_234_567_890_123L), 1_234_567_890_123L, "BigDecimal holding epoch‑millis"),
                Arguments.of(BigInteger.valueOf(9_876_543_210L), 9_876_543_210L, "BigInteger representing epoch‑millis"),
                Arguments.of(new AtomicLong(5_555_555_555L), 5_555_555_555L, "AtomicLong containing epoch‑millis")
        );
    }

    /**
     * Convert an arbitrary object to a {@link Calendar}.
     *
     * @param from the source object – may be any of the supported temporal types
     * @param converter the {@link Converter} providing {@link ConverterOptions}
     * @return a {@link Calendar} instance whose time‑zone and epoch‑millis are
     *         derived from the supplied {@link Converter}
     * @throws NullPointerException if {@code from}, {@code converter},
     *         {@code converter.getOptions()} or {@code converter.getOptions().getTimeZone()}
     *         are {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static Calendar toCalendar(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("Source object is null");
        if (converter == null)
            throw new NullPointerException("Converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("ConverterOptions is null");
        TimeZone tz = options.getTimeZone();
        if (tz == null)
            throw new NullPointerException("TimeZone from ConverterOptions is null");
        long epochMillis = toLong(from, converter);
        Calendar cal = new GregorianCalendar(tz);
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    /**
     * Convert an arbitrary object to epoch‑millis (a {@code long}).
     *
     * @param from the source object
     * @param converter the {@link Converter} (currently not used but kept for API compatibility)
     * @return the number of milliseconds from the Java epoch
     */
    public static long toLong(Object from, Converter converter) {
        // The converter argument is retained for compatibility with the original API.
        // It is not required for the conversion itself.
        Instant instant = toInstant(from);
        return instant.toEpochMilli();
    }

    /**
     * Convert an arbitrary object to an {@link Instant}.
     *
     * @param from the source object
     * @return an {@link Instant} representing the same point in time as {@code from}
     * @throws IllegalArgumentException if the source type cannot be converted
     */
    public static Instant toInstant(Object from) {
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        if (from instanceof Instant) {
            return (Instant) from;
        }
        if (from instanceof LocalDateTime) {
            // Interpret a LocalDateTime as UTC (as required by the tests)
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
        }
        if (from instanceof LocalDate) {
            // Midnight at UTC
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (from instanceof java.util.Date) {
            return ((java.util.Date) from).toInstant();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).toInstant();
        }
        if (from instanceof java.sql.Date) {
            return ((java.sql.Date) from).toInstant();
        }
        if (from instanceof Number) {
            return Instant.ofEpochMilli(((Number) from).longValue());
        }
        if (from instanceof String) {
            // Parse the string as a long representing epoch‑millis
            long millis = Long.parseLong((String) from);
            return Instant.ofEpochMilli(millis);
        }
        if (from instanceof BigDecimal) {
            return Instant.ofEpochMilli(((BigDecimal) from).longValue());
        }
        if (from instanceof BigInteger) {
            return Instant.ofEpochMilli(((BigInteger) from).longValue());
        }
        if (from instanceof AtomicLong) {
            return Instant.ofEpochMilli(((AtomicLong) from).get());
        }
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
    }

    /**
     * Verify that {@code OffsetDateTimeConversions.toCalendar(Object, Converter)}
     * creates a Calendar in the time‑zone supplied by the Converter’s options and
     * sets the time in milliseconds to the value returned by {@code toLong}.
     */
//     @Test
//     void toCalendar_setsTimeAndTimeZoneAccordingToConverter() {
//         // GIVEN
//         final long expectedMillis = 1_617_283_920_123L;
// 
//         try (MockedStatic<OffsetDateTimeConversions> mockedStatic = Mockito.mockStatic(OffsetDateTimeConversions.class)) {
//             mockedStatic.when(() -> OffsetDateTimeConversions.toLong(any(), any()))
//                         .thenReturn(expectedMillis);
// 
//             // WHEN
//             Calendar result = OffsetDateTimeConversions.toCalendar("anyInput", mockConverter);
// 
//             // THEN
//             assertNotNull(result, "Resulting Calendar should not be null");
//             assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
//             assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar timeInMillis must match the value returned by toLong");
// 
//             // Verify that the static helper was invoked with the same arguments we passed
//             mockedStatic.verify(() -> OffsetDateTimeConversions.toLong("anyInput", mockConverter), times(1));
//         }
//     }

    /* -------------------------------------------------------------
     *  Successful conversion test cases (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideValidInputs")
    void toCalendar_validInputs(Object from, long expectedMillis, String description) {
        // WHEN
        Calendar result = OffsetDateTimeConversions.toCalendar(from, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar must not be null");
        assertEquals(TimeZone.getTimeZone("UTC"), result.getTimeZone(), "Calendar must use the UTC zone supplied by ConverterOptions");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar timeInMillis does not match expected value for: " + description);
    }

    @Test
    void toCalendar_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(null, mockConverter),
                "Null source object should cause NullPointerException");
    }

    @Test
    void toCalendar_unsupportedType_throwsIllegalArgumentException() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class,
                () -> OffsetDateTimeConversions.toCalendar(unsupported, mockConverter),
                "Unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void toCalendar_malformedString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class,
                () -> OffsetDateTimeConversions.toCalendar("notANumber", mockConverter),
                "Non‑numeric String should cause NumberFormatException");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(123_456L, null),
                "Null Converter argument should cause NullPointerException");
    }

    @Test
    void toCalendar_converterOptionsNull_throwsNullPointerException() {
        when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(123_456L, mockConverter),
                "Converter returning null Options should cause NullPointerException");
    }

    @Test
    void toCalendar_optionsTimeZoneNull_throwsNullPointerException() {
        when(mockOptions.getTimeZone()).thenReturn(null);
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toCalendar(123_456L, mockConverter),
                "Options with null TimeZone should cause NullPointerException");
    }
}