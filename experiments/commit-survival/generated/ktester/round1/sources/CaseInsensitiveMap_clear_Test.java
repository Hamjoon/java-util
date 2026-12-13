package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_clear_Test {

    private CaseInsensitiveMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal LinkedHashMap.
        map = new CaseInsensitiveMap<>();
        // Populate the map with a few entries (including mixed‑case keys).
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean state for the next test.
        map = null;
    }

    /**
     * Helper that uses reflection to replace the private {@code map} field of a {@link CaseInsensitiveMap}
     * with a custom backing map. This enables testing with various Map implementations without
     * requiring dedicated constructors.
     *
     * @param target   the CaseInsensitiveMap instance whose backing map should be replaced
     * @param newMap   the map to inject as the backing store
     * @throws Exception if reflection fails
     */
    private static void injectBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) throws Exception {
        Field field = CaseInsensitiveMap.class.getDeclaredField("map");
        field.setAccessible(true);
        field.set(target, newMap);
    }

    /**
     * -----------------------------------------------------------------
     *  Tests for clear()
     *  -----------------------------------------------------------------
     */
    @Test
    void clear_RemovesAllEntries_AndMapIsEmpty() {
        // GIVEN – map is already populated in @BeforeEach
        // WHEN
        map.clear();
        // THEN
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size(), "Size should be zero after clear()");
        assertFalse(map.containsKey("One"));
        // case‑insensitive check
        assertFalse(map.containsKey("two"));
        assertTrue(map.keySet().isEmpty(), "keySet should be empty");
        assertTrue(map.values().isEmpty(), "values collection should be empty");
        assertNull(map.get("A"), "Any get after clear should return null");
    }

    @Test
    void clear_AllowsReuseAfterClearing() {
        // GIVEN
        // first clear to make the map empty
        map.clear();
        // WHEN – add new entries after the map has been cleared
        map.put("Alpha", 10);
        map.put("beta", 20);
        // THEN
        assertEquals(2, map.size(), "Map should contain the newly added entries");
        // case‑insensitive get
        assertEquals(Integer.valueOf(10), map.get("ALPHA"));
        assertEquals(Integer.valueOf(20), map.get("BETA"));
    }

    @Test
    void clear_OnAlreadyEmptyMap_NoExceptionAndRemainsEmpty() {
        // GIVEN – a freshly created map (already empty)
        CaseInsensitiveMap<String, Integer> emptyMap = new CaseInsensitiveMap<>();
        // WHEN
        emptyMap.clear();
        // THEN
        assertTrue(emptyMap.isEmpty(), "Map should stay empty after clear()");
        assertEquals(0, emptyMap.size(), "Size should remain zero");
        // No exception should have been thrown – the test would fail otherwise.
    }

    @Test
    void clear_WithNullKeyAndNullValue_RemovesNullEntry() {
        // GIVEN
        map.put(null, null);
        assertTrue(map.containsKey(null), "Map should contain null key before clear");
        assertTrue(map.containsValue(null), "Map should contain null value before clear");
        // WHEN
        map.clear();
        // THEN
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertFalse(map.containsKey(null), "Null key should be removed");
        assertFalse(map.containsValue(null), "Null value should be removed");
        assertNull(map.get(null), "get(null) should return null after clear");
    }

    @Test
    void clear_OnConcurrentHashMapBacking_EmptiesUnderlyingMap() throws Exception {
        // GIVEN – create a CaseInsensitiveMap that wraps a ConcurrentHashMap
        ConcurrentHashMap<String, Integer> backing = new ConcurrentHashMap<>();
        CaseInsensitiveMap<String, Integer> concurrentMap = new CaseInsensitiveMap<>();
        injectBackingMap(concurrentMap, backing);
        concurrentMap.put("A", 1);
        concurrentMap.put("b", 2);
        assertEquals(2, concurrentMap.size());
        // WHEN
        concurrentMap.clear();
        // THEN
        assertTrue(concurrentMap.isEmpty(), "CaseInsensitiveMap should be empty");
        assertEquals(0, concurrentMap.size(), "Size should be zero");
        assertTrue(backing.isEmpty(), "Underlying ConcurrentHashMap should be empty");
    }

    @Test
    void clear_AfterPutAll_RemovesAllBulkLoadedEntries() {
        // GIVEN
        Map<String, Integer> bulk = new HashMap<>();
        bulk.put("X", 100);
        bulk.put("Y", 200);
        bulk.put("Z", 300);
        map.putAll(bulk);
        // 3 from @BeforeEach + 3 from putAll
        assertEquals(6, map.size());
        // WHEN
        map.clear();
        // THEN
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size(), "Size should be zero");
        assertTrue(map.keySet().isEmpty(), "keySet should be empty");
        assertTrue(map.values().isEmpty(), "values should be empty");
    }

    @Test
    void clear_AfterPartialRemoval_ResultsInEmptyMap() {
        // GIVEN
        map.remove("One");
        map.remove("three");
        assertEquals(1, map.size(), "One entry should remain before clear");
        // WHEN
        map.clear();
        // THEN
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size(), "Size should be zero");
        assertTrue(map.keySet().isEmpty(), "keySet should be empty");
        assertTrue(map.values().isEmpty(), "values should be empty");
    }

    @Test
    void clear_OnTreeMapBackingWithCaseInsensitiveComparator() throws Exception {
        // GIVEN – TreeMap with CASE_INSENSITIVE_ORDER comparator
        TreeMap<String, Integer> treeBacking = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        CaseInsensitiveMap<String, Integer> treeMap = new CaseInsensitiveMap<>();
        injectBackingMap(treeMap, treeBacking);
        treeMap.put("Test", 1);
        treeMap.put("tESt2", 2);
        assertEquals(2, treeMap.size());
        // WHEN
        treeMap.clear();
        // THEN
        assertTrue(treeMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, treeMap.size());
        assertTrue(treeBacking.isEmpty(), "Underlying TreeMap should be empty");
        assertNull(treeMap.get("TeSt"), "Lookup after clear should return null");
        assertFalse(treeMap.containsKey("test"), "containsKey should be false after clear");
    }

    @Test
    void clear_OnWeakHashMapBacking() throws Exception {
        // GIVEN – WeakHashMap backing
        WeakHashMap<String, Integer> weakBacking = new WeakHashMap<>();
        CaseInsensitiveMap<String, Integer> weakMap = new CaseInsensitiveMap<>();
        injectBackingMap(weakMap, weakBacking);
        weakMap.put("alpha", 10);
        weakMap.put("beta", 20);
        assertEquals(2, weakMap.size());
        // WHEN
        weakMap.clear();
        // THEN
        assertTrue(weakMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, weakMap.size());
        assertTrue(weakBacking.isEmpty(), "Underlying WeakHashMap should be empty");
    }

    @Test
    void clear_AfterIteratingEntrySet_IteratorHasNoMoreElements() {
        // GIVEN
        Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element before clear");
        // advance once
        it.next();
        // WHEN
        map.clear();
        // THEN
        assertFalse(it.hasNext(), "Iterator should report no further elements after clear");
        assertTrue(map.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, map.size());
    }

    @Test
    void clear_ThenReuseMap_AddNewEntryWorks() {
        // GIVEN
        map.clear();
        // WHEN
        map.put("newKey", 999);
        // THEN
        assertEquals(1, map.size(), "Map should contain one entry after reuse");
        assertEquals(Integer.valueOf(999), map.get("NEWKEY"));
        assertFalse(map.isEmpty(), "Map should not be empty after adding new entry");
    }

    @Test
    void clear_OnConcurrentSkipListMapBacking() throws Exception {
        // GIVEN – ConcurrentSkipListMap backing
        ConcurrentSkipListMap<String, Integer> skipListBacking = new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);
        CaseInsensitiveMap<String, Integer> skipListMap = new CaseInsensitiveMap<>();
        injectBackingMap(skipListMap, skipListBacking);
        skipListMap.put("alpha", 1);
        skipListMap.put("Beta", 2);
        assertEquals(2, skipListMap.size());
        // WHEN
        skipListMap.clear();
        // THEN
        assertTrue(skipListMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, skipListMap.size());
        assertTrue(skipListBacking.isEmpty(), "Underlying ConcurrentSkipListMap should be empty");
    }

    @Test
    void clear_OnUnmodifiableMapBacking_ThrowsUnsupportedOperationException() throws Exception {
        // GIVEN – unmodifiable map backing
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        CaseInsensitiveMap<String, Integer> unmodMap = new CaseInsensitiveMap<>();
        injectBackingMap(unmodMap, unmodifiable);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, unmodMap::clear, "clear() on an unmodifiable backing map should throw UnsupportedOperationException");
    }
}
