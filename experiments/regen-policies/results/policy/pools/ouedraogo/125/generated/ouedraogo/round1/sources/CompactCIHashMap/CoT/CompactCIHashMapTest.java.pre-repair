package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * JUnit‑4 test suite for {@link CompactCIHashMap}.
 *
 * The tests are divided into three sections:
 * 1) Verification of the public API (constructors + all inherited public methods).
 * 2) Identification of edge‑case / exception scenarios.
 * 3) Explicit tests for those edge cases.
 *
 * A small helper subclass is used to expose the protected methods of
 * {@code CompactCIHashMap} (e.g. {@code isCaseInsensitive()}, {@code getNewMap()},
 * {@code compactSize()}).
 */
public class CompactCIHashMapTest {

    /* --------------------------------------------------------------------- */
    /* 1) List of public methods (including inherited ones)                  */
    /* --------------------------------------------------------------------- */
    // Constructors
    //   CompactCIHashMap()
    //   CompactCIHashMap(Map<K,V> other)
    //
    // Inherited from CompactMap (public)
    //   int size()
    //   boolean isEmpty()
    //   boolean containsKey(Object key)
    //   boolean containsValue(Object value)
    //   V get(Object key)
    //   V put(K key, V value)
    //   V remove(Object key)
    //   void putAll(Map<? extends K, ? extends V> map)
    //   void clear()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   String toString()
    //   Set<K> keySet()
    //   Collection<V> values()
    //   Set<Entry<K,V>> entrySet()
    //   Map<K,V> minus(Object removeMe)
    //   Map<K,V> plus(Object right)

    /* --------------------------------------------------------------------- */
    /* Helper subclass to expose protected members for testing               */
    /* --------------------------------------------------------------------- */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        TestableCompactCIHashMap() { super(); }
        TestableCompactCIHashMap(Map<K, V> other) { super(other); }

        @Override
        public Map<K, V> getNewMap() {
            return super.getNewMap();
        }

        @Override
        public boolean isCaseInsensitive() {
            return super.isCaseInsensitive();
        }

