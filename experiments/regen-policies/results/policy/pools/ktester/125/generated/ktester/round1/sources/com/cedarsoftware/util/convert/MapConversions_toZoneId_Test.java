package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Method;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toZoneId_Test {

    @Mock
    private Converter mockConverter;

    private static final String ZONE_KEY = MapConversions.ZONE;

    private static final String ID_KEY = MapConversions.ID;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock between tests to avoid interaction leakage
        reset(mockConverter);
    }

    /**
     * When the source map contains a {@code "zone"} entry, {@code toZoneId}
     * must delegate to {@code Converter.convert(Object, Class)} using that value.
     */
    @Test
    void toZoneId_usesZoneKey_whenPresent() {
        // GIVEN
        String zoneIdString = "America/New_York";
        ZoneId expected = ZoneId.of(zoneIdString);
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, zoneIdString);
        when(mockConverter.convert(zoneIdString, ZoneId.class)).thenReturn(expected);
        // WHEN
        ZoneId actual = MapConversions.toZoneId(map, mockConverter);
        // THEN
        assertSame(expected, actual, "Converter should return the ZoneId produced from the 'zone' entry");
        verify(mockConverter, times(1)).convert(zoneIdString, ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * When the source map does not contain a {@code "zone"} entry but does contain an {@code "id"} entry,
     * {@code toZoneId} must use the {@code "id"} value for conversion.
     */
    @Test
    void toZoneId_usesIdKey_whenZoneMissing() {
        // GIVEN
        String idValue = "Europe/Paris";
        ZoneId expected = ZoneId.of(idValue);
        Map<String, Object> map = new HashMap<>();
        map.put(ID_KEY, idValue);
        when(mockConverter.convert(idValue, ZoneId.class)).thenReturn(expected);
        // WHEN
        ZoneId actual = MapConversions.toZoneId(map, mockConverter);
        // THEN
        assertSame(expected, actual, "Converter should return the ZoneId produced from the 'id' entry");
        verify(mockConverter, times(1)).convert(idValue, ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * When neither {@code "zone"} nor {@code "id"} keys are present, the method falls back to the
     * private {@code fromMap} implementation. For a map that does not provide any recognizable
     * ZoneId information, the expected outcome is {@code null}.
     */
//     @Test
//     void toZoneId_returnsNull_whenNoRelevantKeys() {
//         // GIVEN
//         // empty map – no zone/id keys
//         Map<String, Object> map = new HashMap<>();
//         // Use a real Converter so that internal fallback logic can execute without throwing.
//         Converter realConverter = new Converter(new ConverterOptions());
//         // WHEN
//         ZoneId result = MapConversions.toZoneId(map, realConverter);
//         // THEN
//         assertNull(result, "When no 'zone' or 'id' keys are present, conversion should yield null");
//     }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T> T invokeFromMap(Object from, Converter converter, Class<T> type, String[]... keySets) throws Exception {
        Method m = MapConversions.class.getDeclaredMethod("fromMap", Object.class, Converter.class, Class.class, String[][].class);
        m.setAccessible(true);
        // var‑args are passed as separate arguments after the fixed ones
        Object[] args = new Object[keySets.length + 3];
        args[0] = from;
        args[1] = converter;
        args[2] = type;
        System.arraycopy(keySets, 0, args, 3, keySets.length);
        return (T) m.invoke(null, args);
    }

    @Test
    void toZoneId_ignoresIdWhenZonePresent() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, "UTC");
        // should be ignored
        map.put(ID_KEY, "Europe/Paris");
        ZoneId expected = ZoneId.of("UTC");
        when(mockConverter.convert("UTC", ZoneId.class)).thenReturn(expected);
        // WHEN
        ZoneId actual = MapConversions.toZoneId(map, mockConverter);
        // THEN
        assertSame(expected, actual);
        verify(mockConverter, times(1)).convert("UTC", ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toZoneId_usesIdWhenZoneIsNull() throws Exception {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, null);
        map.put(ID_KEY, "Europe/Paris");
        ZoneId expected = ZoneId.of("Europe/Paris");
        when(mockConverter.convert("Europe/Paris", ZoneId.class)).thenReturn(expected);
        // WHEN
        ZoneId actual = MapConversions.toZoneId(map, mockConverter);
        // THEN
        assertSame(expected, actual);
        verify(mockConverter, times(1)).convert("Europe/Paris", ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

//     @Test
//     void toZoneId_fallbackWhenBothKeysNull() throws Exception {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(ZONE_KEY, null);
//         map.put(ID_KEY, null);
//         map.put("offset", "+01:00");
//         // The mock must not be used – fail fast if it is.
//         doAnswer(invocation -> {
//             throw new AssertionError("Converter.convert should not be called in fallback path");
//         }).when(mockConverter).convert(any(), eq(ZoneId.class));
//         // Compute the expected result via the private fromMap method.
//         Converter realConverter = new Converter(new ConverterOptions());
//         ZoneId expected = invokeFromMap(map, realConverter, ZoneId.class, new String[] { ZONE_KEY }, new String[] { ID_KEY });
//         // WHEN
//         ZoneId actual = MapConversions.toZoneId(map, mockConverter);
//         // THEN
//         assertEquals(expected, actual);
//         verifyNoInteractions(mockConverter);
//     }

    @Test
    void toZoneId_throwsClassCastException_whenFromIsNotMap() {
        // GIVEN
        String notAMap = "Not a map";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toZoneId(notAMap, mockConverter), "Casting a non‑Map should raise ClassCastException");
    }

    @Test
    void toZoneId_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneId(nullFrom, mockConverter), "Null 'from' argument should cause NPE when map.get is invoked");
    }

    @Test
    void toZoneId_throwsNullPointerException_whenConverterIsNull_andZonePresent() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, "UTC");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneId(map, null), "Null converter with a present 'zone' should cause NPE");
    }

    @Test
    void toZoneId_throwsNullPointerException_whenConverterIsNull_andIdPresent() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ID_KEY, "Europe/Paris");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneId(map, null), "Null converter with a present 'id' should cause NPE");
    }

    @Test
    void toZoneId_converterReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, "UTC");
        when(mockConverter.convert("UTC", ZoneId.class)).thenReturn(null);
        // WHEN
        ZoneId result = MapConversions.toZoneId(map, mockConverter);
        // THEN
        assertNull(result, "If the converter returns null, the method should return null");
        verify(mockConverter, times(1)).convert("UTC", ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toZoneId_converterThrowsIllegalArgumentException_forNonStringZone() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ZONE_KEY, 12345);
        when(mockConverter.convert(12345, ZoneId.class)).thenThrow(new IllegalArgumentException("Invalid zone value"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneId(map, mockConverter));
        assertEquals("Invalid zone value", ex.getMessage());
        verify(mockConverter, times(1)).convert(12345, ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toZoneId_converterThrowsIllegalStateException_forIdConversion() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(ID_KEY, "Europe/Paris");
        when(mockConverter.convert("Europe/Paris", ZoneId.class)).thenThrow(new IllegalStateException("Conversion failed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MapConversions.toZoneId(map, mockConverter));
        assertEquals("Conversion failed", ex.getMessage());
        verify(mockConverter, times(1)).convert("Europe/Paris", ZoneId.class);
        verifyNoMoreInteractions(mockConverter);
    }

//     @Test
//     void toZoneId_fallbackEmptyMap() throws Exception {
//         // GIVEN
//         Map<String, Object> emptyMap = new HashMap<>();
//         // Ensure the mock is not used.
//         doAnswer(invocation -> {
//             throw new AssertionError("Converter.convert must not be invoked for empty map");
//         }).when(mockConverter).convert(any(), eq(ZoneId.class));
//         // Expected result via private fromMap.
//         Converter realConverter = new Converter(new ConverterOptions());
//         ZoneId expected = invokeFromMap(emptyMap, realConverter, ZoneId.class, new String[] { ZONE_KEY }, new String[] { ID_KEY });
//         // WHEN
//         ZoneId actual = MapConversions.toZoneId(emptyMap, mockConverter);
//         // THEN
//         assertEquals(expected, actual);
//         verifyNoInteractions(mockConverter);
//     }

    @Test
    void toZoneId_fallbackThrowsIllegalArgumentException_whenFromMapFails() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // no recognized keys
        map.put("random", "value");
        // Mock converter that should never be called.
        doAnswer(invocation -> {
            throw new AssertionError("Converter.convert must not be called when fromMap throws");
        }).when(mockConverter).convert(any(), eq(ZoneId.class));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneId(map, mockConverter));
        // Message is implementation‑specific; we only assert the type.
        assertNotNull(ex);
    }
}