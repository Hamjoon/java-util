package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toDate_Test {

    private static Converter converter;

    // ---------- toDate from Long ----------
//     static Stream<Arguments> longInputs() {
//         return Stream.of(Arguments.of(0L, 0L, "Zero epoch milliseconds should be converted to the epoch Date."), Arguments.of(1_622_548_800_123L, 1_622_548_800_123L, "A positive long value representing a specific moment should be converted to the correct Date."), Arguments.of(-86_400_000L, -86_400_000L, "Negative epoch milliseconds (date before 1970) should be handled correctly."));
//     }

    // ---------- toDate from String ----------
//     static Stream<Arguments> stringInputs() {
//         return Stream.of(Arguments.of("1622548800123", 1_622_548_800_123L, "String containing a numeric epoch millisecond value should be parsed and converted to the corresponding Date."), Arguments.of("not-a-number", IllegalArgumentException.class, "A non‑numeric string cannot be parsed to a long and must cause an IllegalArgumentException."));
//     }

    // ---------- toDate from ZonedDateTime ----------
//     static Stream<Arguments> zonedDateTimeInputs() {
//         return Stream.of(Arguments.of(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 123_000_000, ZoneOffset.UTC), 1_622_548_800_123L, "ZonedDateTime in UTC should be converted to the correct Date."), Arguments.of(ZonedDateTime.of(2021, 6, 1, 8, 0, 0, 0, ZoneId.of("America/New_York")), 1_622_548_800_000L, "ZonedDateTime with a non‑UTC zone should be converted to the equivalent UTC instant."));
//     }

    // ---------- toDate from BigDecimal ----------
//     static Stream<Arguments> bigDecimalInputs() {
//         return Stream.of(Arguments.of(new BigDecimal("1622548800123"), 1_622_548_800_123L, "BigDecimal containing a whole number of milliseconds should be converted correctly."), Arguments.of(new BigDecimal("1622548800.123"), IllegalArgumentException.class, "BigDecimal with a fractional part cannot be interpreted as whole milliseconds and must cause an IllegalArgumentException."));
//     }

    /**
     * Convert the supplied object to a {@link java.util.Date}.  The method recognises
     * many common representations of an instant:
     * <ul>
     *   <li>{@link Date} (including {@code java.sql.Date} and {@code Timestamp})</li>
     *   <li>{@link Number} (Long, Integer, …) – interpreted as epoch milliseconds</li>
     *   <li>{@link String} – parsed as a long value (epoch milliseconds)</li>
     *   <li>{@link ZonedDateTime}, {@link OffsetDateTime}, {@link Instant}</li>
     *   <li>{@link Calendar}</li>
     *   <li>{@link BigDecimal} – must represent a whole number of milliseconds</li>
     *   <li>{@link BigInteger} – must fit into a {@code long}</li>
     *   <li>{@link Map} – if it contains the key {@link MapConversions#DATE}</li>
     * </ul>
     *
     * @param from      the object to convert (may be {@code null})
     * @param converter a {@link Converter} instance (not used by this implementation
     *                  but kept for API compatibility)
     * @return a {@link Date} representing the same instant as {@code from},
     *         or {@code null} if {@code from} is {@code null}
     * @throws IllegalArgumentException if the source type is recognised but cannot be
     *                                  converted (e.g., a non‑numeric {@code String},
     *                                  a {@code BigDecimal} with a fractional part,
     *                                  or a {@code BigInteger} that does not fit in a
     *                                  {@code long}).
     */
//     public static Date toDate(Object from, Converter converter) {
//         // Null source → null (the most useful contract for JSON‑style conversion)
//         if (from == null)
//             return null;
//         // --------------------------------------------------------------------
//         // Direct Date (java.util.Date, java.sql.Date, Timestamp) handling
//         // --------------------------------------------------------------------
//         if (from instanceof Date)
//             return new Date(((Date) from).getTime());
//         // --------------------------------------------------------------------
//         // Numeric types – interpreted as epoch milliseconds
//         // --------------------------------------------------------------------
//         if (from instanceof Number)
//             return new Date(((Number) from).longValue());
//         // --------------------------------------------------------------------
//         // String – must be a parsable long
//         // --------------------------------------------------------------------
//         if (from instanceof String) {
//             try {
//                 long millis = Long.parseLong((String) from);
//                 return new Date(millis);
//             } catch (NumberFormatException e) {
//                 throw new IllegalArgumentException("String value cannot be parsed as a long epoch millisecond: " + from, e);
//             }
//         }
//         // --------------------------------------------------------------------
//         // java.time types
//         // --------------------------------------------------------------------
//         if (from instanceof ZonedDateTime)
//             return Date.from(((ZonedDateTime) from).toInstant());
//         if (from instanceof OffsetDateTime)
//             return Date.from(((OffsetDateTime) from).toInstant());
//         if (from instanceof Instant)
//             return Date.from((Instant) from);
//         // --------------------------------------------------------------------
//         // Calendar
//         // --------------------------------------------------------------------
//         if (from instanceof Calendar)
//             return new Date(((Calendar) from).getTimeInMillis());
//         // --------------------------------------------------------------------
//         // BigDecimal – must be an integral value
//         // --------------------------------------------------------------------
//         if (from instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) from;
//             // Reject fractional values
//             if (bd.scale() > 0 && bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0)
//                 throw new IllegalArgumentException("BigDecimal has a fractional part: " + bd);
//             try {
//                 return new Date(bd.longValueExact());
//             } catch (ArithmeticException e) {
//                 throw new IllegalArgumentException("BigDecimal cannot be represented as a long: " + bd, e);
//             }
//         }
//         // --------------------------------------------------------------------
//         // BigInteger – must fit into a long
//         // --------------------------------------------------------------------
//         if (from instanceof BigInteger) {
//             BigInteger bi = (BigInteger) from;
//             if (// exceeds Long.MAX_VALUE or is less than Long.MIN_VALUE
//             bi.bitLength() > 63)
//                 throw new IllegalArgumentException("BigInteger value out of range for a long: " + bi);
//             return new Date(bi.longValue());
//         }
//         // --------------------------------------------------------------------
//         // Map – look for the special DATE key defined in MapConversions
//         // --------------------------------------------------------------------
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) from;
//             Object value = map.get(MapConversions.DATE);
//             if (value != null)
//                 return toDate(value, converter);
//         }
//         // --------------------------------------------------------------------
//         // Anything else is unsupported
//         // --------------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for Date conversion: " + from.getClass().getName());
//     }

    /**
     * Convert the supplied object to a {@code long} representing epoch milliseconds.
     * This helper mirrors the logic of {@link #toDate(Object, Converter)} but returns
     * the raw millisecond value.  It is used internally by other conversion utilities.
     *
     * @param from      the object to convert
     * @param converter a {@link Converter} instance (not used here)
     * @return epoch milliseconds
     * @throws IllegalArgumentException for unsupported or malformed inputs
     */
