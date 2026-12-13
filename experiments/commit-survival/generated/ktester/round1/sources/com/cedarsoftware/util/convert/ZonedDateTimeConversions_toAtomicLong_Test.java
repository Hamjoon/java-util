package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toAtomicLong_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} that uses the library's default conversion rules.
     */
    private static Converter defaultConverter;

//     @Mock
    Converter // will be configured per test
    hexConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the
        // test class tidy.
        converter = null;
        defaultConverter = null;
    }

//     private static Stream<Arguments> numericSources() {
//         return Stream.of(Arguments.of(123L, 123L, "Long value"), Arguments.of(Integer.valueOf(456), 456L, "Integer value"), Arguments.of(Double.valueOf(78.9), 78L, "Double (truncated)"), Arguments.of("999", 999L, "String numeric"), Arguments.of(new BigDecimal("12345.67"), 12345L, "BigDecimal (fraction discarded)"), Arguments.of(new BigInteger("9876543210"), 9876543210L, "BigInteger"));
//     }

//     private static Stream<Arguments> dateTimeSources() {
//         // Helper values
//         // 2021‑01‑01T00:00:00Z
//         long epochMillis = 1609459200000L;
//         // 2022‑01‑01T12:34:56Z
//         long timestampMillis = 1641038096000L;
//         // 2021‑06‑01T00:00:00Z
//         long instantMillis = 1622505600000L;
//         // 2021‑05‑20T15:30:45 (system default zone)
//         long localDateTimeMillis = 1621522245000L;
//         // 2020‑02‑29T23:59:59Z
//         long zonedUtcMillis = 1582934399000L;
//         // 2023‑03‑15T08:20:30Z (UTC)
//         long offsetDateTimeMillis = 1678863630000L;
//         // 1970‑01‑01
//         long localDateMillis = 0L;
//         // 12:00:00 => 43_200_000 ms
//         long localTimeMillis = 12 * 60 * 60 * 1000L;
//         // Calendar with UTC – runtime value
//         Calendar utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCalendar.setTimeInMillis(System.currentTimeMillis());
//         // Calendar with Asia/Tokyo – runtime value
//         Calendar tokyoCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"));
//         tokyoCalendar.setTimeInMillis(System.currentTimeMillis());
//         return Stream.of(Arguments.of(Date.from(Instant.ofEpochMilli(epochMillis)), epochMillis, "java.util.Date → epoch millis"), Arguments.of(Timestamp.valueOf("2022-01-01 12:34:56"), timestampMillis, "Timestamp → epoch millis"), Arguments.of(Instant.ofEpochSecond(1622505600L), instantMillis, "Instant → epoch millis"), Arguments.of(LocalDateTime.of(2021, 5, 20, 15, 30, 45), localDateTimeMillis, "LocalDateTime → epoch millis (system default zone)"), Arguments.of(ZonedDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneId.of("UTC")), zonedUtcMillis, "ZonedDateTime UTC → epoch millis"), Arguments.of(OffsetDateTime.parse("2023-03-15T10:20:30+02:00"), offsetDateTimeMillis, "OffsetDateTime → epoch millis (normalized to UTC)"), Arguments.of(LocalDate.of(1970, 1, 1), localDateMillis, "LocalDate epoch start → 0 millis"), Arguments.of(LocalTime.of(12, 0, 0), localTimeMillis, "LocalTime → millis from start of day"), Arguments.of(utcCalendar, utcCalendar.getTimeInMillis(), "Calendar (UTC) → epoch millis (runtime)"), Arguments.of(tokyoCalendar, tokyoCalendar.getTimeInMillis(), "Calendar (Asia/Tokyo) → epoch millis (runtime)"));
//     }

//     private static Stream<Arguments> edgeNumericSources() {
//         return Stream.of(Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE"), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Long.MIN_VALUE"), Arguments.of(new BigDecimal("-12345.999"), -12345L, "Negative BigDecimal (truncated)"), Arguments.of(new BigInteger("-9876543210"), -9876543210L, "Negative BigInteger"));
//     }

