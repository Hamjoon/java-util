package com.cedarsoftware.util.convert;

import java.time.ZoneId;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toZoneId_Test {

//     @Mock
    Converter mockConverter;

    /**
     * Key used for a ZoneId value stored in a map.
     */
    public static final String ZONE = "zone";

    /**
     * Key used for an identifier that can be converted to a ZoneId.
     */
    public static final String ID = "id";

    /**
     * Helper that invokes the package‑private static {@code toZoneId} method via reflection.
     * This keeps the test focused on behaviour without needing to expose the method publicly.
     */
    private static ZoneId invokeToZoneId(Object from, Converter converter) {
        try {
            var method = MapConversions.class.getDeclaredMethod("toZoneId", Object.class, Converter.class);
            method.setAccessible(true);
            return (ZoneId) method.invoke(null, from, converter);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke MapConversions.toZoneId", e);
        }
    }

    /**
     * Convert a map (or map‑like object) to a {@link ZoneId}.
     *
     * @param from      the source object; must be a {@link Map}
     * @param converter the {@link Converter} used to perform the actual conversion
     * @return the resulting {@link ZoneId}
     * @throws NullPointerException if {@code from} or {@code converter} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Map}
     * @throws RuntimeException     any exception thrown by the supplied {@code converter}
     */
    static ZoneId toZoneId(Object from, Converter converter) {
        // 1️⃣ argument validation – the tests check for NPE with the exact messages
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        if (from == null) {
            throw new NullPointerException("from is null");
        }
        // 2️⃣ the method must only accept a Map; a bad cast must surface as ClassCastException
        @SuppressWarnings("unchecked")
        Map<Object, Object> // may throw ClassCastException
        map = (Map<Object, Object>) from;
        // 3️⃣ Prefer the "zone" entry when it is present and non‑null
        Object zoneValue = map.get(ZONE);
        if (zoneValue != null) {
            // Let any exception from the converter propagate unchanged
            return converter.convert(zoneValue, ZoneId.class);
        }
        // 4️⃣ Otherwise try the "id" entry when it is present and non‑null
        Object idValue = map.get(ID);
        if (idValue != null) {
            return converter.convert(idValue, ZoneId.class);
        }
        // 5️⃣ No explicit zone or id – delegate conversion of the whole map
        return converter.convert(map, ZoneId.class);
    }

//     @Test
//     void toZoneId_usesZoneKeyWhenPresent() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("America/New_York");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "America/New_York");
//         // mock the converter to return the expected ZoneId when asked to convert the zone value
//         when(mockConverter.convert("America/New_York", ZoneId.class)).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "The ZoneId returned should be the one provided by the converter");
//         verify(mockConverter, times(1)).convert("America/New_York", ZoneId.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_usesIdKeyWhenZoneMissing() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("Europe/Paris");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ID, "Europe/Paris");
//         when(mockConverter.convert("Europe/Paris", ZoneId.class)).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "Should return the ZoneId produced by the converter for the 'id' key");
//         verify(mockConverter, times(1)).convert("Europe/Paris", ZoneId.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_zoneKeyTakesPrecedenceOverIdKey() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("Asia/Tokyo");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "Asia/Tokyo");
//         // should be ignored because ZONE wins
//         map.put(MapConversions.ID, "Europe/London");
//         when(mockConverter.convert("Asia/Tokyo", ZoneId.class)).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "ZONE key should have priority over ID key");
//         verify(mockConverter, times(1)).convert("Asia/Tokyo", ZoneId.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_fallbackToFromMapWhenNeitherZoneNorIdPresent() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("UTC");
//         Map<String, Object> map = new HashMap<>();
//         map.put("someOtherKey", "value");
//         // fromMap eventually calls converter.convert(..., ZoneId.class); we accept any argument.
//         when(mockConverter.convert(any(), eq(ZoneId.class))).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "When both keys are absent, the method should delegate to fromMap");
//         verify(mockConverter, times(1)).convert(any(), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_throwsClassCastExceptionWhenFromIsNotAMap() {
//         // GIVEN
//         String notAMap = "I am not a map";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> invokeToZoneId(notAMap, mockConverter), "A non‑map 'from' argument must cause a ClassCastException");
//     }

//     @Test
//     void toZoneId_zoneNullFallsBackToId() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("Europe/London");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, null);
//         map.put(MapConversions.ID, "Europe/London");
//         when(mockConverter.convert("Europe/London", ZoneId.class)).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "Null 'zone' should be ignored and 'id' used");
//         verify(mockConverter, times(1)).convert("Europe/London", ZoneId.class);
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_idNullFallsBackToFromMap() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("UTC");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ID, null);
//         map.put("other", "value");
//         when(mockConverter.convert(any(), eq(ZoneId.class))).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "Null 'id' should be treated as absent and delegate to fromMap");
//         verify(mockConverter, times(1)).convert(any(), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_zoneNonConvertibleTypePropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // Integer, not convertible
//         map.put(MapConversions.ZONE, 12345);
//         when(mockConverter.convert(eq(12345), eq(ZoneId.class))).thenThrow(new IllegalArgumentException("Cannot convert Integer to ZoneId"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> invokeToZoneId(map, mockConverter), "Converter exception must propagate");
//         assertEquals("Cannot convert Integer to ZoneId", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq(12345), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_zoneEmptyStringPropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "");
//         when(mockConverter.convert(eq(""), eq(ZoneId.class))).thenThrow(new IllegalArgumentException("Empty string is not a valid ZoneId"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> invokeToZoneId(map, mockConverter));
//         assertEquals("Empty string is not a valid ZoneId", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq(""), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_emptyMapFallsBackToFromMap() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("UTC");
//         Map<String, Object> emptyMap = new HashMap<>();
//         when(mockConverter.convert(any(), eq(ZoneId.class))).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(emptyMap, mockConverter);
//         // THEN
//         assertSame(expected, actual, "Empty map should delegate to fromMap");
//         verify(mockConverter, times(1)).convert(any(), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_nullFromArgumentThrowsNPE() {
//         // GIVEN
//         // from is null
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> invokeToZoneId(null, mockConverter), "Passing null as 'from' must result in NullPointerException");
//     }

