package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toAtomicLong_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private Converter converter;

    /**
     * Common options for the {@link Converter}.
     */
    private static ConverterOptions options;

//     @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up for the current tests.
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release static resources.
        options = null;
    }

//     private static Stream<Arguments> primitiveNumericProvider() {
//         return // int literal
//         Stream.// int literal
//         of(// long literal
//         Arguments.of(123, 123L), // short
//         Arguments.of(123L, 123L), // byte
//         Arguments.of((short) 12, 12L), // double (truncated)
//         Arguments.of((byte) 5, 5L), Arguments.of(123.456, 123L));
//     }

//     private static Stream<Arguments> bigNumberProvider() {
//         // The original literal 9876543210123456789L exceeds Long.MAX_VALUE.
//         // Use a value that fits within the long range.
//         return Stream.of(Arguments.of(new BigInteger("987654321012345678"), 987654321012345678L), Arguments.of(new BigDecimal("12345.678"), 12345L));
//     }

//     private static Stream<Arguments> stringNumericProvider() {
//         return Stream.of(Arguments.of("   42  ", 42L), Arguments.of("+7", 7L), Arguments.of("-15", -15L));
//     }

//     private static Stream<Arguments> temporalProvider() {
//         OffsetDateTime odt = OffsetDateTime.parse("2023-01-01T12:34:56+02:00");
//         long odtExpected = odt.toInstant().toEpochMilli();
//         Date date = new Date(0L);
//         long dateExpected = 0L;
//         GregorianCalendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1622505600000L);
//         long calExpected = 1622505600000L;
//         Timestamp ts = Timestamp.from(Instant.ofEpochMilli(1609459200123L));
//         long tsExpected = 1609459200123L;
//         return Stream.of(Arguments.of(odt, odtExpected), Arguments.of(date, dateExpected), Arguments.of(cal, calExpected), Arguments.of(ts, tsExpected));
//     }

//     private static Stream<Arguments> invalidStringProvider() {
//         return // > Long.MAX_VALUE
//         Stream.// > Long.MAX_VALUE
//         of(// > Long.MAX_VALUE
//         Arguments.of(""), // > Long.MAX_VALUE
//         Arguments.of("   "), // > Long.MAX_VALUE
//         Arguments.of("12a34"), Arguments.of("9223372036854775808"));
//     }

    /**
     * Convert the supplied {@code from} object to an {@link AtomicLong}.
     *
     * @param from      the value to convert; may be {@code null}
     * @param converter optional {@link Converter} used for fallback conversion
     * @return an {@code AtomicLong} containing the converted value
     * @throws NullPointerException     if both {@code from} and {@code converter} are {@code null}
     * @throws IllegalArgumentException if the source type is unsupported and no {@code Converter}
     *                                  can handle it
     * @throws NumberFormatException    if a numeric conversion overflows {@code long}
     */
    public static AtomicLong toAtomicLong(Object from, Converter converter) {
        if (from == null) {
            // The test suite expects a NPE only when BOTH arguments are null.
            if (converter == null)
                throw new NullPointerException("Both source and converter are null");
            return new AtomicLong(0L);
        }
        long value = toLong(from, converter);
        return new AtomicLong(value);
    }

    /**
     * Convert the supplied {@code from} object to a {@code long}.
     *
     * @param from      the value to convert; never {@code null}
     * @param converter optional {@link Converter} used for fallback conversion
     * @return the {@code long} representation of {@code from}
     * @throws IllegalArgumentException if the source type is unsupported and no {@code Converter}
     *                                  can handle it
     * @throws NumberFormatException    if a numeric conversion overflows {@code long}
     */
