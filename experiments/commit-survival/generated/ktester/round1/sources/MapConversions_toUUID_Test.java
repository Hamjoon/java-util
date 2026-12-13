package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.CompactLinkedMap;

@ExtendWith(MockitoExtension.class)
class MapConversions_toUUID_Test {

    @Mock
    private Converter // mocked dependency
    converter;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests isolated
        reset(converter);
    }

    @Test
    void testToUUID_WithUuidKey_UsesConverter() {
        // GIVEN
        UUID expected = UUID.randomUUID();
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "someStringValue");
        // stub the converter to return the expected UUID when asked
        when(converter.convert("someStringValue", UUID.class)).thenReturn(expected);
        // WHEN
        Object result = MapConversions.toUUID(map, converter);
        // THEN
        assertEquals(expected, result);
        verify(converter, times(1)).convert("someStringValue", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_WithMostAndLeastSigBits_ConvertsToUuid() {
        // GIVEN
        long most = 0x1122334455667788L;
        long least = 0x99AABBCCDDEEFF00L;
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", most);
        map.put("leastSigBits", least);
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
        map.put("UUID", null);
        map.put("mostSigBits", most);
        map.put("leastSigBits", least);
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

    @Test
    void testToUUID_BothUuidAndBitsPresent_PrioritisesUuidKey() {
        UUID expected = UUID.fromString("11111111-1111-1111-1111-111111111111");
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "string-repr");
        map.put("mostSigBits", "0xAAA");
        map.put("leastSigBits", "0xBBB");
        when(converter.convert("string-repr", UUID.class)).thenReturn(expected);
        Object result = MapConversions.toUUID(map, converter);
        assertEquals(expected, result);
        verify(converter, times(1)).convert("string-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_MostSigBitsOnly_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "0x1234");
        // No stub needed – the method should never call converter.convert
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verifyNoInteractions(converter);
    }

    @Test
    void testToUUID_LeastSigBitsOnly_FallsBackToFromMap_ReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("leastSigBits", "0x5678");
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
        map.put("UUID", "123e4567-e89b-12d3-a456-426614174000");
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, null));
    }

    @Test
    void testToUUID_NullConverter_WithBits_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "0x1");
        map.put("leastSigBits", "0x2");
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, null));
    }

    @Test
    void testToUUID_ConverterThrowsOnUuidConversion_PropagatesException() {
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "invalid-repr");
        when(converter.convert("invalid-repr", UUID.class)).thenThrow(new IllegalArgumentException("bad UUID"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, converter));
        assertEquals("bad UUID", ex.getMessage());
        verify(converter).convert("invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterThrowsOnMostSigBits_PropagatesException() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "bad-value");
        map.put("leastSigBits", "0x9ABCDEF0");
        when(converter.convert("bad-value", long.class)).thenThrow(new IllegalArgumentException("cannot convert mostSigBits"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, converter));
        assertEquals("cannot convert mostSigBits", ex.getMessage());
        verify(converter).convert("bad-value", long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_ConverterReturnsNullForMostSigBits_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "0xDEADBEEF");
        map.put("leastSigBits", "0xFEEDC0DE");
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
        map.put("mostSigBits", "0x12345678");
        map.put("leastSigBits", "0x9ABCDEF0");
        when(converter.convert("0x12345678", long.class)).thenReturn(0x12345678L);
        when(converter.convert("0x9ABCDEF0", long.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(map, converter));
        verify(converter).convert("0x12345678", long.class);
        verify(converter).convert("0x9ABCDEF0", long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_CompactLinkedMapImplementation() {
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("mostSigBits", "0x1111111111111111");
        map.put("leastSigBits", "0x2222222222222222");
        long most = 0x1111111111111111L;
        long least = 0x2222222222222222L;
        when(converter.convert("0x1111111111111111", long.class)).thenReturn(most);
        when(converter.convert("0x2222222222222222", long.class)).thenReturn(least);
        Object result = MapConversions.toUUID(map, converter);
        assertTrue(result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits());
        assertEquals(least, uuid.getLeastSignificantBits());
        verify(converter).convert("0x1111111111111111", long.class);
        verify(converter).convert("0x2222222222222222", long.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_UuidKeyWithUuidObjectValue() {
        // The map contains a string representation; the converter returns the same UUID object.
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "123e4567-e89b-12d3-a456-426614174000");
        when(converter.convert("123e4567-e89b-12d3-a456-426614174000", UUID.class)).thenReturn(expected);
        Object result = MapConversions.toUUID(map, converter);
        assertEquals(expected, result);
        verify(converter).convert("123e4567-e89b-12d3-a456-426614174000", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_UuidConversionReturnsNull() {
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "some-invalid-repr");
        when(converter.convert("some-invalid-repr", UUID.class)).thenReturn(null);
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verify(converter).convert("some-invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }

    @Test
    void testToUUID_MostAndLeastSigBitsAsNumericLongs() {
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", 0L);
        map.put("leastSigBits", 0L);
        when(converter.convert(0L, long.class)).thenReturn(0L);
        // both calls return 0L
        when(converter.convert(0L, long.class)).thenReturn(0L);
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
        map.put("UUID", "some-invalid-repr");
        when(converter.convert("some-invalid-repr", UUID.class)).thenReturn(null);
        Object result = MapConversions.toUUID(map, converter);
        assertNull(result);
        verify(converter).convert("some-invalid-repr", UUID.class);
        verifyNoMoreInteractions(converter);
    }
}
