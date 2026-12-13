package com.cedarsoftware.util.convert;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toTimeZone_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        converter = null;
    }

    /**
     * Convenience factory for a map containing a single {@code "zone"} entry.
     */
//     private static Map<String, Object> mapWithZone(Object zoneValue) {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, zoneValue);
//         return map;
//     }

//     private static Stream<Arguments> validMapConversions() {
//         return // plain String zone
//         Stream.// plain String zone
//         of(// GMT offset string
//         Arguments.of("America/New_York", TimeZone.getTimeZone("America/New_York")), // ZoneId instance
//         Arguments.of("GMT+02:00", TimeZone.getTimeZone("GMT+02:00")), // ZoneOffset instance
//         Arguments.of(ZoneId.of("Europe/Paris"), TimeZone.getTimeZone("Europe/Paris")), // TimeZone instance (should be returned unchanged)
//         Arguments.of(ZoneOffset.ofHoursMinutes(2, 0), TimeZone.getTimeZone("GMT+02:00")), // ZoneId inside map (non‑String value)
//         Arguments.of(TimeZone.getTimeZone("UTC"), TimeZone.getTimeZone("UTC")), // ZoneOffset inside map
//         Arguments.of(ZoneId.of("Asia/Tokyo"), TimeZone.getTimeZone("Asia/Tokyo")), // TimeZone inside map
//         Arguments.of(ZoneOffset.of("-05:00"), TimeZone.getTimeZone("GMT-05:00")), // Offset string without GMT prefix
//         Arguments.of(TimeZone.getTimeZone("UTC"), TimeZone.getTimeZone("UTC")), // Map with extra unrelated keys
//         Arguments.of("+03:00", TimeZone.getTimeZone("GMT+03:00")), Arguments.of(new HashMap<String, Object>() {
// 
//             {
//                 put(MapConversions.ZONE, "Europe/London");
//                 put("extra", "ignored");
//                 put("another", 123);
//             }
//         }, TimeZone.getTimeZone("Europe/London")));
//     }

//     private static Stream<Arguments> validDirectStringConversions() {
//         return // leading/trailing whitespace should be trimmed
//         Stream.// leading/trailing whitespace should be trimmed
//         of(// explicit GMT
//         Arguments.of("Europe/Paris", TimeZone.getTimeZone("Europe/Paris")), Arguments.of("  America/New_York  ", TimeZone.getTimeZone("America/New_York")), Arguments.of("GMT", TimeZone.getTimeZone("GMT")));
//     }

//     private static Stream<Arguments> unsupportedValueTypes() {
//         return // List as direct input
//         Stream.// List as direct input
//         of(// List as map value
//         Arguments.of(Arrays.asList("America/New_York"), IllegalArgumentException.class), // Integer as direct input
//         Arguments.of(mapWithZone(Arrays.asList("GMT")), IllegalArgumentException.class), // Generic Object
//         Arguments.of(42, IllegalArgumentException.class), // Nested Map as zone value
//         Arguments.of(new Object(), IllegalArgumentException.class), // StringBuilder (CharSequence but not String)
//         Arguments.of(mapWithZone(new HashMap<>()), IllegalArgumentException.class), Arguments.of(new StringBuilder("Europe/Paris"), IllegalArgumentException.class));
//     }

    /**
     * Convert the given source object to the requested target type.
     *
     * @param source      the object to convert (may be {@code null})
     * @param targetClass the class we want to convert to
     * @param <T>         the target type
     * @return the converted value
     * @throws RuntimeException if conversion cannot be performed
     */
//     <T> T convert(Object source, Class<T> targetClass);

    /**
     * Verify that a map containing the key {@code "zone"} with a valid zone ID
     * string is converted to the corresponding {@link TimeZone}.
     */
//     @Test
//     void testToTimeZone_WithValidZoneString() {
//         // given
//         Map<String, Object> source = new HashMap<>();
//         source.put(MapConversions.ZONE, "UTC");
//         // when
//         TimeZone tz = MapConversions.toTimeZone(source, converter);
//         // then
//         assertNotNull(tz, "TimeZone should not be null for a valid zone string");
//         assertEquals(TimeZone.getTimeZone("UTC"), tz, "Returned TimeZone should match the requested zone");
//     }

    /**
     * Verify that when the source map does not contain the required {@code "zone"} key,
     * the conversion returns {@code null}.
     */
//     @Test
//     void testToTimeZone_MissingZoneKeyReturnsNull() {
//         // given
//         Map<String, Object> source = new HashMap<>();
//         source.put("someOtherKey", "value");
//         // when
//         TimeZone tz = MapConversions.toTimeZone(source, converter);
//         // then
//         assertNull(tz, "TimeZone should be null when the 'zone' key is absent");
//     }

    /**
     * Verify that passing a non‑map object (e.g., a plain String) results in {@code null}
     * because {@code fromMap} cannot extract a zone identifier.
     */
//     @Test
//     void testToTimeZone_NonMapInputReturnsNull() {
//         // given
//         String notAMap = "GMT";
//         // when
//         TimeZone tz = MapConversions.toTimeZone(notAMap, converter);
//         // then
//         assertNull(tz, "TimeZone should be null when the source is not a Map");
//     }

