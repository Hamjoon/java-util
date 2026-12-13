package com.cedarsoftware.util;

import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link CompactCIHashMap}. The tests focus on the
 * case‑insensitive handling of {@link String} keys, the preservation of the
 * original key case, and the normal {@link Map} contract for non‑String keys.
 *
 * The {@link CompactCIHashMap} class extends {@link CompactMap} and relies on
 * {@link CaseInsensitiveMap} internally.  The tests therefore verify that the
 * public Map API behaves as documented without needing to inspect the internal
 * delegate directly.
 */
public class CompactCIHashMapTest {

    /**
     * Verify that a value stored with a mixed‑case key can be retrieved
     * with any case variation of that key.
     */
    @Test
    public void testCaseInsensitiveLookup() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();

        map.put("FooBar", 42);
        // Different casings should all retrieve the same value
        assertEquals(Integer.valueOf(42), map.get("foobar"));
        assertEquals(Integer.valueOf(42), map.get("FOOBAR"));
        assertEquals(Integer.valueOf(42), map.get("FoObAr"));
        // The original key is still present in the keySet
        assertTrue(map.keySet().contains("FooBar"));
        // The keySet should not contain a different‑case representation
        assertFalse(map.keySet().contains("foobar"));
    }

    /**
     * The original case of the key must be retained in the keySet,
     * entrySet, and when iterating over the map.
     */
    @Test
    public void testKeyCasePreservation() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("MiXeD", "value");

        // keySet returns the key exactly as it was inserted
        Set<String> keys = map.keySet();
        assertEquals(1, keys.size());
        assertTrue(keys.iterator().next().equals("MiXeD"));

        // entrySet likewise preserves the original key case
        Map.Entry<String, String> entry = map.entrySet().iterator().next();
        assertEquals("MiXeD", entry.getKey());
        assertEquals("value", entry.getValue());
    }

    /**
     * Non‑String keys must behave like a regular {@link HashMap}
     * (i.e., they are case‑sensitive because case does not apply).
     */
    @Test
    public void testNonStringKeyBehaviour() {
        CompactCIHashMap<Object, String> map = new CompactCIHashMap<>();

        Integer intKey = 123;
        map.put(intKey, "integer");
        assertEquals("integer", map.get(123));
        assertTrue(map.containsKey(123));

        // A different Integer with same value is considered equal (as per Integer.equals)
        assertEquals("integer", map.get(new Integer(123)));
        // A String that looks like the integer must not be considered the same key
        assertNull(map.get("123"));
    }

    /**
     * Verify that {@code containsKey} is case‑insensitive for String keys.
     */
    @Test
    public void testContainsKeyCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("KeyOne", "value1");

        assertTrue(map.containsKey("keyone"));
        assertTrue(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("KeyTwo"));
    }

    /**
     * Test removal of entries using different casings of the key.
     */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("RemoveMe", "gone");

        // Remove using a different case – should succeed
        String removed = map.remove("removeme");
        assertEquals("gone", removed);
        assertFalse(map.containsKey("RemoveMe"));
        assertTrue(map.isEmpty());
    }

    /**
     * Ensure that {@code putAll} respects case‑insensitivity.
     */
    @Test
    public void testPutAllCaseInsensitive() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();

        Map<String, Integer> source = new HashMap<>();
        source.put("Alpha", 1);
        source.put("BETA", 2);
        map.putAll(source);

        // Lookups with different casings
        assertEquals(Integer.valueOf(1), map.get("alpha"));
        assertEquals(Integer.valueOf(2), map.get("beta"));
    }

    /**
     * Verify that {@code clear} empties the map and that subsequent operations
     * work as expected.
     */
    @Test
    public void testClear() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        assertFalse(map.isEmpty());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("a"));
    }

    /**
     * The {@code minus} method should return a new map without the specified key.
     * The original map must remain unchanged.
     */
    @Test
    public void testMinus() {
        CompactCIHashMap<String, String> original = new CompactCIHashMap<>();
        original.put("Keep", "yes");
        original.put("Drop", "no");

        Map<String, String> result = original.minus("drop"); // case‑insensitive removal
        assertEquals(1, result.size());
        assertTrue(result.containsKey("Keep"));
        assertFalse(result.containsKey("Drop"));

        // original map unchanged
        assertEquals(2, original.size());
        assertTrue(original.containsKey("Drop"));
    }

    /**
     * The {@code plus} method should return a new map that contains the
     * original entries plus the supplied entry (or map).  The original map
     * must stay unchanged.
     */
    @Test
    public void testPlus() {
        CompactCIHashMap<String, Integer> original = new CompactCIHashMap<>();
        original.put("One", 1);

        // Adding a single entry
        Map<String, Integer> plusOne = original.plus(Collections.singletonMap("Two", 2));
        assertEquals(2, plusOne.size());
        assertEquals(Integer.valueOf(1), plusOne.get("one"));
        assertEquals(Integer.valueOf(2), plusOne.get("two"));

        // Original remains unchanged
        assertEquals(1, original.size());
        assertFalse(original.containsKey("Two"));
    }

    /**
     * Equality and hashCode must be consistent with the Map contract.
     * Two maps that contain the same entries (ignoring key case) should be equal.
     */
    @Test
    public void testEqualsAndHashCode() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Hello", "World");

        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("hello", "World"); // different case

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different value => not equal
        map2.put("hello", "Universe");
        assertNotEquals(map1, map2);
    }

    /**
     * Constructor that takes an existing map should copy all entries
     * and preserve case‑insensitivity.
     */
    @Test
    public void testConstructorWithOtherMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("SourceKey", 99);
        source.put("Another", 100);

        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(99), map.get("sourcekey"));
        assertEquals(Integer.valueOf(100), map.get("another"));
        // Original case preserved in keySet
        assertTrue(map.keySet().contains("SourceKey"));
        assertTrue(map.keySet().contains("Another"));
    }

    /**
     * Stress test: add more elements than {@code compactSize()} to ensure that
     * the map still behaves correctly once the internal delegate switches to a
     * regular {@link HashMap}.  The exact threshold is implementation‑specific,
     * so we add a generous number of entries.
     */
    @Test
    public void testLargeNumberOfEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();

        int entries = 200; // well above typical compact thresholds
        for (int i = 0; i < entries; i++) {
            map.put("Key" + i, i);
        }
        assertEquals(entries, map.size());

        // Spot‑check a few random entries with different casings
        assertEquals(Integer.valueOf(0), map.get("key0"));
        assertEquals(Integer.valueOf(50), map.get("KEY50"));
        assertEquals(Integer.valueOf(199), map.get("KeY199"));
    }

    /**
     * Verify that the protected method {@code isCaseInsensitive()} returns {@code true}.
     * Reflection is used because the method is not public.
     */
    @Test
    public void testIsCaseInsensitiveProtectedMethod() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        java.lang.reflect.Method method = CompactCIHashMap.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(map);
        assertTrue("isCaseInsensitive() should return true", result);
    }

    /**
     * Verify that the protected method {@code useCopyIterator()} returns {@code false}.
     * Again using reflection.
     */
    @Test
    public void testUseCopyIteratorProtectedMethod() throws Exception {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        java.lang.reflect.Method method = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(map);
        assertFalse("useCopyIterator() should return false", result);
    }
}