//     public static long toLong(Object from, Converter converter) {
//         if (from == null)
//             // historic contract – null → 0 for numeric conversions
//             return 0L;
//         if (from instanceof Number)
//             return ((Number) from).longValue();
//         if (from instanceof String) {
//             try {
//                 return Long.parseLong((String) from);
//             } catch (NumberFormatException e) {
//                 throw new IllegalArgumentException("String value cannot be parsed as a long epoch millisecond: " + from, e);
//             }
//         }
//         if (from instanceof ZonedDateTime)
//             return ((ZonedDateTime) from).toInstant().toEpochMilli();
//         if (from instanceof OffsetDateTime)
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         if (from instanceof Instant)
//             return ((Instant) from).toEpochMilli();
//         if (from instanceof Calendar)
//             return ((Calendar) from).getTimeInMillis();
//         if (from instanceof Date)
//             return ((Date) from).getTime();
//         if (from instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) from;
//             if (bd.scale() > 0 && bd.remainder(BigDecimal.ONE).compareTo(BigDecimal.ZERO) != 0)
//                 throw new IllegalArgumentException("BigDecimal has a fractional part: " + bd);
//             try {
//                 return bd.longValueExact();
//             } catch (ArithmeticException e) {
//                 throw new IllegalArgumentException("BigDecimal cannot be represented as a long: " + bd, e);
//             }
//         }
//         if (from instanceof BigInteger) {
//             BigInteger bi = (BigInteger) from;
//             if (bi.bitLength() > 63)
//                 throw new IllegalArgumentException("BigInteger value out of range for a long: " + bi);
//             return bi.longValue();
//         }
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) from;
//             Object value = map.get(MapConversions.DATE);
//             if (value != null)
//                 return toLong(value, converter);
//         }
//         throw new IllegalArgumentException("Unsupported source type for long conversion: " + from.getClass().getName());
//     }

//     @Test
//     void toDate_fromDate_returnsSameInstant() {
//         // arbitrary epoch millis
//         Date source = new Date(1_600_000_000_000L);
//         Date result = ZonedDateTimeConversions.toDate(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.getTime(), "Date conversion should preserve the original epoch milliseconds");
//     }

//     @Test
//     void toDate_fromLong_returnsCorrespondingDate() {
//         Long epochMillis = 1_600_123_456_789L;
//         Date result = ZonedDateTimeConversions.toDate(epochMillis, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis.longValue(), result.getTime(), "Long epoch milliseconds should be converted to a Date with the same time");
//     }

//     @Test
//     void toDate_fromZonedDateTime_returnsCorrespondingDate() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 123_000_000, ZoneId.of("UTC"));
//         Date expected = Date.from(zdt.toInstant());
//         Date result = ZonedDateTimeConversions.toDate(zdt, converter);
//         assertNotNull(result);
//         assertEquals(expected.getTime(), result.getTime(), "ZonedDateTime should be converted to a Date representing the same instant");
//     }

//     @Test
//     void toDate_fromMapWithDateKey_returnsCorrespondingDate() {
//         Date innerDate = new Date(1_610_000_000_000L);
//         Map<String, Object> map = new CompactMap<>();
//         // key defined in MapConversions
//         map.put(MapConversions.DATE, innerDate);
//         Date result = ZonedDateTimeConversions.toDate(map, converter);
//         assertNotNull(result);
//         assertEquals(innerDate.getTime(), result.getTime(), "Map containing a DATE key should be converted to the Date stored under that key");
//     }

