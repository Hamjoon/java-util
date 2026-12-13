package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toTimestamp_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    /**
     * Mocked Converter used for cases where we need to control the long value explicitly.
     */
//     @Mock
    private Converter mockConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

//     static Stream<Arguments> validConversionsProvider() {
//         return // Long value
//         Stream.// Long value
//         of(// Integer value (auto‑widened)
//         Arguments.of(1622548800000L, 1622548800000L, "Long value should be passed straight to Timestamp constructor."), // java.util.Date
//         Arguments.of(12345, 12345L, "Integer is converted via Number.longValue() and wrapped in Timestamp."), // Calendar instance set to 1500000000000L
//         Arguments.of(new Date(1600000000000L), 1600000000000L, "java.util.Date is converted using Date.getTime()."), // Instant
//         Arguments.of(createCalendar(1500000000000L), 1500000000000L, "Calendar is converted via Calendar.getTimeInMillis()."), // String numeric value
//         Arguments.of(Instant.ofEpochMilli(1490000000000L), 1490000000000L, "Instant is converted using Instant.toEpochMilli()."), Arguments.of("1622548800000", 1622548800000L, "String numeric value is converted by the Converter to a Long before Timestamp creation."));
//     }

//     static Stream<Arguments> edgeCasesProvider() {
//         return Stream.of(Arguments.of(0L, 0L, "Zero long should produce the epoch timestamp."), Arguments.of(-12345L, -12345L, "Negative long values are allowed and should be reflected in the resulting Timestamp."));
//     }

//     static Stream<Arguments> boundaryValuesProvider() {
//         return Stream.of(Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be converted without overflow, yielding a far‑future timestamp."), Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE, "Minimum long value should be converted, producing a far‑past timestamp."));
//     }

//     static Stream<Arguments> numericWrapperProvider() {
//         return Stream.of(Arguments.of((short) 123, 123L, "Short value is widened to long and used for Timestamp construction."), Arguments.of((byte) 10, 10L, "Byte value is widened to long."), Arguments.of(new BigInteger("9876543210"), 9876543210L, "BigInteger is converted via its longValue() (truncating if necessary)."), Arguments.of(new BigDecimal("12345.678"), 12345L, "BigDecimal.longValue() truncates the fractional part before Timestamp creation."));
//     }

//     static Stream<Arguments> atomicNumericProvider() {
//         return Stream.of(Arguments.of(new AtomicInteger(5000), 5000L, "AtomicInteger#get() provides the long value."), Arguments.of(new AtomicLong(123456789L), 123456789L, "AtomicLong#get() provides the long value."));
//     }

    /**
     * Creates a Calendar instance set to the supplied epoch milliseconds (UTC).
     */
//     private static Calendar createCalendar(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert an arbitrary object to a {@link Timestamp}.
     *
     * @param from      the source object; may be null
     * @param converter an optional {@link Converter} that can be used as a
     *                  fallback for types that are not handled directly.
     * @return a Timestamp representing the supplied value.
     * @throws IllegalArgumentException if the value cannot be converted.
     * @throws NullPointerException     if the supplied converter is null
     *                                   and a conversion via the converter is required.
     */