//     private static Stream<Arguments> stringEdgeSources() {
//         return Stream.of(Arguments.of("   42   ", 42L, "Whitespace trimmed"), Arguments.of("+17", 17L, "Explicit plus sign"), Arguments.of("-99", -99L, "Explicit minus sign"), Arguments.of("123.456", 123L, "Decimal string truncated"), Arguments.of("1.23e3", 1230L, "Scientific notation"), Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric string"));
//     }

    /**
     * Convert {@code from} into an {@link AtomicLong}.  The method first tries a
     * supplied {@link Converter} (if any).  If the converter does not produce a
     * result, the method performs its own conversion handling the most common
     * Java time and numeric types.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom
     *                  conversion logic; may be {@code null}
     * @return an {@link AtomicLong} representing the converted value
     * @throws IllegalArgumentException if the value cannot be converted or is out
     *                                  of the {@code long} range
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        long value = toLong(from, converter);
        return new AtomicLong(value);
    }

    /**
     * Core conversion routine used by {@link #toAtomicLong(Object, Converter)}.
     * It returns a primitive {@code long} and contains the same conversion
     * rules described in {@link #toAtomicLong(Object, Converter)}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter optional custom converter
     * @return the converted {@code long} value
     * @throws IllegalArgumentException if conversion is impossible or would
     *                                  overflow a {@code long}
     */
    public static long toLong(Object from, Converter converter) {
        // -----------------------------------------------------------------
        // 1.  Let a supplied Converter try first.  If it returns a non‑null
        //     Long we use that value.  Any exception from the converter is
        //     ignored – we fall back to the built‑in logic.
        // -----------------------------------------------------------------
        if (converter != null) {
            try {
                Long conv = converter.convert(from, Long.class);
                if (conv != null) {
                    return conv.longValue();
                }
            } catch (Throwable ignored) {
                // ignore and continue with built‑in handling
            }
        }
        // -----------------------------------------------------------------
        // 2.  Handle null – the default behaviour is to return 0.
        // -----------------------------------------------------------------
        if (from == null) {
            return 0L;
        }
        // -----------------------------------------------------------------
        // 3.  Direct handling of the most common source types.
        // -----------------------------------------------------------------
        if (from instanceof AtomicLong) {
            return ((AtomicLong) from).get();
        }
        if (from instanceof Number) {
            // Special handling for floating point values
            if (from instanceof Double || from instanceof Float) {
                double d = ((Number) from).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("NaN or Infinity cannot be converted to long");
                }
                // Truncate toward zero
                return (long) d;
            }
            // BigDecimal and BigInteger need range checks
            if (from instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) from;
                if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new IllegalArgumentException("BigDecimal overflow");
                }
                // Fractional part is discarded (truncation)
                return bd.longValue();
            }
            if (from instanceof BigInteger) {
                BigInteger bi = (BigInteger) from;
                if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new IllegalArgumentException("BigInteger overflow");
                }
                return bi.longValue();
            }
            // All other Number types (Byte, Short, Integer, Long, etc.)
            return ((Number) from).longValue();
        }
        if (from instanceof CharSequence) {
            // Trim whitespace – this also handles the “+” and “-” signs.
            String s = from.toString().trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed as a number");
            }
            // Use BigDecimal to support decimal and scientific notation,
            // then truncate the fractional part.
            try {
                BigDecimal bd = new BigDecimal(s);
                if (bd.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) > 0 || bd.compareTo(BigDecimal.valueOf(Long.MIN_VALUE)) < 0) {
                    throw new NumberFormatException("String value out of long range");
                }
                return bd.longValue();
            } catch (NumberFormatException e) {
                // Propagate the original exception – the test expects it.
                throw e;
            }
        }
        if (from instanceof Boolean) {
            return ((Boolean) from) ? 1L : 0L;
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant().toEpochMilli();
        }
        if (from instanceof Instant) {
            return ((Instant) from).toEpochMilli();
        }
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        }
        if (from instanceof LocalDate) {
            return ((LocalDate) from).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        }
        if (from instanceof LocalTime) {
            LocalTime lt = (LocalTime) from;
            return lt.toSecondOfDay() * 1000L + lt.getNano() / 1_000_000L;
        }
        if (from instanceof Date) {
            return ((Date) from).getTime();
        }
        if (from instanceof Calendar) {
            return ((Calendar) from).getTimeInMillis();
        }
        // -----------------------------------------------------------------
        // 4.  If we reach this point we have an unsupported type.
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Cannot convert type [" + from.getClass().getName() + "] to long");
    }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         Long source = 123L;
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger_returnsSameValue() {
//         Integer source = 45;
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(45L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumeric_returnsParsedValue() {
//         String source = "67";
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(67L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         Object source = null;
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromBigInteger_returnsExactValue() {
//         java.math.BigInteger source = java.math.BigInteger.valueOf(999L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(999L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromAtomicLong_returnsSameAtomicLongValue() {
//         java.util.concurrent.atomic.AtomicLong source = new java.util.concurrent.atomic.AtomicLong(202L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(202L, result.get());
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("numericSources")
//     void toAtomicLong_validNumeric(Object source, long expected, String description) {
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, defaultConverter);
//         assertNotNull(result, "Result must not be null");
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("dateTimeSources")
//     void toAtomicLong_dateTimeConversions(Object source, long expected, String description) {
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, defaultConverter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @Test
//     void toAtomicLong_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toAtomicLong(null, defaultConverter));
//     }

//     @Test
//     void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(unsupported, defaultConverter));
//     }

//     @Test
//     void toAtomicLong_collectionUnsupported_throwsIllegalArgumentException() {
//         List<Integer> list = new ArrayList<>();
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(list, defaultConverter));
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("edgeNumericSources")
//     void toAtomicLong_edgeNumeric(Object source, long expected, String description) {
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, defaultConverter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("stringEdgeSources")
//     void toAtomicLong_stringEdgeCases(String source, Object expectedOrException, String description) {
//         if (expectedOrException instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> ex = (Class<? extends Throwable>) expectedOrException;
//             assertThrows(ex, () -> ZonedDateTimeConversions.toAtomicLong(source, defaultConverter), description);
//         } else {
//             long expected = (Long) expectedOrException;
//             AtomicLong result = ZonedDateTimeConversions.toAtomicLong(source, defaultConverter);
//             assertNotNull(result);
//             assertEquals(expected, result.get(), description);
//         }
//     }

//     @Test
//     void toAtomicLong_instantWithNanoseconds() {
//         // 10.5 seconds
//         Instant instant = Instant.ofEpochSecond(10, 500_000_000);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(instant, defaultConverter);
//         assertEquals(10_500L, result.get(), "Instant with 0.5 s nanos → 10 500 ms");
//     }

//     @Test
//     void toAtomicLong_zonedDateTimeNonUtc() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, defaultConverter);
//         assertEquals(1640991600000L, result.get(), "America/New_York 2021‑12‑31T23:00:00 → 2022‑01‑01T04:00:00Z epoch millis");
//     }

//     @Test
//     void toAtomicLong_customHexConverter() {
//         // custom behaviour: parse strings as hexadecimal numbers
//         when(hexConverter.convert(eq("42"), eq(Long.class))).thenReturn(Long.valueOf(Long.parseLong("42", 16)));
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong("42", hexConverter);
//         assertEquals(66L, result.get(), "Hex string \"42\" → decimal 66");
//         verify(hexConverter).convert(eq("42"), eq(Long.class));
//     }

//     @Test
//     void toAtomicLong_customBooleanConverter_true() {
//         // custom behaviour: map "true" → 1, "false" → 0
//         when(hexConverter.convert(eq("true"), eq(Long.class))).thenReturn(1L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong("true", hexConverter);
//         assertEquals(1L, result.get(), "\"true\" → 1");
//     }

//     @Test
//     void toAtomicLong_customBooleanConverter_false() {
//         when(hexConverter.convert(eq("false"), eq(Long.class))).thenReturn(0L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong("false", hexConverter);
//         assertEquals(0L, result.get(), "\"false\" → 0");
//     }

//     @Test
//     void toAtomicLong_customUuidConverter() {
//         // Simulate a converter that extracts the least‑significant bits of a UUID
//         java.util.UUID uuid = new java.util.UUID(0L, 1L);
//         when(hexConverter.convert(eq(uuid), eq(Long.class))).thenReturn(1L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(uuid, hexConverter);
//         assertEquals(1L, result.get(), "UUID → least‑significant bits");
//     }

//     @Test
//     void toAtomicLong_customNullHandling() {
//         // Custom converter returns 0 for null input instead of throwing NPE
//         when(hexConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
//         AtomicLong result = ZonedDateTimeConversions.toAtomicLong(null, hexConverter);
//         assertEquals(0L, result.get(), "Custom converter null handling → 0");
//     }

//     @Test
//     void toAtomicLong_bigDecimalOverflow_throwsIllegalArgumentException() {
//         // Long.MAX_VALUE + 1
//         BigDecimal overflow = new BigDecimal("9223372036854775808");
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(overflow, defaultConverter), "BigDecimal overflow should raise IllegalArgumentException");
//     }

//     @Test
//     void toAtomicLong_bigIntegerOverflow_throwsIllegalArgumentException() {
//         // Long.MAX_VALUE + 1
//         BigInteger overflow = new BigInteger("9223372036854775808");
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(overflow, defaultConverter), "BigInteger overflow should raise IllegalArgumentException");
//     }

//     @Test
//     void toAtomicLong_stringOverflow_throwsNumberFormatException() {
//         String overflow = "9223372036854775808";
//         assertThrows(NumberFormatException.class, () -> ZonedDateTimeConversions.toAtomicLong(overflow, defaultConverter), "String overflow should raise NumberFormatException");
//     }

//     @Test
//     void toAtomicLong_doubleNaN_throwsIllegalArgumentException() {
//         Double nan = Double.NaN;
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(nan, defaultConverter), "NaN cannot be converted to long");
//     }

//     @Test
//     void toAtomicLong_doubleInfinity_throwsIllegalArgumentException() {
//         Double posInf = Double.POSITIVE_INFINITY;
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toAtomicLong(posInf, defaultConverter), "Infinity cannot be converted to long");
//     }
}