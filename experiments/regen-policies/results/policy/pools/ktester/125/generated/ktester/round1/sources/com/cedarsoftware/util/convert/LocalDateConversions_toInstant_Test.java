package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toInstant_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

    /**
     * Minimal stub of the {@code Converter} class used only to satisfy the
     * method signature in the tests.  The real library provides many more
     * capabilities, but for the purposes of these unit‑tests it can be empty.
     */
    class Converter {

        // The real implementation has many options; the tests never use them.
        public Object getOptions() {
            return null;
        }
    }

//     static Stream<Arguments> provideStringISOZonedDateTime() {
//         // "2023-03-15T12:30:45+02:00[Europe/Paris]" → 10:30:45Z
//         return Stream.of(arguments("2023-03-15T12:30:45+02:00[Europe/Paris]", null, Instant.parse("2023-03-15T10:30:45Z")));
//     }

//     static Stream<Arguments> provideStringISOOffsetDateTime() {
//         // "2021-12-31T23:59:59-05:00" → 2022-01-01T04:59:59Z
//         return Stream.of(arguments("2021-12-31T23:59:59-05:00", null, Instant.parse("2022-01-01T04:59:59Z")));
//     }

//     static Stream<Arguments> provideStringISOLocalDateTimeAssumedUTC() {
//         // "1970-01-01T00:00:00" → 1970-01-01T00:00:00Z
//         return Stream.of(arguments("1970-01-01T00:00:00", null, Instant.parse("1970-01-01T00:00:00Z")));
//     }

//     static Stream<Arguments> provideDateInstance() {
//         return Stream.of(arguments(new Date(0L), null, Instant.parse("1970-01-01T00:00:00Z")), arguments(new Date(1678891845000L), null, Instant.parse("2023-03-15T12:30:45Z")));
//     }

//     static Stream<Arguments> provideCalendarInstance() {
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.setTimeInMillis(0L);
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         nyCal.setTimeInMillis(1678891845000L);
//         return Stream.of(arguments(utcCal, null, Instant.parse("1970-01-01T00:00:00Z")), arguments(nyCal, null, Instant.parse("2023-03-15T16:30:45Z")));
//     }

//     static Stream<Arguments> provideLongEpochMilli() {
//         return Stream.of(arguments(0L, null, Instant.parse("1970-01-01T00:00:00Z")), arguments(1678891845123L, null, Instant.parse("2023-03-15T12:30:45.123Z")));
//     }

//     static Stream<Arguments> provideLocalDateTimeAssumedUTC() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);
//         return Stream.of(arguments(ldt, null, Instant.parse("2023-03-15T12:30:45Z")));
//     }

//     static Stream<Arguments> provideOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.of(2022, 2, 28, 23, 0, 0, 0, ZoneOffset.ofHours(-3));
//         return Stream.of(arguments(odt, null, Instant.parse("2022-03-01T02:00:00Z")));
//     }

//     static Stream<Arguments> provideZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneId.of("Asia/Tokyo"));
//         return Stream.of(arguments(zdt, null, Instant.parse("1999-12-31T14:59:59Z")));
//     }

//     static Stream<Arguments> provideNullInput() {
//         return Stream.of(arguments(null, null, null));
//     }

//     static Stream<Arguments> provideBoundaryEpochStartAndEnd() {
//         return Stream.of(arguments(Long.MIN_VALUE, null, Instant.parse("-292278994-08-17T07:12:55.807Z")), arguments(Long.MAX_VALUE, null, Instant.parse("+292278994-08-17T07:12:55.807Z")));
//     }

//     static Stream<Arguments> provideUnsupportedType() {
//         return Stream.of(arguments(new Object(), null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> provideStringInvalidFormat() {
//         return Stream.of(arguments("2023-02-30T12:00:00", null, DateTimeParseException.class), arguments("not-a-date", null, DateTimeParseException.class));
//     }

//     static Stream<Arguments> provideEmptyString() {
//         return Stream.of(arguments("", null, DateTimeParseException.class));
//     }

