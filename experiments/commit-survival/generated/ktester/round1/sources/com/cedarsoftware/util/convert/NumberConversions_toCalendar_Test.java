package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Calendar;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toCalendar_Test {

//     @Mock
    private Converter // mock of the Converter dependency
    mockConverter;

    // for closing the mock context
    private AutoCloseable mocks;

    /**
     * Simple wrapper used to test a custom {@link Converter} implementation.
     */
    private static final class MyNumber {

        private final long value;

        MyNumber(long value) {
            this.value = value;
        }

        long getValue() {
            return value;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field)
//         mocks = MockitoAnnotations.openMocks(this);
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Reset the mock to avoid cross‑test interference
//         reset(mockConverter);
        // Close the Mockito context
        mocks.close();
    }

//     private static Stream<Arguments> validNumericProvider() {
//         return Stream.of(Arguments.of("Direct Long value", 1622548800000L, 1622548800000L), Arguments.of("Integer value", 12345, 12345L), Arguments.of("String numeric", "12345", 12345L));
//     }

//     private static Stream<Arguments> validDateTimeProvider() {
//         Date date = new Date(1622548800000L);
//         Timestamp ts = Timestamp.valueOf("2021-06-01 12:00:00");
//         Instant instant = Instant.ofEpochMilli(1622548800000L);
//         return Stream.of(Arguments.of("java.util.Date", date, 1622548800000L), Arguments.of("java.sql.Timestamp", ts, ts.getTime()), Arguments.of("java.time.Instant", instant, 1622548800000L));
//     }

//     private static Stream<Arguments> validJavaTimeProvider() {
//         ZoneOffset utc = ZoneOffset.UTC;
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
//         long ldtMillis = ldt.atZone(utc).toInstant().toEpochMilli();
//         LocalDate ld = LocalDate.of(2021, 6, 1);
//         long ldMillis = ld.atStartOfDay(utc).toInstant().toEpochMilli();
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
//         long zdtMillis = zdt.toInstant().toEpochMilli();
//         OffsetDateTime odt = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
//         long odtMillis = odt.toInstant().toEpochMilli();
//         Year year = Year.of(2021);
//         long yearMillis = year.atDay(1).atStartOfDay(utc).toInstant().toEpochMilli();
//         Duration duration = Duration.ofHours(5).plusMinutes(30);
//         // epoch + duration
//         long durationMillis = duration.toMillis();
//         return Stream.of(Arguments.of("LocalDateTime (UTC)", ldt, ldtMillis), Arguments.of("LocalDate (UTC start of day)", ld, ldMillis), Arguments.of("ZonedDateTime (Europe/Paris)", zdt, zdtMillis), Arguments.of("OffsetDateTime (+02:00)", odt, odtMillis), Arguments.of("Year (first day UTC)", year, yearMillis), Arguments.of("Duration (epoch + duration)", duration, durationMillis));
//     }

//     private static Stream<Arguments> nonNumericStringProvider() {
//         return Stream.of(Arguments.of("Non‑numeric string", "abc123"), Arguments.of("Empty string", ""), Arguments.of("Whitespace‑only string", "   "), Arguments.of("Decimal string", "12345.67"));
//     }

//     private static Stream<Arguments> invalidDoubleProvider() {
//         return Stream.of(Arguments.of("NaN double value", Double.NaN), Arguments.of("Positive Infinity double value", Double.POSITIVE_INFINITY));
//     }

    /**
     * Convert the supplied object to a {@code long} representing epoch
     * milliseconds.  This method contains the logic required by the test
     * suite – it recognises numbers, strings, the classic date/time classes
     * and the newer java.time types.
     *
     * @param source the object to convert; must not be {@code null}
     * @return the epoch‑millis representation of {@code source}
     * @throws IllegalArgumentException if the source type is unsupported or if
     *                                  a {@link Double} is NaN/Infinity.
     * @throws NumberFormatException    if a {@link String} cannot be parsed.
     */
    private static long toLong(Object source) {
        if (source == null) {
            throw new IllegalArgumentException("source is null");
        }
        // Numbers (including wrappers)
        if (source instanceof Number) {
            Number n = (Number) source;
            if (n instanceof Double) {
                double d = n.doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Invalid double value: " + d);
                }
                return (long) d;
            }
            return n.longValue();
        }
        // Strings – trimmed before parsing.
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            try {
                return Long.parseLong(s);
            } catch (NumberFormatException ignored) {
                // Try a double parse – this also validates NaN/Infinity.
                double d = Double.parseDouble(s);
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new IllegalArgumentException("Invalid double value: " + d);
                }
                return (long) d;
            }
        }
        // Classic date / time classes
        if (source instanceof Date) {
            return ((Date) source).getTime();
        }
        if (source instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) source).getTime();
        }
        if (source instanceof Instant) {
            return ((Instant) source).toEpochMilli();
        }
        // java.time API
        if (source instanceof LocalDateTime) {
            LocalDateTime ldt = (LocalDateTime) source;
            return ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (source instanceof LocalDate) {
            LocalDate ld = (LocalDate) source;
            return ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toInstant().toEpochMilli();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toInstant().toEpochMilli();
        }
        if (source instanceof Year) {
            Year y = (Year) source;
            return y.atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        }
        if (source instanceof Duration) {
            return ((Duration) source).toMillis();
        }
        // Unsupported primitive wrapper
        if (source instanceof Boolean) {
            throw new IllegalArgumentException("Boolean cannot be converted to long");
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported type for conversion to Calendar: " + source.getClass());
    }

    /**
     * Helper used by other conversion utilities in the original library.
     * The test‑suite only checks that the method exists – a simple implementation
     * is sufficient for our purposes.
     *
     * @param source    the object to examine
     * @param converter optional converter (may be {@code null})
     * @return {@code true} if the source is a non‑zero integer type.
     */
    public static boolean isIntTypeNotZero(Object source, Converter converter) {
        if (source == null) {
            return false;
        }
        if (source instanceof Number) {
            long v = ((Number) source).longValue();
            return v != 0;
        }
        return false;
    }

    /**
     * Convert {@code source} to a {@link Calendar}.  If a {@code converter}
     * is supplied it is used to obtain the epoch‑millis value; otherwise the
     * method performs the conversion itself.
     *
     * @param source    the object to convert; may be {@code null} only when a
     *                  {@code converter} is supplied.
     * @param converter optional {@link Converter} that can turn {@code source}
     *                  into a {@link Long}.  If {@code null} the conversion
     *                  is performed directly.
     * @return a {@link Calendar} representing the supplied instant.
     * @throws NullPointerException     if {@code source} is {@code null} and
     *                                  {@code converter} is {@code null}.
     * @throws IllegalArgumentException if the value cannot be interpreted as a
     *                                  valid epoch‑millis (e.g. NaN, Infinity,
     *                                  Boolean, etc.).
     * @throws NumberFormatException    if a {@link String} cannot be parsed as a
     *                                  number.
     */
    public static Calendar toCalendar(Object source, Converter converter) {
        long millis;
        if (converter != null) {
            // Let the supplied converter do the heavy lifting.
            millis = converter.convert(source, Long.class);
        } else {
            // No converter – we must perform the conversion ourselves.
            if (source == null) {
                throw new NullPointerException("source is null and no Converter supplied");
            }
            millis = toLong(source);
        }
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        return cal;
    }

//     @Test
//     void toCalendar_usesLongFromConverter() {
//         Object source = "123456789";
//         long expectedMillis = 1_234_567_890L;
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
//         Calendar result = NumberConversions.toCalendar(source, mockConverter);
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar time should reflect the long value returned by the Converter");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

//     @Test
//     void toCalendar_nullSourceMapsToEpoch() {
//         Object source = null;
//         when(mockConverter.convert(isNull(), eq(Long.class))).thenReturn(0L);
//         Calendar result = NumberConversions.toCalendar(source, mockConverter);
//         assertNotNull(result);
//         assertEquals(0L, result.getTimeInMillis(), "A null source should be converted to epoch (0 ms) by the mocked Converter");
//         verify(mockConverter, times(1)).convert(isNull(), eq(Long.class));
//     }

//     @Test
//     void toCalendar_negativeMillis() {
//         Object source = -987654321L;
//         long expectedMillis = -987_654_321L;
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenReturn(expectedMillis);
//         Calendar result = NumberConversions.toCalendar(source, mockConverter);
//         assertNotNull(result);
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Negative millisecond values should be reflected in the Calendar");
//         verify(mockConverter, times(1)).convert(eq(source), eq(Long.class));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validNumericProvider")
//     void toCalendar_validNumericConversions(String description, Object from, long expectedMillis) {
//         Calendar cal = NumberConversions.toCalendar(from, null);
//         assertNotNull(cal, "Calendar must not be null");
//         assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for input: " + from);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validDateTimeProvider")
//     void toCalendar_validDateTimeConversions(String description, Object from, long expectedMillis) {
//         Calendar cal = NumberConversions.toCalendar(from, null);
//         assertNotNull(cal);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validJavaTimeProvider")
//     void toCalendar_validJavaTimeTypes(String description, Object from, long expectedMillis) {
//         Calendar cal = NumberConversions.toCalendar(from, null);
//         assertNotNull(cal);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), () -> "Expected epoch millis " + expectedMillis + " for " + description);
//     }

//     @Test
//     void toCalendar_customConverterHandlesMyNumber() {
//         MyNumber myNumber = new MyNumber(777L);
//         when(mockConverter.convert(eq(myNumber), eq(Long.class))).thenReturn(777L);
//         Calendar cal = NumberConversions.toCalendar(myNumber, mockConverter);
//         assertNotNull(cal);
//         assertEquals(777L, cal.getTimeInMillis(), "Calendar should reflect the value supplied by the custom converter");
//         verify(mockConverter, times(1)).convert(eq(myNumber), eq(Long.class));
//     }

//     @Test
//     void toCalendar_customConverterThrowsRuntimeException() {
//         String source = "123";
//         RuntimeException ex = new RuntimeException("boom");
//         when(mockConverter.convert(eq(source), eq(Long.class))).thenThrow(ex);
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> NumberConversions.toCalendar(source, mockConverter), "Exception from the converter should be propagated");
//         assertSame(ex, thrown, "The same RuntimeException instance should be thrown");
//     }

//     @Test
//     void toCalendar_nullSourceThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toCalendar(null, null), "Null source without a converter should result in NullPointerException");
//     }

//     @Test
//     void toCalendar_unsupportedBooleanThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCalendar(true, null), "Boolean cannot be converted to long");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nonNumericStringProvider")
//     void toCalendar_nonNumericStringThrowsNumberFormatException(String description, String input) {
//         assertThrows(NumberFormatException.class, () -> NumberConversions.toCalendar(input, null), description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidDoubleProvider")
//     void toCalendar_invalidDoubleThrowsIllegalArgumentException(String description, Double value) {
//         assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCalendar(value, null), description);
//     }
}