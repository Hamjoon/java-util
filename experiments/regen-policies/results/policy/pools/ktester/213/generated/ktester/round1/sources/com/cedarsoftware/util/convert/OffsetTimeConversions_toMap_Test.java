package com.cedarsoftware.util.convert;

import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toMap_Test {

//     @Mock
    private Converter // not used by the method, but required by the signature
    converter;

    /**
     * Formatter that always prints seconds and prints fractional seconds only when non‑zero.
     */
    private static final DateTimeFormatter OFFSET_TIME_FORMATTER = new DateTimeFormatterBuilder().appendValue(ChronoField.HOUR_OF_DAY, 2).appendLiteral(':').appendValue(ChronoField.MINUTE_OF_HOUR, 2).appendLiteral(':').appendValue(ChronoField.SECOND_OF_MINUTE, 2).// Fractional seconds are optional; printed only if they are non‑zero.
    optionalStart().appendFraction(ChronoField.NANO_OF_SECOND, 0, 9, true).optionalEnd().// Offset: "Z" for UTC, otherwise "+hh:mm" or "-hh:mm"
    appendOffsetId().toFormatter();

    /**
     * Provides all test cases defined in the JSON specification.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the {@link OffsetTime} instance to convert (or {@code null})</li>
     *   <li>a {@link Converter} instance – either {@code null} or a mock that throws</li>
     *   <li>the expected JSON string (or the fully‑qualified exception class name)</li>
     * </ul>
     */
//     private static Stream<Arguments> provideToMapCases() {
//         // Helper to create a mock Converter that throws on any interaction
//         Converter throwingConverter = mock(Converter.class, invocation -> {
//             throw new RuntimeException("Converter should not be invoked");
//         });
//         return Stream.of(// ----- Standard OffsetTime values ------------------------------------
//         arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), throwingConverter, "{\"offsetTime\":\"00:00:00Z\"}"), // ----- Edge cases and special offsets --------------------------------
//         arguments(OffsetTime.of(12, 34, 56, 789_123_456, ZoneOffset.ofHoursMinutes(5, 30)), null, "{\"offsetTime\":\"12:34:56.789123456+05:30\"}"), arguments(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.of("-02:00")), throwingConverter, "{\"offsetTime\":\"23:59:59.999999999-02:00\"}"), arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), throwingConverter, "{\"offsetTime\":\"00:00:00Z\"}"), // ----- Error handling / invalid inputs --------------------------------
//         arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(0)), null, "{\"offsetTime\":\"00:00:00Z\"}"), arguments(OffsetTime.of(6, 30, 15, 0, ZoneOffset.ofHours(-7)), null, "{\"offsetTime\":\"06:30:15-07:00\"}"), arguments(OffsetTime.of(12, 0, 0, 1, ZoneOffset.ofHoursMinutes(0, 0)), null, "{\"offsetTime\":\"12:00:00.000000001Z\"}"), arguments(null, null, "java.lang.NullPointerException"), // a String deliberately – will cause ClassCastException
//         arguments((Object) "12:00", null, "java.lang.ClassCastException"), arguments(OffsetTime.of(10, 15, 30, 0, ZoneOffset.UTC), null, "{\"offsetTime\":\"10:15:30Z\"}"));
//     }

    /**
     * Simple JSON value extractor for the very limited JSON used in the test data.
     * Expected format: {"offsetTime":"<value>"}.
     *
     * @param json the JSON string
     * @return the extracted value (the part after the colon, without surrounding quotes)
     */
//     private static String extractValueFromJson(String json) {
//         // Find the first quote after the colon
//         int colonIdx = json.indexOf(':');
//         int firstQuote = json.indexOf('"', colonIdx);
//         int lastQuote = json.lastIndexOf('"');
//         if (firstQuote < 0 || lastQuote <= firstQuote) {
//             fail("Malformed expected JSON: " + json);
//         }
//         return json.substring(firstQuote + 1, lastQuote);
//     }

    /**
     * Convert an {@link OffsetTime} into a map containing a single entry.
     *
     * @param source    the object to convert; must be a non‑null {@link OffsetTime}
     * @param converter a {@link Converter} (ignored – required for API compatibility)
     * @return an immutable map with the key {@link MapConversions#OFFSET_TIME}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ClassCastException      if {@code source} is not an {@link OffsetTime}
     */
    public static Map<String, Object> toMap(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // The cast will automatically throw ClassCastException for wrong types.
        OffsetTime offsetTime = (OffsetTime) source;
        // Use the formatter that always includes seconds.
        String formatted = offsetTime.format(OFFSET_TIME_FORMATTER);
        Map<String, Object> map = new HashMap<>(1);
        map.put(MapConversions.OFFSET_TIME, formatted);
        return Collections.unmodifiableMap(map);
    }

//     @Test
//     void toMap_WithValidOffsetTime_ReturnsCorrectMap() {
//         // given
//         OffsetTime offsetTime = OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHoursMinutes(5, 30));
//         // when
//         Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, converter);
//         // then
//         assertNotNull(result, "Resulting map should not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertEquals(offsetTime.toString(), result.get(MapConversions.OFFSET_TIME), "Map value must match the OffsetTime string representation");
//     }

//     @Test
//     void toMap_NullSource_ThrowsNullPointerException() {
//         // given: a null source object
//         // when / then
//         assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toMap(null, converter), "Calling toMap with a null source should throw NPE");
//     }

//     @Test
//     void toMap_WrongSourceType_ThrowsClassCastException() {
//         // given: an object that is not an OffsetTime
//         String notAnOffsetTime = "2023-01-01T12:00:00Z";
//         // when / then
//         assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toMap(notAnOffsetTime, converter), "Calling toMap with an incompatible type should throw ClassCastException");
//     }

    /**
     * Parameterised test that executes every case supplied by {@link #provideToMapCases()}.
     *
     * <p>The test distinguishes between successful conversions (expected JSON) and
     * expected exceptions (fully‑qualified class name).</p>
     */
//     @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
//     @MethodSource("provideToMapCases")
//     void toMap_VariousInputs_MatchExpectation(Object from, Converter conv, String expected) {
//         // -----------------------------------------------------------------
//         // 1. Determine whether we expect an exception or a successful map.
//         // -----------------------------------------------------------------
//         boolean expectsException = expected.startsWith("java.");
//         if (expectsException) {
//             // Expected exception path
//             Class<? extends Throwable> exClass;
//             try {
//                 exClass = (Class<? extends Throwable>) Class.forName(expected);
//             } catch (ClassNotFoundException e) {
//                 fail("Test configuration error – unknown exception class: " + expected);
//                 // unreachable
//                 return;
//             }
//             assertThrows(exClass, () -> OffsetTimeConversions.toMap(from, conv), "Expected exception " + expected);
//         } else {
//             // Expected successful conversion
//             @SuppressWarnings("unchecked")
//             OffsetTime offsetTime = (OffsetTime) from;
//             Map<String, Object> result = OffsetTimeConversions.toMap(offsetTime, conv);
//             assertNotNull(result, "Result map must not be null");
//             assertEquals(1, result.size(), "Result map must contain exactly one entry");
//             // Extract the expected string value from the JSON literal
//             String expectedValue = extractValueFromJson(expected);
//             assertEquals(expectedValue, result.get(MapConversions.OFFSET_TIME), "Map value does not match expected string representation");
//             // Verify that the converter (if supplied) was never interacted with
//             if (conv != null) {
//                 verifyNoInteractions(conv);
//             }
//         }
//     }
}