package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.util.Calendar;
import java.util.TimeZone;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toCalendar_Test {

    /**
     * Mocked {@link Converter} used for all tests.
     */
//     @Mock
    Converter converter;

    /**
     * Mocked {@link ConverterOptions} returned by {@code converter.getOptions()}.
     */
//     @Mock
    ConverterOptions options;

    /**
     * Constant used to convert nanoseconds to milliseconds.
     */
    static final BigInteger MILLION = BigInteger.valueOf(1_000_000L);

//     @BeforeEach
    void setupBeforeEach() {
        // The converter must return an options instance that supplies a TimeZone.
        // Use the system default TimeZone for determinism.
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getTimeZone()).thenReturn(TimeZone.getDefault());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference.
//         clearInvocations(converter, options);
    }

//     static Stream<Arguments> standardConversionProvider() {
//         return Stream.of(// Positive nanosecond value: 1_500_000_000 ns → 1_500 ms
//         Arguments.of("1500000000", 1500L, null), // Zero nanoseconds → 0 ms
//         Arguments.of("0", 0L, null), // Negative nanosecond value: -2_500_000_000 ns → -2_500 ms
//         Arguments.of("-2500000000", -2500L, null), // 9223372036854775807000000 / 1_000_000 = 9223372036854775807 (Long.MAX_VALUE)
//         Arguments.of("9223372036854775807000000", Long.MAX_VALUE, null), // Custom TimeZone test (GMT+02:00) with 5_000_000_000 ns → 5_000 ms
//         Arguments.of("5000000000", 5000L, "GMT+02:00"));
//     }

//     static Stream<Arguments> roundingProvider() {
//         return Stream.of(// 1_500_001_234 ns → 1_500 ms (remainder discarded)
//         Arguments.of("1500001234", 1500L), // -1_500_001_234 ns → -1_500 ms (remainder discarded)
//         Arguments.of("-1500001234", -1500L), // 999_999 ns → 0 ms (less than one millisecond)
//         Arguments.of("999999", 0L), // -999_999 ns → 0 ms (truncates toward zero)
//         Arguments.of("-999999", 0L));
//     }

//     static Stream<Arguments> timeZoneProvider() {
//         return Stream.of(// GMT-05:00, 2_000_000_000 ns → 2_000 ms
//         Arguments.of("GMT-05:00", "2000000000", 2000L), // UTC, 3_000_000_000 ns → 3_000 ms
//         Arguments.of("UTC", "3000000000", 3000L));
//     }

