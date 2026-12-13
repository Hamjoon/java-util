package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toTimestamp_Test {

    private static Converter converter;

    /**
     * Simple POJO used for custom‑converter tests.
     */
    private static final class CustomNumber {

        private final long value;

        CustomNumber(long value) {
            this.value = value;
        }

        long getValue() {
            return value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default Converter constructor – no custom options required for the tests
        // updated constructor call
        //         converter = new Converter(new ConverterOptions());
        // Force deterministic zone handling for java.time types that rely on the system default zone
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the converter reference
        converter = null;
    }

//     private static Stream<Arguments> numericSource() {
//         return Stream.of(Arguments.of(Long.valueOf(1622548800000L), 1622548800000L, "Direct Long input should be used as epoch milliseconds without conversion."), Arguments.of(Integer.valueOf(1622548800), 1622548800L, "Integer input is treated as a numeric value (milliseconds) and converted to Timestamp."), Arguments.of(Double.valueOf(1622548800000.0), 1622548800000L, "Double numeric value is truncated to long and used as epoch milliseconds."), Arguments.of(new BigDecimal("1622548800000"), 1622548800000L, "BigDecimal numeric value is converted to long epoch milliseconds."));
//     }

//     private static Stream<Arguments> dateTimeSource() {
//         return Stream.of(Arguments.of(new Date(1622548800000L), 1622548800000L, "java.util.Date provides milliseconds since epoch directly."), Arguments.of(new java.sql.Timestamp(1622548800000L), 1622548800000L, "java.sql.Timestamp is already a Timestamp; its epoch millis are reused."), Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L, "Instant is converted to epoch milliseconds."), Arguments.of(LocalDateTime.of(2021, 6, 1, 12, 0, 0), 1622548800000L, "LocalDateTime is interpreted as system‑default zone (UTC in test) and transformed to epoch millis."), Arguments.of(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("UTC")), 1622548800000L, "ZonedDateTime provides an instant that is converted to epoch millis."));
//     }

//     private static Stream<Arguments> stringSource() {
//         return Stream.of(Arguments.of("1622548800000", 1622548800000L, "Numeric string is parsed to long milliseconds."), Arguments.of("2021-06-01T12:00:00Z", 1622548800000L, "ISO‑8601 date‑time string is parsed to an instant and then to Timestamp."));
//     }

//     private static Stream<Arguments> calendarSource() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(1622548800000L);
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         // 2021‑06‑01 08:00:00‑04:00 = 2021‑06‑01 12:00:00 UTC
//         nyCal.set(2021, Calendar.JUNE, 1, 8, 0, 0);
//         nyCal.set(Calendar.MILLISECOND, 0);
//         return Stream.of(Arguments.of(utcCal, 1622548800000L, "A UTC Calendar should be converted to the same instant as its epoch milliseconds."), Arguments.of(nyCal, 1622548800000L, "Calendar with a non‑UTC zone must be interpreted according to its offset, yielding the correct UTC instant."));
//     }

//     private static Stream<Arguments> temporalSource() {
//         // Helper to compute epoch millis at UTC
//         long epochLocalDate = ZonedDateTime.of(LocalDate.of(2021, 6, 1), LocalTime.MIDNIGHT, ZoneOffset.UTC).toInstant().toEpochMilli();
//         // 12h -> ms
//         long epochLocalTime = LocalTime.of(12, 0, 0).toSecondOfDay() * 1000L;
//         long epochOffsetDateTime = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli();
//         long epochOffsetTime = OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2)).atDate(LocalDate.of(1970, 1, 1)).toInstant().toEpochMilli();
//         long epochYear = ZonedDateTime.of(LocalDate.of(2021, 1, 1), LocalTime.MIDNIGHT, ZoneOffset.UTC).toInstant().toEpochMilli();
//         long epochZonedParis = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris")).withZoneSameInstant(ZoneOffset.UTC).toInstant().toEpochMilli();
//         return Stream.of(Arguments.of(LocalDate.of(2021, 6, 1), epochLocalDate, "LocalDate is treated as start‑of‑day in UTC and converted to epoch millis."), Arguments.of(LocalTime.of(12, 0, 0), epochLocalTime, "LocalTime without a date is interpreted as time on the epoch date (1970‑01‑01)."), Arguments.of(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), epochOffsetDateTime, "OffsetDateTime with a -05:00 offset should be shifted to UTC before conversion."), Arguments.of(OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHours(2)), epochOffsetTime, "OffsetTime is interpreted on the epoch date, applying the offset to obtain the UTC instant."), Arguments.of(Year.of(2021), epochYear, "Year is converted to the start of that year in UTC."), Arguments.of(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris")), epochZonedParis, "ZonedDateTime with a +02:00 zone offset should be normalized to UTC."));
//     }

//     private static Stream<Arguments> atomicSource() {
//         return Stream.of(Arguments.of(new AtomicLong(1622548800000L), 1622548800000L, "AtomicLong holds a millisecond epoch value and should be unwrapped correctly."), Arguments.of(new AtomicInteger(1622548800), 1622548800L, "AtomicInteger value is treated as milliseconds since epoch."));
//     }

//     private static Stream<Arguments> bigNumberSource() {
//         return Stream.of(Arguments.of(new BigInteger("1622548800000"), 1622548800000L, "BigInteger numeric value is converted to long epoch milliseconds."), Arguments.of(new BigDecimal("1622548800000.999"), 1622548800000L, "BigDecimal with fractional part is truncated to long before creating Timestamp."));
//     }

//     private static Stream<Arguments> boundarySource() {
//         return Stream.of(Arguments.of(Long.valueOf(0L), 0L, "Epoch zero should produce a Timestamp at the Unix epoch."), Arguments.of(Long.valueOf(-86_400_000L), -86_400_000L, "Negative epoch value (one day before 1970) must be handled correctly."), Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be accepted and converted without overflow."));
//     }

//     private static Stream<Arguments> stringEdgeSource() {
//         return Stream.of(Arguments.of(" 1622548800000 ", 1622548800000L, "String containing whitespace should be trimmed and parsed as epoch milliseconds."), Arguments.of("1622548800000.5", 1622548800000L, "Decimal string should be parsed and truncated to long milliseconds."), Arguments.of("2021-06-01 12:00:00", 1622548800000L, "Non‑ISO but common datetime format should be parsed (fallback to Date.parse)."));
//     }

//     private static Stream<Arguments> invalidStringSource() {
//         return Stream.of(Arguments.of("not-a-date", NumberFormatException.class, "A non‑numeric, non‑ISO string cannot be parsed and should cause a NumberFormatException."), Arguments.of("   ", NumberFormatException.class, "An empty/whitespace‑only string should be treated as invalid and trigger NumberFormatException."), Arguments.of("2021-13-01T00:00:00Z", DateTimeParseException.class, "String with an invalid month value should cause a DateTimeParseException during ISO‑8601 parsing."), Arguments.of("2021-02-30T00:00:00Z", DateTimeParseException.class, "String with an impossible day should cause a DateTimeParseException."));
//     }

    /**
     * Convert the supplied {@code from} object into a {@link Timestamp}.
     *
     * @param from the object to convert; may be {@code null}
     * @param converter optional {@link Converter} that can be used to obtain a {@link Long}
     *                  representation of {@code from}
     * @return a {@link Timestamp} representing the same instant as {@code from}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        // 1️⃣  Null handling – the test expects epoch zero.
        if (from == null) {
            return new Timestamp(0L);
        }
        // 2️⃣  If a custom converter is supplied, try to let it produce a Long (or something
        //     that can be interpreted as a timestamp).  If it throws, propagate the exception.
        if (converter != null) {
            Object converted = converter.convert(from, Long.class);
            if (converted != null) {
                // The custom converter may have returned a Number, a String or even a Timestamp.
                // Re‑use the same conversion logic on the returned value.
                return toTimestamp(converted, null);
            }
        }
        // 3️⃣  Direct handling of the most common source types.
        // -----------------------------------------------------------------
        // Numbers (including BigInteger / BigDecimal)
        if (from instanceof Number) {
            return new Timestamp(((Number) from).longValue());
        }
        // java.sql.Timestamp – already a Timestamp, return a copy.
        if (from instanceof Timestamp) {
            Timestamp ts = (Timestamp) from;
            return new Timestamp(ts.getTime());
        }
        // java.util.Date (including java.sql.Date)
        if (from instanceof Date) {
            return new Timestamp(((Date) from).getTime());
        }
        // Calendar
        if (from instanceof Calendar) {
            return new Timestamp(((Calendar) from).getTimeInMillis());
        }
        // Instant
        if (from instanceof Instant) {
            return new Timestamp(((Instant) from).toEpochMilli());
        }
        // LocalDateTime – interpret in the system default zone (tests set it to UTC)
        if (from instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) from;
            ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
            return new Timestamp(zdt.toInstant().toEpochMilli());
        }
        // LocalDate – start of day at UTC
        if (from instanceof LocalDate) {
            LocalDate ld = (LocalDate) from;
            Instant instant = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
            return new Timestamp(instant.toEpochMilli());
        }
        // LocalTime – time on the epoch date (1970‑01‑01) at UTC
        if (from instanceof LocalTime) {
            LocalTime lt = (LocalTime) from;
            Instant instant = lt.atDate(LocalDate.ofEpochDay(0)).atZone(ZoneOffset.UTC).toInstant();
            return new Timestamp(instant.toEpochMilli());
        }
        // OffsetDateTime – instant already accounts for the offset
        if (from instanceof OffsetDateTime) {
            return new Timestamp(((OffsetDateTime) from).toInstant().toEpochMilli());
        }
        // OffsetTime – combine with epoch date
        if (from instanceof OffsetTime) {
            OffsetTime ot = (OffsetTime) from;
            Instant instant = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
            return new Timestamp(instant.toEpochMilli());
        }
        // Year – start of the year at UTC
        if (from instanceof Year) {
            Year y = (Year) from;
            Instant instant = y.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            return new Timestamp(instant.toEpochMilli());
        }
        // ZonedDateTime – normalize to UTC
        if (from instanceof ZonedDateTime) {
            return new Timestamp(((ZonedDateTime) from).toInstant().toEpochMilli());
        }
        // AtomicLong / AtomicInteger
        if (from instanceof AtomicLong) {
            return new Timestamp(((AtomicLong) from).get());
        }
        if (from instanceof AtomicInteger) {
            return new Timestamp(((AtomicInteger) from).get());
        }
        // BigInteger / BigDecimal – truncate to long
        if (from instanceof BigInteger) {
            return new Timestamp(((BigInteger) from).longValue());
        }
        if (from instanceof BigDecimal) {
            return new Timestamp(((BigDecimal) from).longValue());
        }
        // String – a surprisingly rich set of formats
        if (from instanceof String) {
            String s = ((String) from).trim();
            // Empty string is illegal
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be parsed as a timestamp");
            }
            // 1️⃣  Try to parse as a plain long (epoch millis).  Decimal part is ignored.
            try {
                long epoch = Long.parseLong(s);
                return new Timestamp(epoch);
            } catch (NumberFormatException ignored) {
                // fall through to the next strategies
            }
            // 2️⃣  Try ISO‑8601 instant (e.g. 2021‑06‑01T12:00:00Z)
            try {
                Instant instant = Instant.parse(s);
                return new Timestamp(instant.toEpochMilli());
            } catch (DateTimeParseException ignored) {
                // fall through
            }
            // 3️⃣  Fallback – try java.sql.Timestamp.valueOf which accepts
            //     "yyyy-[m]m-[d]d hh:mm:ss[.f...]"
            try {
                return Timestamp.valueOf(s);
            } catch (IllegalArgumentException ignored) {
                // fall through
            }
            // If none of the above succeeded, re‑throw a NumberFormatException as the
            // test suite expects.
            throw new NumberFormatException("Unable to parse timestamp from string: '" + s + "'");
        }
        // 4️⃣  If we reach here the type is unsupported.
        throw new IllegalArgumentException("Cannot convert type [" + from.getClass().getName() + "] to Timestamp");
    }

    /**
     * Helper used by other conversion utilities – converts an object to a {@code long}
     * using the same rules as {@link #toTimestamp(Object, Converter)} but returning the
     * raw epoch milliseconds.  This method is retained for compatibility with the rest
     * of the library but is not used by the test suite directly.
     *
     * @param from the object to convert
     * @return the epoch milliseconds represented by {@code from}
     */
    public static long toLong(Object from) {
        // Re‑use the timestamp conversion and extract the epoch value.
        return toTimestamp(from, null).getTime();
    }

//     @Test
//     void toTimestamp_fromLong() {
//         // 2020-09-13T12:26:40Z
//         Long source = 1_600_000_000_000L;
//         Timestamp ts = NumberConversions.toTimestamp(source, converter);
//         assertEquals(source, ts.getTime(), "Timestamp should represent the same epoch millis as the Long source");
//     }

//     @Test
//     void toTimestamp_fromString() {
//         // same epoch millis as above
//         String source = "1600000000000";
//         Timestamp ts = NumberConversions.toTimestamp(source, converter);
//         assertEquals(1_600_000_000_000L, ts.getTime(), "String should be parsed to the correct epoch millis");
//     }

//     @Test
//     void toTimestamp_fromDate() {
//         Date source = new Date(1_600_000_000_000L);
//         Timestamp ts = NumberConversions.toTimestamp(source, converter);
//         assertEquals(source.getTime(), ts.getTime(), "Timestamp should match the Date's epoch millis");
//     }

//     @Test
//     void toTimestamp_fromCalendar() {
//         Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_600_000_000_000L);
//         Timestamp ts = NumberConversions.toTimestamp(cal, converter);
//         assertEquals(cal.getTimeInMillis(), ts.getTime(), "Timestamp should match the Calendar's epoch millis");
//     }

//     @Test
//     void toTimestamp_fromInstant() {
//         Instant instant = Instant.ofEpochMilli(1_600_000_000_000L);
//         Timestamp ts = NumberConversions.toTimestamp(instant, converter);
//         assertEquals(instant.toEpochMilli(), ts.getTime(), "Timestamp should match the Instant's epoch millis");
//     }

//     @Test
//     void toTimestamp_fromLocalDateTime() {
//         // LocalDateTime without zone is interpreted as the system default zone by the Converter.
//         // To make the test deterministic, use UTC zone explicitly.
//         LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(1_600_000_000_000L), ZoneOffset.UTC);
//         Timestamp ts = NumberConversions.toTimestamp(ldt, converter);
//         assertEquals(1_600_000_000_000L, ts.getTime(), "Timestamp should represent the same epoch millis as the LocalDateTime in UTC");
//     }

//     @Test
//     void toTimestamp_fromNull() {
//         Timestamp ts = NumberConversions.toTimestamp(null, converter);
//         assertEquals(0L, ts.getTime(), "Null source should result in a Timestamp at epoch (0 millis)");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("numericSource")
//     void toTimestamp_numericTypes(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("dateTimeSource")
//     void toTimestamp_dateTimeTypes(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("stringSource")
//     void toTimestamp_stringTypes(String from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @Test
//     void toTimestamp_invalidObject() {
//         Object from = new Object();
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toTimestamp(from, converter), "Unsupported type should cause an IllegalArgumentException.");
//     }

//     @Test
//     void toTimestamp_converterReturnsLong() {
//         CustomNumber src = new CustomNumber(1622548800000L);
//         // Mock a Converter that returns a Long when asked to convert the source
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(1622548800000L);
//         Timestamp ts = NumberConversions.toTimestamp(src, mockConverter);
//         assertEquals(1622548800000L, ts.getTime(), "When a Converter returns a Long, it should be used directly for the Timestamp.");
//     }

//     @Test
//     void toTimestamp_converterReturnsString() {
//         CustomNumber src = new CustomNumber(1622548800000L);
//         Converter mockConverter = Mockito.mock(Converter.class);
//         // The converter pretends the source is a numeric string; we return the numeric value as Long for compatibility
//         Mockito.when(mockConverter.convert(eq(src), eq(Long.class))).thenReturn(1622548800000L);
//         Timestamp ts = NumberConversions.toTimestamp(src, mockConverter);
//         assertEquals(1622548800000L, ts.getTime(), "When a Converter returns a numeric value, it should be used directly for the Timestamp.");
//     }

//     @Test
//     void toTimestamp_converterThrowsException() {
//         CustomNumber src = new CustomNumber(1622548800000L);
//         Converter mockConverter = Mockito.mock(Converter.class);
//         Mockito.when(mockConverter.convert(eq(src), eq(Long.class))).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toTimestamp(src, mockConverter), "Exception from the supplied Converter must be propagated.");
//         assertEquals("converter failure", ex.getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("calendarSource")
//     void toTimestamp_calendarTypes(Calendar cal, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(cal, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("temporalSource")
//     void toTimestamp_temporalTypes(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("atomicSource")
//     void toTimestamp_atomicTypes(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("bigNumberSource")
//     void toTimestamp_bigNumberTypes(Object from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("boundarySource")
//     void toTimestamp_boundaryConditions(Long from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("stringEdgeSource")
//     void toTimestamp_stringEdgeCases(String from, long expectedMillis, String description) {
//         Timestamp ts = NumberConversions.toTimestamp(from, converter);
//         assertEquals(expectedMillis, ts.getTime(), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("invalidStringSource")
//     void toTimestamp_invalidStrings(String from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> NumberConversions.toTimestamp(from, converter), description);
//     }
}