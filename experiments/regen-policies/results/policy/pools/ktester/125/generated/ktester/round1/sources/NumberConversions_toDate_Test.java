package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.*;
import java.util.function.Function;
import java.util.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDate_Test {

    private Converter converter;

    // --------------------------------------------------------------------- //
    private static final class MyEpochHolder {

        final long epoch;

        MyEpochHolder(long epoch) {
            this.epoch = epoch;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Use default options – they provide the standard conversion mappings.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure each test gets a fresh Converter.
        converter = null;
    }

    /**
     * Convert an object that is known to be a {@link Number} (or a subclass
     * that represents a numeric value) to a {@code long} epoch millisecond
     * value.  This method centralises the handling of overflow, special
     * floating‑point values and the various atomic / big number classes.
     *
     * @param obj a numeric object
     * @return the {@code long} value
     * @throws IllegalArgumentException if the value is NaN or infinite
     * @throws ArithmeticException      if a {@link BigInteger} or
     *                                  {@link BigDecimal} does not fit in a {@code long}
     * @throws ClassCastException      if {@code obj} is not a {@link Number}
     */
    static long toLong(Object obj) {
        if (!(obj instanceof Number)) {
            throw new ClassCastException("Object is not a Number: " + obj);
        }
        Number n = (Number) obj;
        // -----------------------------------------------------------------
        // Primitive wrappers – direct conversion
        // -----------------------------------------------------------------
        if (n instanceof Byte || n instanceof Short || n instanceof Integer || n instanceof Long) {
            return n.longValue();
        }
        // -----------------------------------------------------------------
        // Atomic types
        // -----------------------------------------------------------------
        if (n instanceof AtomicInteger) {
            return ((AtomicInteger) n).get();
        }
        if (n instanceof AtomicLong) {
            return ((AtomicLong) n).get();
        }
        // -----------------------------------------------------------------
        // Floating‑point – reject NaN / Infinity, truncate otherwise
        // -----------------------------------------------------------------
        if (n instanceof Float) {
            float f = n.floatValue();
            if (Float.isNaN(f) || Float.isInfinite(f)) {
                throw new IllegalArgumentException("Invalid float value: " + f);
            }
            return (long) f;
        }
        if (n instanceof Double) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new IllegalArgumentException("Invalid double value: " + d);
            }
            return (long) d;
        }
        // -----------------------------------------------------------------
        // BigInteger – exact conversion required
        // -----------------------------------------------------------------
        if (n instanceof BigInteger) {
            // may throw ArithmeticException
            return ((BigInteger) n).longValueExact();
        }
        // -----------------------------------------------------------------
        // BigDecimal – exact conversion required
        // -----------------------------------------------------------------
        if (n instanceof BigDecimal) {
            // may throw ArithmeticException
            return ((BigDecimal) n).longValueExact();
        }
        // -----------------------------------------------------------------
        // Fallback – use longValue (truncates fractional part)
        // -----------------------------------------------------------------
        return n.longValue();
    }

//     private static Stream<Arguments> validNumericAndDateSources() {
//         Instant expected = Instant.parse("2021-06-01T00:00:00Z");
//         return Stream.of(// Long epoch milliseconds
//         Arguments.of(1622548800000L, expected), // Integer (interpreted as milliseconds)
//         Arguments.of(12345, Instant.ofEpochMilli(12345)), // String containing numeric epoch
//         Arguments.of("1622548800000", expected), // java.util.Date
//         Arguments.of(new Date(1622548800000L), expected), // java.sql.Timestamp
//         Arguments.of(Timestamp.valueOf("2021-06-01 00:00:00.000"), expected), // java.time.Instant
//         Arguments.of(Instant.ofEpochMilli(1622548800000L), expected), // LocalDateTime (system default zone -> UTC conversion)
//         Arguments.of(LocalDateTime.of(2021, 6, 1, 0, 0), expected), // LocalDate (start‑of‑day)
//         Arguments.of(LocalDate.of(2021, 6, 1), expected), // ZonedDateTime UTC
//         Arguments.of(ZonedDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneId.of("UTC")), expected), // OffsetDateTime UTC
//         Arguments.of(OffsetDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), expected), // BigDecimal
//         Arguments.of(new BigDecimal("1622548800000"), expected), // BigInteger
//         Arguments.of(new BigInteger("1622548800000"), expected), // AtomicLong
//         Arguments.of(new AtomicLong(1622548800000L), expected), // Calendar instance (time set to the same epoch)
//         Arguments.of(createCalendar(1622548800000L, TimeZone.getTimeZone("UTC")), expected));
//     }

    private static Calendar createCalendar(long millis, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(millis);
        return cal;
    }

