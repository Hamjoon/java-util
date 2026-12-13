package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class MapUtilities_mapOfEntries_Test {

    @Test
    void testMapOfEntries_NullOrEmpty() {
        // Null array should produce an empty unmodifiable map
        // Explicit generic type arguments and a cast are required so the compiler can infer K and V.
        @SuppressWarnings("unchecked")
        Map<Object, Object> nullResult = MapUtilities.<Object, Object>mapOfEntries((Map.Entry<Object, Object>[]) null);
        assertNotNull(nullResult);
        assertTrue(nullResult.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> nullResult.put("a", "b"));
        // Empty array should behave the same
        Map<Object, Object> emptyResult = MapUtilities.mapOfEntries();
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> emptyResult.put("a", "b"));
    }

    @Test
    void testMapOfEntries_NormalEntries() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("one", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("two", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("three", 3);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2, e3);
        // Verify contents
        assertEquals(3, map.size());
        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
        // Verify ordering (LinkedHashMap preserves insertion order)
        Set<String> keyOrder = map.keySet();
        assertEquals("[one, two, three]", keyOrder.toString());
        // Verify map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> map.put("four", 4));
    }

    @Test
    void testMapOfEntries_DuplicateKeyOverrides() {
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("dup", 1);
        // later entry should win
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("dup", 2);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2);
        assertEquals(1, map.size());
        assertEquals(2, map.get("dup"));
    }

    @Test
    void testMapOfEntries_NullEntryThrows() {
        Map.Entry<String, Integer> good = new AbstractMap.SimpleEntry<>("good", 1);
        Map.Entry<String, Integer> nullEntry = null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapUtilities.mapOfEntries(good, nullEntry));
        assertEquals("Entries must not be null.", ex.getMessage());
    }

    @Test
    void testMapOfEntries_UnmodifiableView() {
        Map.Entry<String, String> e1 = new AbstractMap.SimpleEntry<>("k", "v");
        Map<String, String> result = MapUtilities.mapOfEntries(e1);
        // The map returned must be unmodifiable – any mutating operation should fail
        // same reference
        assertTrue(Collections.unmodifiableMap(result) == result);
        assertThrows(UnsupportedOperationException.class, () -> result.remove("k"));
        assertThrows(UnsupportedOperationException.class, () -> result.clear());
    }

    @Test
    void testMapOfEntries_NullKeyIsAllowed() {
        // LinkedHashMap permits null keys; the utility should not reject them.
        Map.Entry<String, String> nullKeyEntry = new AbstractMap.SimpleEntry<>(null, "nullKeyValue");
        Map<String, String> map = MapUtilities.mapOfEntries(nullKeyEntry);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertEquals("nullKeyValue", map.get(null));
        // Verify unmodifiable behaviour
        assertThrows(UnsupportedOperationException.class, () -> map.put("x", "y"));
    }

    @Test
    void testMapOfEntries_NullValueIsAllowed() {
        // LinkedHashMap permits null values; the utility should store them.
        Map.Entry<String, String> nullValueEntry = new AbstractMap.SimpleEntry<>("nullValueKey", null);
        Map<String, String> map = MapUtilities.mapOfEntries(nullValueEntry);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("nullValueKey"));
        assertNull(map.get("nullValueKey"));
        // Verify unmodifiable behaviour
        assertThrows(UnsupportedOperationException.class, () -> map.remove("nullValueKey"));
    }

    @Test
    void testMapOfEntries_NullKeyAndValueAreAllowed() {
        Map.Entry<String, String> nullBoth = new AbstractMap.SimpleEntry<>(null, null);
        Map<String, String> map = MapUtilities.mapOfEntries(nullBoth);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
        // Unmodifiable check
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }

    @Test
    void testMapOfEntries_GenericTypesWorkForDifferentKeyValueClasses() {
        // Use LocalDate as key and BigDecimal as value to ensure generics are handled.
        LocalDate today = LocalDate.now();
        Map.Entry<LocalDate, BigDecimal> entry = new AbstractMap.SimpleEntry<>(today, BigDecimal.TEN);
        Map<LocalDate, BigDecimal> map = MapUtilities.mapOfEntries(entry);
        assertEquals(1, map.size());
        assertEquals(BigDecimal.TEN, map.get(today));
        // Ensure map is unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> map.put(today.plusDays(1), BigDecimal.ONE));
    }

    @Test
    void testMapOfEntries_NullEntryAmongMultipleEntriesThrows() {
        // The method should detect a null entry even if it appears after valid entries.
        Map.Entry<String, Integer> good = new AbstractMap.SimpleEntry<>("a", 1);
        Map.Entry<String, Integer> nullEntry = null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapUtilities.mapOfEntries(good, nullEntry));
        assertEquals("Entries must not be null.", ex.getMessage());
    }

    @Test
    void testMapOfEntries_MultipleEntriesPreserveInsertionOrder() {
        // Verify that insertion order is preserved for more than two entries.
        Map.Entry<String, Integer> e1 = new AbstractMap.SimpleEntry<>("first", 1);
        Map.Entry<String, Integer> e2 = new AbstractMap.SimpleEntry<>("second", 2);
        Map.Entry<String, Integer> e3 = new AbstractMap.SimpleEntry<>("third", 3);
        Map.Entry<String, Integer> e4 = new AbstractMap.SimpleEntry<>("fourth", 4);
        Map<String, Integer> map = MapUtilities.mapOfEntries(e1, e2, e3, e4);
        assertEquals("[first, second, third, fourth]", map.keySet().toString());
    }

    @Test
    void testMapOfEntries_ReturnedMapIsUnmodifiable() {
        // Any mutating operation on the returned map must throw UnsupportedOperationException.
        Map.Entry<String, Integer> entry = new AbstractMap.SimpleEntry<>("a", 1);
        Map<String, Integer> map = MapUtilities.mapOfEntries(entry);
        assertThrows(UnsupportedOperationException.class, () -> map.put("b", 2));
        assertThrows(UnsupportedOperationException.class, () -> map.remove("a"));
        assertThrows(UnsupportedOperationException.class, () -> map.clear());
    }
}
