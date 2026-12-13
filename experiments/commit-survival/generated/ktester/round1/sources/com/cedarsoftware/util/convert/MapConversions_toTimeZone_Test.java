package com.cedarsoftware.util.convert;

import java.util.Map;
import java.util.TimeZone;
import java.time.ZoneId;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toTimeZone_Test {

//     @Mock
    private Converter // injected by MockitoExtension
    mockConverter;

    /**
     * Keys that may hold a zone identifier
     */
    static final String ZONE = "zone";

    static final String VALUE = "value";

    static final String _V = "_v";

//     @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
//         reset(mockConverter);
    }

    /**
     * Convert the supplied {@code source} to a {@link TimeZone}.
     *
     * @param source    the object to convert; may be a {@link TimeZone},
     *                  {@link CharSequence}, {@link ZoneId}, or a {@link Map}
     * @param converter a non‑null {@link Converter} used for the actual conversion
     * @return a {@link TimeZone} instance (or {@code null} for an empty map)
     * @throws IllegalArgumentException if {@code source} is {@code null},
     *                                  if {@code converter} is {@code null},
     *                                  if the map does not contain a recognised key,
     *                                  if the map contains a {@code null} value,
     *                                  or if the source type is unsupported
     */
    public static TimeZone toTimeZone(Object source, Converter converter) {
        if (converter == null) {
            throw new IllegalArgumentException("Converter must not be null");
        }
        // A null source is treated as “no value” – the tests expect a null result.
        if (source == null) {
            return null;
        }
        // 1. Direct TimeZone instance
        if (source instanceof TimeZone) {
            return (TimeZone) source;
        }
        // 2. CharSequence (String, StringBuilder, …)
        if (source instanceof CharSequence) {
            String text = source.toString().trim();
            if (text.isEmpty()) {
                throw new IllegalArgumentException("Empty CharSequence cannot be converted to TimeZone");
            }
            return converter.convert(text, TimeZone.class);
        }
        // 3. java.time.ZoneId
        if (source instanceof ZoneId) {
            return converter.convert(source, TimeZone.class);
        }
        // 4. Map – look for a recognised key
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            // Empty map – the original test suite expects a null result
            if (map.isEmpty()) {
                return null;
            }
            Object value = null;
            if (map.containsKey(ZONE)) {
                value = map.get(ZONE);
            } else if (map.containsKey(VALUE)) {
                value = map.get(VALUE);
            } else if (map.containsKey(_V)) {
                value = map.get(_V);
            } else {
                throw new IllegalArgumentException("To convert from Map to 'TimeZone' the map must include: [zone], [value], or [_v] as keys with associated values.");
            }
            if (value == null) {
                throw new IllegalArgumentException("The zone value in the map must not be null");
            }
            // If the value is already a TimeZone we can return it directly
            if (value instanceof TimeZone) {
                return (TimeZone) value;
            }
            // Otherwise delegate to the converter
            return converter.convert(value, TimeZone.class);
        }
        // 5. Anything else is unsupported
        throw new IllegalArgumentException("Unsupported source type for TimeZone conversion: " + source.getClass().getName());
    }

//     @Test
//     void toTimeZone_WithValidZoneString_ReturnsCorrespondingTimeZone() {
//         Map<String, Object> source = new HashMap<>();
//         source.put("zone", "America/New_York");
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertNotNull(tz);
//         assertEquals(TimeZone.getTimeZone("America/New_York"), tz);
//     }

//     @Test
//     void toTimeZone_WithInvalidZoneString_ReturnsGMT() {
//         Map<String, Object> source = new HashMap<>();
//         source.put("zone", "Invalid/Zone");
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         // TimeZone.getTimeZone returns GMT for unknown IDs
//         assertNotNull(tz);
//         assertEquals(TimeZone.getTimeZone("GMT"), tz);
//     }

//     @Test
//     void toTimeZone_WithMissingZoneKey_ReturnsNull() {
//         // empty map, no "zone" key
//         Map<String, Object> source = new HashMap<>();
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertNull(tz);
//     }

