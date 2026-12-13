package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toUUID_Test {

    @Mock
    Converter // Mockito will inject a mock Converter
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        reset(mockConverter);
    }

    /**
     * When the map contains a key named "UUID", the method should delegate to
     * {@code converter.convert(uuidValue, UUID.class)} and return the result.
     */
    @Test
    void toUUID_usesUuidKey_whenPresent() {
        // GIVEN
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "123e4567-e89b-12d3-a456-426655440000");
        // Stub the converter to return the expected UUID
        when(mockConverter.convert(eq("123e4567-e89b-12d3-a456-426655440000"), eq(UUID.class))).thenReturn(expected);
        // WHEN
        Object result = MapConversions.toUUID(map, mockConverter);
        // THEN
        assertSame(expected, result, "Result should be the UUID returned by the converter");
        verify(mockConverter, times(1)).convert(eq("123e4567-e89b-12d3-a456-426655440000"), eq(UUID.class));
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * When the map contains both "mostSigBits" and "leastSigBits", the method should
     * convert each to a {@code long} via the converter and construct a new {@code UUID}.
     */
    @Test
    void toUUID_usesMostAndLeastSigBits_whenBothPresent() {
        // GIVEN
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", most);
        map.put("leastSigBits", least);
        // Stub converter.convert for both long conversions
        when(mockConverter.convert(eq(most), eq(long.class))).thenReturn(most);
        when(mockConverter.convert(eq(least), eq(long.class))).thenReturn(least);
        // WHEN
        Object result = MapConversions.toUUID(map, mockConverter);
        // THEN
        assertTrue(result instanceof UUID, "Result should be a UUID instance");
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits(), "Most significant bits should match");
        assertEquals(least, uuid.getLeastSignificantBits(), "Least significant bits should match");
        verify(mockConverter, times(1)).convert(eq(most), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(least), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }

    /**
     * When the map does not contain any of the recognised keys, the method should fall back
     * to the private {@code fromMap} logic which, for a UUID, ultimately returns {@code null}
     * if no suitable data is found.
     */
    @Test
    void toUUID_returnsNull_whenNoRelevantKeys() {
        // GIVEN
        Map<String, Object> emptyMap = new HashMap<>();
        // WHEN
        Object result = MapConversions.toUUID(emptyMap, mockConverter);
        // THEN
        assertNull(result, "Result should be null when map lacks UUID related keys");
        // No conversion should have been attempted
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toUUID_propagatesExceptionFromUuidConversion() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("UUID", "invalid‑uuid‑string");
        // Converter throws IllegalArgumentException for the bad string
        when(mockConverter.convert(eq("invalid‑uuid‑string"), eq(UUID.class))).thenThrow(new IllegalArgumentException("Bad UUID"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, mockConverter), "Converter exception should propagate");
        assertEquals("Bad UUID", ex.getMessage());
        verify(mockConverter, times(1)).convert(eq("invalid‑uuid‑string"), eq(UUID.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_usesMostAndLeastSigBits_whenBothPresent_numericValues() {
        // GIVEN
        long most = 0x1234567890ABCDEFL;
        long least = 0x0FEDCBA098765432L;
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", most);
        map.put("leastSigBits", least);
        // Stub converter to simply return the same long values
        when(mockConverter.convert(eq(most), eq(long.class))).thenReturn(most);
        when(mockConverter.convert(eq(least), eq(long.class))).thenReturn(least);
        // WHEN
        Object result = MapConversions.toUUID(map, mockConverter);
        // THEN
        assertTrue(result instanceof UUID, "Result should be a UUID instance");
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits(), "Most significant bits should match");
        assertEquals(least, uuid.getLeastSignificantBits(), "Least significant bits should match");
        verify(mockConverter, times(1)).convert(eq(most), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(least), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_usesMostAndLeastSigBits_whenBothPresent_stringValues() {
        // GIVEN
        String mostStr = "1234567890123456789";
        String leastStr = "987654321098765432";
        long most = Long.parseLong(mostStr);
        long least = Long.parseLong(leastStr);
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", mostStr);
        map.put("leastSigBits", leastStr);
        // Converter turns the strings into longs
        when(mockConverter.convert(eq(mostStr), eq(long.class))).thenReturn(most);
        when(mockConverter.convert(eq(leastStr), eq(long.class))).thenReturn(least);
        // WHEN
        Object result = MapConversions.toUUID(map, mockConverter);
        // THEN
        assertTrue(result instanceof UUID, "Result should be a UUID instance");
        UUID uuid = (UUID) result;
        assertEquals(most, uuid.getMostSignificantBits());
        assertEquals(least, uuid.getLeastSignificantBits());
        verify(mockConverter, times(1)).convert(eq(mostStr), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(leastStr), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_propagatesExceptionWhenMostSigBitsConversionFails() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "not-a-number");
        map.put("leastSigBits", "0");
        when(mockConverter.convert(eq("not-a-number"), eq(long.class))).thenThrow(new NumberFormatException("For input string: \"not-a-number\""));
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toUUID(map, mockConverter), "NumberFormatException should propagate");
        assertTrue(ex.getMessage().contains("not-a-number"));
        verify(mockConverter, times(1)).convert(eq("not-a-number"), eq(long.class));
        // leastSigBits conversion never happens because the exception aborts the method
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_propagatesExceptionWhenLeastSigBitsConversionFails() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("mostSigBits", "1234567890123456789");
        map.put("leastSigBits", "not‑a‑number");
        when(mockConverter.convert(eq("1234567890123456789"), eq(long.class))).thenReturn(1234567890123456789L);
        when(mockConverter.convert(eq("not‑a‑number"), eq(long.class))).thenThrow(new NumberFormatException("For input string: \"not‑a‑number\""));
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toUUID(map, mockConverter), "NumberFormatException should propagate");
        assertTrue(ex.getMessage().contains("not‑a‑number"));
        verify(mockConverter).convert(eq("1234567890123456789"), eq(long.class));
        verify(mockConverter).convert(eq("not‑a‑number"), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_propagatesClassCastExceptionWhenMostSigBitsConversionFails() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // Boolean value
        map.put("mostSigBits", true);
        map.put("leastSigBits", 0L);
        when(mockConverter.convert(eq(true), eq(long.class))).thenThrow(new ClassCastException("Cannot convert Boolean to long"));
        // WHEN / THEN
        ClassCastException ex = assertThrows(ClassCastException.class, () -> MapConversions.toUUID(map, mockConverter), "ClassCastException should propagate");
        assertTrue(ex.getMessage().contains("Boolean"));
        verify(mockConverter).convert(eq(true), eq(long.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_fallsBackToFromMap_whenNoUuidOrBitsPresent() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("value", "123e4567-e89b-12d3-a456-426655440000");
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // The fallback path eventually calls converter.convert(value, UUID.class)
        when(mockConverter.convert(eq("123e4567-e89b-12d3-a456-426655440000"), eq(UUID.class))).thenReturn(expected);
        // WHEN
        Object result = MapConversions.toUUID(map, mockConverter);
        // THEN
        assertEquals(expected, result, "Result should be the UUID produced by the fallback conversion");
        verify(mockConverter, times(1)).convert(eq("123e4567-e89b-12d3-a456-426655440000"), eq(UUID.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toUUID_fallbackThrowsIllegalArgumentException_whenNoSuitableKey() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "value");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toUUID(map, mockConverter), "Fallback should throw IllegalArgumentException when no suitable key is found");
        // No interaction with the converter is expected because fromMap fails before conversion
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toUUID_throwsClassCastException_whenFromIsNotMap() {
        // GIVEN
        String notAMap = "JustAString";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toUUID(notAMap, mockConverter), "Providing a non‑Map should result in ClassCastException");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toUUID_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toUUID(nullFrom, mockConverter), "Passing null should cause a NullPointerException when the method attempts to dereference the map");
        verifyNoInteractions(mockConverter);
    }
}