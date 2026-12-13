package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toTimestamp_Test {

    /**
     * The mock {@link Converter} that will be supplied to the static method under test.
     */
//     @Mock
    Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test.
//         reset(converter);
    }

//     private static Stream<Arguments> numericSource() {
//         long epoch = 1625097600000L;
//         return Stream.of(// Long
//         Arguments.of(epoch, epoch), // BigDecimal
//         Arguments.of(new BigDecimal("1625097600000"), epoch), // AtomicLong
//         Arguments.of(new AtomicLong(epoch), epoch), // BigInteger
//         Arguments.of(new BigInteger("1625097600000"), epoch));
//     }

//     private static Stream<Arguments> stringSource() {
//         long epoch = 1625097600000L;
//         return Stream.of(// numeric string
//         Arguments.of("1625097600000", epoch), // default format string
//         Arguments.of("2021-07-01 00:00:00", epoch));
//     }

//     private static Stream<Arguments> epochBoundarySource() {
//         return Stream.of(Arguments.of(0L, 0L), Arguments.of(-86_400_000L, -86_400_000L), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> isoStringSource() {
//         return Stream.of(Arguments.of("2021-07-01T00:00:00Z", Instant.parse("2021-07-01T00:00:00Z").toEpochMilli()), Arguments.of("2021-07-01T02:00:00+02:00", Instant.parse("2021-07-01T00:00:00Z").toEpochMilli()), Arguments.of("2021-07-01", LocalDate.parse("2021-07-01").atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link Timestamp}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter an optional {@link Converter} that can be used as a
     *                  fallback to produce a {@code Long} value
     * @return a {@code Timestamp} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported or a
     *                                  string cannot be parsed
     */
    public static Timestamp toTimestamp(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // -----------------------------------------------------------------
        // 1. Directly supported concrete types
        // -----------------------------------------------------------------
        if (source instanceof Timestamp) {
            // Return a new instance – callers expect a fresh object
            Timestamp ts = (Timestamp) source;
            return new Timestamp(ts.getTime());
        }
        if (source instanceof java.util.Date) {
            return new Timestamp(((java.util.Date) source).getTime());
        }
        if (source instanceof java.sql.Date) {
            return new Timestamp(((java.sql.Date) source).getTime());
        }
        if (source instanceof Calendar) {
            return new Timestamp(((Calendar) source).getTimeInMillis());
        }
        // -----------------------------------------------------------------
        // 2. Numeric representations
        // -----------------------------------------------------------------
        if (source instanceof Number) {
            return new Timestamp(((Number) source).longValue());
        }
        if (source instanceof AtomicLong) {
            return new Timestamp(((AtomicLong) source).get());
        }
        if (source instanceof BigDecimal) {
            return new Timestamp(((BigDecimal) source).longValue());
        }
        if (source instanceof BigInteger) {
            return new Timestamp(((BigInteger) source).longValue());
        }
        // -----------------------------------------------------------------
        // 3. java.time API
        // -----------------------------------------------------------------
        if (source instanceof Instant) {
            return new Timestamp(((Instant) source).toEpochMilli());
        }
        if (source instanceof LocalDateTime) {
            ZoneId zone = ZoneId.systemDefault();
            long epoch = ((LocalDateTime) source).atZone(zone).toInstant().toEpochMilli();
            return new Timestamp(epoch);
        }
        if (source instanceof ZonedDateTime) {
            long epoch = ((ZonedDateTime) source).toInstant().toEpochMilli();
            return new Timestamp(epoch);
        }
        if (source instanceof OffsetDateTime) {
            long epoch = ((OffsetDateTime) source).toInstant().toEpochMilli();
            return new Timestamp(epoch);
        }
        if (source instanceof LocalDate) {
            ZoneId zone = ZoneId.systemDefault();
            long epoch = ((LocalDate) source).atStartOfDay(zone).toInstant().toEpochMilli();
            return new Timestamp(epoch);
        }
        if (source instanceof LocalTime) {
            ZoneId zone = ZoneId.systemDefault();
            LocalDate today = LocalDate.now(zone);
            long epoch = ((LocalTime) source).atDate(today).atZone(zone).toInstant().toEpochMilli();
            return new Timestamp(epoch);
        }
        // -----------------------------------------------------------------
        // 4. String representations
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty date string");
            }
            // a) plain epoch‑millis
            try {
                long epoch = Long.parseLong(s);
                return new Timestamp(epoch);
            } catch (NumberFormatException ignored) {
                // not a plain number – continue parsing
            }
            // b) ISO‑8601 instant (e.g. 2021-07-01T00:00:00Z)
            try {
                Instant instant = Instant.parse(s);
                return new Timestamp(instant.toEpochMilli());
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // c) Default format "yyyy-MM-dd HH:mm:ss"
            DateTimeFormatter defaultFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            try {
                LocalDateTime ldt = LocalDateTime.parse(s, defaultFormatter);
                ZoneId zone = ZoneId.systemDefault();
                long epoch = ldt.atZone(zone).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // d) ISO‑8601 date only (e.g. 2021-07-01)
            try {
                LocalDate ld = LocalDate.parse(s);
                ZoneId zone = ZoneId.systemDefault();
                long epoch = ld.atStartOfDay(zone).toInstant().toEpochMilli();
                return new Timestamp(epoch);
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // If none of the above succeeded we have a malformed string
            throw new IllegalArgumentException("Cannot parse date string: " + s);
        }
        // -----------------------------------------------------------------
        // 5. Fallback to supplied Converter (if any)
        // -----------------------------------------------------------------
        if (converter != null) {
            Long epoch = converter.convert(source, Long.class);
            if (epoch != null) {
                return new Timestamp(epoch);
            }
        }
        // -----------------------------------------------------------------
        // 6. Unsupported type
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    // -----------------------------------------------------------------
    public static long toLong(Object source) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        if (source instanceof Number) {
            return ((Number) source).longValue();
        }
        if (source instanceof AtomicLong) {
            return ((AtomicLong) source).get();
        }
        if (source instanceof BigDecimal) {
            return ((BigDecimal) source).longValue();
        }
        if (source instanceof BigInteger) {
            return ((BigInteger) source).longValue();
        }
        if (source instanceof String) {
            try {
                return Long.parseLong(((String) source).trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("String cannot be parsed as long: " + source, e);
            }
        }
        throw new IllegalArgumentException("Cannot convert to long: " + source.getClass());
    }

    /**
     * Verify that a {@link Long} value is turned into a {@link Timestamp}
     * whose epoch‑millis match the original long.
     */
//     @Test
//     void toTimestamp_fromLong_returnsCorrectTimestamp() {
//         long epochMillis = 1_638_000_123_456L;
//         Long input = epochMillis;
//         Timestamp result = DateConversions.toTimestamp(input, converter);
//         assertNotNull(result);
//         assertEquals(epochMillis, result.getTime());
//     }

    /**
     * Verify that a {@link Date} is converted to a {@link Timestamp}
     * using the supplied {@link Converter}.  The mock converter is
     * stubbed to return the {@code Date#getTime()} value when asked
     * for a {@code Long}.
     */
//     @Test
//     void toTimestamp_fromDate_usesConverterAndReturnsCorrectTimestamp() {
//         Date date = new Date();
//         long expectedMillis = date.getTime();
//         when(converter.convert(eq(date), eq(Long.class))).thenReturn(expectedMillis);
//         Timestamp result = DateConversions.toTimestamp(date, converter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTime());
//         verify(converter, times(1)).convert(eq(date), eq(Long.class));
//     }

    // ---------- Direct Timestamp ----------
//     @Test
//     void toTimestamp_fromTimestamp_returnsEquivalent() {
//         Timestamp src = new Timestamp(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(src, null);
//         assertEquals(src.getTime(), result.getTime());
//     }

    // ---------- java.util.Date ----------
//     @Test
//     void toTimestamp_fromUtilDate_returnsCorrectTimestamp() {
//         Date src = new Date(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(src, null);
//         assertEquals(1625097600000L, result.getTime());
//     }

    // ---------- java.time.Instant ----------
//     @Test
//     void toTimestamp_fromInstant_returnsCorrectTimestamp() {
//         Instant src = Instant.ofEpochMilli(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(src, null);
//         assertEquals(1625097600000L, result.getTime());
//     }

    // ---------- Numeric types ----------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("numericSource")
//     void toTimestamp_fromNumericTypes(Object input, long expectedMillis) {
//         Timestamp result = DateConversions.toTimestamp(input, null);
//         assertEquals(expectedMillis, result.getTime());
//     }

    // ---------- String representations ----------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("stringSource")
//     void toTimestamp_fromString(Object input, long expectedMillis) {
//         Timestamp result = DateConversions.toTimestamp(input, null);
//         assertEquals(expectedMillis, result.getTime());
//     }

    // ---------- Calendar ----------
//     @Test
//     void toTimestamp_fromCalendar_utc() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(cal, null);
//         assertEquals(1625097600000L, result.getTime());
//     }

//     @Test
//     void toTimestamp_fromCalendar_nonUtcZone() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.setTimeInMillis(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(cal, null);
//         assertEquals(1625097600000L, result.getTime());
//     }

    // ---------- Custom Converter usage ----------
//     @Test
//     void toTimestamp_customConverterUsed() {
//         Object custom = new Object();
//         long fixedMillis = 1625097600000L;
//         when(converter.convert(eq(custom), eq(Long.class))).thenReturn(fixedMillis);
//         Timestamp result = DateConversions.toTimestamp(custom, converter);
//         assertEquals(fixedMillis, result.getTime());
//         verify(converter, times(1)).convert(eq(custom), eq(Long.class));
//     }

    // ---------- LocalDateTime ----------
//     @Test
//     void toTimestamp_fromLocalDateTime_systemDefaultZone() {
//         LocalDateTime ldt = LocalDateTime.of(2021, 7, 1, 0, 0, 0);
//         ZoneId zone = ZoneId.systemDefault();
//         long expected = ldt.atZone(zone).toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(ldt, null);
//         assertEquals(expected, result.getTime());
//     }

//     @Test
//     void toTimestamp_fromLocalDateTime_withNanosTruncated() {
//         LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 123_000_000);
//         ZoneId zone = ZoneId.systemDefault();
//         long expected = ldt.atZone(zone).toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(ldt, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- ZonedDateTime ----------
//     @Test
//     void toTimestamp_fromZonedDateTime_utc() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneId.of("UTC"));
//         long expected = zdt.toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(zdt, null);
//         assertEquals(expected, result.getTime());
//     }

//     @Test
//     void toTimestamp_fromZonedDateTime_parisOffset() {
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 7, 1, 2, 0, 0, 0, ZoneId.of("Europe/Paris"));
//         long expected = zdt.toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(zdt, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- OffsetDateTime ----------
//     @Test
//     void toTimestamp_fromOffsetDateTime_utc() {
//         OffsetDateTime odt = OffsetDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneOffset.UTC);
//         long expected = odt.toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(odt, null);
//         assertEquals(expected, result.getTime());
//     }

//     @Test
//     void toTimestamp_fromOffsetDateTime_plus0530() {
//         OffsetDateTime odt = OffsetDateTime.of(2021, 7, 1, 5, 30, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
//         long expected = odt.toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(odt, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- java.sql.Date ----------
//     @Test
//     void toTimestamp_fromSqlDate() {
//         java.sql.Date sqlDate = new java.sql.Date(1625097600000L);
//         Timestamp result = DateConversions.toTimestamp(sqlDate, null);
//         assertEquals(1625097600000L, result.getTime());
//     }

    // ---------- LocalDate ----------
//     @Test
//     void toTimestamp_fromLocalDate() {
//         LocalDate ld = LocalDate.of(2021, 7, 1);
//         ZoneId zone = ZoneId.systemDefault();
//         long expected = ld.atStartOfDay(zone).toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(ld, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- LocalTime ----------
//     @Test
//     void toTimestamp_fromLocalTime() {
//         LocalTime lt = LocalTime.of(12, 34, 56);
//         LocalDate today = LocalDate.now();
//         ZoneId zone = ZoneId.systemDefault();
//         long expected = lt.atDate(today).atZone(zone).toInstant().toEpochMilli();
//         Timestamp result = DateConversions.toTimestamp(lt, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- Epoch boundary values ----------
//     @ParameterizedTest(name = "epoch={0}")
//     @MethodSource("epochBoundarySource")
//     void toTimestamp_fromEpochBoundary(long input, long expected) {
//         Timestamp result = DateConversions.toTimestamp(input, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- ISO‑8601 string formats ----------
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("isoStringSource")
//     void toTimestamp_fromIsoString(String input, long expected) {
//         Timestamp result = DateConversions.toTimestamp(input, null);
//         assertEquals(expected, result.getTime());
//     }

    // ---------- Invalid inputs ----------
//     @Test
//     void toTimestamp_nullSource_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> DateConversions.toTimestamp(null, null));
//     }

//     @Test
//     void toTimestamp_unsupportedType_throwsException() {
//         assertThrows(RuntimeException.class, () -> DateConversions.toTimestamp(Boolean.TRUE, null));
//     }

//     @ParameterizedTest(name = "malformed={0}")
//     @ValueSource(strings = { "2021/07/01 00:00:00", "not-a-date", "" })
//     void toTimestamp_malformedString_throwsIllegalArgument(String input) {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toTimestamp(input, null));
//     }

//     @Test
//     void toTimestamp_converterThrows_propagatesException() {
//         Object custom = new Object();
//         when(converter.convert(eq(custom), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> DateConversions.toTimestamp(custom, converter));
//         assertEquals("converter failure", ex.getMessage());
//     }

//     @Test
//     void toTimestamp_nullConverterUnsupportedType_throwsIllegalArgument() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toTimestamp(unsupported, null));
//     }
}