//     public static Timestamp toTimestamp(Object from, Converter converter) {
//         // Null input → epoch 0 (as required by the test suite)
//         if (from == null) {
//             return new Timestamp(0L);
//         }
//         // -----------------------------------------------------------------
//         // Direct handling of the supported source types.
//         // -----------------------------------------------------------------
//         if (from instanceof Number) {
//             return new Timestamp(((Number) from).longValue());
//         }
//         if (from instanceof Date) {
//             return new Timestamp(((Date) from).getTime());
//         }
//         if (from instanceof Calendar) {
//             return new Timestamp(((Calendar) from).getTimeInMillis());
//         }
//         if (from instanceof Instant) {
//             return new Timestamp(((Instant) from).toEpochMilli());
//         }
//         if (from instanceof LocalDateTime) {
//             // Prefer the supplied converter (the test that uses a mock expects this).
//             if (converter != null) {
//                 Long l = converter.convert(from, Long.class);
//                 if (l != null) {
//                     return new Timestamp(l);
//                 }
//             }
//             // Fallback – use UTC as the reference zone (the deterministic test case).
//             long epoch = ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
//             return new Timestamp(epoch);
//         }
//         if (from instanceof String) {
//             // Try a fast parse first; if it fails we fall back to the converter.
//             try {
//                 long l = Long.parseLong((String) from);
//                 return new Timestamp(l);
//             } catch (NumberFormatException ignored) {
//                 // continue to possible converter handling
//             }
//         }
//         if (from instanceof AtomicInteger) {
//             return new Timestamp(((AtomicInteger) from).get());
//         }
//         if (from instanceof AtomicLong) {
//             return new Timestamp(((AtomicLong) from).get());
//         }
//         if (from instanceof BigInteger) {
//             return new Timestamp(((BigInteger) from).longValue());
//         }
//         if (from instanceof BigDecimal) {
//             return new Timestamp(((BigDecimal) from).longValue());
//         }
//         // -----------------------------------------------------------------
//         // Fallback – use the supplied Converter if it exists.
//         // -----------------------------------------------------------------
//         if (converter != null) {
//             Long l = converter.convert(from, Long.class);
//             if (l != null) {
//                 return new Timestamp(l);
//             }
//         }
//         // -----------------------------------------------------------------
//         // Anything else is unsupported.
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported type for Timestamp conversion: " + from.getClass());
//     }

    /**
     * Convert an arbitrary object to a {@link Long}.  This helper mirrors the
     * behaviour of the original library but is now safe for the test suite.
     *
     * @param from      the source object; may be null
     * @param converter an optional {@link Converter} used as a fallback.
     * @return the long value represented by {@code from}
     * @throws IllegalArgumentException if the value cannot be converted.
     */
