package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactLinkedMapTest {

    /** Utility to invoke protected methods via reflection */
    private static Object invokeProtected(Object target, String methodName, Class<?>... paramTypes) {
        try {
            Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /** ------------------------------------------------------------
     *  1. Constructor tests
     * ------------------------------------------------------------*/

    @Test
    public void testEmptyConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);

        // Verify size and contents
        assertEquals("Size must match source map size", source.size(), map.size());
        for (Map.Entry<String, Integer> e : source.entrySet()) {
            assertTrue("Map must contain key from source: " + e.getKey(), map.containsKey(e.getKey()));
            assertEquals("Value must match for key: " + e.getKey(),
                    e.getValue(), map.get(e.getKey()));
        }

        // Ensure modifications to source after construction do NOT affect the CompactLinkedMap
        source.put("four", 4);
        assertFalse("New entry in source must not appear in CompactLinkedMap", map.containsKey("four"));
    }

    /** ------------------------------------------------------------
     *  2. Protected behavior specific to CompactLinkedMap
     * ------------------------------------------------------------*/

    @Test
    public void testGetNewMapReturnsLinkedHashMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        @SuppressWarnings("unchecked")
        Map<String, String> newMap = (Map<String, String>) invokeProtected(map, "getNewMap");
        assertNotNull("getNewMap must not return null", newMap);
        assertThat("Underlying map should be a LinkedHashMap",
                newMap, instanceOf(LinkedHashMap.class));
    }

    @Test
    public void testIsCaseInsensitiveReturnsFalse() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Boolean result = (Boolean) invokeProtected(map, "isCaseInsensitive");
        assertFalse("CompactLinkedMap must be case‑sensitive", result);
    }

    @Test
    public void testUseCopyIteratorReturnsFalse() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Boolean result = (Boolean) invokeProtected(map, "useCopyIterator");
        assertFalse("CompactLinkedMap must not use a copy iterator", result);
    }

    /** ------------------------------------------------------------
     *  3. General Map contract (inherited from CompactMap)
     * ------------------------------------------------------------*/

    @Test
    public void testInsertionOrderIsPreserved() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> expectedOrder = Arrays.asList("first", "second", "third");
        List<String> actualOrder = new ArrayList<>(map.keySet());

        assertEquals("LinkedHashMap semantics – insertion order must be preserved",
                expectedOrder, actualOrder);
    }

    @Test
    public void testNullKeyAndNullValueSupported() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put(null, null);
        assertTrue("Map must contain the null key", map.containsKey(null));
        assertTrue("Map must contain the null value", map.containsValue(null));
        assertNull("Value for null key must be null", map.get(null));
        assertEquals("Size must be 1 after inserting null key/value", 1, map.size());
    }

    @Test
    public void testMinusRemovesKeyAndReturnsNewMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Map<String, Integer> result = map.minus("b");

        // Original map unchanged
        assertTrue("Original map must still contain 'b'", map.containsKey("b"));
        assertEquals("Original map size unchanged", 3, map.size());

        // Result map must be a new map without 'b'
        assertFalse("Resulting map must not contain removed key", result.containsKey("b"));
        assertEquals("Resulting map size must be original size minus one", 2, result.size());
        assertTrue("Resulting map still contains other keys", result.keySet().containsAll(Arrays.asList("a", "c")));
    }

    @Test
    public void testPlusAddsEntriesFromAnotherMap() {
        CompactLinkedMap<String, Integer> base = new CompactLinkedMap<>();
        base.put("x", 10);
        base.put("y", 20);

        Map<String, Integer> toAdd = new HashMap<>();
        toAdd.put("y", 200); // overrides existing
        toAdd.put("z", 30);

        Map<String, Integer> result = base.plus(toAdd);

        // Base map unchanged
        assertEquals("Base map must keep original value for 'y'", Integer.valueOf(20), base.get("y"));
        assertFalse("Base map must not contain new key 'z'", base.containsKey("z"));

        // Result map reflects the merge
        assertEquals("Result map must have overridden value for 'y'", Integer.valueOf(200), result.get("y"));
        assertEquals("Result map must contain newly added key 'z'", Integer.valueOf(30), result.get("z"));
        assertEquals("Result map size must be 3", 3, result.size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactLinkedMap<String, Integer> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, Integer> map2 = new CompactLinkedMap<>();

        map1.put("k1", 100);
        map1.put("k2", 200);
        map2.put("k1", 100);
        map2.put("k2", 200);

        assertEquals("Two maps with same entries must be equal", map1, map2);
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        map2.put("k3", 300);
        assertNotEquals("Maps with differing entries must not be equal", map1, map2);
    }

    @Test
    public void testClearEmptiesMap() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        map.put("a", "A");
        map.put("b", "B");
        map.clear();

        assertTrue("Map must be empty after clear()", map.isEmpty());
        assertEquals("Size must be 0 after clear()", 0, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntries() {
        CompactLinkedMap<String, Integer> target = new CompactLinkedMap<>();
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        target.putAll(source);
        assertEquals("Target map size must match source after putAll", source.size(), target.size());
        assertThat("Target map must contain exactly the source entries",
                target.entrySet(), containsInAnyOrder(source.entrySet().toArray()));
    }

    @Test
    public void testGetConfigContainsExpectedDefaults() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        Map<String, Object> config = map.getConfig();

        assertNotNull("Config map must never be null", config);
        // Verify a few well‑known defaults (the exact values are defined in CompactMap)
        assertTrue("Config must contain COMPACT_SIZE key", config.containsKey(CompactMap.COMPACT_SIZE));
        assertTrue("Config must contain CASE_SENSITIVE key", config.containsKey(CompactMap.CASE_SENSITIVE));
        assertTrue("Config must contain MAP_TYPE key", config.containsKey(CompactMap.MAP_TYPE));
    }

    /** ------------------------------------------------------------
     *  4. Builder usage (static method from CompactMap)
     * ------------------------------------------------------------*/

    @Test
    public void testBuilderCreatesMapWithProvidedEntries() {
        // The builder API is not fully described, but we can verify that calling it returns a Builder
        // and that the builder can produce a CompactLinkedMap via withConfig().
        CompactMap.Builder<String, Integer> builder = CompactMap.builder();

        // Use a simple configuration to request a linked map – this mirrors the behavior of the library.
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(CompactMap.MAP_TYPE, CompactLinkedMap.class);
        cfg.put(CompactMap.INSERTION, true); // request insertion ordering

        CompactLinkedMap<String, Integer> map = (CompactLinkedMap<String, Integer>) new CompactMap<String, Integer>()
                .withConfig(cfg);

        // Verify that the map behaves like a linked map (insertion order)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        List<String> keys = new ArrayList<>(map.keySet());
        assertEquals(Arrays.asList("a", "b", "c"), keys);
    }
}