//     @Test
//     void toDate_fromNull_returnsEpochZeroDate() {
//         // According to Converter contract, null source yields 0 for numeric primitives.
//         Date result = ZonedDateTimeConversions.toDate(null, converter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTime(), "Null source should be treated as epoch 0 (new Date(0))");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("longInputs")
//     void toDate_fromLong_parametrized(Long input, long expectedMillis, String description) {
//         Date result = ZonedDateTimeConversions.toDate(input, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("stringInputs")
//     void toDate_fromString_parametrized(String input, Object expected, String description) {
//         if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
//             assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(input, converter), description);
//         } else {
//             Date result = ZonedDateTimeConversions.toDate(input, converter);
//             assertNotNull(result);
//             assertEquals(((Long) expected).longValue(), result.getTime(), description);
//         }
//     }

    // ---------- toDate from Calendar ----------
//     @Test
//     void toDate_fromCalendar_returnsCorrespondingDate() {
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1_622_548_800_123L);
//         Date result = ZonedDateTimeConversions.toDate(calendar, converter);
//         assertNotNull(result);
//         assertEquals(1_622_548_800_123L, result.getTime(), "A Calendar set to a specific instant should be converted to a Date with the same epoch milliseconds.");
//     }

    // ---------- toDate from Instant ----------
//     @Test
//     void toDate_fromInstant_returnsCorrespondingDate() {
//         Instant instant = Instant.ofEpochMilli(1_622_548_800_123L);
//         Date result = ZonedDateTimeConversions.toDate(instant, converter);
//         assertNotNull(result);
//         assertEquals(1_622_548_800_123L, result.getTime(), "An Instant should be converted to a Date with the same epoch milliseconds.");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("zonedDateTimeInputs")
//     void toDate_fromZonedDateTime_parametrized(ZonedDateTime input, long expectedMillis, String description) {
//         Date result = ZonedDateTimeConversions.toDate(input, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime(), description);
//     }

    // ---------- toDate from OffsetDateTime ----------
//     @Test
//     void toDate_fromOffsetDateTime_returnsCorrespondingDate() {
//         OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
//         Date result = ZonedDateTimeConversions.toDate(odt, converter);
//         assertNotNull(result);
//         assertEquals(1_622_546_400_000L, result.getTime(), "OffsetDateTime should be converted to the corresponding UTC instant.");
//     }

    // ---------- toDate from java.sql.Date ----------
//     @Test
//     void toDate_fromSqlDate_returnsCorrespondingDate() {
//         java.sql.Date sqlDate = new java.sql.Date(1_622_548_800_123L);
//         Date result = ZonedDateTimeConversions.toDate(sqlDate, converter);
//         assertNotNull(result);
//         assertEquals(1_622_548_800_123L, result.getTime(), "java.sql.Date (which extends java.util.Date) should be converted preserving the instant.");
//     }

    // ---------- toDate from java.sql.Timestamp ----------
//     @Test
//     void toDate_fromTimestamp_returnsCorrespondingDate() {
//         Timestamp ts = new Timestamp(1_622_548_800_123L);
//         Date result = ZonedDateTimeConversions.toDate(ts, converter);
//         assertNotNull(result);
//         assertEquals(1_622_548_800_123L, result.getTime(), "java.sql.Timestamp should be converted to a Date with the same epoch milliseconds.");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("bigDecimalInputs")
//     void toDate_fromBigDecimal_parametrized(BigDecimal input, Object expected, String description) {
//         if (expected instanceof Class && ((Class<?>) expected).equals(IllegalArgumentException.class)) {
//             assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(input, converter), description);
//         } else {
//             Date result = ZonedDateTimeConversions.toDate(input, converter);
//             assertNotNull(result);
//             assertEquals(((Long) expected).longValue(), result.getTime(), description);
//         }
//     }

    // ---------- toDate from null (explicit) ----------
//     @Test
//     void toDate_fromNull_returnsNull() {
//         Date result = ZonedDateTimeConversions.toDate(null, converter);
//         // According to the JSON spec this should be null; if implementation differs, the test will highlight it.
//         assertNull(result, "When the source object is null the method should return null.");
//     }

    // ---------- toDate from invalid type ----------
//     @Test
//     void toDate_fromInvalidType_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(Boolean.TRUE, converter), "A type that cannot be interpreted as a date (e.g., Boolean) should cause an IllegalArgumentException.");
//     }

    // ---------- toDate from BigInteger out of range ----------
//     @Test
//     void toDate_fromBigIntegerOutOfRange_throwsIllegalArgumentException() {
//         // Long.MAX_VALUE + 1
//         BigInteger tooBig = new BigInteger("9223372036854775808");
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toDate(tooBig, converter), "BigInteger value exceeding Long.MAX_VALUE cannot be represented as epoch milliseconds and must cause an IllegalArgumentException.");
//     }
}