//     static Stream<Arguments> extremeBoundaryProvider() {
//         return Stream.of(// Long.MAX_VALUE * 1_000_000 (fits exactly after division)
//         Arguments.of("9223372036854775807000000"), // Long.MIN_VALUE * 1_000_000 (fits exactly after division)
//         Arguments.of("-9223372036854775808000000"));
//     }

    /**
     * Convert a {@link BigInteger} representing epoch nanoseconds to a {@link Calendar}.
     *
     * @param from      the source object – must be a {@link BigInteger}
     * @param converter the {@link Converter} providing conversion options
     * @return a {@link Calendar} representing the same instant as {@code from}
     *
     * @throws NullPointerException  if {@code from} or {@code converter} is {@code null}
     * @throws ClassCastException    if {@code from} is not a {@link BigInteger}
     */
    public static Calendar toCalendar(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("from is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // This will throw ClassCastException if the object is not a BigInteger,
        // which is exactly what the test suite expects.
        BigInteger nanos = (BigInteger) from;
        // Obtain the time‑zone from the converter's options, falling back to the default.
        ConverterOptions options = converter.getOptions();
        TimeZone tz = (options != null) ? options.getTimeZone() : null;
        if (tz == null)
            tz = TimeZone.getDefault();
        // Convert nanoseconds to milliseconds, truncating toward zero.
        long millis = nanos.divide(MILLION).longValue();
        // Build the Calendar with the correct time‑zone and set the instant.
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(millis);
        return cal;
    }

//     @Test
//     void toCalendar_convertsEpochNanosToCalendarWithCorrectMillis() {
//         // GIVEN: a BigInteger representing epoch nanoseconds.
//         // 1.5e18 ns
//         BigInteger epochNanos = new BigInteger("1500000000000000000");
//         // Expected milliseconds = epochNanos / 1_000_000
//         long expectedMillis = epochNanos.divide(BigInteger.valueOf(1_000_000)).longValue();
//         // WHEN: converting to a Calendar.
//         Calendar result = BigIntegerConversions.toCalendar(epochNanos, converter);
//         // THEN: the Calendar holds the correct millisecond instant.
//         assertNotNull(result, "Resulting Calendar should not be null");
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should represent the epoch milliseconds derived from the supplied nanoseconds");
//         // AND: the Calendar uses the TimeZone supplied by the Converter's options.
//         assertEquals(TimeZone.getDefault(), result.getTimeZone(), "Calendar's TimeZone should match the Converter's configured TimeZone");
//     }

//     @Test
//     void toCalendar_handlesZeroNanos() {
//         // GIVEN: zero nanoseconds.
//         BigInteger epochNanos = BigInteger.ZERO;
//         // WHEN: converting.
//         Calendar result = BigIntegerConversions.toCalendar(epochNanos, converter);
//         // THEN: the Calendar is at the epoch start (0 ms).
//         assertNotNull(result);
//         assertEquals(0L, result.getTimeInMillis(), "Zero nanoseconds should produce a Calendar at the epoch (0 milliseconds)");
//     }

//     @Test
//     void toCalendar_usesConverterProvidedTimeZone() {
//         // GIVEN: a specific TimeZone different from the default.
//         TimeZone customTz = TimeZone.getTimeZone("UTC");
//         when(options.getTimeZone()).thenReturn(customTz);
//         // 2 seconds in nanoseconds
//         BigInteger epochNanos = BigInteger.valueOf(2_000_000_000L);
//         // WHEN: converting.
//         Calendar result = BigIntegerConversions.toCalendar(epochNanos, converter);
//         // THEN: the Calendar's TimeZone matches the one supplied by the Converter.
//         assertEquals(customTz, result.getTimeZone(), "Calendar should be created with the TimeZone provided by the Converter's options");
//     }

    /**
     * Standard conversion scenarios: positive, zero, negative, very large,
     * and a custom TimeZone.
     */
//     @ParameterizedTest(name = "[{index}] from={0}, tz={2}, expectedMillis={1}")
//     @MethodSource("standardConversionProvider")
//     void toCalendar_standardConversions(String fromString, long expectedMillis, String tzId) {
//         // Arrange
//         BigInteger from = new BigInteger(fromString);
//         if (tzId != null) {
//             TimeZone customTz = TimeZone.getTimeZone(tzId);
//             when(options.getTimeZone()).thenReturn(customTz);
//         }
//         // Act
//         Calendar result = BigIntegerConversions.toCalendar(from, converter);
//         // Assert
//         assertNotNull(result, "Resulting Calendar must not be null");
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should contain the correct epoch milliseconds");
//         TimeZone expectedTz = (tzId == null) ? TimeZone.getDefault() : TimeZone.getTimeZone(tzId);
//         assertEquals(expectedTz, result.getTimeZone(), "Calendar's TimeZone must match the one supplied by the Converter");
//     }

    /**
     * Verify that integer division truncates toward zero.
     */
//     @ParameterizedTest(name = "[{index}] from={0}, expectedMillis={1}")
//     @MethodSource("roundingProvider")
//     void toCalendar_roundingBehavior(String fromString, long expectedMillis) {
//         // Arrange
//         BigInteger from = new BigInteger(fromString);
//         // Act
//         Calendar result = BigIntegerConversions.toCalendar(from, converter);
//         // Assert
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Division should truncate the remainder toward zero");
//     }

    /**
     * Ensure the Calendar is created with the TimeZone supplied by the Converter.
     */
//     @ParameterizedTest(name = "[{index}] tz={0}, from={1}, expectedMillis={2}")
//     @MethodSource("timeZoneProvider")
//     void toCalendar_timeZoneVariations(String tzId, String fromString, long expectedMillis) {
//         // Arrange
//         TimeZone customTz = TimeZone.getTimeZone(tzId);
//         when(options.getTimeZone()).thenReturn(customTz);
//         BigInteger from = new BigInteger(fromString);
//         // Act
//         Calendar result = BigIntegerConversions.toCalendar(from, converter);
//         // Assert
//         assertEquals(customTz, result.getTimeZone(), "Calendar must use the supplied TimeZone");
//         assertEquals(expectedMillis, result.getTimeInMillis(), "Milliseconds conversion must be correct");
//     }

    /**
     * Test conversion when the nanosecond value is close to {@code Long.MAX_VALUE}
     * or {@code Long.MIN_VALUE} after division.
     */
//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("extremeBoundaryProvider")
//     void toCalendar_extremeLongBoundaries(String fromString) {
//         // Arrange
//         BigInteger from = new BigInteger(fromString);
//         long expected = from.divide(BigInteger.valueOf(1_000_000)).longValue();
//         // Act
//         Calendar result = BigIntegerConversions.toCalendar(from, converter);
//         // Assert
//         assertEquals(expected, result.getTimeInMillis(), "Resulting milliseconds should match the mathematically expected value");
//     }

//     @Test
//     void toCalendar_nullFrom_throwsNullPointerException() {
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toCalendar(null, converter), "Passing null for 'from' should result in NullPointerException");
//     }

//     @Test
//     void toCalendar_wrongType_throwsClassCastException() {
//         // Arrange
//         Long notABigInteger = 12345L;
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> BigIntegerConversions.toCalendar(notABigInteger, converter), "Providing a non‑BigInteger argument should cause ClassCastException");
//     }

//     @Test
//     void toCalendar_nullConverter_throwsNullPointerException() {
//         // Arrange
//         BigInteger from = BigInteger.valueOf(1234567890L);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toCalendar(from, null), "Passing a null Converter should result in NullPointerException");
//     }

//     @Test
//     void toCalendar_nullTimeZoneFallsBackToDefault() {
//         // Arrange: make options return null for the TimeZone.
//         when(options.getTimeZone()).thenReturn(null);
//         // 1_230 ms
//         BigInteger from = new BigInteger("1230000000");
//         // Act
//         Calendar result = BigIntegerConversions.toCalendar(from, converter);
//         // Assert
//         assertEquals(1230L, result.getTimeInMillis(), "Conversion must still produce correct milliseconds");
//         assertEquals(TimeZone.getDefault(), result.getTimeZone(), "When Converter returns null TimeZone, Calendar should use the JVM default");
//     }
}