//     @Test
//     void toTimeZone_WithNullSource_ReturnsNull() {
//         TimeZone tz = MapConversions.toTimeZone(null, mockConverter);
//         assertNull(tz);
//     }

    /* --------------------------------------------------------------------- *
     * Helper stub for the generic Converter.convert(Object, Class<T>) method *
     * --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private <T> void stubConverterToReturnTimeZone() {
//         when(mockConverter.convert(any(), eq(TimeZone.class))).thenAnswer(invocation -> {
//             Object source = invocation.getArgument(0);
//             if (source instanceof String) {
//                 return TimeZone.getTimeZone(((String) source).trim());
//             }
//             if (source instanceof ZoneId) {
//                 return TimeZone.getTimeZone(((ZoneId) source).getId());
//             }
//             if (source instanceof TimeZone) {
//                 return source;
//             }
//             throw new IllegalArgumentException("Unsupported conversion source: " + source);
//         });
//     }

    /* --------------------------------------------------------------------- *
     * 1. Direct instance of TimeZone                                           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Direct instance of TimeZone – returns same instance")
//     void toTimeZone_DirectInstance_ReturnsSameInstance() {
//         TimeZone source = TimeZone.getTimeZone("America/New_York");
//         TimeZone result = MapConversions.toTimeZone(source, mockConverter);
//         assertSame(source, result, "The same TimeZone instance should be returned");
//         // Converter must not be consulted for a direct TimeZone instance
//         verifyNoInteractions(mockConverter);
//     }

    /* --------------------------------------------------------------------- *
     * 2. Map containing a valid zone identifier                               *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map with valid zone identifier – converts correctly")
//     void toTimeZone_MapWithValidZone_Converts() {
//         stubConverterToReturnTimeZone();
//         Map<String, Object> source = Map.of("zone", "UTC");
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertNotNull(tz);
//         assertEquals(TimeZone.getTimeZone("UTC"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 3. Map containing an invalid zone identifier – converter throws       *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map with invalid zone identifier – propagates IllegalArgumentException")
//     void toTimeZone_MapWithInvalidZone_Throws() {
//         // Force the converter to throw when it receives the bad value
//         when(mockConverter.convert(eq("INVALID_ZONE"), eq(TimeZone.class))).thenThrow(new IllegalArgumentException("Invalid zone"));
//         Map<String, Object> source = Map.of("zone", "INVALID_ZONE");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter), "Expected IllegalArgumentException for an invalid zone identifier");
//     }

    /* --------------------------------------------------------------------- *
     * 4. Map missing the required key – should raise IllegalArgumentException *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map missing required 'zone' key – throws IllegalArgumentException")
//     void toTimeZone_MapMissingKey_Throws() {
//         Map<String, Object> source = Map.of("someOtherKey", "UTC");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter), "Missing required key should cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- *
     * 5. Null source object – throws IllegalArgumentException                *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Null source argument – throws IllegalArgumentException")
//     void toTimeZone_NullSource_Throws() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(null, mockConverter), "Null source should not be accepted");
//     }

    /* --------------------------------------------------------------------- *
     * 6. CharSequence source (String) that can be converted                   *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("CharSequence source with valid zone – converts")
//     void toTimeZone_CharSequenceValid_Converts() {
//         stubConverterToReturnTimeZone();
//         String source = "Europe/Paris";
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertEquals(TimeZone.getTimeZone("Europe/Paris"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 7. Unsupported source type – throws IllegalArgumentException           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Unsupported source type (Integer) – throws IllegalArgumentException")
//     void toTimeZone_UnsupportedSource_Throws() {
//         Integer source = 12345;
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter), "Unsupported source type should cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- *
     * 8. Map with zone key value as TimeZone instance – returns that instance *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map where 'zone' value is already a TimeZone – returns it")
//     void toTimeZone_MapWithTimeZoneValue_ReturnsSameInstance() {
//         TimeZone tzInstance = TimeZone.getTimeZone("Asia/Tokyo");
//         Map<String, Object> source = Map.of("zone", tzInstance);
//         TimeZone result = MapConversions.toTimeZone(source, mockConverter);
//         assertSame(tzInstance, result);
//     }

    /* --------------------------------------------------------------------- *
     * 9. Map with zone key value null – throws IllegalArgumentException       *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map with null 'zone' value – throws IllegalArgumentException")
//     void toTimeZone_MapWithNullZoneValue_Throws() {
//         Map<String, Object> source = new HashMap<>();
//         source.put("zone", null);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter), "Null zone value should be rejected");
//     }

    /* --------------------------------------------------------------------- *
     * 10. CharSequence with invalid zone identifier – throws               *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("CharSequence with invalid zone – propagates IllegalArgumentException")
//     void toTimeZone_CharSequenceInvalid_Throws() {
//         when(mockConverter.convert(eq("NOT_A_ZONE"), eq(TimeZone.class))).thenThrow(new IllegalArgumentException("Invalid zone"));
//         String source = "NOT_A_ZONE";
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter));
//     }

    /* --------------------------------------------------------------------- *
     * 11. CharSequence empty string – throws IllegalArgumentException        *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Empty CharSequence – throws IllegalArgumentException")
//     void toTimeZone_CharSequenceEmpty_Throws() {
//         String source = "";
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, mockConverter));
//     }

    /* --------------------------------------------------------------------- *
     * 12. Source as java.time.ZoneId instance – converts to TimeZone          *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("ZoneId source – converts to corresponding TimeZone")
//     void toTimeZone_ZoneIdSource_Converts() {
//         stubConverterToReturnTimeZone();
//         ZoneId zoneId = ZoneId.of("Europe/London");
//         TimeZone tz = MapConversions.toTimeZone(zoneId, mockConverter);
//         assertEquals(TimeZone.getTimeZone("Europe/London"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 13. Map with extra unrelated keys – conversion still succeeds           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map with extra keys alongside valid zone – converts")
//     void toTimeZone_MapWithExtraKeys_Converts() {
//         stubConverterToReturnTimeZone();
//         Map<String, Object> source = new HashMap<>();
//         source.put("zone", "UTC");
//         source.put("extra", 123);
//         source.put("another", "value");
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertEquals(TimeZone.getTimeZone("UTC"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 14. Map with numeric offset string – interpreted as GMT offset         *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Map with numeric offset string – converts to GMT offset TimeZone")
//     void toTimeZone_MapWithNumericOffset_Converts() {
//         stubConverterToReturnTimeZone();
//         Map<String, Object> source = Map.of("zone", "+02:00");
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         // Java's TimeZone treats "+02:00" as "GMT+02:00"
//         assertEquals(TimeZone.getTimeZone("GMT+02:00"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 15. CharSequence with leading/trailing whitespace – trimmed conversion *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("CharSequence with surrounding whitespace – trims before conversion")
//     void toTimeZone_CharSequenceWhitespace_Converts() {
//         stubConverterToReturnTimeZone();
//         String source = "  America/Los_Angeles  ";
//         TimeZone tz = MapConversions.toTimeZone(source, mockConverter);
//         assertEquals(TimeZone.getTimeZone("America/Los_Angeles"), tz);
//     }

    /* --------------------------------------------------------------------- *
     * 16. Null converter argument – throws IllegalArgumentException           *
     * --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Null converter argument – throws IllegalArgumentException")
//     void toTimeZone_NullConverter_Throws() {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone("UTC", null), "A null Converter should cause IllegalArgumentException");
//     }
}