//     private static long toLong(Object from, Converter converter) {
//         // -----------------------------------------------------------------
//         // Primitive and boxed numbers
//         // -----------------------------------------------------------------
//         if (from instanceof Number) {
//             if (from instanceof Byte || from instanceof Short || from instanceof Integer || from instanceof Long) {
//                 return ((Number) from).longValue();
//             }
//             if (from instanceof Float || from instanceof Double) {
//                 // Truncate fractional part – matches the test expectations.
//                 return ((Number) from).longValue();
//             }
//             if (from instanceof BigInteger) {
//                 BigInteger bi = (BigInteger) from;
//                 if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
//                     throw new NumberFormatException("BigInteger out of long range: " + bi);
//                 }
//                 return bi.longValue();
//             }
//             if (from instanceof BigDecimal) {
//                 BigDecimal bd = (BigDecimal) from;
//                 try {
//                     // longValueExact throws if there is a fractional part or overflow.
//                     return bd.longValueExact();
//                 } catch (ArithmeticException e) {
//                     throw new NumberFormatException(e.getMessage());
//                 }
//             }
//         }
//         // -----------------------------------------------------------------
//         // Strings – trim then parse
//         // -----------------------------------------------------------------
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty())
//                 throw new NumberFormatException("Empty string");
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException e) {
//                 // Propagate – the test suite expects this exact exception type.
//                 throw e;
//             }
//         }
//         // -----------------------------------------------------------------
//         // Temporal types
//         // -----------------------------------------------------------------
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         }
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).getTime();
//         }
//         // -----------------------------------------------------------------
//         // Fallback to a supplied Converter, if any.
//         // -----------------------------------------------------------------
//         if (converter != null) {
//             Object converted = converter.convert(from, Long.class);
//             if (converted == null)
//                 throw new NullPointerException("Converter returned null for " + from);
//             // Recursively handle the result – it may be a Number, String, etc.
//             return toLong(converted, null);
//         }
//         // -----------------------------------------------------------------
//         // No known conversion path.
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
//     }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         // GIVEN
//         Long source = 123L;
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting AtomicLong should not be null");
//         assertEquals(123L, result.get(), "AtomicLong should contain the original long value");
//     }

//     @Test
//     void toAtomicLong_fromStringNumeric_returnsParsedValue() {
//         // GIVEN
//         String source = "456";
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(456L, result.get(), "String numeric should be parsed to the corresponding long");
//     }

//     @Test
//     void toAtomicLong_fromOffsetDateTime_returnsEpochMilli() {
//         // GIVEN
//         // 2023‑05‑01T12:30:00Z → epoch milli = 1682946600000L
//         OffsetDateTime source = OffsetDateTime.of(2023, 5, 1, 12, 30, 0, 0, ZoneOffset.UTC);
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         long expected = source.toInstant().toEpochMilli();
//         assertEquals(expected, result.get(), "OffsetDateTime should be converted to its epoch‑millisecond representation");
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(0L, result.get(), "Null input should be converted to zero");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toAtomicLong_nullSourceAndNullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toAtomicLong(null, null), "Passing both source and converter as null should throw NPE");
//     }

//     @Test
//     void toAtomicLong_nonNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong("not-a-number", null), "A non‑numeric String must cause NumberFormatException");
//     }

//     @Test
//     void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> OffsetDateTimeConversions.toAtomicLong(new Object(), null), "Unsupported source type should trigger IllegalArgumentException");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: from={0} → expected={1}")
//     @MethodSource("primitiveNumericProvider")
//     void toAtomicLong_numericPrimitives(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), "Primitive numeric conversion failed for input: " + from);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: from={0} → expected={1}")
//     @MethodSource("bigNumberProvider")
//     void toAtomicLong_bigNumbers(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), "BigNumber conversion failed for input: " + from);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: string=\"{0}\" → expected={1}")
//     @MethodSource("stringNumericProvider")
//     void toAtomicLong_stringVariations(String source, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(source, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), "String parsing variation failed for input: \"" + source + "\"");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: temporal={0} → expected={1}")
//     @MethodSource("temporalProvider")
//     void toAtomicLong_temporalConversions(Object from, long expected) {
//         AtomicLong result = OffsetDateTimeConversions.toAtomicLong(from, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), "Temporal conversion failed for input: " + from);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toAtomicLong_bigIntegerOverflow_throwsNumberFormatException() {
//         // Long.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(tooBig, converter), "BigInteger larger than Long.MAX_VALUE must cause NumberFormatException");
//     }

//     @Test
//     void toAtomicLong_bigDecimalOverflow_throwsNumberFormatException() {
//         // Value exceeds Long.MAX_VALUE
//         BigDecimal tooBig = new BigDecimal("9.223372036854775808E18");
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(tooBig, converter), "BigDecimal exceeding Long.MAX_VALUE must cause NumberFormatException");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "{index}: invalidString=\"{0}\" → throws NumberFormatException")
//     @MethodSource("invalidStringProvider")
//     void toAtomicLong_invalidStringParsing(String source) {
//         assertThrows(NumberFormatException.class, () -> OffsetDateTimeConversions.toAtomicLong(source, converter), "Parsing invalid string should throw NumberFormatException: \"" + source + "\"");
//     }
}