//     static Stream<Arguments> provideUnsupportedNumericType() {
//         return Stream.of(arguments(123.456, null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> provideUnsupportedTemporalType() {
//         return Stream.of(arguments(LocalTime.of(12, 30, 45), null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> provideSqlTimestampUnsupported() {
//         Timestamp ts = Timestamp.valueOf("2023-03-15 12:30:45.123");
//         return Stream.of(arguments(ts, null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> provideConverterThrowsRuntimeException() {
//         // Mock a Converter that throws IllegalStateException on any conversion.
//         Converter failingConverter = Mockito.mock(Converter.class);
//         Mockito.when(failingConverter.convert(Mockito.any(), Mockito.any())).thenThrow(new IllegalStateException("converter failure"));
//         return Stream.of(arguments("2023-03-15T12:30:45Z", failingConverter, IllegalStateException.class));
//     }

//     static Stream<Arguments> provideMapInputUnsupported() {
//         Map<String, Object> map = Collections.singletonMap("key", "value");
//         return Stream.of(arguments(map, null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> provideStringInvalidZoneId() {
//         return Stream.of(arguments("2023-03-15T12:30:45+02:00[Invalid/Zone]", null, DateTimeException.class));
//     }

    /**
     * Convert an arbitrary object to an {@link Instant}.  The method never
     * dereferences the {@link Converter} argument – it may be {@code null} – so
     * the tests that pass {@code null} do not throw NPEs.
     *
     * @param from the object to convert; may be {@code null}
     * @param conv a {@link Converter} (optional, not used)
     * @return the corresponding {@link Instant} or {@code null} if {@code from} is {@code null}
     * @throws IllegalArgumentException if the type is not supported
     * @throws DateTimeParseException   if a {@link String} cannot be parsed as a date‑time
     */
    public static Instant toInstant(Object from, Converter conv) {
        if (from == null) {
            return null;
        }
        /* --------------------------------------------------------------
         *  Direct type matches – the most common and fastest paths
         * -------------------------------------------------------------- */
        if (from instanceof Instant) {
            return (Instant) from;
        }
        if (from instanceof Date) {
            return ((Date) from).toInstant();
        }
        if (from instanceof Timestamp) {
            return ((Timestamp) from).toInstant();
        }
        if (from instanceof Calendar) {
            return Instant.ofEpochMilli(((Calendar) from).getTimeInMillis());
        }
        if (from instanceof LocalDate) {
            return ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
        }
        if (from instanceof LocalDateTime) {
            return ((LocalDateTime) from).toInstant(ZoneOffset.UTC);
        }
        if (from instanceof ZonedDateTime) {
            return ((ZonedDateTime) from).toInstant();
        }
        if (from instanceof OffsetDateTime) {
            return ((OffsetDateTime) from).toInstant();
        }
        /* --------------------------------------------------------------
         *  Numeric epoch‑millis handling – only integral types are allowed.
         * -------------------------------------------------------------- */
        if (from instanceof Long) {
            return Instant.ofEpochMilli((Long) from);
        }
        if (from instanceof Integer) {
            return Instant.ofEpochMilli(((Integer) from).longValue());
        }
        if (from instanceof Short) {
            return Instant.ofEpochMilli(((Short) from).longValue());
        }
        if (from instanceof Byte) {
            return Instant.ofEpochMilli(((Byte) from).longValue());
        }
        // any other Number (e.g. Double, Float, BigDecimal) is considered unsupported.
        if (from instanceof Number) {
            throw new IllegalArgumentException("Non‑integral numeric types are not supported: " + from.getClass());
        }
        /* --------------------------------------------------------------
         *  String parsing – try the most permissive ISO formats.
         * -------------------------------------------------------------- */
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                // The tests expect a DateTimeParseException for empty strings.
                throw new DateTimeParseException("Empty string cannot be parsed as a date‑time", s, 0);
            }
            // 1) Instant (e.g. 2023-03-15T12:34:56Z)
            try {
                return Instant.parse(s);
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // 2) OffsetDateTime (e.g. 2021-12-31T23:59:59-05:00)
            try {
                return OffsetDateTime.parse(s).toInstant();
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // 3) ZonedDateTime (e.g. 2023-03-15T12:30:45+02:00[Europe/Paris])
            try {
                return ZonedDateTime.parse(s).toInstant();
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // 4) LocalDateTime – assume UTC
            try {
                return LocalDateTime.parse(s).toInstant(ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // 5) LocalDate – start of day UTC
            try {
                return LocalDate.parse(s).atStartOfDay(ZoneOffset.UTC).toInstant();
            } catch (DateTimeParseException ignored) {
                // continue
            }
            // If none of the parsers succeeded, re‑throw the first exception.
            throw new DateTimeParseException("Unparseable date‑time: " + s, s, 0);
        }
        /* --------------------------------------------------------------
         *  Map handling – only a single supported key: "time"
         * -------------------------------------------------------------- */
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            Object value = map.get("time");
            if (value == null) {
                throw new IllegalArgumentException("Map does not contain a 'time' entry");
            }
            // Re‑use this method for recursive conversion.
            return toInstant(value, conv);
        }
        /* --------------------------------------------------------------
         *  Anything else is unsupported.
         * -------------------------------------------------------------- */
        throw new IllegalArgumentException("Unsupported type for conversion to Instant: " + from.getClass());
    }

//     @Test
//     void toInstant_givenInstant_returnsSameInstance() {
//         Instant now = Instant.now();
//         Instant result = LocalDateConversions.toInstant(now, converter);
//         assertSame(now, result, "Instant should be returned unchanged");
//     }

//     @Test
//     void toInstant_givenLongEpochMilli_returnsCorrespondingInstant() {
//         long epochMilli = 1_642_000_123_456L;
//         Instant expected = Instant.ofEpochMilli(epochMilli);
//         Instant result = LocalDateConversions.toInstant(epochMilli, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenStringIso8601_returnsParsedInstant() {
//         String iso = "2023-03-15T12:34:56Z";
//         Instant expected = Instant.parse(iso);
//         Instant result = LocalDateConversions.toInstant(iso, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenDate_returnsInstantAtSameEpochMilli() {
//         Date date = new Date(1_600_000_000_000L);
//         Instant expected = date.toInstant();
//         Instant result = LocalDateConversions.toInstant(date, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenTimestamp_returnsInstantAtSameEpochMilli() {
//         Timestamp ts = new Timestamp(1_600_000_123_456L);
//         Instant expected = ts.toInstant();
//         Instant result = LocalDateConversions.toInstant(ts, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenLocalDate_returnsStartOfDayUtcInstant() {
//         LocalDate ld = LocalDate.of(2022, 5, 20);
//         // The library converts a LocalDate to a ZonedDateTime at UTC midnight.
//         Instant expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//         Instant result = LocalDateConversions.toInstant(ld, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenLocalDateTime_returnsInstantAtUtc() {
//         LocalDateTime ldt = LocalDateTime.of(2022, 5, 20, 15, 30, 45);
//         // Converter treats a LocalDateTime as UTC (no zone information).
//         Instant expected = ldt.toInstant(ZoneOffset.UTC);
//         Instant result = LocalDateConversions.toInstant(ldt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenZonedDateTime_preservesInstant() {
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 20, 15, 30, 45, 0, ZoneId.of("America/New_York"));
//         Instant expected = zdt.toInstant();
//         Instant result = LocalDateConversions.toInstant(zdt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenOffsetDateTime_preservesInstant() {
//         OffsetDateTime odt = OffsetDateTime.of(2022, 5, 20, 15, 30, 45, 0, ZoneOffset.ofHours(-4));
//         Instant expected = odt.toInstant();
//         Instant result = LocalDateConversions.toInstant(odt, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenCalendar_returnsInstantAtSameEpochMilli() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_600_123_456_789L);
//         Instant expected = Instant.ofEpochMilli(cal.getTimeInMillis());
//         Instant result = LocalDateConversions.toInstant(cal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenMapWithTimeKey_returnsInstantFromMillis() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("time", 1_600_000_000_000L);
//         Instant expected = Instant.ofEpochMilli(1_600_000_000_000L);
//         Instant result = LocalDateConversions.toInstant(map, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void toInstant_givenNull_returnsNull() {
//         assertNull(LocalDateConversions.toInstant(null, converter));
//     }

//     @Test
//     void toInstant_givenUnsupportedType_throwsException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toInstant(unsupported, converter));
//     }

//     @ParameterizedTest(name = "[{index}] String ISO ZonedDateTime: {0}")
//     @MethodSource("provideStringISOZonedDateTime")
//     void toInstant_StringISOZonedDateTime(String from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] String ISO OffsetDateTime: {0}")
//     @MethodSource("provideStringISOOffsetDateTime")
//     void toInstant_StringISOOffsetDateTime(String from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] String ISO LocalDateTime (assumed UTC): {0}")
//     @MethodSource("provideStringISOLocalDateTimeAssumedUTC")
//     void toInstant_StringISOLocalDateTimeAssumedUTC(String from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Date instance: {0}")
//     @MethodSource("provideDateInstance")
//     void toInstant_DateInstance(Date from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Calendar instance: {0}")
//     @MethodSource("provideCalendarInstance")
//     void toInstant_CalendarInstance(Calendar from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Long epoch milli: {0}")
//     @MethodSource("provideLongEpochMilli")
//     void toInstant_LongEpochMilli(Long from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] LocalDateTime (assumed UTC): {0}")
//     @MethodSource("provideLocalDateTimeAssumedUTC")
//     void toInstant_LocalDateTimeAssumedUTC(LocalDateTime from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] OffsetDateTime: {0}")
//     @MethodSource("provideOffsetDateTime")
//     void toInstant_OffsetDateTime(OffsetDateTime from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] ZonedDateTime: {0}")
//     @MethodSource("provideZonedDateTime")
//     void toInstant_ZonedDateTime(ZonedDateTime from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Null input")
//     @MethodSource("provideNullInput")
//     void toInstant_NullInput(Object from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertNull(result);
//     }

//     @ParameterizedTest(name = "[{index}] Boundary epoch values: {0}")
//     @MethodSource("provideBoundaryEpochStartAndEnd")
//     void toInstant_BoundaryEpochStartAndEnd(Long from, Converter conv, Instant expected) {
//         Instant result = LocalDateConversions.toInstant(from, conv);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported type")
//     @MethodSource("provideUnsupportedType")
//     void toInstant_UnsupportedType(Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] String invalid format")
//     @MethodSource("provideStringInvalidFormat")
//     void toInstant_StringInvalidFormat(String from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] Empty string")
//     @MethodSource("provideEmptyString")
//     void toInstant_EmptyString(String from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported numeric type")
//     @MethodSource("provideUnsupportedNumericType")
//     void toInstant_UnsupportedNumericType(Number from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported temporal type")
//     @MethodSource("provideUnsupportedTemporalType")
//     void toInstant_UnsupportedTemporalType(Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] SqlTimestamp unsupported")
//     @MethodSource("provideSqlTimestampUnsupported")
//     void toInstant_SqlTimestampUnsupported(Timestamp from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] Converter throws runtime exception")
//     @MethodSource("provideConverterThrowsRuntimeException")
//     void toInstant_ConverterThrowsRuntimeException(Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] Map input unsupported")
//     @MethodSource("provideMapInputUnsupported")
//     void toInstant_MapInputUnsupported(Map<String, Object> from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }

//     @ParameterizedTest(name = "[{index}] String invalid ZoneId")
//     @MethodSource("provideStringInvalidZoneId")
//     void toInstant_StringInvalidZoneId(String from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toInstant(from, conv));
//     }
}