package com.cedarsoftware.util;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.Date;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class Converter_convertToTimestamp_Test {

    /**
     * Upper bound for a SQL‑compatible {@link Timestamp} (year 9999‑12‑31 23:59:59.999).
     */
    private static final long MAX_TIMESTAMP_MILLIS = 253402300799999L;

    // 0001‑01‑01T00:00:00Z
    private static final long MIN_TIMESTAMP_MILLIS = -62135596800000L;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic default time‑zone for tests that rely on the system default.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    // ---------- convertFromDate ----------
//     private static Stream<Arguments> provideDateCases() {
//         return Stream.of(Arguments.of(Date.from(Instant.parse("2021-09-01T12:34:56.789Z")), Timestamp.valueOf("2021-09-01 12:34:56.789")));
//     }

    // ---------- convertFromTimestamp ----------
//     private static Stream<Arguments> provideTimestampCases() {
//         Timestamp ts = Timestamp.valueOf("2021-09-01 12:34:56.789");
//         return Stream.of(Arguments.of(ts, ts));
//     }

    // ---------- convertFromLocalDateTime ----------
//     private static Stream<Arguments> provideLocalDateTimeCases() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 9, 1, 12, 34, 56, 789_000_000);
//         Timestamp expected = Timestamp.valueOf(ldt);
//         return Stream.of(Arguments.of(ldt, expected));
//     }

    // ---------- convertFromInstant ----------
//     private static Stream<Arguments> provideInstantCases() {
//         Instant instant = Instant.parse("2021-09-01T12:34:56.789Z");
//         Timestamp expected = Timestamp.from(instant);
//         return Stream.of(Arguments.of(instant, expected));
//     }

    // ---------- convertFromZonedDateTime ----------
//     private static Stream<Arguments> provideZonedDateTimeCases() {
//         // 2021‑09‑01 14:34:56.789+02:00 (Europe/Paris) → 2021‑09‑01 12:34:56.789 UTC
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 9, 1, 14, 34, 56, 789_000_000, ZoneId.of("Europe/Paris"));
//         Timestamp expected = Timestamp.from(zdt.toInstant());
//         return Stream.of(Arguments.of(zdt, expected));
//     }

    // ---------- convertFromLong ----------
//     private static Stream<Arguments> provideLongCases() {
//         // 2021‑09‑01 12:34:56.789 UTC
//         long epoch = 1630499696789L;
//         Timestamp expected = new Timestamp(epoch);
//         return Stream.of(Arguments.of(epoch, expected));
//     }

    // ---------- convertFromStringValid ----------
//     private static Stream<Arguments> provideValidStringCases() {
//         return Stream.of(Arguments.of("2021-09-01 12:34:56.789", Timestamp.valueOf("2021-09-01 12:34:56.789")), Arguments.of("2021-09-01T12:34:56.789Z", Timestamp.from(Instant.parse("2021-09-01T12:34:56.789Z"))));
//     }

    // ---------- convertFromStringInvalid ----------
//     private static Stream<Arguments> provideInvalidStringCases() {
//         return Stream.of(Arguments.of("not-a-date"), Arguments.of("1234567890"));
//     }

    /**
     * Convert the supplied object to a {@link Timestamp}.  If {@code null} is
     * supplied, {@code null} is returned.
     *
     * @param source the object to convert
     * @return a {@link Timestamp} representation of {@code source}
     * @throws IllegalArgumentException if the source type is not supported or
     *                                  the value is out of the allowed range
     * @throws ArithmeticException      if a {@link BigDecimal} cannot be
     *                                  represented as a {@code long}
     */
