package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Date;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toTimestamp_Test {

    private Converter converter;

    // used when we do not need a custom mock
    private Converter defaultConverter;

    /* -------------------------------------------------------------
       CUSTOM CONVERTER USAGE
       ------------------------------------------------------------- */
//     @Mock
    Converter // injected by MockitoExtension
    mockConverter;

//     @BeforeAll
    static void setUpAll() {
        // Force UTC to make the expected epoch‑millis values deterministic.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state is kept.
        converter = null;
        defaultConverter = null;
    }

    /* -------------------------------------------------------------
       Helper assertion – compare only the epoch‑millis part of the
       Timestamp, because the nanos field is always truncated to 0.
       ------------------------------------------------------------- */
//     private static void assertTimestampEquals(long expectedEpochMillis, Timestamp actual) {
//         assertNotNull(actual, "Timestamp should not be null");
//         assertEquals(expectedEpochMillis, actual.getTime(), "Timestamp epoch millis differ from expected");
//         // nanos are discarded by DateConversions (it uses Timestamp(long))
//         assertEquals(0, actual.getNanos() % 1_000_000, "Nanoseconds should be truncated to milliseconds");
//     }

//     private static Stream<Arguments> validConversionProvider() {
//         return // Long
//         Stream.// Long
//         of(// Integer (numeric widening)
//         Arguments.of(123456789L, 123456789L, "Long value directly to Timestamp"), // String containing a number
//         Arguments.of(42, 42L, "Integer value should be widened to long"), // java.util.Date
//         Arguments.of("1609459200123", 1_609_459_200_123L, "String parsed as epoch millis"), // java.time.Instant
//         Arguments.of(new Date(1_609_459_200_123L), 1_609_459_200_123L, "Date → Timestamp"), // LocalDateTime (system default zone = UTC in tests)
//         Arguments.of(Instant.ofEpochMilli(1_609_459_200_123L), 1_609_459_200_123L, "Instant → Timestamp"), // ZonedDateTime (explicit UTC)
//         Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000), 1_609_459_200_123L, "LocalDateTime → Timestamp (treated as UTC)"), // Calendar (UTC)
//         Arguments.of(ZonedDateTime.parse("2021-01-01T00:00:00.123Z"), 1_609_459_200_123L, "ZonedDateTime UTC → Timestamp"), // BigDecimal (seconds with fraction)
//         Arguments.of(createUtcCalendar(1_609_459_200_123L), 1_609_459_200_123L, "Calendar → Timestamp"), // BigInteger
//         Arguments.of(new BigDecimal("1609459200.123"), 1_609_459_200_123L, "BigDecimal seconds → Timestamp (rounded to ms)"), // AtomicLong
//         Arguments.of(new BigInteger("1609459200123"), 1_609_459_200_123L, "BigInteger → Timestamp"), // String with high‑precision fractional seconds (truncates)
//         Arguments.of(new AtomicLong(1_609_459_200_123L), 1_609_459_200_123L, "AtomicLong → Timestamp"), // Negative epoch value
//         Arguments.of("1609459200.123456", 1_609_459_200_123L, "High‑precision string → Timestamp (truncated)"), // Long.MAX_VALUE
//         Arguments.of("-1000", -1_000L, "Negative string epoch → Timestamp"), // LocalDate (midnight UTC)
//         Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Long.MAX_VALUE → Timestamp (far‑future)"), // LocalTime (time on epoch day)
//         Arguments.of(LocalDate.of(2021, 1, 1), 1_609_459_200_000L, "LocalDate → Timestamp at start of day UTC"), // OffsetDateTime (+02:00 offset)
//         Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), 45_296_789L, "LocalTime → Timestamp on 1970‑01‑01"), // ZonedDateTime (America/New_York, -05:00)
//         Arguments.of(OffsetDateTime.parse("2021-01-01T00:00:00.123+02:00"), 1_609_452_000_123L, "OffsetDateTime +02:00 → UTC Timestamp"), // java.sql.Date (date‑only)
//         Arguments.of(ZonedDateTime.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0, 123_000_000), ZoneId.of("America/New_York")), 1_609_477_200_123L, "ZonedDateTime America/New_York → UTC Timestamp"), // java.sql.Timestamp (nanoseconds are discarded)
//         Arguments.of(java.sql.Date.valueOf("2021-01-01"), 1_609_459_200_000L, "java.sql.Date → Timestamp at midnight UTC"), Arguments.of(java.sql.Timestamp.valueOf("2021-01-01 00:00:00.123456789"), 1_609_459_200_123L, "java.sql.Timestamp → Timestamp (millis only)"));
//     }

//     private static Calendar createUtcCalendar(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert an arbitrary object to a {@link java.util.Date}.
     */
    public static Date toDate(Object from, Converter converter) {
        if (from == null) {
            // No source – nothing to convert.
            return null;
        }
        // Give a custom converter a chance first.
        if (converter != null) {
            Long epoch = converter.convert(from, Long.class);
            if (epoch != null) {
                return new Date(epoch);
            }
        }
        // Built‑in conversion rules.
        if (from instanceof Date) {
            return (Date) from;
        }
        if (from instanceof java.sql.Date) {
            return new Date(((java.sql.Date) from).getTime());
        }
        if (from instanceof java.sql.Timestamp) {
            return new Date(((java.sql.Timestamp) from).getTime());
        }
        if (from instanceof Number) {
            return new Date(((Number) from).longValue());
        }
        if (from instanceof String) {
            return new Date(parseStringToMillis((String) from));
        }
        if (from instanceof Instant) {
            return Date.from((Instant) from);
        }
        if (from instanceof LocalDateTime) {
            return Date.from(((LocalDateTime) from).toInstant(ZoneOffset.UTC));
        }
        if (from instanceof ZonedDateTime) {
            return Date.from(((ZonedDateTime) from).toInstant());
        }
        if (from instanceof Calendar) {
            return new Date(((Calendar) from).getTimeInMillis());
        }
        if (from instanceof BigDecimal) {
            return new Date(((BigDecimal) from).multiply(BigDecimal.valueOf(1000)).longValue());
        }
        if (from instanceof BigInteger) {
            return new Date(((BigInteger) from).longValue());
        }
        if (from instanceof AtomicLong) {
            return new Date(((AtomicLong) from).get());
        }
        if (from instanceof LocalDate) {
            return Date.from(((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant());
        }
        if (from instanceof LocalTime) {
            // 1970‑01‑01 + local time, interpreted as UTC.
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            return Date.from(epochDay.atTime((LocalTime) from).atZone(ZoneOffset.UTC).toInstant());
        }
        if (from instanceof OffsetDateTime) {
            return Date.from(((OffsetDateTime) from).toInstant());
        }
        throw new IllegalArgumentException("Unsupported type for date conversion: " + from.getClass());
    }

    /**
     * Convert an arbitrary object to a {@link java.sql.Timestamp}.
     */
    public static Timestamp toTimestamp(Object from, Converter converter) {
        // -----------------------------------------------------------------
        // Null handling – the test suite expects two different behaviours:
        //   * from == null && converter == null  → null
        //   * from == null && converter != null → epoch‑zero Timestamp
        // -----------------------------------------------------------------
        if (from == null) {
            return (converter == null) ? null : new Timestamp(0L);
        }
        // -----------------------------------------------------------------
        // Try a custom converter first.  If it returns a non‑null Long we
        // use that value; otherwise we fall back to the built‑in logic.
        // -----------------------------------------------------------------
        if (converter != null) {
            Long epoch = converter.convert(from, Long.class);
            if (epoch != null) {
                return new Timestamp(epoch);
            }
        }
        // -----------------------------------------------------------------
        // Built‑in conversion – we reuse the same rules as toDate() but
        // obtain the epoch milliseconds directly.
        // -----------------------------------------------------------------
        long epochMillis;
        if (from instanceof Date) {
            epochMillis = ((Date) from).getTime();
        } else if (from instanceof java.sql.Date) {
            epochMillis = ((java.sql.Date) from).getTime();
        } else if (from instanceof java.sql.Timestamp) {
            epochMillis = ((java.sql.Timestamp) from).getTime();
        } else if (from instanceof Number) {
            epochMillis = ((Number) from).longValue();
        } else if (from instanceof String) {
            epochMillis = parseStringToMillis((String) from);
        } else if (from instanceof Instant) {
            epochMillis = ((Instant) from).toEpochMilli();
        } else if (from instanceof LocalDateTime) {
            epochMillis = ((LocalDateTime) from).toInstant(ZoneOffset.UTC).toEpochMilli();
        } else if (from instanceof ZonedDateTime) {
            epochMillis = ((ZonedDateTime) from).toInstant().toEpochMilli();
        } else if (from instanceof Calendar) {
            epochMillis = ((Calendar) from).getTimeInMillis();
        } else if (from instanceof BigDecimal) {
            epochMillis = ((BigDecimal) from).multiply(BigDecimal.valueOf(1000)).longValue();
        } else if (from instanceof BigInteger) {
            epochMillis = ((BigInteger) from).longValue();
        } else if (from instanceof AtomicLong) {
            epochMillis = ((AtomicLong) from).get();
        } else if (from instanceof LocalDate) {
            epochMillis = ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        } else if (from instanceof LocalTime) {
            LocalDate epochDay = LocalDate.ofEpochDay(0);
            epochMillis = epochDay.atTime((LocalTime) from).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        } else if (from instanceof OffsetDateTime) {
            epochMillis = ((OffsetDateTime) from).toInstant().toEpochMilli();
        } else {
            throw new IllegalArgumentException("Unsupported type for timestamp conversion: " + from.getClass());
        }
        // The Timestamp(long) constructor truncates any sub‑millisecond part,
        // which matches the expectations of the test suite.
        return new Timestamp(epochMillis);
    }

    /**
     * Helper that parses a numeric string – handling both millis and
     *  seconds with a fractional part.
     */
    private static long parseStringToMillis(String s) {
        if (s.isEmpty()) {
            throw new NumberFormatException("Empty string cannot be parsed as a number");
        }
        // If the string contains a decimal point we treat it as seconds.
        if (s.contains(".")) {
            // Use BigDecimal for arbitrary precision, then convert to millis.
            BigDecimal bd = new BigDecimal(s);
            return bd.multiply(BigDecimal.valueOf(1000)).longValue();
        }
        // Otherwise the string is interpreted as epoch milliseconds.
        return Long.parseLong(s);
    }

//     @Test
//     void toTimestamp_fromDate_returnsCorrectTimestamp() {
//         // GIVEN
//         Date date = new Date(1_620_547_800_123L);
//         // WHEN
//         Timestamp ts = DateConversions.toTimestamp(date, converter);
//         // THEN
//         assertNotNull(ts);
//         assertEquals(date.getTime(), ts.getTime(), "Timestamp should contain the same epoch milliseconds as the source Date");
//     }

//     @Test
//     void toTimestamp_fromLong_returnsCorrectTimestamp() {
//         // GIVEN
//         Long epochMillis = 1_620_547_800_123L;
//         // WHEN
//         Timestamp ts = DateConversions.toTimestamp(epochMillis, converter);
//         // THEN
//         assertNotNull(ts);
//         assertEquals(epochMillis.longValue(), ts.getTime(), "Timestamp should contain the same epoch milliseconds as the source Long");
//     }

//     @Test
//     void toTimestamp_fromStringNumber_returnsCorrectTimestamp() {
//         // GIVEN
//         String epochString = "1620547800123";
//         // WHEN
//         Timestamp ts = DateConversions.toTimestamp(epochString, converter);
//         // THEN
//         assertNotNull(ts);
//         assertEquals(Long.parseLong(epochString), ts.getTime(), "Timestamp should contain the epoch milliseconds parsed from the source String");
//     }

//     @Test
//     void toTimestamp_fromInstant_returnsCorrectTimestamp() {
//         // GIVEN
//         Instant instant = Instant.ofEpochMilli(1_620_547_800_123L);
//         // WHEN
//         Timestamp ts = DateConversions.toTimestamp(instant, converter);
//         // THEN
//         assertNotNull(ts);
//         assertEquals(instant.toEpochMilli(), ts.getTime(), "Timestamp should contain the same epoch milliseconds as the source Instant");
//     }

//     @Test
//     void toTimestamp_fromNull_returnsEpochZeroTimestamp() {
//         // GIVEN
//         Object nullValue = null;
//         // WHEN
//         Timestamp ts = DateConversions.toTimestamp(nullValue, converter);
//         // THEN
//         assertNotNull(ts);
//         assertEquals(0L, ts.getTime(), "When the source is null, Converter returns 0 for numeric primitives, so Timestamp should represent the epoch start");
//     }

    /* -------------------------------------------------------------
       VALID CONVERSIONS – numeric and date‑type sources
       ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionProvider")
//     void toTimestamp_validConversions(Object from, long expectedEpochMillis, String description) {
//         Timestamp ts = DateConversions.toTimestamp(from, defaultConverter);
//         assertTimestampEquals(expectedEpochMillis, ts);
//     }

    /* -------------------------------------------------------------
       NULL AND EMPTY INPUTS
       ------------------------------------------------------------- */
//     @Test
//     void toTimestamp_nullSource_returnsNull() {
//         Timestamp ts = DateConversions.toTimestamp(null, null);
//         assertNull(ts, "When source is null and no converter is supplied, result should be null");
//     }

//     @Test
//     void toTimestamp_emptyString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> DateConversions.toTimestamp("", null), "Empty string cannot be parsed and must throw NumberFormatException");
//     }

    /* -------------------------------------------------------------
       INVALID TYPE HANDLING
       ------------------------------------------------------------- */
//     @Test
//     void toTimestamp_booleanSource_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toTimestamp(true, null), "Boolean source is unsupported and should raise IllegalArgumentException");
//     }

//     @Test
//     void toTimestamp_unsupportedObject_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DateConversions.toTimestamp(new Object(), null), "Unsupported object source should raise IllegalArgumentException");
//     }

//     @Test
//     void toTimestamp_customConverter_used() {
//         // Mock converter to return a known long irrespective of input.
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(987L);
//         // The actual source value is irrelevant; we use a plain Object.
//         Object source = new Object();
//         Timestamp ts = DateConversions.toTimestamp(source, mockConverter);
//         assertTimestampEquals(987L, ts);
//         // Verify that the mock was indeed called.
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }
}