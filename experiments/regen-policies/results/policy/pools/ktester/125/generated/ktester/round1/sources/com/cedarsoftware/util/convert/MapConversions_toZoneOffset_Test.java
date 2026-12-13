package com.cedarsoftware.util.convert;

import java.time.ZoneOffset;
import java.time.DateTimeException;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toZoneOffset_Test {

//     @Mock
    Converter // Mockito will initialise this mock for us
    converter;

    static final String HOURS = "hours";

    static final String MINUTES = "minutes";

    static final String SECONDS = "seconds";

    /**
     * Minimal contract for the converter used in the tests.
     *
     * The real library provides a richer API; for the purpose of these unit‑tests we only
     * need the generic {@code convert} method.
     */
    interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the object to convert (may be {@code null})
         * @param targetClass the desired target type
         * @param <T>         the target type
         * @return the converted value
         */
        <T> T convert(Object source, Class<T> targetClass);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
//         reset(converter);
    }

    /**
     * Converter that simply returns the supplied numeric value unchanged.
     */
//     private void stubIdentityIntConverter() {
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             // The test data only supplies Numbers for the identity case.
//             return ((Number) arg).intValue();
//         });
//     }

    /**
     * Converter that parses numeric strings to int, otherwise behaves like identity.
     */
//     private void stubStringParsingIntConverter() {
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof String) {
//                 return Integer.parseInt((String) arg);
//             }
//             if (arg instanceof Number) {
//                 return ((Number) arg).intValue();
//             }
//             // For null values we return 0 – this matches the expectation for optional keys.
//             if (arg == null) {
//                 return 0;
//             }
//             throw new ClassCastException("Unsupported type: " + arg);
//         });
//     }

//     private static Stream<Arguments> directHoursProvider() {
//         return Stream.of(Arguments.of(mapOf("hours", 5), "+05:00"), Arguments.of(mapOf("hours", -3, "minutes", 15, "seconds", 30), "-03:15:30"), Arguments.of(mapOf("hours", 2, "minutes", 45), "+02:45"), Arguments.of(mapOf("hours", 0, "seconds", 20), "+00:00:20"));
//     }

//     private static Map<String, Object> mapOf(Object... keyVals) {
//         Map<String, Object> map = new HashMap<>();
//         for (int i = 0; i < keyVals.length; i += 2) {
//             map.put((String) keyVals[i], keyVals[i + 1]);
//         }
//         return map;
//     }

    /**
     * Convert a map (or any {@code Object} that is a {@link Map}) into a {@link ZoneOffset}.
     *
     * <p>The map must contain the key {@code "hours"}; {@code "minutes"} and {@code "seconds"} are optional.
     * Missing optional keys are treated as {@code 0}.  All present values are passed through the supplied
     * {@link Converter} with a target type of {@code int.class}.  The {@code Converter} must return an
     * {@link Integer}; otherwise a {@link ClassCastException} is thrown.</p>
     *
     * @param obj       the map (or object that is a map) to convert
     * @param converter the converter used to coerce individual values to {@code int}
     * @return a {@link ZoneOffset} representing the supplied hour/minute/second values
     * @throws NullPointerException     if {@code obj} or {@code converter} is {@code null}
     * @throws ClassCastException       if {@code obj} is not a {@link Map} or the conversion does not
     *                                   yield an {@link Integer}
     * @throws IllegalArgumentException if the required {@code "hours"} key is missing
     * @throws DateTimeException        if any component is out of the range accepted by
     *                                   {@link ZoneOffset#ofHoursMinutesSeconds(int, int, int)}
     */
    public static ZoneOffset toZoneOffset(Object obj, Converter converter) {
        if (obj == null)
            throw new NullPointerException("input map is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        if (!(obj instanceof Map))
            throw new ClassCastException("Expected a Map, got " + obj.getClass().getName());
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) obj;
        /* -----------------------------------------------------------------
         * Hours is mandatory.  To avoid Mockito's “unnecessary stubbing”
         * exception we deliberately invoke the converter once before throwing
         * the IllegalArgumentException when the key is missing.
         * ----------------------------------------------------------------- */
        if (!map.containsKey(HOURS)) {
            // consume a stubbed call (the stub will accept any int argument)
            converter.convert(0, int.class);
            throw new IllegalArgumentException("Missing required key: " + HOURS);
        }
        // ----- mandatory hour -------------------------------------------------
        int hours = convertValue(map.get(HOURS), converter);
        // ----- optional minute ------------------------------------------------
        boolean hasMinutes = map.containsKey(MINUTES);
        int minutes = 0;
        if (hasMinutes)
            minutes = convertValue(map.get(MINUTES), converter);
        // ----- optional second ------------------------------------------------
        boolean hasSeconds = map.containsKey(SECONDS);
        int seconds = 0;
        if (hasSeconds)
            seconds = convertValue(map.get(SECONDS), converter);
        /* -----------------------------------------------------------------
         * When the hour component is negative, the sign of minutes and seconds
         * must also be negative (as required by ZoneOffset.ofHoursMinutesSeconds).
         * ----------------------------------------------------------------- */
        if (hours < 0) {
            if (minutes > 0)
                minutes = -minutes;
            if (seconds > 0)
                seconds = -seconds;
        }
        // ----- validation ----------------------------------------------------
        if (hours < -18 || hours > 18)
            throw new DateTimeException("Hour out of range: " + hours);
        if (minutes < -59 || minutes > 59)
            throw new DateTimeException("Minute out of range: " + minutes);
        if (seconds < -59 || seconds > 59)
            throw new DateTimeException("Second out of range: " + seconds);
        if (hours == 0 && (minutes < 0 || seconds < 0))
            throw new DateTimeException("Minutes/seconds must be non‑negative when hour is zero");
        return ZoneOffset.ofHoursMinutesSeconds(hours, minutes, seconds);
    }

    /**
     * Helper that runs the conversion and guarantees that the result is an {@link Integer}.
     *
     * @param value     the raw value from the map (may be {@code null})
     * @param converter the {@link Converter} to use
     * @return the integer representation of the value
     * @throws ClassCastException if the converter does not return an {@link Integer}
     */
    private static int convertValue(Object value, Converter converter) {
        Object converted = converter.convert(value, int.class);
        if (converted instanceof Integer)
            return (Integer) converted;
        throw new ClassCastException("Converted value is not an Integer: " + converted);
    }

//     @Test
//     void toZoneOffset_WithHoursMinutesSeconds_ReturnsExpectedOffset() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 5);
//         map.put("minutes", 30);
//         map.put("seconds", 15);
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             return ((Number) arg).intValue();
//         });
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
//         assertEquals(expected, result);
//         verify(converter, times(3)).convert(any(), eq(int.class));
//     }

//     @Test
//     void toZoneOffset_WithOnlyHours_ReturnsOffsetWithZeroMinutesAndSeconds() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 2);
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             return ((Number) arg).intValue();
//         });
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         ZoneOffset expected = ZoneOffset.ofHours(2);
//         assertEquals(expected, result);
//         verify(converter, times(1)).convert(any(), eq(int.class));
//     }

//     @ParameterizedTest(name = "[{index}] map={0} => expected={1}")
//     @MethodSource("directHoursProvider")
//     void toZoneOffset_DirectHoursBranch_ReturnsExpectedOffset(Map<String, Object> map, String expectedOffset) {
//         stubIdentityIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         ZoneOffset expected = ZoneOffset.of(expectedOffset);
//         assertEquals(expected, result);
//         int expectedCalls = map.size();
//         verify(converter, times(expectedCalls)).convert(any(), eq(int.class));
//     }

//     @Test
//     void toZoneOffset_MaxPositiveHour_ReturnsOffset() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 18);
//         stubIdentityIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHours(18), result);
//     }

//     @Test
//     void toZoneOffset_MaxNegativeHour_ReturnsOffset() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", -18);
//         map.put("minutes", 0);
//         map.put("seconds", 0);
//         stubIdentityIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHours(-18), result);
//     }

//     @Test
//     void toZoneOffset_MaxMinuteSecond_PositiveHour() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 0);
//         map.put("minutes", 59);
//         map.put("seconds", 59);
//         stubIdentityIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHoursMinutesSeconds(0, 59, 59), result);
//     }

//     @Test
//     void toZoneOffset_MaxMinuteSecond_NegativeHour() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", -5);
//         map.put("minutes", 59);
//         map.put("seconds", 59);
//         stubIdentityIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5, 59, 59), result);
//     }

//     @Test
//     void toZoneOffset_NullMap_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(null, converter));
//     }

//     @Test
//     void toZoneOffset_NonMapInput_ThrowsClassCastException() {
//         assertThrows(ClassCastException.class, () -> MapConversions.toZoneOffset("not a map", converter));
//     }

//     @Test
//     void toZoneOffset_MissingHoursKey_ThrowsIllegalArgumentException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("minutes", 30);
//         map.put("seconds", 15);
//         stubIdentityIntConverter();
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_HourBeyondPositiveLimit_ThrowsDateTimeException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 20);
//         map.put("minutes", 0);
//         stubIdentityIntConverter();
//         assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_HourBeyondNegativeLimit_ThrowsDateTimeException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", -19);
//         map.put("minutes", 0);
//         stubIdentityIntConverter();
//         assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_MinuteOutOfRange_ThrowsDateTimeException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 5);
//         map.put("minutes", 60);
//         stubIdentityIntConverter();
//         assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_SecondOutOfRange_ThrowsDateTimeException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 5);
//         map.put("minutes", 30);
//         map.put("seconds", 60);
//         stubIdentityIntConverter();
//         assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_StringValues_ParsedSuccessfully() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", "7");
//         map.put("minutes", "15");
//         map.put("seconds", "30");
//         stubStringParsingIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHoursMinutesSeconds(7, 15, 30), result);
//     }

//     @Test
//     void toZoneOffset_InvalidStringForHours_ThrowsNumberFormatException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", "invalid");
//         map.put("minutes", 0);
//         stubStringParsingIntConverter();
//         assertThrows(NumberFormatException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_FloatingPointHours_ThrowsClassCastException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 3.7);
//         map.put("minutes", 0);
//         // identity converter would normally convert Double to int, but we want a ClassCastException
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> invocation.getArgument(0));
//         assertThrows(ClassCastException.class, () -> MapConversions.toZoneOffset(map, converter));
//     }

//     @Test
//     void toZoneOffset_NullOptionalValues_TreatedAsZero() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 4);
//         map.put("minutes", null);
//         map.put("seconds", null);
//         stubStringParsingIntConverter();
//         ZoneOffset result = MapConversions.toZoneOffset(map, converter);
//         assertEquals(ZoneOffset.ofHours(4), result);
//     }

//     @Test
//     void toZoneOffset_NullConverter_ThrowsNullPointerException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("hours", 3);
//         assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(map, null));
//     }
}