//     @ParameterizedTest(name = "[{index}] map zone={0}")
//     @MethodSource("validMapConversions")
//     void testToTimeZone_ValidMapConversions(Object zoneValue, TimeZone expected) {
//         // given
//         Map<String, Object> source = mapWithZone(zoneValue);
//         // when
//         TimeZone tz = MapConversions.toTimeZone(source, converter);
//         // then
//         assertNotNull(tz, "Resulting TimeZone must not be null");
//         assertEquals(expected.getID(), tz.getID(), () -> "Expected TimeZone ID " + expected.getID() + " but got " + tz.getID());
//     }

//     @ParameterizedTest(name = "[{index}] direct string ''{0}''")
//     @MethodSource("validDirectStringConversions")
//     void testToTimeZone_DirectStringInput(String zoneString, TimeZone expected) {
//         // when
//         TimeZone tz = MapConversions.toTimeZone(zoneString, converter);
//         // then
//         assertNotNull(tz);
//         assertEquals(expected.getID(), tz.getID());
//     }

//     @Test
//     void testToTimeZone_DirectZoneId() {
//         ZoneId zid = ZoneId.of("Europe/Paris");
//         TimeZone tz = MapConversions.toTimeZone(zid, converter);
//         assertNotNull(tz);
//         assertEquals("Europe/Paris", tz.getID());
//     }

//     @Test
//     void testToTimeZone_DirectZoneOffset() {
//         ZoneOffset zo = ZoneOffset.ofHours(2);
//         TimeZone tz = MapConversions.toTimeZone(zo, converter);
//         assertNotNull(tz);
//         assertEquals("GMT+02:00", tz.getID());
//     }

//     @Test
//     void testToTimeZone_DirectCalendar() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         TimeZone tz = MapConversions.toTimeZone(cal, converter);
//         assertNotNull(tz);
//         assertEquals("America/Los_Angeles", tz.getID());
//     }

//     @Test
//     void testToTimeZone_MapMissingZoneKeyReturnsNull() {
//         Map<String, Object> source = new HashMap<>();
//         source.put("someOtherKey", "value");
//         assertNull(MapConversions.toTimeZone(source, converter));
//     }

//     @Test
//     void testToTimeZone_NullSourceReturnsNull() {
//         assertNull(MapConversions.toTimeZone(null, converter));
//     }

//     @Test
//     void testToTimeZone_MapZoneKeyNullReturnsNull() {
//         Map<String, Object> source = mapWithZone(null);
//         assertNull(MapConversions.toTimeZone(source, converter));
//     }

//     @Test
//     void testToTimeZone_MapZoneNonStringNonConvertibleThrowsIllegalArgument() {
//         // Integer
//         Map<String, Object> source = mapWithZone(12345);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toTimeZone(source, converter));
//     }

//     @Test
//     void testToTimeZone_InvalidZoneStringFallsBackToGMT() {
//         // TimeZone.getTimeZone returns "GMT" when the ID is unknown.
//         String bogus = "Invalid/Zone/Name";
//         TimeZone tz = MapConversions.toTimeZone(bogus, converter);
//         assertNotNull(tz);
//         assertEquals("GMT", tz.getID());
//     }

//     @ParameterizedTest(name = "[{index}] unsupported type {0}")
//     @MethodSource("unsupportedValueTypes")
//     void testToTimeZone_UnsupportedValueTypes(Object unsupported, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MapConversions.toTimeZone(unsupported, converter));
//     }

//     @Test
//     void testToTimeZone_NullConverterThrowsException() {
//         Map<String, Object> source = mapWithZone("America/Los_Angeles");
//         // The implementation will eventually call a method on the converter,
//         // which will cause a NullPointerException.
//         assertThrows(NullPointerException.class, () -> MapConversions.toTimeZone(source, null));
//     }

//     @Test
//     void testToTimeZone_FaultyConverterThrowsConversionException(@Mock Converter faultyConverter) {
//         // Simulate a converter that always throws a RuntimeException (or a
//         // specific ConversionException) when asked to convert.
//         when(faultyConverter.convert(any(), any())).thenThrow(new RuntimeException("conversion failed"));
//         Map<String, Object> source = mapWithZone("America/Los_Angeles");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toTimeZone(source, faultyConverter));
//         assertEquals("conversion failed", ex.getMessage());
//     }

//     @Test
//     void testToTimeZone_ConverterThrowsRuntimeException(@Mock Converter runtimeExceptionConverter) {
//         when(runtimeExceptionConverter.convert(any(), any())).thenThrow(new RuntimeException("unexpected runtime"));
//         Map<String, Object> source = mapWithZone("America/Los_Angeles");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toTimeZone(source, runtimeExceptionConverter));
//         assertEquals("unexpected runtime", ex.getMessage());
//     }

//     @Test
//     void testToTimeZone_KeyCaseSensitivityReturnsNull() {
//         Map<String, Object> source = new HashMap<>();
//         // uppercase key – should be ignored
//         source.put("ZONE", "Europe/Paris");
//         assertNull(MapConversions.toTimeZone(source, converter));
//     }

//     @Test
//     void testToTimeZone_EmptyStringReturnsNull() {
//         assertNull(MapConversions.toTimeZone("", converter));
//     }
}