//     private static Stream<Arguments> nullAndErrorHandlingSources() {
//         return Stream.of(// Null source – expected NPE according to spec
//         Arguments.of(null, NullPointerException.class, "null source"), // Empty string
//         Arguments.of("", NumberFormatException.class, "empty string"), // Non‑numeric string
//         Arguments.of("notANumber", NumberFormatException.class, "non‑numeric string"));
//     }

//     private static Stream<Arguments> customConverterSources() {
//         // Custom object that holds an epoch value
//         // 2022‑01‑01T00:00:00Z
//         MyEpochHolder holder = new MyEpochHolder(1640995200000L);
//         return Stream.of(Arguments.of(holder, Instant.parse("2022-01-01T00:00:00Z")));
//     }

//     private static Stream<Arguments> nonUtcZoneConversions() {
//         return Stream.of(// America/New_York is UTC‑4 in June
//         Arguments.of(ZonedDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), Instant.parse("2021-06-01T04:00:00Z")), // Offset -05:00
//         Arguments.of(OffsetDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), Instant.parse("2021-06-01T05:00:00Z")));
//     }

//     private static Stream<Arguments> fractionalNumericSources() {
//         Instant expected = Instant.parse("2021-06-01T00:00:00Z");
//         return Stream.of(Arguments.of(new BigDecimal("1622548800000.987"), expected), Arguments.of(Double.valueOf(1622548800000.5), expected), Arguments.of(Float.valueOf(1622548800000.9f), expected));
//     }

//     private static Stream<Arguments> boundaryEpochSources() {
//         return Stream.of(Arguments.of(Long.MAX_VALUE, Instant.ofEpochMilli(Long.MAX_VALUE)), Arguments.of(Long.MIN_VALUE, Instant.ofEpochMilli(Long.MIN_VALUE)));
//     }

//     private static Stream<Arguments> sqlDateSource() {
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2021-06-01");
//         // java.sql.Date represents midnight UTC of the given date
//         Instant expected = Instant.parse("2021-06-01T00:00:00Z");
//         return Stream.of(Arguments.of(sqlDate, expected));
//     }

//     private static Stream<Arguments> calendarWithExplicitZoneSource() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
//         cal.setTimeInMillis(1622548800000L);
//         Instant expected = Instant.parse("2021-06-01T00:00:00Z");
//         return Stream.of(Arguments.of(cal, expected));
//     }

//     private static Stream<Arguments> unsupportedSourceTypes() {
//         return Stream.of(Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean"), Arguments.of(Year.of(2021), IllegalArgumentException.class, "Year"), Arguments.of(Duration.ofHours(1), IllegalArgumentException.class, "Duration"), Arguments.of(new AtomicBoolean(true), IllegalArgumentException.class, "AtomicBoolean"));
//     }

//     private static Stream<Arguments> numericOverflowParsing() {
//         return Stream.of(// String exceeds Long.MAX_VALUE
//         Arguments.of("9223372036854775808", NumberFormatException.class, "String overflow"), // BigInteger out of long range
//         Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class, "BigInteger overflow"), // BigDecimal out of long range
//         Arguments.of(new BigDecimal("9223372036854775808"), ArithmeticException.class, "BigDecimal overflow"));
//     }

