package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

/**
 * JUnit‑4 test suite for {@link CompactCIHashMap}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors.</li>
 *   <li>Inherited Map operations (put, get, containsKey, remove, etc.) with a focus on case‑insensitivity for {@link String} keys.</li>
 *   <li>Behaviour with non‑String keys (should be case‑sensitive).</li>
 *   <li>Edge cases such as {@code null} keys/values.</li>
 *   <li>Utility methods {@code minus} and {@code plus}.</li>
 *   <li>Transition to the internal delegate {@code HashMap} when the map grows beyond {@code compactSize()} (indirectly verified).</li>
 * </ul>
 *
 * The test class does **not** use any mocking frameworks – it creates real objects
 * using only the public API and protected helpers accessed via reflection where
 * necessary.
 */
public class CompactCIHashMapTest {

    /** Helper to obtain the protected {@code compactSize()} value via reflection. */
    private static int getCompactSize(CompactCIHashMap<?, ?> map) {
        try {
            java.lang.reflect.Method m = CompactMap.class.getDeclaredMethod("compactSize");
            m.setAccessible(true);
            return (int) m.invoke(map);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        assertTrue("Map should be empty after default construction", map.isEmpty());
        assertEquals("Size should be 0", 0, map.size());
    }

    @Test
    public void testConstructorWithMapCopiesEntries() {
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>(source);

        assertEquals("Map should contain all entries from source", source, map);
        // verify case‑insensitivity for a key from the source map
        assertEquals(Integer.valueOf(1), map.get("one"));
    }

    @Test
    public void testPutAndGetCaseInsensitive() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "value1");
        assertEquals("value1", map.get("key"));
        assertEquals("value1", map.get("KEY"));
        assertTrue(map.containsKey("kEy"));
    }

    @Test
    public void testOverwriteWithDifferentCase() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Test", "first");
        // put same logical key with different case – should replace the value
        map.put("test", "second");
        assertEquals(1, map.size());
        assertEquals("second", map.get("TEST"));
    }

    @Test
    public void testNonStringKeyIsCaseSensitive() {
        CompactCIHashMap<Integer, String> map = new CompactCIHashMap<>();
        map.put(42, "answer");
        // Integer keys are not strings – case does not apply
        assertTrue(map.containsKey(42));
        assertFalse(map.containsKey(43));
        assertEquals("answer", map.get(42));
    }

    @Test
    public void testNullKeyAndNullValueHandling() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "nullKey");
        map.put("nullValue", null);

        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));
        assertTrue(map.containsKey("nullValue"));
        assertNull(map.get("nullValue"));

        // retrieval with different case for a null key should still work (null has no case)
        assertEquals("nullKey", map.get(null));
    }

    @Test
    public void testRemoveCaseInsensitive() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("RemoveMe", 99);
        Integer removed = map.remove("removeme");
        assertEquals(Integer.valueOf(99), removed);
        assertFalse(map.containsKey("REMOVEme"));
        assertTrue(map.isEmpty());
    }

    @Test
    public void testPutAllAndClear() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        Map<String, String> batch = new HashMap<>();
        batch.put("A", "alpha");
        batch.put("b", "bravo");
        batch.put("C", "charlie");

        map.putAll(batch);
        assertEquals(3, map.size());
        assertEquals("alpha", map.get("a"));
        assertEquals("bravo", map.get("B"));
        assertEquals("charlie", map.get("c"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);

        Map<String, Integer> result = map.minus("two"); // case‑insensitive removal
        assertEquals(2, result.size());
        assertFalse(result.containsKey("Two"));
        assertTrue(result.containsKey("One"));
        assertTrue(result.containsKey("Three"));
        // original map must stay unchanged
        assertEquals(3, map.size());
        assertTrue(map.containsKey("Two"));
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("x", "ex");
        Map<String, String> result = map.plus(Collections.singletonMap("Y", "why"));
        assertEquals(2, result.size());
        assertEquals("ex", result.get("X"));
        assertEquals("why", result.get("y"));
        // original map unchanged
        assertEquals(1, map.size());
    }

    @Test
    public void testKeySetAndValuesReflectCaseInsensitivity() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("First", 1);
        map.put("second", 2);
        map.put("THIRD", 3);

        Set<String> keys = map.keySet();
        // keySet should contain the original case as inserted
        assertThat(keys, containsInAnyOrder("First", "second", "THIRD"));

        Collection<Integer> values = map.values();
        assertThat(values, containsInAnyOrder(1, 2, 3));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();

        map1.put("A", "alpha");
        map2.put("a", "alpha");

        assertTrue("Maps with case‑insensitive equivalent keys should be equal", map1.equals(map2));
        assertEquals(map1.hashCode(), map2.hashCode());
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        String s = map.toString();
        assertTrue(s.contains("One=1"));
        assertTrue(s.contains("Two=2"));
    }

    @Test
    public void testTransitionToDelegateMapWhenLarge() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        int compactSize = getCompactSize(map);
        // Insert more than compactSize entries to force the internal delegate to become a HashMap
        for (int i = 0; i < compactSize + 5; i++) {
            map.put("Key" + i, i);
        }
        // All entries must be retrievable case‑insensitively
        for (int i = 0; i < compactSize + 5; i++) {
            assertEquals(Integer.valueOf(i), map.get("key" + i));
        }
        assertEquals(compactSize + 5, map.size());
    }

    @Test(expected = NullPointerException.class)
    public void testMinusWithNullKeyThrowsException() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("a", "A");
        // According to Map contract, passing null to a method that expects a key may throw NPE;
        // CompactCIHashMap delegates to CaseInsensitiveMap which throws NPE for null key removal.
        map.minus(null);
    }

    @Test(expected = NullPointerException.class)
    public void testPlusWithNullArgumentThrowsException() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.plus(null);
    }
}
