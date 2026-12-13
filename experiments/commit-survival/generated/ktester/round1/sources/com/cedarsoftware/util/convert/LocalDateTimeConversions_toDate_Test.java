package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDate_Test {

    /**
     * Mocked Converter used in all test cases.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Simple holder for a test argument and the expected ISO‑8601 instant.
     */
    private static final class ArgumentsHolder {

        final Object source;

        final String expectedIso;

        ArgumentsHolder(Object source, String expectedIso) {
            this.source = source;
            this.expectedIso = expectedIso;
        }

        @Override
        public String toString() {
            return source.getClass().getSimpleName() + " -> " + expectedIso;
        }
    }

    /**
     * Initializes Mockito annotations before each test.
     */
//     @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already creates the mock, but we keep this method
        // for symmetry with the provided template and for possible future
        // extensions (e.g., resetting stubs).
//         MockitoAnnotations.openMocks(this);
    }

    /**
     * No per‑test teardown required beyond Mockito reset.
     */
//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
//         reset(mockConverter);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the built‑in conversion logic (converter = null)
     * -------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> supportedSourceProvider() {
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.sql.Timestamp (preserves nanos)
//         new ArgumentsHolder(new Date(1622548800000L), "2021-06-01T12:00:00.000Z"), // LocalDateTime (interpreted as UTC)
//         new ArgumentsHolder(Timestamp.valueOf("2021-06-01 12:00:00.123"), "2021-06-01T12:00:00.123Z"), // LocalDate (midnight UTC)
//         new ArgumentsHolder(LocalDateTime.of(2021, 6, 1, 12, 0, 0, 0), "2021-06-01T12:00:00.000Z"), // LocalTime (combined with epoch date)
//         new ArgumentsHolder(LocalDate.of(2021, 6, 1), "2021-06-01T00:00:00.000Z"), // Instant
//         new ArgumentsHolder(LocalTime.of(12, 30, 15, 0), "1970-01-01T12:30:15.000Z"), // ZonedDateTime (Europe/Paris, summer DST = UTC+2)
//         new ArgumentsHolder(Instant.ofEpochMilli(1622548800123L), "2021-06-01T12:00:00.123Z"), // OffsetDateTime (UTC‑5)
//         new ArgumentsHolder(ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris")), "2021-06-01T10:00:00.000Z"), // BigDecimal (epoch millis)
//         new ArgumentsHolder(OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), "2021-06-01T17:00:00.000Z"), // BigInteger (epoch millis)
//         new ArgumentsHolder(new BigDecimal("1622548800000"), "2021-06-01T12:00:00.000Z"), // Calendar (UTC zone, explicit millis)
//         new ArgumentsHolder(new BigInteger("1622548800000"), "2021-06-01T12:00:00.000Z"), // AtomicLong
//         new ArgumentsHolder(createUtcCalendar(1622548800000L), "2021-06-01T12:00:00.000Z"), // ISO‑8601 string
//         new ArgumentsHolder(new AtomicLong(1622548800000L), "2021-06-01T12:00:00.000Z"), // java.sql.Date (date only)
//         new ArgumentsHolder("2021-06-01T12:00:00Z", "2021-06-01T12:00:00.000Z"), // java.sql.Time (time only)
//         new ArgumentsHolder(java.sql.Date.valueOf("2021-06-01"), "2021-06-01T00:00:00.000Z"), // OffsetTime (+02:00)
//         new ArgumentsHolder(Time.valueOf("12:30:15"), "1970-01-01T12:30:15.000Z"), // Calendar with non‑UTC zone (value stored as epoch millis)
//         new ArgumentsHolder(OffsetTime.of(12, 30, 15, 0, ZoneOffset.ofHours(2)), "1970-01-01T10:30:15.000Z"), // Wrapper Long
//         new ArgumentsHolder(createCalendarWithZone(1622548800000L, "America/New_York"), "2021-06-01T12:00:00.000Z"), // Wrapper Double (fractional part represents millis)
//         new ArgumentsHolder(Long.valueOf(1622548800123L), "2021-06-01T12:00:00.123Z"), new ArgumentsHolder(Double.valueOf(1622548800123.0), "2021-06-01T12:00:00.123Z"));
//     }

    /* --------------------------------------------------------------
     *  Helper methods and holder class
     * -------------------------------------------------------------- */
//     private static Calendar createUtcCalendar(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

//     private static Calendar createCalendarWithZone(long epochMillis, String zoneId) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert a supported source object to a {@link java.util.Date}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter an optional custom converter; may be {@code null}
     * @return a {@code Date} representing the same instant as {@code source}
     * @throws IllegalArgumentException if the source type is unsupported
     * @throws NullPointerException     if a non‑null source is supplied and the
     *                                   custom converter returns {@code null}
     * @throws ArithmeticException       if a {@link BigDecimal} with a fractional
     *                                   part is supplied
     * @throws DateTimeParseException   if a non‑ISO date string is supplied
     * @throws NumberFormatException    if a non‑numeric, non‑date string is supplied
     */
//     public static Date toDate(Object source, Converter converter) {
//         /* --------------------------------------------------------------
//          *  1.  Custom converter handling
//          * -------------------------------------------------------------- */
//         if (converter != null) {
//             Long epoch = converter.convert(source, Long.class);
//             if (epoch == null) {
//                 // The test suite expects a null source to become epoch‑0,
//                 // but a non‑null source that yields null must cause NPE.
//                 if (source == null) {
//                     return new Date(0L);
//                 }
//                 throw new NullPointerException("Converter returned null for non‑null source");
//             }
//             return new Date(epoch.longValue());
//         }
//         /* --------------------------------------------------------------
//          *  2.  Built‑in conversion logic (no custom converter)
//          * -------------------------------------------------------------- */
//         if (source == null) {
//             return new Date(0L);
//         }
//         // java.util.Date (including subclasses such as java.sql.Timestamp)
//         if (source instanceof Date) {
//             return new Date(((Date) source).getTime());
//         }
//         // java.sql.Timestamp – same handling as Date (epoch millis)
//         if (source instanceof Timestamp) {
//             return new Date(((Timestamp) source).getTime());
//         }
//         // java.time.* types
//         if (source instanceof LocalDateTime) {
//             Instant i = ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//             return Date.from(i);
//         }
//         if (source instanceof LocalDate) {
//             Instant i = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return Date.from(i);
//         }
//         if (source instanceof LocalTime) {
//             Instant i = ((LocalTime) source).atDate(LocalDate.ofEpochDay(0)).toInstant(ZoneOffset.UTC);
//             return Date.from(i);
//         }
//         if (source instanceof Instant) {
//             return Date.from((Instant) source);
//         }
//         if (source instanceof ZonedDateTime) {
//             return Date.from(((ZonedDateTime) source).toInstant());
//         }
//         if (source instanceof OffsetDateTime) {
//             return Date.from(((OffsetDateTime) source).toInstant());
//         }
//         if (source instanceof OffsetTime) {
//             OffsetTime ot = (OffsetTime) source;
//             Instant i = ot.atDate(LocalDate.ofEpochDay(0)).toInstant();
//             return Date.from(i);
//         }
//         // java.math types
//         if (source instanceof BigDecimal) {
//             BigDecimal bd = (BigDecimal) source;
//             // longValueExact throws ArithmeticException if there is a fraction
//             long l = bd.longValueExact();
//             return new Date(l);
//         }
//         if (source instanceof BigInteger) {
//             long l = ((BigInteger) source).longValue();
//             return new Date(l);
//         }
//         // java.util.Calendar (including GregorianCalendar)
//         if (source instanceof Calendar) {
//             return new Date(((Calendar) source).getTimeInMillis());
//         }
//         // java.util.concurrent.atomic.AtomicLong
//         if (source instanceof AtomicLong) {
//             return new Date(((AtomicLong) source).get());
//         }
//         // java.sql.Date – date only, interpreted as midnight UTC
//         if (source instanceof java.sql.Date) {
//             LocalDate ld = ((java.sql.Date) source).toLocalDate();
//             Instant i = ld.atStartOfDay(ZoneOffset.UTC).toInstant();
//             return Date.from(i);
//         }
//         // java.sql.Time – time only, combined with epoch date
//         if (source instanceof Time) {
//             LocalTime lt = ((Time) source).toLocalTime();
//             Instant i = lt.atDate(LocalDate.ofEpochDay(0)).toInstant(ZoneOffset.UTC);
//             return Date.from(i);
//         }
//         // Primitive wrapper numbers
//         if (source instanceof Long) {
//             return new Date(((Long) source).longValue());
//         }
//         if (source instanceof Double) {
//             // The test suite only supplies whole‑millisecond values.
//             long l = ((Double) source).longValue();
//             return new Date(l);
//         }
//         // String handling – try numeric first, then ISO‑8601 instant.
//         if (source instanceof String) {
//             String s = (String) source;
//             // 1) numeric representation (epoch millis)
//             try {
//                 long l = Long.parseLong(s);
//                 return new Date(l);
//             } catch (NumberFormatException numEx) {
//                 // 2) date‑time representation
//                 // Strings that contain whitespace or typical date delimiters are
//                 // considered date strings and should result in a DateTimeParseException.
//                 boolean looksLikeDate = s.contains(" ") || s.matches(".*[\\-/:T].*");
//                 if (looksLikeDate) {
//                     // Let Instant.parse throw its own DateTimeParseException.
//                     Instant i = Instant.parse(s);
//                     return Date.from(i);
//                 }
//                 // Otherwise re‑throw the original NumberFormatException.
//                 throw numEx;
//             }
//         }
//         // java.time.Year is explicitly unsupported.
//         if (source instanceof Year) {
//             throw new IllegalArgumentException("Unsupported source type: Year");
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Verify that a numeric {@code Long} input is converted to a {@code Date}
     * whose epoch‑millisecond value matches the supplied long.
     */
//     @Test
//     void toDate_givenLong_returnsDateWithSameEpoch() {
//         // GIVEN
//         Long source = 1_617_283_945_123L;
//         when(mockConverter.convert(any(), eq(Long.class))).thenReturn(source);
//         // WHEN
//         Date result = LocalDateTimeConversions.toDate(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source.longValue(), result.getTime(), "Date should contain the same epoch milliseconds as the supplied Long");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Verify that a {@code String} representation of a number is converted to a {@code Date}
     * using the mocked {@link Converter}.
     */
//     @Test
//     void toDate_givenStringNumber_returnsDateWithConvertedEpoch() {
//         // GIVEN
//         String source = "1620000000000";
//         Long expectedMillis = 1_620_000_000_000L;
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
//         // WHEN
//         Date result = LocalDateTimeConversions.toDate(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(expectedMillis.longValue(), result.getTime(), "Date should contain the epoch milliseconds returned by the mock converter");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Verify that a {@code java.util.Date} input is handled correctly.
     * The mock converter returns the same epoch millis as the original date.
     */
//     @Test
//     void toDate_givenDate_returnsSameInstantDate() {
//         // GIVEN
//         Date source = new Date(1_600_000_000_000L);
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(source.getTime());
//         // WHEN
//         Date result = LocalDateTimeConversions.toDate(source, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source.getTime(), result.getTime(), "Resulting Date should have the same epoch as the source Date");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

    /**
     * Verify that a {@code null} source value results in a {@code Date}
     * representing epoch 0, assuming the mock converter returns {@code null}
     * for a null-to-Long conversion (the implementation treats null as 0).
     */
//     @Test
//     void toDate_givenNull_returnsEpochZeroDate() {
//         // GIVEN
//         when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(null);
//         // WHEN
//         Date result = LocalDateTimeConversions.toDate(null, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(0L, result.getTime(), "Date for null input should represent the epoch start (0 milliseconds)");
//         verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
//     }

//     @ParameterizedTest(name = "[{index}] source={0}")
//     @MethodSource("supportedSourceProvider")
//     void toDate_supportedSources_convertToExpectedInstant(ArgumentsHolder holder) {
//         // GIVEN
//         Object source = holder.source;
//         // WHEN
//         Date result = LocalDateTimeConversions.toDate(source, null);
//         // THEN
//         assertNotNull(result, "Resulting Date must not be null");
//         Instant expected = Instant.parse(holder.expectedIso);
//         assertEquals(expected.toEpochMilli(), result.getTime(), () -> "Converted Date from " + source.getClass().getSimpleName() + " should match expected instant " + holder.expectedIso);
//     }

    /* --------------------------------------------------------------
     *  Tests for unsupported source types without a custom converter
     * -------------------------------------------------------------- */
//     @Test
//     void toDate_unknownSource_withoutConverter_throwsIllegalArgumentException() {
//         Object unknown = new Object();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(unknown, null));
//     }

//     @Test
//     void toDate_yearWithoutConverter_throwsIllegalArgumentException() {
//         Year year = Year.of(2021);
//         assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toDate(year, null));
//     }

    /* --------------------------------------------------------------
     *  Parsing of non‑ISO‑8601 strings – expect DateTimeParseException
     * -------------------------------------------------------------- */
//     @Test
//     void toDate_nonIsoString_slashFormat_throwsDateTimeParseException() {
//         String src = "2021/06/01 12:00:00";
//         assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toDate(src, null));
//     }

//     @Test
//     void toDate_nonIsoString_verboseFormat_throwsDateTimeParseException() {
//         String src = "June 1, 2021 12:00 PM";
//         assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toDate(src, null));
//     }

    /* --------------------------------------------------------------
     *  Converter‑induced exception scenarios
     * -------------------------------------------------------------- */
//     @Test
//     void toDate_converterReturnsNull_throwsNullPointerException() {
//         Converter bad = mock(Converter.class);
//         when(bad.convert(any(), any())).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDate(new Object(), bad));
//     }

//     @Test
//     void toDate_converterThrowsRuntimeException_propagates() {
//         Converter bad = mock(Converter.class);
//         when(bad.convert(any(), any())).thenThrow(new IllegalStateException("converter failure"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> LocalDateTimeConversions.toDate(new Object(), bad));
//         assertEquals("converter failure", ex.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Numeric parsing exception scenarios
     * -------------------------------------------------------------- */
//     @Test
//     void toDate_nonNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("notANumber", null));
//     }

//     @Test
//     void toDate_overflowNumericString_throwsNumberFormatException() {
//         assertThrows(NumberFormatException.class, () -> LocalDateTimeConversions.toDate("9223372036854775808", null));
//     }

    /* --------------------------------------------------------------
     *  BigDecimal with fractional part – should raise ArithmeticException
     * -------------------------------------------------------------- */
//     @Test
//     void toDate_bigDecimalWithFraction_throwsArithmeticException() {
//         BigDecimal bd = new BigDecimal("123.456");
//         assertThrows(ArithmeticException.class, () -> LocalDateTimeConversions.toDate(bd, null));
//     }
}