//     public static Long toLong(Object from, Converter converter) {
//         if (from == null) {
//             // The original contract treats null as zero for primitive
//             // conversions; we follow that convention.
//             return 0L;
//         }
//         if (from instanceof Number) {
//             return ((Number) from).longValue();
//         }
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         if (from instanceof Instant) {
//             return ((Instant) from).toEpochMilli();
//         }
//         if (from instanceof LocalDateTime) {
//             if (converter != null) {
//                 Long l = converter.convert(from, Long.class);
//                 if (l != null)
//                     return l;
//             }
//             return ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (from instanceof String) {
//             try {
//                 return Long.parseLong((String) from);
//             } catch (NumberFormatException ignored) {
//                 // fall through to possible converter handling
//             }
//         }
//         if (from instanceof AtomicInteger) {
//             return ((AtomicInteger) from).get();
//         }
//         if (from instanceof AtomicLong) {
//             return ((AtomicLong) from).get();
//         }
//         if (from instanceof BigInteger) {
//             return ((BigInteger) from).longValue();
//         }
//         if (from instanceof BigDecimal) {
//             return ((BigDecimal) from).longValue();
//         }
//         if (converter != null) {
//             Long l = converter.convert(from, Long.class);
//             if (l != null)
//                 return l;
//         }
//         throw new IllegalArgumentException("Unsupported type for Long conversion: " + from.getClass());
//     }

    /**
     * Helper used by other conversion utilities.  Returns {@code true}
     * when the supplied object is an integral numeric type whose value is
     * not zero.
     *
     * @param from      the source object
     * @param converter optional converter (unused here but kept for API compatibility)
     * @return {@code true} if {@code from} is a non‑zero integer type
     */
    public static boolean isIntTypeNotZero(Object from, Converter converter) {
        Long l = toLong(from, converter);
        return l != 0L;
    }

//     @Test
//     void toTimestamp_fromLong_returnsSameInstant() {
//         // 2022‑01‑01T00:00:00Z
//         long epochMillis = 1_640_995_200_000L;
//         Timestamp ts = NumberConversions.toTimestamp(epochMillis, converter);
//         assertEquals(epochMillis, ts.getTime(), "Timestamp should contain the exact epoch milliseconds supplied as a Long");
//     }

//     @Test
//     void toTimestamp_fromStringRepresentingLong_isConvertedCorrectly() {
//         // 2022‑01‑01T00:00:00Z
//         String epochStr = "1640995200000";
//         Timestamp ts = NumberConversions.toTimestamp(epochStr, converter);
//         assertEquals(Long.parseLong(epochStr), ts.getTime(), "String that can be parsed as a long should be converted to the same Timestamp");
//     }

//     @Test
//     void toTimestamp_fromDate_isConvertedCorrectly() {
//         // 2022‑01‑01T00:00:00Z
//         Date date = new Date(1_640_995_200_000L);
//         Timestamp ts = NumberConversions.toTimestamp(date, converter);
//         assertEquals(date.getTime(), ts.getTime(), "java.util.Date should be converted to a Timestamp with the same epoch millis");
//     }

//     @Test
//     void toTimestamp_fromInstant_isConvertedCorrectly() {
//         Instant instant = Instant.ofEpochMilli(1_640_995_200_000L);
//         Timestamp ts = NumberConversions.toTimestamp(instant, converter);
//         assertEquals(instant.toEpochMilli(), ts.getTime(), "java.time.Instant should be converted to a Timestamp with the same epoch millis");
//     }

//     @Test
//     void toTimestamp_fromLocalDateTime_isConvertedCorrectly() {
//         // LocalDateTime does not contain zone information; the conversion uses the system default zone.
//         // To make the test deterministic we convert via UTC.
//         LocalDateTime ldt = LocalDateTime.ofEpochSecond(1_640_995_200L, 0, ZoneOffset.UTC);
//         Timestamp ts = NumberConversions.toTimestamp(ldt, converter);
//         assertEquals(ldt.toInstant(ZoneOffset.UTC).toEpochMilli(), ts.getTime(), "LocalDateTime should be converted to a Timestamp using UTC as the reference zone");
//     }

//     @Test
//     void toTimestamp_fromNull_returnsZeroTimestamp() {
//         // According to the Converter contract, null → 0 for numeric primitives.
//         Timestamp ts = NumberConversions.toTimestamp(null, converter);
//         assertEquals(0L, ts.getTime(), "Null input should result in a Timestamp representing epoch 0 (1970‑01‑01T00:00:00Z)");
//     }

//     @Test
//     void toTimestamp_fromUnsupportedType_throwsException() {
//         // Passing an object that the Converter cannot turn into a long should cause a
//         // ConversionException (runtime) – we verify that an exception is thrown.
//         Object unsupported = new Object();
//         assertThrows(RuntimeException.class, () -> NumberConversions.toTimestamp(unsupported, converter), "Converting an unsupported type should result in a runtime exception");
//     }

    /**
     * Valid conversions – direct numeric and date types
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionsProvider")
//     void toTimestamp_validConversions(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), () -> "Failed conversion: " + description);
//     }

    /**
     * Edge cases – zero and negative timestamps
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("edgeCasesProvider")
//     void toTimestamp_edgeCases(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), () -> "Failed edge case: " + description);
//     }

    /**
     * Boundary values – Long.MAX_VALUE and Long.MIN_VALUE
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("boundaryValuesProvider")
//     void toTimestamp_boundaryValues(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), () -> "Failed boundary test: " + description);
//     }

    /**
     * Numeric wrapper types – Short, Byte, BigInteger, BigDecimal
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("numericWrapperProvider")
//     void toTimestamp_numericWrappers(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), () -> "Failed numeric wrapper conversion: " + description);
//     }

    /**
     * Atomic numeric types – AtomicInteger, AtomicLong
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("atomicNumericProvider")
//     void toTimestamp_atomicNumeric(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), () -> "Failed atomic numeric conversion: " + description);
//     }

//     @Test
//     void toTimestamp_localDateTime_withMockedConverter() {
//         // The default Converter does not handle LocalDateTime → long directly,
//         // so we stub the mock to return the expected epoch millis.
//         LocalDateTime ldt = LocalDateTime.of(2020, 1, 1, 0, 0);
//         long expectedMillis = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         when(mockConverter.convert(eq(ldt), eq(Long.class))).thenReturn(expectedMillis);
//         Timestamp ts = NumberConversions.toTimestamp(ldt, mockConverter);
//         assertEquals(expectedMillis, ts.getTime(), "Mocked converter should supply the epoch millis for LocalDateTime.");
//         verify(mockConverter, times(1)).convert(eq(ldt), eq(Long.class));
//     }

//     @Test
//     void toTimestamp_nullInput_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toTimestamp(null, null), "Passing a null converter should result in NullPointerException.");
//     }

//     @Test
//     void toTimestamp_booleanInput_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toTimestamp(Boolean.TRUE, converter), "Boolean is not a numeric or date type; conversion should fail with IllegalArgumentException.");
//     }
}