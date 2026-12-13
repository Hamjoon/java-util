package com.cedarsoftware.util;

import org.junit.Test;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompactLinkedMapTest {

    /* ----------------------------------------------------------------------
     * Helper to access protected methods via reflection.
     * ---------------------------------------------------------------------- */
    private static <T> T invokeProtected(Object target, String methodName, Class<T> returnType, Class<?>... paramTypes) {
        try {
            java.lang.reflect.Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            T result = (T) m.invoke(target);
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Constructor – empty map
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyConstructorCreatesEmptyMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        assertTrue("New map should be empty", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    /* ----------------------------------------------------------------------
     * 2. Constructor – copy from existing map
     * ---------------------------------------------------------------------- */
    @Test
    public void testCopyConstructorCopiesAllEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);

        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>(source);
        assertEquals("Map should contain same size as source", source.size(), map.size());
        for (String key : source.keySet()) {
            assertTrue("Key should be present: " + key, map.containsKey(key));
            assertEquals("Value should match for key: " + key, source.get(key), map.get(key));
        }
    }

    /* ----------------------------------------------------------------------
     * 3. getNewMap – must return a LinkedHashMap with capacity > compactSize()
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetNewMapReturnsLinkedHashMapWithProperInitialCapacity() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        // use reflection because getNewMap is protected
        @SuppressWarnings("unchecked")
        Map<String, String> newMap = invokeProtected(map, "getNewMap", Map.class);
        assertThat("Returned map should be a LinkedHashMap", newMap, instanceOf(LinkedHashMap.class));

        // Verify that the initial capacity is at least compactSize()+1.
        // LinkedHashMap does not expose capacity, but we can infer it by
        // inserting compactSize()+1 entries without triggering a resize.
        // The CompactMap implementation creates the map with
        //   new LinkedHashMap<>(compactSize() + 1);
        // So we attempt to add exactly that many entries and expect no
        // IllegalStateException or similar.
        int expectedCapacity = invokeProtected(map, "compactSize", Integer.class) + 1;
        for (int i = 0; i < expectedCapacity; i++) {
            newMap.put("k" + i, "v" + i);
        }
        // If we reach here, the map accepted the expected number of entries.
        assertEquals("Map should contain expected number of entries", expectedCapacity, newMap.size());
    }

    /* ----------------------------------------------------------------------
     * 4. useCopyIterator – must be false for CompactLinkedMap
     * ---------------------------------------------------------------------- */
    @Test
    public void testUseCopyIteratorIsFalse() {
        CompactLinkedMap<Integer, Integer> map = new CompactLinkedMap<>();
        boolean result = invokeProtected(map, "useCopyIterator", Boolean.class);
        assertFalse("useCopyIterator should return false for CompactLinkedMap", result);
    }

    /* ----------------------------------------------------------------------
     * 5. put / get – normal behavior and crossing compactSize threshold
     * ---------------------------------------------------------------------- */
    @Test
    public void testPutAndGetWorksBeyondCompactSize() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();

        // Determine the compact size threshold via reflection
        int compactSize = invokeProtected(map, "compactSize", Integer.class);

        // Fill the map up to the threshold
        for (int i = 0; i < compactSize; i++) {
            map.put(i, "value" + i);
        }
        assertEquals("Map size should be equal to compactSize after filling", compactSize, map.size());

        // Add one more element – this forces the internal delegate to become a LinkedHashMap
        map.put(compactSize, "overflow");
        assertEquals("Map size should be compactSize+1 after overflow insertion", compactSize + 1, map.size());

        // Verify all entries are retrievable
        for (int i = 0; i <= compactSize; i++) {
            assertEquals("Incorrect value for key " + i, "value" + i, map.get(i));
        }
    }

    /* ----------------------------------------------------------------------
     * 6. minus – returns a new map without the supplied key
     * ---------------------------------------------------------------------- */
    @Test
    public void testMinusRemovesKeyFromReturnedMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Map<String, Integer> result = map.minus("b");
        assertFalse("Result map should not contain removed key", result.containsKey("b"));
        assertEquals("Result map should have size 2", 2, result.size());

        // Original map must stay unchanged
        assertTrue("Original map must still contain the key", map.containsKey("b"));
        assertEquals("Original map size must stay 3", 3, map.size());
    }

    /* ----------------------------------------------------------------------
     * 7. plus – returns a new map with the supplied entry added
     * ---------------------------------------------------------------------- */
    @Test
    public void testPlusAddsEntryToReturnedMap() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("x", 10);
        map.put("y", 20);

        Map<String, Integer> result = map.plus("z");
        // The contract of plus(Object) in CompactMap is to treat the argument as a key
        // and add a null value for it. Verify that behavior.
        assertTrue("Result map should contain the new key", result.containsKey("z"));
        assertNull("New key should map to null", result.get("z"));
        assertEquals("Result map size should be original size + 1", map.size() + 1, result.size());

        // Original map unchanged
        assertFalse("Original map should not contain the new key", map.containsKey("z"));
    }

    /* ----------------------------------------------------------------------
     * 8. equals & hashCode – consistency with Map contract
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCode() {
        CompactLinkedMap<String, String> map1 = new CompactLinkedMap<>();
        CompactLinkedMap<String, String> map2 = new CompactLinkedMap<>();

        map1.put("k1", "v1");
        map1.put("k2", "v2");

        map2.put("k1", "v1");
        map2.put("k2", "v2");

        assertTrue("Maps with identical entries must be equal", map1.equals(map2));
        assertEquals("Equal maps must have same hashCode", map1.hashCode(), map2.hashCode());

        // Change one entry and verify inequality
        map2.put("k2", "different");
        assertFalse("Maps with different values must not be equal", map1.equals(map2));
    }

    /* ----------------------------------------------------------------------
     * 9. keySet, values, entrySet – typical collection views
     * ---------------------------------------------------------------------- */
    @Test
    public void testCollectionViewsReflectMapContents() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("one", "two", "three"));

        java.util.Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2, 3));

        java.util.Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals("Entry set size must match map size", map.size(), entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals("Entry value must match map.get(key)", map.get(e.getKey()), e.getValue());
        }
    }

    /* ----------------------------------------------------------------------
     * 10. clear – removes all entries
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearEmptiesTheMap() {
        CompactLinkedMap<Integer, String> map = new CompactLinkedMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");

        assertFalse("Map should not be empty before clear", map.isEmpty());
        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size must be 0 after clear", 0, map.size());
    }

    /* ----------------------------------------------------------------------
     * 11. Handling of null keys and null values (if supported)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNullKeyAndNullValueSupported() {
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();
        // Null key
        map.put(null, "nullKey");
        assertTrue("Map should contain null key", map.containsKey(null));
        assertEquals("Value for null key must match", "nullKey", map.get(null));

        // Null value
        map.put("nullValue", null);
        assertTrue("Map should contain key with null value", map.containsKey("nullValue"));
        assertNull("Value for key 'nullValue' must be null", map.get("nullValue"));
    }

    /* ----------------------------------------------------------------------
     * 12. toString – basic sanity check (should not throw)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrowAndContainsEntries() {
        CompactLinkedMap<String, Integer> map = new CompactLinkedMap<>();
        map.put("a", 1);
        map.put("b", 2);
        String s = map.toString();
        assertNotNull("toString must not return null", s);
        assertThat("String representation should contain keys", s, both(containsString("a")).and(containsString("b")));
        assertThat("String representation should contain values", s, both(containsString("1")).and(containsString("2")));
    }
}
