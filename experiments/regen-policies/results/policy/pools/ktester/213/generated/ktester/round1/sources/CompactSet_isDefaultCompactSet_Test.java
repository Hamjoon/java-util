package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.TreeMap;

@ExtendWith(MockitoExtension.class)
class CompactSet_isDefaultCompactSet_Test {

    /**
     * The default {@link CompactSet} created with the no‑arg constructor should satisfy
     * all conditions checked by {@code isDefaultCompactSet()} and therefore return {@code true}.
     */
    @Test
    void defaultCompactSetIsRecognisedAsDefault() {
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.isDefaultCompactSet(), "A freshly created CompactSet should be recognised as the default configuration");
    }

    /**
     * Changing the compact size away from the library default must cause the method to return {@code false}.
     */
    @Test
    void compactSizeDifferentFromDefaultReturnsFalse() {
        // Build a CompactMap with a non‑default compact size (e.g., 10 instead of 50)
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder().compactSize(10).caseSensitive(true).build();
        CompactSet<String> set = new CompactSet<>(customMap);
        assertFalse(set.isDefaultCompactSet(), "Changing compactSize should make isDefaultCompactSet() return false");
    }

    /**
     * Making the set case‑insensitive must cause the method to return {@code false}.
     */
    @Test
    void caseInsensitiveSetReturnsFalse() {
        // Build a case‑insensitive map (caseSensitive = false)
        CompactMap<String, Object> ciMap = CompactMap.<String, Object>builder().compactSize(CompactMap.DEFAULT_COMPACT_SIZE).caseSensitive(false).build();
        CompactSet<String> set = new CompactSet<>(ciMap);
        assertFalse(set.isDefaultCompactSet(), "A case‑insensitive CompactSet should not be considered the default");
    }

    /**
     * Altering the ordering configuration (e.g., to \"sorted\") must cause the method to return {@code false}.
     * The {@code withConfig} method is used because it is the public way to modify the internal map's
     * configuration without accessing private fields.
     */
    @Test
    void differentOrderingReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = new HashMap<>();
        // any value other than "unordered"
        cfg.put("ordering", "sorted");
        set = set.withConfig(cfg);
        assertFalse(set.isDefaultCompactSet(), "Changing ordering away from \"unordered\" should make isDefaultCompactSet() return false");
    }

    /**
     * Changing the single‑value key from the default (\"id\") must cause the method to return {@code false}.
     */
    @Test
    void differentSingleValueKeyReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = new HashMap<>();
        cfg.put("singleValueKey", "differentKey");
        set = set.withConfig(cfg);
        assertFalse(set.isDefaultCompactSet(), "Changing the single value key should make isDefaultCompactSet() return false");
    }

    /**
     * Using a backing map implementation other than {@link java.util.HashMap} must cause the method to return {@code false}.
     */
    @Test
    void nonHashMapBackingImplementationReturnsFalse() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = new HashMap<>();
        // request a TreeMap instead of HashMap
        cfg.put("newMapClass", TreeMap.class.getName());
        set = set.withConfig(cfg);
        assertFalse(set.isDefaultCompactSet(), "A backing map that is not a HashMap should make isDefaultCompactSet() return false");
    }

    /**
     * Multiple mismatches (compactSize & ordering) still result in {@code false}.
     */
    @Test
    void multipleMismatchesReturnFalse() {
        // Build a map with a non‑default compact size and a non‑default ordering (sorted)
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder().compactSize(20).sortedOrder().caseSensitive(true).build();
        CompactSet<String> set = new CompactSet<>(customMap);
        assertFalse(set.isDefaultCompactSet(), "When several configuration values differ from the defaults the method must still return false");
    }

    /**
     * Builder that produces a map with a missing/invalid configuration (e.g., null ordering)
     * should cause {@code isDefaultCompactSet()} to return {@code false}.
     */