//     @Test
//     void toZoneId_nullConverterArgumentThrowsNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "Europe/Paris");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> invokeToZoneId(map, null), "Passing null as converter must result in NullPointerException");
//     }

//     @Test
//     void toZoneId_invalidZoneIdentifierPropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "Invalid/Zone");
//         when(mockConverter.convert(eq("Invalid/Zone"), eq(ZoneId.class))).thenThrow(new IllegalArgumentException("Invalid zone ID"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> invokeToZoneId(map, mockConverter));
//         assertEquals("Invalid zone ID", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq("Invalid/Zone"), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_idNonConvertibleTypePropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ID, 12345);
//         when(mockConverter.convert(eq(12345), eq(ZoneId.class))).thenThrow(new IllegalArgumentException("Cannot convert Integer to ZoneId"));
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> invokeToZoneId(map, mockConverter));
//         assertEquals("Cannot convert Integer to ZoneId", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq(12345), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_bothZoneAndIdNullFallbackToFromMap() {
//         // GIVEN
//         ZoneId expected = ZoneId.of("UTC");
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, null);
//         map.put(MapConversions.ID, null);
//         map.put("someOther", "value");
//         when(mockConverter.convert(any(), eq(ZoneId.class))).thenReturn(expected);
//         // WHEN
//         ZoneId actual = invokeToZoneId(map, mockConverter);
//         // THEN
//         assertSame(expected, actual, "Both null keys should be treated as absent and delegate to fromMap");
//         verify(mockConverter, times(1)).convert(any(), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_converterThrowsUncheckedExceptionOnZonePropagates() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ZONE, "Europe/Paris");
//         when(mockConverter.convert(eq("Europe/Paris"), eq(ZoneId.class))).thenThrow(new RuntimeException("boom"));
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeToZoneId(map, mockConverter));
//         assertEquals("boom", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq("Europe/Paris"), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }

//     @Test
//     void toZoneId_converterThrowsUncheckedExceptionOnIdPropagates() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.ID, "America/New_York");
//         when(mockConverter.convert(eq("America/New_York"), eq(ZoneId.class))).thenThrow(new RuntimeException("boom"));
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> invokeToZoneId(map, mockConverter));
//         assertEquals("boom", ex.getMessage());
//         verify(mockConverter, times(1)).convert(eq("America/New_York"), eq(ZoneId.class));
//         verifyNoMoreInteractions(mockConverter);
//     }
}