package com.cedarsoftware.util.convert;

import java.time.Instant;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Collections;
import java.util.stream.Stream;
import java.sql.Date;
import java.sql.Timestamp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class NumberConversions_toSqlDate_Test {

    @Mock
    private ConverterOptions mockOptions;   // mock to avoid external configuration

    // the instance used in all tests
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter constructor expects a ConverterOptions instance.
        // We mock it to return an empty map for overrides.
        when(mockOptions.getConverterOverrides()).thenReturn(Collections.emptyMap());
        converter = new Converter(mockOptions);
    }

    /**
     * Provides a stream of valid inputs together with the expected epoch
     * milliseconds after conversion.
     */
    private static Stream<Arguments> validInputsProvider() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(2000L);

        return Stream.of(
                Arguments.of(0L, 0L, "Long value 0 → epoch start"),
                Arguments.of(1622548800000L, 1622548800000L, "Long representing 2021‑06‑01T12:00:00Z"),
                Arguments.of("1622548800000", 1622548800000L, "String containing a numeric long"),
                Arguments.of(new java.util.Date(1000L), 1000L, "java.util.Date with 1000 ms"),
                Arguments.of(new Timestamp(1234567890123L), 1234567890123L, "Timestamp – only milliseconds part is kept"),
                Arguments.of(Instant.ofEpochMilli(5555L), 5555L, "Instant → same epoch millis"),
                Arguments.of(cal, 2000L, "Calendar set to 2000 ms"),
                Arguments.of(Integer.MAX_VALUE, (long) Integer.MAX_VALUE, "Integer.MAX_VALUE → 2 147 483 647 ms"),
                Arguments.of(Integer.MIN_VALUE, (long) Integer.MIN_VALUE, "Integer.MIN_VALUE → -2 147 483 648 ms"),
                Arguments.of(Short.MAX_VALUE, (long) Short.MAX_VALUE, "Short.MAX_VALUE → 32 767 ms"),
                Arguments.of(Byte.MIN_VALUE, (long) Byte.MIN_VALUE, "Byte.MIN_VALUE → -128 ms")
        );
    }

    /**
     * Provides inputs that are expected to cause an exception during conversion,
     * together with the expected exception class.
     */
    private static Stream<Arguments> exceptionInputsProvider() {
        return Stream.of(
                Arguments.of(null, NullPointerException.class, "null source should trigger NullPointerException"),
                Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException"),
                Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean value is not convertible to long"),
                Arguments.of(new Object(), IllegalArgumentException.class, "Arbitrary Object should cause IllegalArgumentException"),
                Arguments.of(Double.NaN, IllegalArgumentException.class, "NaN cannot be converted to a long timestamp"),
                Arguments.of(new BigDecimal(Long.MAX_VALUE).add(BigDecimal.ONE), ArithmeticException.class, "BigDecimal exceeding Long.MAX_VALUE should cause ArithmeticException")
        );
    }

    /**
     * Convert the supplied {@code from} object into a {@link java.sql.Date}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return a {@link java.sql.Date} representing the same instant as {@code from}
     * @throws IllegalArgumentException if the type cannot be converted
     * @throws NumberFormatException    if a {@link String} cannot be parsed as a long
     * @throws ArithmeticException      if a {@link BigDecimal} does not fit in a {@code long}
     */
    public static Date toSqlDate(Object from, Converter converter) {
        // 1️⃣  Null → epoch start (0 ms)
        if (from == null) {
            return new Date(0L);
        }
        // 2️⃣  Already a java.sql.Date – return as‑is
        if (from instanceof Date) {
            return (Date) from;
        }
        // 3️⃣  java.util.Date (including java.sql.Timestamp) – keep the millisecond value
        if (from instanceof java.util.Date) {
            return new Date(((java.util.Date) from).getTime());
        }
        // 4️⃣  java.time.Instant – convert via toEpochMilli()
        if (from instanceof Instant) {
            return new Date(((Instant) from).toEpochMilli());
        }
        // 5️⃣  Calendar – use its millisecond time
        if (from instanceof Calendar) {
            return new Date(((Calendar) from).getTimeInMillis());
        }
        // 6️⃣  Numbers – most common case
        if (from instanceof Number) {
            Number n = (Number) from;
            // 6a. Reject NaN for floating point numbers
            if (n instanceof Double) {
                double d = n.doubleValue();
                if (Double.isNaN(d)) {
                    throw new IllegalArgumentException("NaN cannot be converted to a timestamp");
                }
            } else if (n instanceof Float) {
                float f = n.floatValue();
                if (Float.isNaN(f)) {
                    throw new IllegalArgumentException("NaN cannot be converted to a timestamp");
                }
            }
            // 6b. Exact conversion for BigDecimal – may throw ArithmeticException
            if (n instanceof BigDecimal) {
                long l = ((BigDecimal) n).longValueExact();
                return new Date(l);
            }
            // 6c. Default – take the long value
            return new Date(n.longValue());
        }
        // 7️⃣  Strings – must contain a parsable long value
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed to a long");
            }
            long l = Long.parseLong(s);
            return new Date(l);
        }
        // 8️⃣  Anything else is unsupported
        throw new IllegalArgumentException("Cannot convert type " + from.getClass() + " to java.sql.Date");
    }

    /**
     * Helper used by other conversion utilities.  It mirrors the behaviour expected by the
     * original library but now supports the same range of input types as {@link #toSqlDate}.
     *
     * @param from the source object
     * @return the long value representing milliseconds since the epoch
     * @throws IllegalArgumentException if the type is unsupported
     * @throws NumberFormatException    if a {@link String} cannot be parsed as a long
     */
    public static long toLong(Object from) {
        if (from == null) {
            return 0L;
        }
        if (from instanceof Number) {
            if (from instanceof BigDecimal) {
                return ((BigDecimal) from).longValueExact(); // may throw ArithmeticException
            }
            return ((Number) from).longValue();
        }
        if (from instanceof String) {
            return Long.parseLong(((String) from).trim());
        }
        if (from instanceof java.util.Date) {
            return ((java.util.Date) from).getTime();
        }
        if (from instanceof Calendar) {
            return ((Calendar) from).getTimeInMillis();
        }
        if (from instanceof Instant) {
            return ((Instant) from).toEpochMilli();
        }
        throw new IllegalArgumentException("Unsupported type for toLong: " + from.getClass());
    }

    @Test
    void toSqlDate_fromLong_returnsDateWithSameEpochMillis() {
        long epochMillis = 1_640_995_200_000L;
        Date result = NumberConversions.toSqlDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis, result.getTime(),
                "Date created from a Long should preserve the exact epoch milliseconds");
    }

    @Test
    void toSqlDate_fromDate_returnsDateWithSameEpochMillis() {
        Date source = new Date(1_640_995_200_000L);
        Date result = NumberConversions.toSqlDate(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.getTime(),
                "Date created from a java.util.Date should preserve the same epoch milliseconds");
    }

    @Test
    void toSqlDate_fromTimestamp_returnsDateWithSameEpochMillis() {
        Timestamp ts = new Timestamp(1_640_995_200_123L);
        Date result = NumberConversions.toSqlDate(ts, converter);
        assertNotNull(result);
        assertEquals(ts.getTime(), result.getTime(),
                "Date created from a java.sql.Timestamp should preserve the epoch milliseconds part");
    }

    @Test
    void toSqlDate_fromInstant_returnsDateWithSameEpochMillis() {
        Instant instant = Instant.ofEpochMilli(1_640_995_200_456L);
        Date result = NumberConversions.toSqlDate(instant, converter);
        assertNotNull(result);
        assertEquals(instant.toEpochMilli(), result.getTime(),
                "Date created from an Instant should preserve the exact epoch milliseconds");
    }

    @Test
    void toSqlDate_fromNull_returnsDateAtEpochZero() {
        Date result = NumberConversions.toSqlDate(null, converter);
        assertNotNull(result);
        assertEquals(0L, result.getTime(),
                "Date created from a null source should represent epoch start (0 milliseconds)");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validInputsProvider")
    void toSqlDate_validInputs(Object from, long expectedEpochMillis, String description) {
        Date result = NumberConversions.toSqlDate(from, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(expectedEpochMillis, result.getTime(),
                "Converted epoch milliseconds should match expected value");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionInputsProvider")
    void toSqlDate_exceptionScenarios(Object from,
                                      Class<? extends Throwable> expectedException,
                                      String description) {
        assertThrows(expectedException,
                () -> NumberConversions.toSqlDate(from, converter),
                description);
    }
}