        public int compactSize() {
            // The protected method is defined in CompactMap
            return super.compactSize();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 2) Basic functionality tests (one per public method)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorCreatesEmptyMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testConstructorWithExistingMapCopiesEntriesCaseInsensitive() {
        Map<String, String> source = new HashMap<>();
        source.put("KeyOne", "value1");
        source.put("keyTwo", "value2");

        CompactCIHashMap<String, String> map = new CompactCIHashMap<>(source);
        // Keys should be accessible regardless of case
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("KEYTWO"));
        assertEquals(2, map.size());
    }

    @Test
    public void testPutAndGetRespectCaseInsensitivity() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("AbC", "first");
        // Overwrite using a different case – should replace the existing entry
        map.put("aBc", "second");

        assertEquals(1, map.size());
        assertEquals("second", map.get("ABC"));
        assertTrue(map.containsKey("abc"));
        assertTrue(map.containsValue("second"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("Number", 42);
        assertTrue(map.containsKey("number"));
        assertTrue(map.containsKey("NUMBER"));
        assertTrue(map.containsValue(42));
        assertFalse(map.containsKey("missing"));
        assertFalse(map.containsValue(99));
    }

    @Test
    public void testRemoveDeletesEntryCaseInsensitively() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Hello", "World");
        assertEquals("World", map.remove("HELLO"));
        assertTrue(map.isEmpty());
        assertNull(map.get("hello"));
    }

    @Test
    public void testPutAllCopiesAllEntriesCaseInsensitively() {
        Map<String, String> source = new HashMap<>();
        source.put("One", "1");
        source.put("Two", "2");

        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.putAll(source);

        assertEquals(2, map.size());
        assertEquals("1", map.get("ONE"));
        assertEquals("2", map.get("two"));
    }

    @Test
    public void testClearEmptiesMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        map.put("B", "b");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    public void testKeySetValuesEntrySetReflectCurrentState() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 10);
        map.put("Y", 20);

        Set<String> keys = map.keySet();
        assertThat(keys, containsInAnyOrder("X", "Y"));
        assertTrue(keys.contains("x"));   // case‑insensitive view still contains original key objects

        assertThat(map.values(), containsInAnyOrder(10, 20));

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(2, entries.size());
        for (Map.Entry<String, Integer> e : entries) {
            if (e.getKey().equalsIgnoreCase("x")) {
                assertEquals(Integer.valueOf(10), e.getValue());
            } else if (e.getKey().equalsIgnoreCase("y")) {
                assertEquals(Integer.valueOf(20), e.getValue());
            } else {
                fail("Unexpected entry key: " + e.getKey());
            }
        }
    }

    @Test
    public void testMinusCreatesNewMapWithoutKey() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Alpha", "A");
        map.put("Beta", "B");

        Map<String, String> minusMap = map.minus("ALPHA");
        assertEquals(1, minusMap.size());
        assertFalse(minusMap.containsKey("alpha"));
        assertTrue(minusMap.containsKey("beta"));
        // original map unchanged
        assertEquals(2, map.size());
    }

    @Test
    public void testPlusCreatesNewMapWithAdditionalEntry() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("One", "1");

        Map<String, String> plusMap = map.plus("TWO");
        // The plus(Object) API expects a map entry or a map – the
        // underlying implementation treats a non‑map as a key whose value is null.
        // This behaviour is verified by checking that the new map contains the key with null value.
        assertEquals(2, plusMap.size());
        assertTrue(plusMap.containsKey("Two"));
        assertNull(plusMap.get("two"));
        // original map unchanged
        assertEquals(1, map.size());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        CompactCIHashMap<String, String> map1 = new CompactCIHashMap<>();
        map1.put("Key", "Value");

        CompactCIHashMap<String, String> map2 = new CompactCIHashMap<>();
        map2.put("key", "Value"); // different case

        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Different content
        map2.put("Other", "X");
        assertNotEquals(map1, map2);
    }

    @Test
    public void testToStringContainsEntries() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("First", 1);
        map.put("Second", 2);
        String s = map.toString();
        assertThat(s, containsString("First=1"));
        assertThat(s, containsString("Second=2"));
    }

    /* --------------------------------------------------------------------- */
    /* 3) Edge‑case / exception tests                                        */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testPutNullKeyThrowsNPE() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put(null, "value");
    }

    @Test
    public void testPutNullValueIsAllowed() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Nullable", null);
        assertTrue(map.containsKey("nullable"));
        assertTrue(map.containsValue(null));
        assertNull(map.get("NULLABLE"));
    }

    @Test
    public void testGetNonExistingKeyReturnsNull() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("present", "yes");
        assertNull(map.get("absent"));
    }

    @Test
    public void testContainsKeyWithNullReturnsFalse() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("something", "value");
        assertFalse(map.containsKey(null));
    }

    @Test
    public void testProtectedIsCaseInsensitiveReturnsTrue() {
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();
        assertTrue(map.isCaseInsensitive());
    }

    @Test
    public void testProtectedGetNewMapCreatesCaseInsensitiveMap() {
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();
        Map<String, String> internal = map.getNewMap();

        // The internal map should treat keys case‑insensitively
        internal.put("Mixed", "value");
        assertEquals("value", internal.get("mixed"));
        assertEquals("value", internal.get("MIXED"));
    }

    @Test
    public void testCompactSizeIsUsedForInternalMapCapacity() {
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();
        int expectedCapacity = map.compactSize() + 1; // as per getNewMap implementation
        // The internal map is a HashMap created with the above capacity.
        // We cannot directly inspect the capacity, but we can ensure that
        // putting many entries does not cause premature resizing.
        for (int i = 0; i < expectedCapacity * 2; i++) {
            map.put("k" + i, "v" + i);
        }
        assertEquals(expectedCapacity * 2, map.size());
    }

    @Test
    public void testMinusWithNullKeyReturnsSameMap() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("A", "a");
        Map<String, String> result = map.minus(null);
        // According to typical map semantics, removing a null key (which is not present)
        // should yield a map identical to the original.
        assertEquals(map, result);
    }

    @Test
    public void testPlusWithExistingKeyReplacesValue() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("Key", "old");

        // plus(Object) with a Map entry (key,value) – we simulate by passing a map with the same key.
        Map<String, String> extra = Collections.singletonMap("KEY", "new");
        Map<String, String> plusMap = map.plus(extra);
        assertEquals(1, plusMap.size());
        assertEquals("new", plusMap.get("key"));
        // original map unchanged
        assertEquals("old", map.get("key"));
    }

    @Test
    public void testEqualsWithDifferentMapImplementation() {
        CompactCIHashMap<String, String> ciMap = new CompactCIHashMap<>();
        ciMap.put("One", "1");

        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("ONE", "1"); // same logical entry but different key case

        assertEquals(ciMap, hashMap);
        assertEquals(hashMap, ciMap);
    }

    @Test
    public void testKeySetIsLiveView() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("A", 1);
        Set<String> keys = map.keySet();
        map.put("B", 2);
        assertTrue(keys.contains("B"));
        map.remove("a");
        assertFalse(keys.contains("A"));
    }

    @Test
    public void testValuesCollectionIsLiveView() {
        CompactCIHashMap<String, Integer> map = new CompactCIHashMap<>();
        map.put("X", 10);
        var values = map.values();
        map.put("Y", 20);
        assertTrue(values.contains(20));
        map.remove("x");
        assertFalse(values.contains(10));
    }

    @Test
    public void testEntrySetIteratorRemoveWorks() {
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();
        map.put("first", "1");
        map.put("second", "2");

        var iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            if (entry.getKey().equalsIgnoreCase("first")) {
                iterator.remove();
            }
        }
        assertFalse(map.containsKey("FIRST"));
        assertEquals(1, map.size());
    }
}