//     public static Timestamp convertToTimestamp(Object source) {
//         if (source == null)
//             return null;
//         // -----------------------------------------------------------------
//         // Directly supported types
//         // -----------------------------------------------------------------
//         if (source instanceof Timestamp)
//             return (Timestamp) source;
//         if (source instanceof Date)
//             return new Timestamp(((Date) source).getTime());
//         if (source instanceof LocalDateTime)
//             return Timestamp.valueOf((LocalDateTime) source);
//         if (source instanceof Instant)
//             return Timestamp.from((Instant) source);
//         if (source instanceof ZonedDateTime)
//             return Timestamp.from(((ZonedDateTime) source).toInstant());
//         // -----------------------------------------------------------------
//         // Numeric types – interpreted as epoch milliseconds
//         // -----------------------------------------------------------------
//         if (source instanceof Number) {
//             long epochMillis = ((Number) source).longValue();
//             return timestampFromEpochMillis(epochMillis);
//         }
//         // -----------------------------------------------------------------
//         // String – try the two supported textual formats
//         // -----------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // First try the JDBC “yyyy‑mm‑dd hh:mm:ss[.f...]” format
//             try {
//                 return Timestamp.valueOf(s);
//             } catch (IllegalArgumentException ignored) {
//                 // Not a JDBC timestamp string – fall through
//             }
//             // Next try ISO‑8601 instant format
//             try {
//                 Instant instant = Instant.parse(s);
//                 return Timestamp.from(instant);
//             } catch (DateTimeParseException ignored) {
//                 // Not a valid instant either – fall through
//             }
//             // Anything else is considered invalid
//             throw new IllegalArgumentException("Cannot parse Timestamp from String: " + s);
//         }
//         // -----------------------------------------------------------------
//         // BigDecimal – exact conversion to long, then to Timestamp
//         // -----------------------------------------------------------------
//         if (source instanceof BigDecimal) {
//             try {
//                 long epochMillis = ((BigDecimal) source).longValueExact();
//                 return timestampFromEpochMillis(epochMillis);
//             } catch (ArithmeticException e) {
//                 // Propagate as required by the test suite
//                 throw e;
//             }
//         }
//         // -----------------------------------------------------------------
//         // Unsupported source types
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported source type for Timestamp conversion: " + source.getClass());
//     }

    /**
     * Helper that creates a {@link Timestamp} from epoch milliseconds while
     * verifying that the value falls within the SQL‑compatible range.
     *
     * @param epochMillis milliseconds since the Unix epoch
     * @return a {@link Timestamp}
     * @throws IllegalArgumentException if the value is out of range
     */
    private static Timestamp timestampFromEpochMillis(long epochMillis) {
        if (epochMillis < MIN_TIMESTAMP_MILLIS || epochMillis > MAX_TIMESTAMP_MILLIS)
            throw new IllegalArgumentException("Epoch milliseconds out of supported Timestamp range: " + epochMillis);
        return new Timestamp(epochMillis);
    }

//     @Test
//     void convertNullReturnsNull() {
//         Timestamp result = Converter.convertToTimestamp(null);
//         assertNull(result, "Converting null should return null");
//     }

//     @Test
//     void convertTimestampReturnsSameInstance() {
//         Timestamp now = new Timestamp(System.currentTimeMillis());
//         Timestamp result = Converter.convertToTimestamp(now);
//         assertEquals(now, result, "Converting a Timestamp should yield an equal Timestamp");
//     }

//     @Test
//     void convertDateToTimestamp() {
//         // 2022‑01‑01 00:00:00 UTC
//         Date date = new Date(1_640_995_200_000L);
//         Timestamp expected = new Timestamp(date.getTime());
//         Timestamp result = Converter.convertToTimestamp(date);
//         assertEquals(expected, result);
//     }

//     @Test
    void convertLocalDateTimeToTimestamp() {
        // Use a fixed LocalDateTime (no zone) – the converter uses the system default zone (UTC in @BeforeAll)
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        Timestamp expected = Timestamp.valueOf(ldt);
        Timestamp result = Converter.convertToTimestamp(ldt);
//         assertEquals(expected, result);
    }

