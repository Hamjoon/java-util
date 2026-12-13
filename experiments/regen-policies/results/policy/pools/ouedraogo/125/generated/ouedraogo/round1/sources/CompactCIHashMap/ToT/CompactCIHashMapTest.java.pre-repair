package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (default and copy)</li>
 *   <li>All public Map operations (put, get, remove, contains*, size, isEmpty, clear, putAll)</li>
 *   <li>Case‑insensitive behaviour (different capitalisations of the same key are treated as equal)</li>
 *   <li>Special API supplied by {@link CompactMap} (minus, plus, equals, hashCode, toString)</li>
 *   <li>Protected hooks specific to the CI implementation (isCaseInsensitive, useCopyIterator, getNewMap)</li>
 *   <li>Edge cases such as null keys/values</li>
 * </ul>
 *
 * No mocking or subclassing of library classes is performed – only the public (or reflective) API
 * presented in the source snippet is used.
 */
public class CompactCIHashMapTest {

    /*** Construction ***/

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testCopyConstructorCopiesEntries() {
        CompactCIHashMap<String, Integer> original = new CompactCIHashMap<>();
        original.put("One", 1);
        original.put("Two", 2);

        CompactCIHashMap<String, Integer> copy = new CompactCIHashMap<>(original);
        assertEquals("Copy should have same size as original", original.size(), copy.size());
        assertEquals("Copy should contain same mapping for 'One'", Integer.valueOf(1), copy.get("One"));
        assertEquals("Copy should contain same mapping for 'Two'", Integer.valueOf(2), copy.get("Two"));
        // ensure case‑insensitivity is preserved
        assertEquals("Copy should retrieve value with different case", Integer.valueOf(1), copy.get("ONE"));
    }

    /*** Core Map behaviour – case‑insensitivity ***/

    @Test
    public void testCaseInsensitivePutAndGet() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");
        // Same logical key with different capitalisation should replace the previous entry
        map.put("kEy", "value2");

