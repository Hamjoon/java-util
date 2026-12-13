package com.cedarsoftware.util.convert;

import java.util.Calendar;
import java.math.BigInteger;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * Mocked {@link Converter} – the real implementation is not needed for these tests.
     */
    private Converter mockConverter;

    /**
     * Mocked static methods of {@link CalendarConversions}.
     */
//     private MockedStatic<CalendarConversions> calendarConversionsMock;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference.
//         mockConverter = mock(Converter.class);
        // Mock static calls on CalendarConversions.
//         calendarConversionsMock = Mockito.mockStatic(CalendarConversions.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock; otherwise it leaks into other tests.
        calendarConversionsMock.close();
    }

//     private static Stream<Arguments> provideSuccessfulConversions() {
//         return // Long literal
//         Stream.// Long literal
//         of(// Integer (auto‑boxed)
//         Arguments.of(1622548800000L, 1622548800000L), // Numeric String
//         Arguments.of(123_456_789, 123_456_789L), // java.util.Date
//         Arguments.of("1622548800000", 1622548800000L), // java.time.Instant
//         Arguments.of(new Date(1622548800000L), 1622548800000L), // LocalDateTime (treated as UTC)
//         Arguments.of(Instant.ofEpochMilli(1622548800000L), 1622548800000L), // java.sql.Timestamp
//         Arguments.of(LocalDateTime.of(2021, 6, 1, 0, 0, 0), 1622505600000L), Arguments.of(new java.sql.Timestamp(1622548800000L), 1622548800000L));
//     }

//     private static Stream<Arguments> provideFailureConversions() {
//         return // Null source
//         Stream.// Null source
//         of(// Unsupported type (Boolean) – using IllegalArgumentException as a stand‑in
//         Arguments.of(null, NullPointerException.class), // Invalid numeric string
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class), // Empty string
//         Arguments.of("abc", NumberFormatException.class), // Unsupported temporal type (LocalTime)
//         Arguments.of("", NumberFormatException.class), // Null converter (will be simulated inside the test)
//         Arguments.of(LocalTime.of(12, 34, 56), DateTimeException.class), // BigInteger overflow (value > Long.MAX_VALUE)
//         Arguments.of(1622548800000L, NullPointerException.class), Arguments.of(new BigInteger("9223372036854775808"), ArithmeticException.class));
//     }

    /**
     * Convert a supported source object to a {@link Calendar} using the supplied {@link Converter}
     * (the converter is only forwarded to {@link CalendarConversions#create(long, Converter)}).
     *
     * @param source    the value to convert; may be any of the supported types listed above
     * @param converter the converter instance used by {@link CalendarConversions#create}
     * @return a {@link Calendar} representing the same instant as the source
     */
    public static Calendar toCalendar(Object source, Converter converter) {
        long epochMillis = toLong(source);
        return CalendarConversions.create(epochMillis, converter);
    }

    /**
     * Convert a supported source object to an epoch‑millisecond {@code long}.
     *
     * @param source the value to convert
     * @return the epoch milliseconds represented by {@code source}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws IllegalArgumentException if the type of {@code source} is not supported
     * @throws NumberFormatException  if a {@link String} cannot be parsed as a long
     * @throws DateTimeException      if a {@link LocalTime} is supplied (conversion undefined)
     * @throws ArithmeticException   if a {@link BigInteger} is out of the {@code long} range
     */
//     public static long toLong(Object source) {
//         if (source == null) {
//             throw new NullPointerException("Source value is null");
//         }
//         // Instant – direct conversion
//         if (source instanceof Instant) {
//             return ((Instant) source).toEpochMilli();
//         }
//         // Numbers (Long, Integer, Double, etc.)
//         if (source instanceof Number) {
//             return ((Number) source).longValue();
//         }
//         // String – parse as decimal long
//         if (source instanceof String) {
//             // Trim to allow surrounding whitespace; let Long.parseLong throw NumberFormatException if needed
//             return Long.parseLong(((String) source).trim());
//         }
//         // java.util.Date (including java.sql.Timestamp, which extends Date)
//         if (source instanceof Date) {
//             return ((Date) source).getTime();
//         }
//         // LocalDateTime – treat as UTC
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         // LocalTime – undefined conversion, signal via DateTimeException
//         if (source instanceof LocalTime) {
//             throw new DateTimeException("Cannot convert LocalTime to epoch milliseconds");
//         }
//         // BigInteger – ensure it fits into a long
//         if (source instanceof BigInteger) {
//             BigInteger bi = (BigInteger) source;
//             if (bi.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0 || bi.compareTo(BigInteger.valueOf(Long.MIN_VALUE)) < 0) {
//                 throw new ArithmeticException("BigInteger value out of long range");
//             }
//             return bi.longValue();
//         }
//         // Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

//     @Test
//     void toCalendar_givenLong_returnsCalendarFromCalendarConversions() {
//         // GIVEN
//         // 2022‑01‑01T00:00:00Z
//         long epochMillis = 1_642_548_800_000L;
//         Calendar expectedCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         expectedCalendar.setTimeInMillis(epochMillis);
//         // Mock the static factory method to return the prepared Calendar.
//         calendarConversionsMock.when(() -> CalendarConversions.create(epochMillis, mockConverter)).thenReturn(expectedCalendar);
//         // WHEN
//         Calendar actual = InstantConversions.toCalendar(epochMillis, mockConverter);
//         // THEN
//         assertSame(expectedCalendar, actual, "InstantConversions.toCalendar should return the Calendar produced by CalendarConversions.create");
//         // Verify that the static method was invoked exactly once with the expected arguments.
//         calendarConversionsMock.verify(() -> CalendarConversions.create(epochMillis, mockConverter), times(1));
//     }

    /* --------------------------------------------------------------
     *  Successful conversion tests (various source types)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0} → expectedMillis={1}")
//     @MethodSource("provideSuccessfulConversions")
//     void toCalendar_successfulConversion(Object from, long expectedMillis) {
//         // Arrange – make the static factory return a Calendar that reflects the supplied epoch millis.
//         calendarConversionsMock.when(() -> CalendarConversions.create(expectedMillis, mockConverter)).thenAnswer(invocation -> {
//             long millis = invocation.getArgument(0);
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(millis);
//             return cal;
//         });
//         // Act
//         Calendar result = InstantConversions.toCalendar(from, mockConverter);
//         // Assert – the returned Calendar must contain the expected epoch‑millisecond value.
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar timeInMillis does not match expected value");
//         // Verify that CalendarConversions.create was invoked exactly once with the computed millis.
//         calendarConversionsMock.verify(() -> CalendarConversions.create(expectedMillis, mockConverter), times(1));
//     }

    /* --------------------------------------------------------------
     *  Failure conversion tests – expected exceptions
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0} → throws {1}")
//     @MethodSource("provideFailureConversions")
//     void toCalendar_failureConversion(Object from, Class<? extends Throwable> expectedException) {
//         // No need to stub CalendarConversions – the exception is thrown before the static call.
//         assertThrows(expectedException, () -> InstantConversions.toCalendar(from, mockConverter), "Expected conversion to fail with " + expectedException.getSimpleName());
//     }
}