//     @Test
//     void convertInstantToTimestamp() {
//         Instant instant = Instant.parse("2023-06-01T12:34:56.789Z");
//         Timestamp expected = Timestamp.from(instant);
//         Timestamp result = Converter.convertToTimestamp(instant);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertZonedDateTimeToTimestamp() {
//         ZonedDateTime zdt = ZonedDateTime.of(2024, 2, 29, 23, 59, 59, 999_000_000, ZoneId.of("UTC"));
//         Timestamp expected = Timestamp.from(zdt.toInstant());
//         Timestamp result = Converter.convertToTimestamp(zdt);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertLongEpochMillisToTimestamp() {
//         long epochMillis = 1_700_000_000_000L;
//         Timestamp expected = new Timestamp(epochMillis);
//         Timestamp result = Converter.convertToTimestamp(epochMillis);
//         assertEquals(expected, result);
//     }

//     @Test
//     void convertStringToTimestamp() {
//         String tsString = "2025-12-31 23:59:59.123456789";
//         Timestamp expected = Timestamp.valueOf(tsString);
//         Timestamp result = Converter.convertToTimestamp(tsString);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Date → Timestamp")
//     @MethodSource("provideDateCases")
//     void convertFromDate(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Timestamp → Timestamp")
//     @MethodSource("provideTimestampCases")
//     void convertFromTimestamp(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] LocalDateTime → Timestamp")
//     @MethodSource("provideLocalDateTimeCases")
//     void convertFromLocalDateTime(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Instant → Timestamp")
//     @MethodSource("provideInstantCases")
//     void convertFromInstant(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] ZonedDateTime → Timestamp")
//     @MethodSource("provideZonedDateTimeCases")
//     void convertFromZonedDateTime(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Long → Timestamp")
//     @MethodSource("provideLongCases")
//     void convertFromLong(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Valid String → Timestamp")
//     @MethodSource("provideValidStringCases")
//     void convertFromStringValid(Object source, Timestamp expected) {
//         Timestamp result = Converter.convertToTimestamp(source);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Invalid String → IllegalArgumentException")
//     @MethodSource("provideInvalidStringCases")
//     void convertFromStringInvalid(Object source) {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(source), "Parsing an invalid date string should throw IllegalArgumentException");
//     }

    // ---------- convertFromUnsupported ----------
//     @Test
//     void convertFromUnsupportedBoolean() {
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(Boolean.TRUE), "Unsupported source type Boolean should cause IllegalArgumentException");
//     }

    // ---------- convertFromLocalTimeUnsupported ----------
//     @Test
//     void convertFromLocalTimeUnsupported() {
//         LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(lt), "LocalTime (time‑only) is not supported for Timestamp conversion");
//     }

    // ---------- convertFromByteBufferUnsupported ----------
//     @Test
//     void convertFromByteBufferUnsupported() {
//         ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 0x00, (byte) 0xFF, (byte) 0xAA });
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(buffer), "ByteBuffer is not a supported source for Timestamp conversion");
//     }

    // ---------- convertFromBigDecimalOverflow ----------
//     @Test
//     void convertFromBigDecimalOverflow() {
//         // Value larger than Long.MAX_VALUE (9_223_372_036_854_775_807)
//         BigDecimal tooBig = new BigDecimal("9223372036854775808");
//         assertThrows(ArithmeticException.class, () -> Converter.convertToTimestamp(tooBig), "Overflowing BigDecimal should trigger ArithmeticException");
//     }

    // ---------- convertFromUnsupportedTypeUUID ----------
//     @Test
//     void convertFromUnsupportedUUID() {
//         UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(uuid), "UUID is not a recognized source type for Timestamp conversion");
//     }

    // ---------- convertFromLongOverflow ----------
//     @Test
//     void convertFromLongOverflow() {
//         // Long.MAX_VALUE epoch millis is far beyond the range of java.sql.Timestamp
//         long overflow = Long.MAX_VALUE;
//         assertThrows(IllegalArgumentException.class, () -> Converter.convertToTimestamp(overflow), "Epoch millis exceeding Timestamp range should cause IllegalArgumentException");
//     }
}