        assertEquals("Only one entry should exist after case‑insensitive replace", 1, map.size());
        assertEquals("Retrieving with original case returns latest value", "value2", map.get("Key"));
        assertEquals("Retrieving with different case returns latest value", "value2", map.get("KEY"));
    }

    @Test
    public void testCaseInsensitiveContainsKeyAndValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        assertTrue("containsKey should be true for different case", map.containsKey("ALPHA"));
        assertTrue("containsKey should be true for exact case", map.containsKey("Alpha"));
        assertTrue("containsValue should be true for existing value", map.containsValue("B"));
        assertFalse("containsKey should be false for absent key", map.containsKey("Gamma"));
    }

    @Test
    public void testRemoveWithDifferentCase() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("RemoveMe", "toBeRemoved");
        map.put("stay", "stayValue");

        String removed = map.remove("removeme"); // different case
        assertEquals("remove should return the removed value", "toBeRemoved", removed);
        assertFalse("Map should no longer contain the removed key (any case)", map.containsKey("REMOVEme"));
        assertEquals("Map size should be reduced by one", 1, map.size());
        assertTrue("Other entries must stay untouched", map.containsKey("stay"));
    }

    @Test
    public void testPutAllCopiesCaseInsensitive() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        Map<String, Integer> source = new java.util.HashMap<>();
        source.put("One", 1);
        source.put("TWO", 2);
        source.put("three", 3);

        map.putAll(source);
        // verify that case‑insensitivity works for the imported keys
        assertEquals(Integer.valueOf(1), map.get("ONE"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));
        assertEquals("Map size should reflect number of distinct logical keys", 3, map.size());
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("a", "A");
        map.put("b", "B");
        assertFalse("Map should not be empty before clear", map.isEmpty());

        map.clear();
        assertTrue("Map should be empty after clear", map.isEmpty());
        assertEquals("Size must be 0 after clear", 0, map.size());
    }

    /*** CompactMap specific operations ***/

    @Test
    public void testMinusReturnsMapWithoutKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("keep", "1");
        map.put("remove", "2");

        Map<String, String> result = map.minus("REMOVE"); // different case
        // original map must stay unchanged
        assertEquals("Original map size unchanged after minus", 2, map.size());
        assertTrue("Original map still contains removed key", map.containsKey("remove"));

        // result map must not contain the key
        assertFalse("Result map should not contain the key", result.containsKey("remove"));
        assertTrue("Result map should still contain other key", result.containsKey("keep"));
        assertEquals("Result map size should be original size - 1", 1, result.size());
    }

    @Test
    public void testPlusReturnsMapWithAdditionalEntry() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("x", 10);

        Map<String, Integer> result = map.plus("Y"); // plus with a single key (value will be null)
        // original map unchanged
        assertEquals("Original map size unchanged after plus", 1, map.size());
        assertFalse("Original map should not contain new key", map.containsKey("Y"));

        // result map contains the new key with null value
        assertTrue("Result map should contain new key", result.containsKey("Y"));
        assertNull("Value for new key should be null", result.get("Y"));
        assertEquals("Result map size should be original size + 1", 2, result.size());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();

        map1.put("Key", "Value");
        map2.put("kEy", "Value"); // different case, same logical entry

        assertEquals("Maps with same logical entries should be equal", map1, map2);
        assertEquals("Equal maps must have identical hash codes", map1.hashCode(), map2.hashCode());

        // modify one map
        map2.put("Other", "X");
        assertNotEquals("Maps should no longer be equal after mutation", map1, map2);
    }

    @Test
    public void testKeySetValuesEntrySetReflectCaseInsensitive() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("First", 1);
        map.put("SECOND", 2);
        map.put("third", 3);

        Set<String> keys = map.keySet();
        Collection<Integer> values = map.values();
        Set<Map.Entry<String, Integer>> entries = map.entrySet();

        // keySet should contain logical keys only once, case‑insensitively
        assertThat(keys, containsInAnyOrder("First", "SECOND", "third"));
        assertThat(values, containsInAnyOrder(1, 2, 3));
        assertEquals("Entry set size must match map size", 3, entries.size());

        // verify that entry lookup is case‑insensitive
        for (Map.Entry<String, Integer> e : entries) {
            assertEquals("Entry key should retrieve same value irrespective of case",
                    e.getValue(),
                    map.get(e.getKey().toUpperCase()));
        }
    }

    @Test
    public void testToStringContainsAllEntries() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("a", "A");
        map.put("b", "B");

        String s = map.toString();
        assertThat("toString should contain both keys", s, both(containsString("a")).and(containsString("b")));
        assertThat("toString should contain both values", s, both(containsString("A")).and(containsString("B")));
    }

    /*** Protected hooks – accessed via reflection ***/

    @Test
    public void testIsCaseInsensitiveReturnsTrue() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Method m = CompactCIHashMap.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(map);
        assertTrue("isCaseInsensitive should return true", result);
    }

    @Test
    public void testUseCopyIteratorReturnsFalse() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Method m = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(map);
        assertFalse("useCopyIterator should return false", result);
    }

    @Test
    public void testGetNewMapCreatesCaseInsensitiveMapBehaviour() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Method m = CompactCIHashMap.class.getDeclaredMethod("getNewMap");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> newMap = (Map<String, String>) m.invoke(map);

        // The returned map should behave case‑insensitively
        newMap.put("Hello", "World");
        assertEquals("Retrieval with different case must succeed", "World", newMap.get("HELLO"));
        newMap.put("hELLo", "Again");
        assertEquals("Second put with different case must replace previous entry", "Again", newMap.get("hello"));
        assertEquals("Map size should be 1 after case‑insensitive replace", 1, newMap.size());
    }

    /*** Edge cases – null handling ***/

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsNPE() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "value");
    }

    @Test
    public void testPutNullValueIsAllowed() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("nullable", null);
        assertTrue("Map should contain the key even if value is null", map.containsKey("NULLABLE"));
        assertNull("Value retrieved must be null", map.get("nullable"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetNewMapRejectsNullKeyViaReflection() throws Exception {
        // Ensure the underlying CaseInsensitiveMap also throws NPE for null keys
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Method m = CompactCIHashMap.class.getDeclaredMethod("getNewMap");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> newMap = (Map<String, String>) m.invoke(map);
        newMap.get(null);
    }
}
