package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Array;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_keySet_Test {

    private CaseInsensitiveMap<String, String> map;

    private Set<String> keySet;

    @BeforeEach
    void setupBeforeEach() {
        // Populate the map with a mixture of cases for the generic tests
        map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        // upper‑case key
        map.put("FOUR", "4");
        // mixed case key
        map.put("fIvE", "5");
        // also add a non‑String key to ensure it does not interfere
        // raw cast to satisfy generics
        map.put((String) (Object) Integer.valueOf(99), "numeric");
        keySet = map.keySet();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default value so other tests are not affected
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @Test
    void keySetSizeMatchesMapSize() {
        assertEquals(map.size(), keySet.size(), "keySet().size() should delegate to the underlying map size");
    }

    @Test
    void keySetContainsIsCaseInsensitive() {
        assertTrue(keySet.contains("one"));
        assertTrue(keySet.contains("ONE"));
        assertTrue(keySet.contains("OnE"));
        assertTrue(keySet.contains("four"));
        assertTrue(keySet.contains("FOUR"));
        assertTrue(keySet.contains("FiVe"));
        // not present
        assertFalse(keySet.contains("six"));
    }

    @Test
    void iteratorReturnsOriginalKeyCasing() {
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        // The original case strings must be present exactly as they were inserted
        assertTrue(iterated.contains("One"));
        assertTrue(iterated.contains("Two"));
        assertTrue(iterated.contains("Three"));
        assertTrue(iterated.contains("FOUR"));
        assertTrue(iterated.contains("fIvE"));
    }

    @Test
    void removeViaKeySetUpdatesUnderlyingMap() {
        // different case
        boolean removed = keySet.remove("tWo");
        assertTrue(removed, "remove should succeed for a present key (case‑insensitive)");
        assertNull(map.get("Two"), "Underlying map must no longer contain the removed key");
        assertEquals(4, map.size(), "Map size must decrease after removal");
    }

    @Test
    void toArrayReturnsOriginalKeysAndHandlesExtraSpace() {
        // larger than needed
        String[] a = new String[10];
        String[] result = keySet.toArray(a);
        // The returned array should be the same instance we passed in
        assertSame(a, result, "When the supplied array is large enough, it should be returned");
        // Verify that the first 'size' elements contain the original keys (order is map‑dependent)
        Set<String> expected = new HashSet<>(Arrays.asList("One", "Two", "Three", "FOUR", "fIvE"));
        Set<String> actual = new HashSet<>();
        for (int i = 0; i < map.size(); i++) {
            actual.add(result[i]);
        }
        assertEquals(expected, actual, "Array contents must match the original keys");
        // The element immediately after the last entry must be null
        assertNull(result[map.size()], "Element after the last entry should be null");
    }

    @Test
    void hashCodeIsSumOfUnderlyingKeyHashCodes() {
        int expected = 0;
        for (String k : map.keySet()) {
            // underlying CaseInsensitiveString uses case‑insensitive hashCode
            expected += k.hashCode();
        }
        assertEquals(expected, keySet.hashCode(), "keySet().hashCode() must be the sum of the hash codes of the underlying keys");
    }

    @Test
    void retainAllKeepsOnlySpecifiedKeysCaseInsensitively() {
        // Retain only "ONE" and "four" (different cases)
        Collection<String> toKeep = Arrays.asList("ONE", "four");
        boolean changed = keySet.retainAll(toKeep);
        assertTrue(changed, "retainAll should report a change when elements are removed");
        // After retainAll, only the two keys should remain
        assertEquals(2, map.size());
        assertTrue(map.containsKey("One"));
        assertTrue(map.containsKey("FOUR"));
        assertFalse(map.containsKey("Two"));
        assertFalse(map.containsKey("Three"));
        assertFalse(map.containsKey("fIvE"));
    }

    @Test
    void iteratorPreservesOriginalStringCase() {
        CaseInsensitiveMap<String, Integer> stringMap = new CaseInsensitiveMap<>();
        stringMap.put("Apple", 1);
        stringMap.put("Banana", 2);
        Set<String> ks = stringMap.keySet();
        List<String> iterated = new ArrayList<>();
        for (String s : ks) {
            iterated.add(s);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.containsAll(Arrays.asList("Apple", "Banana")), "Iterator must return the original strings preserving case");
    }

    @Test
    void iteratorReturnsNonStringKeysUnchanged() {
        CaseInsensitiveMap<Integer, String> intMap = new CaseInsensitiveMap<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        Set<Integer> ks = intMap.keySet();
        List<Integer> iterated = new ArrayList<>();
        for (Integer i : ks) {
            iterated.add(i);
        }
        assertEquals(2, iterated.size());
        assertTrue(iterated.containsAll(Arrays.asList(1, 2)), "Iterator must return non‑String keys unchanged");
    }

    @Test
    void hashCodeSkipsNullKey() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        m.put("Apple", "red");
        Set<String> ks = m.keySet();
        // null key is ignored
        int expected = "Apple".hashCode();
        assertEquals(expected, ks.hashCode(), "hashCode should sum only non‑null key hash codes");
    }

    @Test
    void hashCodeWithIntegerKeys() {
        CaseInsensitiveMap<Integer, String> m = new CaseInsensitiveMap<>();
        m.put(10, "ten");
        m.put(20, "twenty");
        Set<Integer> ks = m.keySet();
        int expected = Integer.valueOf(10).hashCode() + Integer.valueOf(20).hashCode();
        assertEquals(expected, ks.hashCode(), "hashCode should be the sum of integer key hash codes");
    }

    @Test
    void sizeEmptyMap() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().size(), "Empty map should report size 0");
    }

    @Test
    void containsNullKeyWhenPresent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        assertTrue(m.keySet().contains(null), "keySet().contains(null) must be true when null key exists");
    }

    @Test
    void containsNullKeyWhenAbsent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        assertFalse(m.keySet().contains(null), "keySet().contains(null) must be false when no null key");
    }

    @Test
    void removeNullKeyWhenPresent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put(null, "nullVal");
        boolean removed = m.keySet().remove(null);
        assertTrue(removed, "Removing existing null key should return true");
        assertFalse(m.containsKey(null), "Map must no longer contain the null key");
    }

    @Test
    void removeNullKeyWhenAbsent() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        boolean removed = m.keySet().remove(null);
        assertFalse(removed, "Removing non‑existent null key should return false");
    }

    @Test
    void iteratorRemoveUpdatesUnderlyingMap() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Set<String> ks = m.keySet();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        // could be Apple or Banana
        String first = it.next();
        // remove the element we just visited
        it.remove();
        assertEquals(1, m.size(), "Map size must decrease after iterator.remove()");
        assertFalse(ks.contains(first), "Set must no not contain the removed element");
        // The removed element should also be absent from the map
        assertNull(m.get(first));
    }

    @Test
    void toArrayExactSizeReturnsSuppliedArray() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Set<String> ks = m.keySet();
        String[] a = new String[2];
        String[] result = ks.toArray(a);
        assertSame(a, result, "When array length equals set size, the same array must be returned");
        Set<String> expected = new HashSet<>(Arrays.asList("Apple", "Banana"));
        Set<String> actual = new HashSet<>(Arrays.asList(result));
        assertEquals(expected, actual, "Array contents must match the keys");
    }

    @Test
    void toArrayNullArgumentThrowsNPE() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        // Cast null to the appropriate array type to avoid ambiguity between
        // Collection.toArray(IntFunction<T[]>) and Collection.toArray(T[])
        assertThrows(NullPointerException.class, () -> m.keySet().toArray((String[]) null), "Passing null to toArray(T[]) must throw NullPointerException");
    }

    @Test
    void toArrayArrayStoreExceptionOnTypeMismatch() {
        CaseInsensitiveMap<String, Integer> m = new CaseInsensitiveMap<>();
        m.put("Apple", 1);
        m.put("Banana", 2);
        Integer[] a = new Integer[2];
        assertThrows(ArrayStoreException.class, () -> m.keySet().toArray(a), "ArrayStoreException expected when array component type does not match key type");
    }

    @Test
    void hashCodeEmptyMapIsZero() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().hashCode(), "hashCode of an empty keySet must be 0");
    }

    @Test
    void containsNonStringKey() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().contains(42), "contains should work for non‑String keys");
        assertFalse(m.keySet().contains(99), "contains should return false for absent non‑String keys");
    }

    @Test
    void removeNonStringKey() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().remove(42), "Removing existing non‑String key should return true");
        assertFalse(m.containsKey(42), "Key must be removed from the underlying map");
        assertFalse(m.keySet().remove(99), "Removing absent non‑String key should return false");
    }

    @Test
    void iteratorNextOnEmptySetThrowsException() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        Iterator<String> it = empty.keySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }
}