//     @Test
//     void nullConfigurationReturnsFalse() {
//         // Create a mock CompactMap that pretends to be built by a faulty builder.
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.compactSize()).thenReturn(CompactMap.DEFAULT_COMPACT_SIZE);
//         when(mockMap.isCaseInsensitive()).thenReturn(false);
//         // missing ordering
//         when(mockMap.getOrdering()).thenReturn(null);
//         when(mockMap.getSingleValueKey()).thenReturn(CompactMap.DEFAULT_SINGLE_KEY);
//         when(mockMap.getNewMap()).thenReturn(new HashMap<>());
//         CompactSet<String> set = new CompactSet<>(mockMap);
//         assertFalse(set.isDefaultCompactSet(), "A CompactSet whose internal map has a null ordering should not be considered default");
//     }

    /**
     * If the internal {@code map} field is {@code null}, {@code isDefaultCompactSet()}
     * should throw a {@link NullPointerException}.
     */
    @Test
    void mapIsNullThrowsNPE() throws Exception {
        CompactSet<String> set = new CompactSet<>();
        // Use reflection to set the private final field 'map' to null.
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        assertThrows(NullPointerException.class, set::isDefaultCompactSet, "When the internal map is null a NullPointerException should be thrown");
    }

    /**
     * When {@code getNewMap()} returns {@code null}, the final check dereferences a null
     * reference and a {@link NullPointerException} is expected.
     */
//     @Test
//     void getNewMapReturnsNullThrowsNPE() {
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.compactSize()).thenReturn(CompactMap.DEFAULT_COMPACT_SIZE);
//         when(mockMap.isCaseInsensitive()).thenReturn(false);
//         when(mockMap.getOrdering()).thenReturn("unordered");
//         when(mockMap.getSingleValueKey()).thenReturn(CompactMap.DEFAULT_SINGLE_KEY);
//         // simulate null backing map
//         when(mockMap.getNewMap()).thenReturn(null);
//         CompactSet<String> set = new CompactSet<>(mockMap);
//         assertThrows(NullPointerException.class, set::isDefaultCompactSet, "If getNewMap() returns null, isDefaultCompactSet() should throw NPE");
//     }

    /**
     * If {@code getOrdering()} throws a {@link RuntimeException}, the exception should propagate.
     */
//     @Test
//     void getOrderingThrowsRuntimeException() {
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.compactSize()).thenReturn(CompactMap.DEFAULT_COMPACT_SIZE);
//         when(mockMap.isCaseInsensitive()).thenReturn(false);
//         when(mockMap.getOrdering()).thenThrow(new RuntimeException("ordering failure"));
//         // The remaining methods are irrelevant because the exception occurs first
//         CompactSet<String> set = new CompactSet<>(mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, set::isDefaultCompactSet, "RuntimeException from getOrdering() must propagate");
//         assertEquals("ordering failure", ex.getMessage());
//     }

    /**
     * If {@code getSingleValueKey()} throws a {@link RuntimeException}, the exception should propagate.
     */
//     @Test
//     void getSingleValueKeyThrowsRuntimeException() {
//         @SuppressWarnings("unchecked")
//         CompactMap<String, Object> mockMap = mock(CompactMap.class);
//         when(mockMap.compactSize()).thenReturn(CompactMap.DEFAULT_COMPACT_SIZE);
//         when(mockMap.isCaseInsensitive()).thenReturn(false);
//         when(mockMap.getOrdering()).thenReturn("unordered");
//         when(mockMap.getSingleValueKey()).thenThrow(new RuntimeException("single key failure"));
//         when(mockMap.getNewMap()).thenReturn(new HashMap<>());
//         CompactSet<String> set = new CompactSet<>(mockMap);
//         RuntimeException ex = assertThrows(RuntimeException.class, set::isDefaultCompactSet, "RuntimeException from getSingleValueKey() must propagate");
//         assertEquals("single key failure", ex.getMessage());
//     }
}