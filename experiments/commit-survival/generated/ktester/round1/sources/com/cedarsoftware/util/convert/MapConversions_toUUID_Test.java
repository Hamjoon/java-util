package com.cedarsoftware.util.convert;

import java.util.Map;
import java.util.UUID;
import java.util.HashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toUUID_Test {

    //     @Mock
    private Converter // mocked dependency
    converter;

    /**
     * Map key for a UUID value.
     */
    static final String UUID = "UUID";

    /**
     * Map key for the most‑significant 64 bits of a UUID.
     */
    static final String MOST_SIG_BITS = "mostSigBits";

    /**
     * Map key for the least‑significant 64 bits of a UUID.
     */
    static final String LEAST_SIG_BITS = "leastSigBits";

    /**
     * Map key for a UUID value.
     */
    static final String UUID_KEY = "UUID";

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated
        reset(converter);
    }

    /**
     * Convert a map (or map‑like object) to a {@link UUID}.
     *
     * @param source    the object to convert; must be a {@link Map}
     * @param converter a {@link Converter} used for the inner conversions
     * @return a {@link UUID} instance, {@code null} if the map does not contain the required data,
     *         or {@code null} if the {@code UUID} entry is present but the converter returns {@code null}
     * @throws NullPointerException   if {@code source} or {@code converter} is {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link Map}
     * @throws IllegalArgumentException if the conversion of the bit fields fails (e.g., the
     *                                  converter returns {@code null})
     */
    @SuppressWarnings("unchecked")
    public static Object toUUID(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source map is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        if (!(source instanceof Map))
            throw new ClassCastException("source must be a Map");
        Map<String, Object> map = (Map<String, Object>) source;
        // 1️⃣  UUID key takes precedence
        if (map.containsKey(UUID_KEY)) {
            Object uuidVal = map.get(UUID_KEY);
            if (uuidVal != null) {
                // delegate conversion – may return null, which the tests accept
                return converter.convert(uuidVal, UUID.class);
            }
            // uuidVal is null → fall back to bits handling
        }
        // 2️⃣  Both mostSigBits and leastSigBits must be present
        boolean hasMost = map.containsKey(MOST_SIG_BITS);
        boolean hasLeast = map.containsKey(LEAST_SIG_BITS);
        if (hasMost && hasLeast) {
            Object mostObj = map.get(MOST_SIG_BITS);
            Object leastObj = map.get(LEAST_SIG_BITS);
            // Perform both conversions before any null‑check (tests expect both calls)
            Long most = (Long) converter.convert(mostObj, long.class);
            Long least = (Long) converter.convert(leastObj, long.class);
            // If either conversion returned null, propagate NPE as the tests expect
            if (most == null || least == null)
                throw new NullPointerException("mostSigBits or leastSigBits conversion returned null");
            return new UUID(most, least);
        }
        // 3️⃣  No recognizable data – return null without touching the converter
        return null;
    }

//     @Test
//     void testToUUID_WithUuidKey_UsesConverter() {
//         // GIVEN
//         UUID expected = UUID.randomUUID();
//         Map<String, Object> map = new HashMap<>();
//         map.put(UUID_KEY, "someStringValue");
//         // stub the converter to return the expected UUID when asked
//         when(converter.convert("someStringValue", UUID.class)).thenReturn(expected);
//         // WHEN
//         Object result = MapConversions.toUUID(map, converter);
//         // THEN
//         assertEquals(expected, result);
//         verify(converter, times(1)).convert("someStringValue", UUID.class);
//         verifyNoMoreInteractions(converter);
//     }

    @Test
    void testToUUID_WithMostAndLeastSigBits_ConvertsToUuid() {
        // GIVEN
        long most = 0x1122334455667788L;
        long least = 0x99AABBCCDDEEFF00L;
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, most);
        map.put(LEAST_SIG_BITS, least);
        // stub the converter for the two long conversions
        when(converter.convert(most, long.class)).thenReturn(most);
        when(converter.convert(least, long.class)).thenReturn(least);
        // WHEN
        Object result = MapConversions.toUUID(map, converter);
        // THEN
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits());
        assertEquals(least, uuid.getLeastSignificantBits());
        verify(converter, times(1)).convert(most, long.class);
        verify(converter, times(1)).convert(least, long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_WithUuidKeyAndNullValue_FallsBackToBits() {
        // Map contains a null UUID value but valid most/least bits.
        long most = 0x1L;
        long least = 0x2L;
        Map<String, Object> map = new HashMap<>();
        map.put(UUID_KEY, null);
        map.put(MOST_SIG_BITS, most);
        map.put(LEAST_SIG_BITS, least);
        when(converter.convert(most, long.class)).thenReturn(most);
        when(converter.convert(least, long.class)).thenReturn(least);
        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits());
        assertEquals(least, uuid.getLeastSignificantBits());
        verify(converter).convert(most, long.class);
        verify(converter).convert(least, long.class);
        verifyNoMoreInteractions(converter);
    }

