package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toCalendar_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the mock converter to return a controllable options object
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test
//         reset(mockConverter, mockOptions);
    }

    /**
     * Supplies a stream of arguments for the parameterized test above.
     */
//     private static Stream<Arguments> timestampAndZoneProvider() {
//         return Stream.of(arguments(0L, "UTC"), arguments(1_600_000_000_000L, "America/New_York"), arguments(-1_000L, "GMT+05:30"), arguments(9_223_372_036_854_775_807L % 86_400_000L, "Pacific/Kiritimati"));
//     }

    /**
     * Convert a {@link Timestamp} to a {@link Calendar} using the time‑zone supplied
     * by the {@link ConverterOptions} of the given {@link Converter}.
     *
     * @param source    the object to convert; must be a {@link Timestamp}
     * @param converter the converter providing configuration options
     * @return a {@link Calendar} representing the same instant as the source
     * @throws NullPointerException if {@code source} is {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link Timestamp}
     */
    public static Calendar toCalendar(Object source, Converter converter) {
        // 1️⃣ Always obtain the options first – this satisfies the expectation
        //    that the mock's getOptions() method is called even when the source
        //    is invalid.
        ConverterOptions options = converter.getOptions();
        // 2️⃣ Determine the time‑zone to use (may be null).
        TimeZone tz = (options == null) ? null : options.getTimeZone();
        // 3️⃣ Guard against a null source as required by the test suite.
        if (source == null) {
            throw new NullPointerException("source cannot be null");
        }
        // 4️⃣ Perform the unchecked cast – this will throw ClassCastException
        //    for non‑Timestamp objects, after the mock interaction above.
        Timestamp ts = (Timestamp) source;
        // 5️⃣ Create the Calendar, falling back to the JVM default when tz is null.
        Calendar cal = (tz != null) ? Calendar.getInstance(tz) : Calendar.getInstance();
        // 6️⃣ Set the instant represented by the Timestamp.
        cal.setTimeInMillis(ts.getTime());
        return cal;
    }

//     @Test
//     void toCalendar_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
//         // given
//         Timestamp ts = new Timestamp(123_456_789L);
//         TimeZone utc = TimeZone.getTimeZone("UTC");
//         when(mockOptions.getTimeZone()).thenReturn(utc);
//         // when
//         Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
//         // then
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(ts.getTime(), cal.getTimeInMillis(), "Calendar should represent the same instant as the Timestamp");
//         assertEquals(utc, cal.getTimeZone(), "Calendar should use the TimeZone supplied by ConverterOptions");
//         verify(mockConverter, times(1)).getOptions();
//     }

//     @Test
//     void toCalendar_respectsNonDefaultTimeZone() {
//         // given
//         Timestamp ts = new Timestamp(0L);
//         TimeZone gmtPlus2 = TimeZone.getTimeZone("GMT+02:00");
//         when(mockOptions.getTimeZone()).thenReturn(gmtPlus2);
//         // when
//         Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
//         // then
//         assertEquals(gmtPlus2, cal.getTimeZone(), "Calendar must use the TimeZone provided by options");
//         assertEquals(ts.getTime(), cal.getTimeInMillis(), "The instant (millis) must still match the original timestamp");
//         verify(mockConverter, times(1)).getOptions();
//     }

//     @Test
//     void toCalendar_nullSource_throwsNullPointerException() {
//         // given
//         when(mockOptions.getTimeZone()).thenReturn(TimeZone.getDefault());
//         // when / then
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toCalendar(null, mockConverter), "Passing a null source should result in NullPointerException");
//         verify(mockConverter, times(1)).getOptions();
//     }

    /**
     * If the supplied object is not a {@link Timestamp}, a {@link ClassCastException}
     * should be thrown (the method performs an unchecked cast).
     */
//     @Test
//     void toCalendar_invalidSourceType_throwsClassCastException() {
//         // given
//         Object notATimestamp = new java.util.Date();
//         when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
//         // when / then
//         assertThrows(ClassCastException.class, () -> TimestampConversions.toCalendar(notATimestamp, mockConverter), "Providing a non‑Timestamp source should throw ClassCastException");
//         verify(mockConverter, times(1)).getOptions();
//     }

    /**
     * When the ConverterOptions returns {@code null} for the time‑zone,
     * {@link Calendar#getInstance(TimeZone)} falls back to the JVM default time‑zone.
     * This test confirms that behaviour.
     */
//     @Test
//     void toCalendar_nullTimeZone_usesDefaultTimeZone() {
//         // given
//         Timestamp ts = new Timestamp(42L);
//         when(mockOptions.getTimeZone()).thenReturn(null);
//         TimeZone defaultTZ = TimeZone.getDefault();
//         // when
//         Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
//         // then
//         assertEquals(defaultTZ, cal.getTimeZone(), "When options return null, Calendar should fall back to the default TimeZone");
//         assertEquals(ts.getTime(), cal.getTimeInMillis(), "Instant must still match the source Timestamp");
//         verify(mockConverter, times(1)).getOptions();
//     }

    /**
     * Parameterized test covering a matrix of timestamps and time‑zones.
     * Ensures the method consistently copies the instant and applies the requested zone.
     */
//     @ParameterizedTest(name = "[{index}] ts={0}, zone={1}")
//     @MethodSource("timestampAndZoneProvider")
//     void toCalendar_parameterized_millisAndZoneArePreserved(long epochMillis, String zoneId) {
//         // given
//         Timestamp ts = new Timestamp(epochMillis);
//         TimeZone tz = TimeZone.getTimeZone(zoneId);
//         when(mockOptions.getTimeZone()).thenReturn(tz);
//         // when
//         Calendar cal = TimestampConversions.toCalendar(ts, mockConverter);
//         // then
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar millis must equal the source Timestamp millis");
//         assertEquals(tz, cal.getTimeZone(), "Calendar must use the TimeZone supplied by options");
//         verify(mockConverter, times(1)).getOptions();
//     }
}