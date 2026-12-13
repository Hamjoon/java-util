package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * JUnit‑4 test suite for {@link CompactCILinkedMap}.
 *
 * The tests cover:
 *  <ul>
 *      <li>All public constructors.</li>
 *      <li>All public methods inherited from {@link CompactMap} / {@link java.util.Map}.</li>
 *      <li>Case‑insensitive key handling (the core feature of this class).</li>
 *      <li>Typical usage, edge‑case scenarios and expected exceptions.</li>
 *  </ul>
 *
 *  The test class is deliberately self‑contained – it creates real instances of the
 *  map rather than using mocks – and it uses only the API that is visible in the
 *  supplied source code and the public API of {@link CompactMap}.
 */
public class CompactCILinkedMapTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public constructors                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntries() {
        Map<String, Integer> source = new LinkedHashMap<>();
        source.put("One", 1);
        source.put("Two", 2);

        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>(source);

        // Verify that all entries are present
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(1), map.get("One"));
        assertEquals(Integer.valueOf(2), map.get("Two"));

        // Verify case‑insensitivity (original keys are stored, but lookup is case‑insensitive)
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("TWO"));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMapThrowsNPE() {
        // CompactMap's constructor delegates to super(other) which expects a non‑null map.
        new CompactCILinkedMap<>(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic Map operations (put, get, remove, contains…)               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPutAndGetAreCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Lookup with different case
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("keytwo"));
        assertEquals("value2", map.get("KeYtWo")); // mixed case

        // containsKey must also be case‑insensitive
        assertTrue(map.containsKey("KEYONE"));
        assertTrue(map.containsKey("keytwo"));
    }

    @Test
    public void testPutReplacesExistingKeyIgnoringCase() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("Abc", 10);
        Integer previous = map.put("aBC", 20); // same logical key, different case
        assertEquals(Integer.valueOf(10), previous);
        assertEquals(Integer.valueOf(20), map.get("ABC"));
        assertEquals(1, map.size()); // still only one logical entry
    }

    @Test
    public void testRemoveIsCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        String removed = map.remove("ALPHA");
        assertEquals("A", removed);
        assertFalse(map.containsKey("alpha"));
        assertEquals(1, map.size());
    }

    @Test
    public void testContainsValueWorksNormally() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        assertTrue(map.containsValue("1"));
        assertFalse(map.containsValue("3"));
    }

    @Test
    public void testClearEmptiesTheMap() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitively() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        Map<String, Integer> other = new LinkedHashMap<>();
        other.put("X", 100);
        other.put("y", 200);
        map.putAll(other);

        // Verify content
        assertEquals(Integer.valueOf(100), map.get("x"));
        assertEquals(Integer.valueOf(200), map.get("Y"));
        assertEquals(2, map.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Collection views (keySet, values, entrySet)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testKeySetPreservesInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("first", 1);
        map.put("second", 2);
        map.put("THIRD", 3);

        // The underlying map is a LinkedHashMap, so iteration order must be insertion order.
        Set<String> keys = map.keySet();
        assertThat(keys, contains("first", "second", "THIRD"));
    }

    @Test
    public void testValuesPreservesInsertionOrder() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("A", 10);
        map.put("B", 20);
        map.put("C", 30);

        assertThat(map.values(), contains(10, 20, 30));
    }

    @Test
    public void testEntrySetIteratesInInsertionOrderAndIsCaseInsensitive() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("One", "1");
        map.put("Two", "2");

        // Verify iteration order
        assertThat(map.entrySet(), contains(
                hasProperty("key", equalTo("One")),
                hasProperty("key", equalTo("Two"))
        ));

        // Verify case‑insensitive lookup via entrySet
        map.entrySet().forEach(e -> {
            if (e.getKey().equalsIgnoreCase("one")) {
                assertEquals("1", e.getValue());
            }
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Equality, hashCode and toString                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeAreConsistent() {
        CompactCILinkedMap<String, Integer> map1 = new CompactCILinkedMap<>();
        CompactCILinkedMap<String, Integer> map2 = new CompactCILinkedMap<>();

        map1.put("Key", 5);
        map2.put("kEy", 5); // different case, same logical entry

        assertTrue(map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("A", "alpha");
        map.put("B", "beta");
        String s = map.toString();
        assertThat(s, allOf(containsString("A=alpha"), containsString("B=beta")));
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  Edge cases and exception handling                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsNPE() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put(null, "value");
    }

    @Test
    public void testPutNullValueIsAllowed() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        map.put("someKey", null);
        assertTrue(map.containsKey("SOMEKEY"));
        assertNull(map.get("somekey"));
        assertEquals(1, map.size());
    }

    @Test
    public void testRemoveNonExistingKeyReturnsNull() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("X", 1);
        assertNull(map.remove("nonexistent"));
    }

    @Test
    public void testMinusCreatesNewMapWithoutRemovedKey() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("A", 1);
        map.put("B", 2);
        Map<String, Integer> result = map.minus("a"); // case‑insensitive removal
        assertFalse(result.containsKey("A"));
        assertTrue(result.containsKey("B"));
        assertEquals(1, result.size());
        // original map must stay unchanged
        assertEquals(2, map.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("X", 10);
        Map<String, Integer> result = map.plus(Collections.singletonMap("y", 20));
        assertEquals(Integer.valueOf(10), result.get("X"));
        assertEquals(Integer.valueOf(20), result.get("y"));
        assertEquals(2, result.size());
        // original map unchanged
        assertEquals(1, map.size());
    }

    @Test
    public void testGetLogicalValueTypeIsNotNull() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        assertNotNull(map.getLogicalValueType());
    }

    @Test
    public void testWithConfigReturnsSameImplementationType() {
        CompactCILinkedMap<String, String> map = new CompactCILinkedMap<>();
        Map<String, Object> cfg = Collections.singletonMap(CompactMap.CASE_SENSITIVE, false);
        CompactCILinkedMap<String, String> configured = map.withConfig(cfg);
        // The returned instance should still be a CompactCILinkedMap (case‑insensitive)
        assertTrue(configured instanceof CompactCILinkedMap);
        // Verify that config has been applied (case‑sensitivity flag)
        assertFalse(configured.isCaseInsensitive() == false); // internal flag stays true for CI maps
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  Protected helper verification (via subclassing)                  */
    /* ---------------------------------------------------------------------- */

    /**
     * Helper subclass that exposes the protected methods of {@link CompactMap}
     * for verification in tests.
     */
    private static class ExposedCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {
        ExposedCompactCILinkedMap() { super(); }
        ExposedCompactCILinkedMap(Map<K, V> other) { super(other); }

        @Override
        public boolean isCaseInsensitive() {
            return super.isCaseInsensitive();
        }

        @Override
        public int compactSize() {
            return super.compactSize();
        }
    }

    @Test
    public void testProtectedMethodsExposeCorrectBehaviour() {
        ExposedCompactCILinkedMap<String, String> map = new ExposedCompactCILinkedMap<>();
        assertTrue("CompactCILinkedMap must report case‑insensitive", map.isCaseInsensitive());
        // The default compact size is defined in CompactMap.DEFAULT_COMPACT_SIZE
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, map.compactSize());
    }
}
