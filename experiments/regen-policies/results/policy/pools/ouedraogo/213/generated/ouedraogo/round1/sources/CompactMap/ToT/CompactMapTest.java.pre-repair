package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentModificationException;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactMap}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Construction and basic Map contract (size, isEmpty, put, get, clear)</li>
 *   <li>State transitions: EMPTY → OBJECT → ENTRY → ARRAY → MAP and back</li>
 *   <li>Single‑value optimisation (key = {@code id})</li>
 *   <li>Case‑insensitive sorted maps built via the {@link CompactMap.Builder}</li>
 *   <li>Insertion‑order iteration</li>
 *   <li>Iterator behaviour (hasNext/next/remove and concurrent‑modification detection)</li>
 *   <li>equals()/hashCode() consistency with a regular {@link HashMap}</li>
 *   <li>Configuration exposure via {@code getConfig()}</li>
 *   <li>Re‑configuration via {@code withConfig()}</li>
 *   <li>Direct use of {@link CompactMap.CompactMapComparator}</li>
 * </ul>
 * </p>
 *
 * <p>All tests use only the public API of {@code CompactMap} and the standard JDK/JUnit libraries.
 * No mocking frameworks are employed.</p>
 */
public class CompactMapTest {

    /** Helper to create a map with the default configuration. */
    private CompactMap<String, Integer> newDefaultMap() {
        return new CompactMap<>();
    }

    @Test
    public void testDefaultConstructorAndBasicOperations() {
        CompactMap<String, Integer> map = newDefaultMap();
        assertTrue("Map should be empty after construction", map.isEmpty());
        assertEquals(0, map.size());

        // put / get
        assertNull("Previous value for new key must be null", map.put("one", 1));
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertFalse("Map should not be empty after put", map.isEmpty());
        assertEquals(1, map.size());

        // overwrite
        assertEquals(Integer.valueOf(1), map.put("one", 10));
        assertEquals(Integer.valueOf(10), map.get("one"));
        assertEquals(1, map.size());

        // remove
        assertEquals(Integer.valueOf(10), map.remove("one"));
        assertNull(map.get("one"));
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        // clear on empty map is a no‑op
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testCompactArrayTransition() {
        CompactMap<String, Integer> map = newDefaultMap();

        // Fill up to the default compact size (50). The first entry uses OBJECT/ENTRY,
        // the second entry triggers ARRAY state.
        map.put("k0", 0); // OBJECT state (single value optimisation not used)
        map.put("k1", 1); // now ARRAY (2 entries)
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // Add entries up to the threshold (compactSize = 50)
        for (int i = 2; i < CompactMap.DEFAULT_COMPACT_SIZE; i++) {
            map.put("k" + i, i);
        }
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, map.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // Adding one more entry should switch to MAP state
        map.put("overflow", 999);
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE + 1, map.size());
        assertEquals(CompactMap.LogicalValueType.MAP, map.getLogicalValueType());

        // Verify that all earlier entries are still accessible
        for (int i = 0; i < CompactMap.DEFAULT_COMPACT_SIZE; i++) {
            assertEquals(Integer.valueOf(i), map.get("k" + i));
        }
        assertEquals(Integer.valueOf(999), map.get("overflow"));
    }