//     private static Stream<Arguments> specialFloatingPointValues() {
//         return Stream.of(Arguments.of(Double.NaN, IllegalArgumentException.class, "Double.NaN"), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class, "Double.POSITIVE_INFINITY"), Arguments.of(Float.NEGATIVE_INFINITY, IllegalArgumentException.class, "Float.NEGATIVE_INFINITY"));
//     }

    @Test
    void toDate_givenLong_returnsDateWithSameEpoch() {
        // given
        // 2021‑05‑03T00:00:00Z
        long epochMillis = 1_620_997_200_000L;
        Long source = epochMillis;
        // when
        Date result = NumberConversions.toDate(source, converter);
        // then
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis, result.getTime(), "Date time should match the long value supplied");
    }

    @Test
    void toDate_givenDate_returnsEqualDate() {
        // given
        // some arbitrary instant
        Date source = new Date(1_600_000_000_000L);
        // when
        Date result = NumberConversions.toDate(source, converter);
        // then
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(), "Date converted from a Date should preserve the epoch milliseconds");
        // Ensure a new instance is returned (the implementation creates a new Date)
        assertNotSame(source, result, "A new Date instance should be created");
    }

    @Test
    void toDate_givenCalendar_returnsDateWithCalendarTime() {
        // given
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1_500_000_000_000L);
        cal.setTimeZone(TimeZone.getTimeZone("UTC"));
        // when
        Date result = NumberConversions.toDate(cal, converter);
        // then
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.getTime(), "Date should reflect the Calendar's time in milliseconds");
    }

    @Test
    void toDate_givenNull_returnsEpochZeroDate() {
        // given
        Object source = null;
        // when
        Date result = NumberConversions.toDate(source, converter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null input should be converted to a Date at epoch (0 milliseconds)");
    }

    @Test
    void toDate_givenStringNumber_returnsDateWithParsedLong() {
        // given
        // corresponds to 2021‑07‑01T00:00:00Z
        String source = "1625097600000";
        // when
        Date result = NumberConversions.toDate(source, converter);
        // then
        assertNotNull(result);
        assertEquals(1_625_097_600_000L, result.getTime(), "String representing a numeric epoch should be parsed correctly");
    }

    @ParameterizedTest(name = "[{index}] toDate valid conversion from {0}")
    @MethodSource("validNumericAndDateSources")
    void toDate_validConversions(Object source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result, "Result should never be null for valid input");
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), () -> "Converted Date epoch does not match expected for source: " + source);
    }

    @ParameterizedTest(name = "[{index}] toDate error handling – {2}")
    @MethodSource("nullAndErrorHandlingSources")
    void toDate_nullAndErrorHandling(Object source, Class<? extends Throwable> expectedException, String description) {
        Throwable thrown = assertThrows(expectedException, () -> NumberConversions.toDate(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for " + description);
        // For NullPointerException we additionally assert the message is not empty (implementation detail)
        if (expectedException == NullPointerException.class) {
            assertNotNull(thrown.getMessage());
        }
    }

    @Test
    void toDate_customConverterUsage() {
        // Arrange: a mock Converter that knows how to extract epoch from MyEpochHolder
        MyEpochHolder holder = new MyEpochHolder(1640995200000L);
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert MyEpochHolder to Long, return the stored epoch.
        Mockito.when(mockConverter.convert(holder, Long.class)).thenReturn(holder.epoch);
        // The NumberConversions implementation will then turn that Long into a Date.
        Date result = NumberConversions.toDate(holder, mockConverter);
        assertNotNull(result);
        assertEquals(Instant.parse("2022-01-01T00:00:00Z").toEpochMilli(), result.getTime(), "Custom converter should extract epoch from MyEpochHolder");
    }

    @ParameterizedTest(name = "[{index}] toDate non‑UTC zone conversion from {0}")
    @MethodSource("nonUtcZoneConversions")
    void toDate_nonUtcZoneConversions(Object source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), "UTC conversion of non‑UTC source failed");
    }

    @ParameterizedTest(name = "[{index}] toDate fractional numeric source {0}")
    @MethodSource("fractionalNumericSources")
    void toDate_fractionalNumeric(Object source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), "Fractional part should be truncated when converting to Date");
    }

    @ParameterizedTest(name = "[{index}] toDate boundary epoch value {0}")
    @MethodSource("boundaryEpochSources")
    void toDate_boundaryEpochValues(Long source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), "Boundary epoch value conversion failed");
    }

    @ParameterizedTest(name = "[{index}] toDate java.sql.Date conversion")
    @MethodSource("sqlDateSource")
    void toDate_sqlDateConversion(java.sql.Date source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), "java.sql.Date should be treated as midnight UTC");
    }

    @ParameterizedTest(name = "[{index}] toDate Calendar with explicit zone")
    @MethodSource("calendarWithExplicitZoneSource")
    void toDate_calendarExplicitZone(Calendar source, Instant expectedInstant) {
        Date result = NumberConversions.toDate(source, converter);
        assertEquals(expectedInstant.toEpochMilli(), result.getTime(), "Calendar's underlying millis must be used regardless of its zone");
    }

    @ParameterizedTest(name = "[{index}] toDate unsupported source type {2}")
    @MethodSource("unsupportedSourceTypes")
    void toDate_unsupportedSourceTypes(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDate(source, converter), () -> "Unsupported source type '" + description + "' should raise " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "[{index}] toDate numeric overflow parsing – {2}")
    @MethodSource("numericOverflowParsing")
    void toDate_numericOverflowParsing(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDate(source, converter), () -> "Overflow source '" + description + "' should raise " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "[{index}] toDate special floating‑point value {2}")
    @MethodSource("specialFloatingPointValues")
    void toDate_specialFloatingPointValues(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> NumberConversions.toDate(source, converter), () -> "Special floating‑point value '" + description + "' should raise " + expectedException.getSimpleName());
    }
}