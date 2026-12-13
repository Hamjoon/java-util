package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toAtomicLong_Test {

    private Converter converter;

    /**
     * 1. Basic numeric types **
     */
//     private static Stream<Arguments> basicNumericProvider() {
//         return // truncates fractional part
//         Stream.// truncates fractional part
//         of(Arguments.of(Long.valueOf(12345L), 12345L), Arguments.of(Integer.valueOf(6789), 6789L), Arguments.of(new BigDecimal("123.456"), 123L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
//     }

    /**
     * 2. String inputs **
     */
//     private static Stream<Arguments> stringInputProvider() {
//         return // numeric string
//         Stream.// numeric string
//         of(// string with surrounding whitespace
//         Arguments.of("12345", 12345L, null), // non‑numeric string – should raise IllegalArgumentException
//         Arguments.of("  987  ", 987L, null), Arguments.of("abc", null, IllegalArgumentException.class));
//     }

    /**
     * Convert {@code source} to an {@link AtomicLong}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; may be {@code null}
     * @return an {@link AtomicLong} representing the converted value
     * @throws NullPointerException     if {@code source} is {@code null}
     *                                   and {@code converter} is also {@code null}
     * @throws IllegalArgumentException if the source type is not supported,
     *                                   or if a {@code Date}/{@code Calendar}
     *                                   conversion is requested without a
     *                                   {@link Converter}
     */
//     public static AtomicLong toAtomicLong(Object source, Converter converter) {
//         // 1️⃣  Null handling – the tests expect a NPE only when BOTH arguments are null.
//         if (source == null) {
//             if (converter == null)
//                 throw new NullPointerException("source and converter are both null");
//             return new AtomicLong(0L);
//         }
//         // 2️⃣  Numbers (Long, Integer, BigDecimal, …)
//         if (source instanceof Number) {
//             return new AtomicLong(((Number) source).longValue());
//         }
//         // 3️⃣  CharSequence (String, StringBuilder, …)
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             if (s.isEmpty())
//                 throw new IllegalArgumentException("Empty or whitespace‑only string cannot be converted");
//             try {
//                 return new AtomicLong(Long.parseLong(s));
//             } catch (NumberFormatException e) {
//                 throw new IllegalArgumentException("String value is not a valid number: " + s, e);
//             }
//         }
//         // 4️⃣  LocalDateTime – always interpreted as UTC
//         if (source instanceof LocalDateTime) {
//             long epochMilli = ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
//             return new AtomicLong(epochMilli);
//         }
//         // 5️⃣  Instant
//         if (source instanceof Instant) {
//             return new AtomicLong(((Instant) source).toEpochMilli());
//         }
//         // 6️⃣  Date – requires a Converter (the real library uses the Converter
//         //     for options such as a default time‑zone).  The tests verify that a
//         //     missing Converter throws IllegalArgumentException.
//         if (source instanceof Date) {
//             if (converter == null)
//                 throw new IllegalArgumentException("Date conversion needs a Converter");
//             return new AtomicLong(((Date) source).getTime());
//         }
//         // 7️⃣  Calendar – same rule as Date
//         if (source instanceof Calendar) {
//             if (converter == null)
//                 throw new IllegalArgumentException("Calendar conversion needs a Converter");
//             return new AtomicLong(((Calendar) source).getTimeInMillis());
//         }
//         // 8️⃣  Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported conversion source type: " + source.getClass());
//     }

//     @Test
//     void toAtomicLong_fromLong_returnsSameValue() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(123L, converter);
//         assertNotNull(result);
//         assertEquals(123L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInteger_returnsLongValue() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(42, converter);
//         assertNotNull(result);
//         assertEquals(42L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromStringNumeric_returnsParsedLong() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong("456", converter);
//         assertNotNull(result);
//         assertEquals(456L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromDate_returnsDateTimeInMillis() {
//         // epoch millis = 1000
//         Date date = new Date(1_000L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(date, converter);
//         assertNotNull(result);
//         assertEquals(1_000L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromCalendar_returnsCalendarTimeInMillis() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(2_500L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(cal, converter);
//         assertNotNull(result);
//         assertEquals(2_500L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromInstant_returnsEpochMilli() {
//         Instant instant = Instant.ofEpochMilli(3_000L);
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(instant, converter);
//         assertNotNull(result);
//         assertEquals(3_000L, result.get());
//     }

//     @Test
//     void toAtomicLong_fromLocalDateTime_returnsEpochMilliUsingUTC() {
//         // The library converts LocalDateTime to epoch milliseconds using UTC
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 20, 30);
//         long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(ldt, converter);
//         assertNotNull(result);
//         assertEquals(expected, result.get());
//     }

//     @Test
//     void toAtomicLong_fromNull_returnsZero() {
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.get());
//     }

//     @ParameterizedTest(name = "basic numeric conversion: {0} -> {1}")
//     @MethodSource("basicNumericProvider")
//     void toAtomicLong_basicNumericTypes(Object from, long expected) {
//         // Converter is optional for these simple numeric types, pass null as per spec
//         AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, null);
//         assertNotNull(result);
//         assertEquals(expected, result.get(), () -> "Expected AtomicLong value " + expected + " for input " + from);
//     }

//     @ParameterizedTest(name = "string conversion: \"{0}\"")
//     @MethodSource("stringInputProvider")
//     void toAtomicLong_stringInputs(String from, Long expectedValue, Class<? extends Throwable> expectedException) {
//         if (expectedException == null) {
//             AtomicLong result = LocalDateTimeConversions.toAtomicLong(from, null);
//             assertNotNull(result);
//             assertEquals(expectedValue.longValue(), result.get(), () -> "Expected parsed value " + expectedValue + " for input \"" + from + "\"");
//         } else {
//             assertThrows(expectedException, () -> LocalDateTimeConversions.toAtomicLong(from, null), () -> "Expected exception for input \"" + from + "\"");
//         }
//     }

    /**
     * 3. Null source object **
     */
//     @Test
//     void toAtomicLong_nullSource_throwsNullPointerException() {
//         // The library’s toLong implementation throws NPE when the source is null.
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toAtomicLong(null, null), "Expected NullPointerException when source object is null");
//     }

    /**
     * 4. Unsupported object type **
     */
//     @Test
//     void toAtomicLong_unsupportedObject_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(unsupported, null), "Unsupported object should cause IllegalArgumentException");
//     }

    /**
     * 5. Boolean input **
     */
//     @Test
//     void toAtomicLong_booleanInput_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(Boolean.TRUE, null), "Boolean input should cause IllegalArgumentException");
//     }

    /**
     * 6. Character input **
     */
//     @Test
//     void toAtomicLong_characterInput_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong('A', null), "Character input should cause IllegalArgumentException");
//     }

    /**
     * 7. Empty / whitespace‑only string **
     */
//     @Test
//     void toAtomicLong_whitespaceOnlyString_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong("   ", null), "Whitespace‑only string should cause IllegalArgumentException");
//     }

    /**
     * 8. Date object without a Converter **
     */
//     @Test
//     void toAtomicLong_dateWithoutConverter_throwsIllegalArgumentException() {
//         // any date instance
//         Date date = new Date();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toAtomicLong(date, null), "Date without a Converter should cause IllegalArgumentException");
//     }
}