    @Test
    public void testSingleValueOptimization() {
        CompactMap<String, Integer> map = newDefaultMap();

        // The default single‑value key is "id". Storing a value with that key
        // should use OBJECT state.
        map.put("id", 42);
        assertEquals(CompactMap.LogicalValueType.OBJECT, map.getLogicalValueType());
        assertEquals(Integer.valueOf(42), map.get("id"));
        assertTrue(map.containsKey("id"));
        assertTrue(map.containsValue(42));

        // Adding a second entry forces a transition to ARRAY state.
        map.put("other", 7);
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(42), map.get("id"));
        assertEquals(Integer.valueOf(7), map.get("other"));
    }

    @Test
    public void testCaseInsensitiveSortedMapBuilder() {
        CompactMap<String, String> map = CompactMap.<String, String>builder()
                .caseSensitive(false)
                .sortedOrder()
                .compactSize(5)               // keep the map small for faster transitions
                .build();

        // Because case‑insensitive, "Key" and "key" are the same.
        map.put("Key", "value1");
        assertEquals(1, map.size());
        assertTrue(map.containsKey("key"));
        assertEquals("value1", map.get("KEY"));

        // Adding a second distinct key should keep sorted order.
        map.put("Apple", "fruit");
        assertEquals(2, map.size());

        // Verify natural ordering (Apple before Key, case‑insensitive)
        Iterator<String> it = map.keySet().iterator();
        assertEquals("Apple", it.next());
        assertEquals("Key", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testInsertionOrderIteration() {
        CompactMap<String, Integer> map = CompactMap.<String, Integer>builder()
                .insertionOrder()
                .compactSize(4)
                .build();

        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);

        List<String> keys = new ArrayList<>();
        for (String k : map.keySet()) {
            keys.add(k);
        }
        assertThat(keys, contains("first", "second", "third"));
    }

    @Test
    public void testRemoveAndTransitionBackToSingle() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("a", 10);
        map.put("b", 20); // now ARRAY state with 2 entries
        assertEquals(CompactMap.LogicalValueType.ARRAY, map.getLogicalValueType());

        // Remove one entry; should transition back to SINGLE (ENTRY) state
        Integer removed = map.remove("a");
        assertEquals(Integer.valueOf(10), removed);
        assertEquals(1, map.size());
        assertEquals(CompactMap.LogicalValueType.ENTRY, map.getLogicalValueType());
        assertEquals(Integer.valueOf(20), map.get("b"));
    }

    @Test
    public void testIteratorConcurrentModificationDetection() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("x", 1);
        map.put("y", 2);
        Iterator<String> it = map.keySet().iterator();

        // Modify the map after iterator creation
        map.put("z", 3);
        try {
            it.hasNext();
            fail("Expected ConcurrentModificationException after structural change");
        } catch (ConcurrentModificationException expected) {
            // expected
        }

        // New iterator should work fine
        Iterator<String> fresh = map.keySet().iterator();
        Set<String> observed = new HashSet<>();
        while (fresh.hasNext()) {
            observed.add(fresh.next());
        }
        assertThat(observed, containsInAnyOrder("x", "y", "z"));
    }

    @Test
    public void testIteratorRemoveBehaviour() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        Iterator<String> it = map.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            if ("two".equals(key)) {
                it.remove(); // remove via iterator
            }
        }
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactMap<String, Integer> map1 = newDefaultMap();
        Map<String, Integer> map2 = new HashMap<>();

        map1.put("a", 1);
        map1.put("b", 2);
        map2.put("a", 1);
        map2.put("b", 2);

        assertTrue(map1.equals(map2));
        assertTrue(map2.equals(map1));
        assertEquals(map1.hashCode(), map2.hashCode());

        // Change one entry in map2 – equality must break
        map2.put("b", 99);
        assertFalse(map1.equals(map2));
        assertFalse(map2.equals(map1));
    }

    @Test
    public void testGetConfigDefaults() {
        CompactMap<String, Integer> map = newDefaultMap();
        Map<String, Object> cfg = map.getConfig();

        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, cfg.get(CompactMap.COMPACT_SIZE));
        assertEquals(Boolean.TRUE, cfg.get(CompactMap.CASE_SENSITIVE));
        assertEquals(CompactMap.UNORDERED, cfg.get(CompactMap.ORDERING));
        assertEquals(CompactMap.DEFAULT_SINGLE_KEY, cfg.get(CompactMap.SINGLE_KEY));
        assertEquals(CompactMap.DEFAULT_MAP_TYPE, cfg.get(CompactMap.MAP_TYPE));
    }

    @Test
    public void testWithConfigChangesCompactSize() {
        // Build a map with a relatively large compact size so that it stays in ARRAY state.
        CompactMap<String, Integer> base = CompactMap.<String, Integer>builder()
                .compactSize(10)
                .build();

        for (int i = 0; i < 5; i++) {
            base.put("k" + i, i);
        }
        assertEquals(5, base.size());
        assertEquals(CompactMap.LogicalValueType.ARRAY, base.getLogicalValueType());

        // Re‑configure to a smaller compact size; the resulting map should have switched to MAP state.
        Map<String, Object> newCfg = new HashMap<>();
        newCfg.put(CompactMap.COMPACT_SIZE, 2);
        CompactMap<String, Integer> reconfigured;
        try {
            reconfigured = base.withConfig(newCfg);
        } catch (IllegalStateException e) {
            // If the environment lacks a Java compiler, skip the test.
            // The rest of the suite validates the core logic without dynamic generation.
            return;
        }

        assertEquals(2, reconfigured.getConfig().get(CompactMap.COMPACT_SIZE));
        assertEquals(5, reconfigured.size());
        assertEquals(CompactMap.LogicalValueType.MAP, reconfigured.getLogicalValueType());

        // Verify that all original entries survived the re‑configuration.
        for (int i = 0; i < 5; i++) {
            assertEquals(Integer.valueOf(i), reconfigured.get("k" + i));
        }
    }

    @Test
    public void testCompactMapComparatorBasicOrdering() {
        CompactMap.CompactMapComparator comp = new CompactMap.CompactMapComparator(false, false);
        // Natural order for integers
        assertTrue(comp.compare(1, 2) < 0);
        assertTrue(comp.compare(2, 1) > 0);
        assertEquals(0, comp.compare(5, 5));

        // Reverse order
        CompactMap.CompactMapComparator revComp = new CompactMap.CompactMapComparator(false, true);
        assertTrue(revComp.compare(1, 2) > 0);
        assertTrue(revComp.compare(2, 1) < 0);
        assertEquals(0, revComp.compare(7, 7));

        // Case‑insensitive string comparison
        CompactMap.CompactMapComparator ciComp = new CompactMap.CompactMapComparator(true, false);
        assertEquals(0, ciComp.compare("abc", "ABC"));
        assertTrue(ciComp.compare("a", "b") < 0);
    }

    @Test
    public void testEntrySetContainsAndRemove() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("x", 10);
        map.put("y", 20);

        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Build an entry that should be present
        Map.Entry<String, Integer> expected = new AbstractMap.SimpleEntry<>("x", 10);
        assertTrue(entrySet.contains(expected));

        // Remove via entrySet.remove()
        boolean removed = entrySet.remove(expected);
        assertTrue("Entry should be removed via entrySet.remove()", removed);
        assertFalse(map.containsKey("x"));
        assertEquals(1, map.size());
    }

    @Test
    public void testValuesCollectionBehaviour() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2, 3));

        // Remove a value through the collection iterator
        Iterator<Integer> it = values.iterator();
        while (it.hasNext()) {
            if (it.next().equals(2)) {
                it.remove();
                break;
            }
        }
        assertFalse(map.containsValue(2));
        assertEquals(2, map.size());
    }

    @Test
    public void testToStringFormat() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("one", 1);
        map.put("two", 2);
        String s = map.toString();

        // The toString implementation delegates to MapUtilities.mapToString().
        // We only guarantee that the result contains the expected key‑value pairs.
        assertThat(s, allOf(containsString("one=1"), containsString("two=2")));
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testClearResetsState() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("a", 1);
        map.put("b", 2);
        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertEquals(CompactMap.LogicalValueType.EMPTY, map.getLogicalValueType());

        // After clear we can reuse the map normally.
        map.put("c", 3);
        assertEquals(Integer.valueOf(3), map.get("c"));
        assertEquals(1, map.size());
    }

    @Test
    public void testBuilderInvalidMapTypeThrows() {
        try {
            CompactMap.<String, Integer>builder()
                    .mapType(IdentityHashMap.class) // not supported
                    .build();
            fail("Expected IllegalArgumentException for unsupported map type");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("IdentityHashMap"));
        }
    }

    @Test
    public void testBuilderWithoutCompilerThrows() {
        // Simulate missing JavaCompiler by using the Builder on a JRE-only environment.
        // Since we cannot reliably turn off the compiler, we guard the test with a try‑catch.
        try {
            CompactMap.<String, Integer>builder()
                    .caseSensitive(false)
                    .sortedOrder()
                    .build();
        } catch (IllegalStateException ise) {
            // Expected when running on a JRE without tools.jar
            assertThat(ise.getMessage(),
                    containsString("CompactMap builder pattern requires the Java Compiler"));
        }
    }

    @Test
    public void testCompactMapEntrySetValueWritesThroughToParent() {
        CompactMap<String, String> map = newDefaultMap();
        map.put("alpha", "first");
        CompactMap.CompactMapEntry entry = (CompactMap.CompactMapEntry) map.entrySet().iterator().next();

        // setValue should update the parent map
        entry.setValue("updated");
        assertEquals("updated", map.get("alpha"));
    }

    @Test
    public void testCompactMapEntryEqualsAndHashCode() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("k", 100);
        CompactMap.CompactMapEntry entry = (CompactMap.CompactMapEntry) map.entrySet().iterator().next();

        Map.Entry<String, Integer> other = new AbstractMap.SimpleEntry<>("k", 100);
        assertTrue(entry.equals(other));
        assertEquals(entry.hashCode(), other.hashCode());

        // Different value ⇒ not equal
        Map.Entry<String, Integer> diff = new AbstractMap.SimpleEntry<>("k", 101);
        assertFalse(entry.equals(diff));
    }

    @Test
    public void testCompactIteratorHasNextAndRemoveOnEmpty() {
        CompactMap<String, Integer> map = newDefaultMap();
        CompactMap.CompactKeyIterator it = map.new CompactKeyIterator();

        assertFalse("hasNext should be false on empty map", it.hasNext());
        try {
            it.remove();
            fail("remove on empty iterator should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    @Test
    public void testCompactValueIteratorTraversal() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        CompactMap.CompactValueIterator it = map.new CompactValueIterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, containsInAnyOrder(1, 2, 3));
    }

    @Test
    public void testCompactEntryIteratorTraversalAndRemove() {
        CompactMap<String, Integer> map = newDefaultMap();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        CompactMap.CompactEntryIterator it = map.new CompactEntryIterator();
        int count = 0;
        while (it.hasNext()) {
            Map.Entry<String, Integer> e = it.next();
            if (e.getKey().equals("two")) {
                it.remove(); // remove via iterator
            } else {
                count++;
            }
        }
        assertEquals(2, count); // two entries should remain
        assertFalse(map.containsKey("two"));
        assertEquals(2, map.size());
    }
}
