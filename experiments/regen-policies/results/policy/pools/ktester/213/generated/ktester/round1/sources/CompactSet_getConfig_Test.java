package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

// kept from the template; not required for these tests
@ExtendWith(MockitoExtension.class)
class CompactSet_getConfig_Test {

    /* Helper to replace the private final CompactMap field via reflection. */
    private static void injectMap(CompactSet<?> set, CompactMap<?, ?> map) throws Exception {
        Field f = CompactSet.class.getDeclaredField("map");
        f.setAccessible(true);
        f.set(set, map);
    }

    /**
     * Verify that a default‑constructed {@link CompactSet} returns a configuration
     * map with the three expected keys and that the map is unmodifiable.
     */
    @Test
    void testGetConfigDefault() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        // The map should contain exactly the three Set‑relevant entries
        assertEquals(3, cfg.size(), "Config map should contain exactly three entries");
        assertTrue(cfg.containsKey(CompactMap.COMPACT_SIZE), "Missing COMPACT_SIZE");
        assertTrue(cfg.containsKey(CompactMap.CASE_SENSITIVE), "Missing CASE_SENSITIVE");
        assertTrue(cfg.containsKey(CompactMap.ORDERING), "Missing ORDERING");
        // Values should be non‑null (the concrete values depend on the default builder)
        assertNotNull(cfg.get(CompactMap.COMPACT_SIZE), "COMPACT_SIZE value is null");
        assertNotNull(cfg.get(CompactMap.CASE_SENSITIVE), "CASE_SENSITIVE value is null");
        assertNotNull(cfg.get(CompactMap.ORDERING), "ORDERING value is null");
        // The returned map must be immutable
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("anyKey", "anyValue"), "Config map should be unmodifiable");
    }

    /**
     * Verify that a {@link CompactSet} built with a custom configuration returns a
     * configuration map reflecting those settings.
     */
    @Test
    void testGetConfigCustom() {
        // Build a CompactSet with explicit configuration
        CompactSet<String> set = CompactSet.<String>builder().caseSensitive(// case‑insensitive
        false).// sorted ordering
        sortedOrder().compactSize(// custom compact size
        80).build();
        Map<String, Object> cfg = set.getConfig();
        // Same three entries must be present
        assertEquals(3, cfg.size(), "Config map should contain exactly three entries");
        assertTrue(cfg.containsKey(CompactMap.COMPACT_SIZE), "Missing COMPACT_SIZE");
        assertTrue(cfg.containsKey(CompactMap.CASE_SENSITIVE), "Missing CASE_SENSITIVE");
        assertTrue(cfg.containsKey(CompactMap.ORDERING), "Missing ORDERING");
        // Verify that the values match the builder configuration
        assertEquals(80, cfg.get(CompactMap.COMPACT_SIZE), "Unexpected COMPACT_SIZE");
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE), "Unexpected CASE_SENSITIVE");
        // Ordering value is implementation‑specific; we only assert that it is present
        // and contains the word “sorted” (the typical value used by the builder).
        Object ordering = cfg.get(CompactMap.ORDERING);
        assertNotNull(ordering, "ORDERING value is null");
        assertTrue(ordering.toString().toLowerCase().contains("sorted"), "ORDERING should indicate sorted order");
    }

    /* 1. Basic functionality – all config entries present */
    @Test
    void testBasicFunctionalityAllEntriesPresent() {
        CompactSet<String> set = CompactSet.<String>builder().compactSize(128).caseSensitive(true).insertionOrder().build();
        Map<String, Object> cfg = set.getConfig();
        assertEquals(3, cfg.size(), "Config map should contain exactly three entries");
        assertEquals(128, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals("INSERTION", cfg.get(CompactMap.ORDERING).toString().toUpperCase());
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("NEW", 1));
    }

    /* 2. Null handling – missing config keys */
    @Test
    void testNullHandlingMissingKeys() throws Exception {
        // Mock CompactMap to return a map with null values for the three keys
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Map<String, Object> mockConfig = new HashMap<>();
        mockConfig.put(CompactMap.COMPACT_SIZE, null);
        mockConfig.put(CompactMap.CASE_SENSITIVE, null);
        mockConfig.put(CompactMap.ORDERING, null);
        when(mockMap.getConfig()).thenReturn(mockConfig);
        CompactSet<String> set = new CompactSet<>();
        injectMap(set, mockMap);
        Map<String, Object> cfg = set.getConfig();
        assertEquals(3, cfg.size());
        assertNull(cfg.get(CompactMap.COMPACT_SIZE));
        assertNull(cfg.get(CompactMap.CASE_SENSITIVE));
        assertNull(cfg.get(CompactMap.ORDERING));
        assertThrows(UnsupportedOperationException.class, () -> cfg.remove(CompactMap.COMPACT_SIZE));
    }

    /* 3. Unmodifiable map behavior – put & remove */
    @Test
    void testUnmodifiableMapPutAndRemove() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.put("NEW_KEY", 1));
        assertThrows(UnsupportedOperationException.class, () -> cfg.remove(CompactMap.COMPACT_SIZE));
    }

    /* 4. Map identity – each call returns a new unmodifiable map */
    @Test
    void testMapIdentityDistinctInstances() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg1 = set.getConfig();
        Map<String, Object> cfg2 = set.getConfig();
        assertNotSame(cfg1, cfg2, "Two calls to getConfig() should return distinct map instances");
        assertEquals(cfg1, cfg2, "Contents of the two config maps should be equal");
    }

    /* 5. Extra config entries ignored */
    @Test
    void testExtraConfigEntriesIgnored() throws Exception {
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        Map<String, Object> underlying = new LinkedHashMap<>();
        underlying.put(CompactMap.COMPACT_SIZE, 64);
        underlying.put(CompactMap.CASE_SENSITIVE, Boolean.FALSE);
        underlying.put(CompactMap.ORDERING, "NATURAL");
        underlying.put("EXTRA", "ignored");
        when(mockMap.getConfig()).thenReturn(underlying);
        CompactSet<String> set = new CompactSet<>();
        injectMap(set, mockMap);
        Map<String, Object> cfg = set.getConfig();
        assertEquals(3, cfg.size(), "Config map must contain exactly three entries");
        assertFalse(cfg.containsKey("EXTRA"), "Extra entry should not be present");
        assertEquals(64, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.FALSE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals("NATURAL", cfg.get(CompactMap.ORDERING));
    }

    /* 6. Config updates via withConfig */
    @Test
    void testConfigUpdatesViaWithConfig() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> newCfg = new LinkedHashMap<>();
        newCfg.put(CompactMap.COMPACT_SIZE, 256);
        newCfg.put(CompactMap.CASE_SENSITIVE, Boolean.TRUE);
        newCfg.put(CompactMap.ORDERING, "INSERTION");
        set.withConfig(newCfg);
        Map<String, Object> cfg = set.getConfig();
        assertEquals(256, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals("INSERTION", cfg.get(CompactMap.ORDERING).toString().toUpperCase());
    }

    /* 7. Map iteration order consistency */
    @Test
    void testIterationOrderConsistency() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        List<String> expectedOrder = List.of(CompactMap.COMPACT_SIZE, CompactMap.CASE_SENSITIVE, CompactMap.ORDERING);
        List<String> actualOrder = new ArrayList<>(cfg.keySet());
        assertEquals(expectedOrder, actualOrder, "Key iteration order must follow insertion order");
    }

    /* 8. Unmodifiable keySet removal */
    @Test
    void testUnmodifiableKeySetRemoval() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.keySet().remove(CompactMap.COMPACT_SIZE));
    }

    /* 9. Unmodifiable entrySet value modification */
    @Test
    void testEntrySetValueModification() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        Map.Entry<String, Object> entry = cfg.entrySet().iterator().next();
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("new"));
    }

    /* 10. Unmodifiable map clear operation */
    @Test
    void testMapClearOperation() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        assertThrows(UnsupportedOperationException.class, cfg::clear);
    }

    /* 11. Null underlying map */
    @Test
    void testNullUnderlyingMap() throws Exception {
        CompactSet<String> set = new CompactSet<>();
        // force internal map to null
        injectMap(set, null);
        assertThrows(NullPointerException.class, set::getConfig);
    }

    /* 12. Underlying map returns null config */
    @Test
    void testUnderlyingMapReturnsNullConfig() throws Exception {
        @SuppressWarnings("unchecked")
        CompactMap<String, Object> mockMap = mock(CompactMap.class);
        when(mockMap.getConfig()).thenReturn(null);
        CompactSet<String> set = new CompactSet<>();
        injectMap(set, mockMap);
        assertThrows(NullPointerException.class, set::getConfig);
    }

    /* 13. EntrySet iterator remove */
    @Test
    void testEntrySetIteratorRemove() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        Iterator<Map.Entry<String, Object>> it = cfg.entrySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /* 14. Values collection immutability – remove */
    @Test
    void testValuesCollectionRemove() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        Object someValue = cfg.get(CompactMap.COMPACT_SIZE);
        assertThrows(UnsupportedOperationException.class, () -> cfg.values().remove(someValue));
    }

    /* 15. Values collection immutability – add */
    @Test
    void testValuesCollectionAdd() {
        CompactSet<String> set = new CompactSet<>();
        Map<String, Object> cfg = set.getConfig();
        assertThrows(UnsupportedOperationException.class, () -> cfg.values().add("new"));
    }
}