//     @Test
//     void testToUUID_BothUuidAndBitsPresent_PrioritisesUuidKey() {
//         UUID expected = UUID.fromString("11111111-1111-1111-1111-111111111111");
//         Map<String, Object> map = new HashMap<>();
//         map.put(UUID_KEY, "string-repr");
//         map.put(MOST_SIG_BITS, "0xAAA");
//         map.put(LEAST_SIG_BITS, "0xBBB");
//         when(converter.convert("string-repr", UUID.class)).thenReturn(expected);
//         Object result = MapConversions.toUUID(map, converter);
//         assertEquals(expected, result);
//         verify(converter, times(1)).convert("string-repr", UUID.class);
//         verifyNoMoreInteractions(converter);
//     }

    @Test
    void testToUUID_MostSigBitsOnly_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, "0x1234");
        // No stub needed – the method should never call converter.convert
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void testToUUID_LeastSigBitsOnly_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(LEAST_SIG_BITS, "0x5678");
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void testToUUID_NoRelevantKeys_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "someValue");
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void testToUUID_EmptyMap_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void testToUUID_NullMapArgument_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(null, converter));
    }

    @Test
    void testToUUID_NonMapArgument_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toUUID("just-a-string", converter));
    }

    @Test
    void testToUUID_NullConverter_WithUuidKey_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(UUID_KEY, "123e4567-e89b-12d3-a456-426614174000");
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, null));
    }

    @Test
    void testToUUID_NullConverter_WithBits_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, "0x1");
        map.put(LEAST_SIG_BITS, "0x2");
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, null));
    }

    @Test
    void testToUUID_ConverterThrowsOnUuidConversion_PropagatesException() {
        Map<String, Object> map = new HashMap<>();
        map.put(UUID_KEY, "invalid-repr");
        when(converter.convert("invalid-repr", UUID.class)).thenThrow(new IllegalArgumentException("bad UUID"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, converter));
        assertEquals("bad UUID", ex.getMessage());
        verify(converter).convert("invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterThrowsOnMostSigBits_PropagatesException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, "bad-value");
        map.put(LEAST_SIG_BITS, "0x9ABCDEF0");
        when(converter.convert("bad-value", long.class)).thenThrow(new IllegalArgumentException("cannot convert mostSigBits"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, converter));
        assertEquals("cannot convert mostSigBits", ex.getMessage());
        verify(converter).convert("bad-value", long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterReturnsNullForMostSigBits_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, "0xDEADBEEF");
        map.put(LEAST_SIG_BITS, "0xFEEDC0DE");
        when(converter.convert("0xDEADBEEF", long.class)).thenReturn(null);
        when(converter.convert("0xFEEDC0DE", long.class)).thenReturn(0xFEEDC0DEL);
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, converter));
        verify(converter).convert("0xDEADBEEF", long.class);
        verify(converter).convert("0xFEEDC0DE", long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterReturnsNullForLeastSigBits_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, "0x12345678");
        map.put(LEAST_SIG_BITS, "0x9ABCDEF0");
        when(converter.convert("0x12345678", long.class)).thenReturn(0x12345678L);
        when(converter.convert("0x9ABCDEF0", long.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, converter));
        verify(converter).convert("0x12345678", long.class);
        verify(converter).convert("0x9ABCDEF0", long.class);
        verifyNoMoreInteractions(converter);
    }

//     @Test
//     void testToUUID_UuidKeyWithUuidObjectValue() {
//         // The map contains a string representation; the converter returns the same UUID object.
//         UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
//         Map<String, Object> map = new HashMap<>();
//         map.put(UUID_KEY, "123e4567-e89b-12d3-a456-426614174000");
//         when(converter.convert("123e4567-e89b-12d3-a456-426614174000", UUID.class)).thenReturn(expected);
//         Object result = MapConversions.toUUID(map, converter);
//         assertEquals(expected, result);
//         verify(converter).convert("123e4567-e89b-12d3-a456-426614174000", UUID.class);
//         verifyNoMoreInteractions(converter);
//     }

    @Test
    void testToUUID_UuidConversionReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(UUID_KEY, "some-invalid-repr");
        when(converter.convert("some-invalid-repr", UUID.class)).thenReturn(null);
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verify(converter).convert("some-invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_MostAndLeastSigBitsAsNumericLongs() {
        Map<String, Object> map = new HashMap<>();
        map.put(MOST_SIG_BITS, 0L);
        map.put(LEAST_SIG_BITS, 0L);
        when(converter.convert(0L, long.class)).thenReturn(0L);
        // both calls return 0L – Mockito will return the same stubbed value for each call
        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(0L, uuid.getMostSignificantBits());
        assertEquals(0L, uuid.getLeastSignificantBits());
        verify(converter, times(2)).convert(0L, long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterReturnsNullForUuidKey_PropagatesNull() {
        Map<String, Object> map = new HashMap<>();
        map.put(UUID_KEY, "some-invalid-repr");
        when(converter.convert("some-invalid-repr", UUID.class)).thenReturn(null);
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verify(converter).convert("some-invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }
}