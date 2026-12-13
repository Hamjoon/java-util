package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_keySet_Test {

    private CaseInsensitiveMap<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
        map.put("One", "1");
        map.put("Two", "2");
        map.put("Three", "3");
        // add a non‑String key to ensure it does not interfere with case‑insensitive logic
        map.put((String) null, "null");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset static cache configuration to defaults (mirrors other tests in the suite)
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    private static Stream<Arguments> provideContainsCases() {
        return Stream.of(// case‑insensitive String
        Arguments.of("hello", true), // absent String
        Arguments.of("missing", false), // null key
        Arguments.of(null, true), // non‑String present
        Arguments.of(42, true), // non‑String absent
        Arguments.of(43, false));
    }

    private static Stream<Arguments> provideRemoveCases() {
        return Stream.of(// case‑insensitive String removal
        Arguments.of("world", true), // absent String
        Arguments.of("absent", false), // null removal
        Arguments.of(null, true), // non‑String removal
        Arguments.of(42, true), // non‑String absent
        Arguments.of(43, false));
    }

    private static Stream<Arguments> provideToArrayTypeCases() {
        return Stream.of(// compatible supertype
        Arguments.of(new Object[3], null), // incompatible component type
        Arguments.of(new Integer[3], ArrayStoreException.class));
    }

    @Test
    void keySetIteratorReturnsOriginalCaseStrings() {
        Set<String> keySet = map.keySet();
        List<String> iterated = new ArrayList<>();
        for (String k : keySet) {
            iterated.add(k);
        }
        // The original case used when inserting must be preserved
        assertTrue(iterated.containsAll(Arrays.asList("One", "Two", "Three", null)));
        assertEquals(4, iterated.size());
    }

    @Test
    void keySetContainsIsCaseInsensitive() {
        Set<String> keySet = map.keySet();
        assertTrue(keySet.contains("ONE"));
        assertTrue(keySet.contains("two"));
        assertTrue(keySet.contains("ThReE"));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains("Four"));
    }

    @Test
    void keySetRemoveUpdatesUnderlyingMap() {
        Set<String> keySet = map.keySet();
        // case‑insensitive removal
        assertTrue(keySet.remove("tWo"));
        assertFalse(map.containsKey("Two"));
        assertEquals(3, keySet.size());
        // removing a non‑existent key returns false and does not change size
        assertFalse(keySet.remove("nonexistent"));
        assertEquals(3, keySet.size());
    }

    @Test
    void keySetSizeMatchesMapSize() {
        Set<String> keySet = map.keySet();
        assertEquals(map.size(), keySet.size());
        map.put("Four", "4");
        assertEquals(map.size(), keySet.size());
    }

    @Test
    void keySetHashCodeIsSumOfElementHashCodes() {
        Set<String> keySet = map.keySet();
        int expected = 0;
        for (String k : map.keySet()) {
            if (k != null) {
                // CaseInsensitiveString already provides case‑insensitive hashCode
                expected += k.hashCode();
            }
        }
        assertEquals(expected, keySet.hashCode());
    }

    @Test
    void keySetToArrayPreservesOriginalElements() {
        Set<String> keySet = map.keySet();
        // Provide an array that is too small to force allocation of a new one
        String[] small = new String[2];
        String[] result = keySet.toArray(small);
        assertEquals(4, result.length);
        assertTrue(Arrays.asList(result).containsAll(Arrays.asList("One", "Two", "Three", null)));
        // Provide a correctly sized array and verify the trailing null is set when there is extra capacity
        String[] larger = new String[6];
        String[] result2 = keySet.toArray(larger);
        assertSame(larger, result2);
        assertEquals(4, result2.length);
        // extra slot should be null
        assertNull(result2[4]);
    }

    @Test
    void keySetRetainAllKeepsOnlySpecifiedElements() {
        Set<String> keySet = map.keySet();
        // Retain only "ONE" and null (case‑insensitive)
        Collection<String> toRetain = Arrays.asList("ONE", null);
        boolean changed = keySet.retainAll(toRetain);
        assertTrue(changed);
        assertEquals(2, keySet.size());
        assertTrue(keySet.contains("One"));
        assertTrue(keySet.contains(null));
        assertFalse(keySet.contains("Two"));
        assertFalse(keySet.contains("Three"));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorReturnsOriginalStringWhenKeyIsCaseInsensitiveString() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        // Directly insert a CaseInsensitiveString to simulate internal storage
        // (the public API does this automatically, but we want to verify the unwrap)
        m.put("Hello", "world");
        Set<String> ks = m.keySet();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        // should be the original "Hello"
        String next = it.next();
        assertEquals("Hello", next);
    }

    @Test
    void iteratorReturnsNonStringKeyUnchanged() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        Set<Object> ks = m.keySet();
        Iterator<Object> it = ks.iterator();
        assertTrue(it.hasNext());
        Object next = it.next();
        assertEquals(42, next);
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionWhenExhausted() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next);
    }

    // -----------------------------------------------------------------
    @Test
    void hashCodeEmptyMapIsZero() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().hashCode());
    }

    // -----------------------------------------------------------------
    @Test
    void sizeOnEmptyMapIsZero() {
        CaseInsensitiveMap<String, String> empty = new CaseInsensitiveMap<>();
        assertEquals(0, empty.keySet().size());
    }

    // -----------------------------------------------------------------
    @Test
    void containsCaseInsensitiveString() {
        map.put("HeLLo", "greeting");
        assertTrue(map.keySet().contains("hello"));
    }

    @Test
    void containsMissingKeyReturnsFalse() {
        assertFalse(map.keySet().contains("missing"));
    }

    @Test
    void containsNullKeyReturnsTrueWhenPresent() {
        assertTrue(map.keySet().contains(null));
    }

    @Test
    void containsNonStringKeyWorks() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().contains(42));
        assertFalse(m.keySet().contains(43));
    }

    // -----------------------------------------------------------------
    @Test
    void removeCaseInsensitiveStringChangesSize() {
        map.put("World", "earth");
        assertTrue(map.keySet().remove("world"));
        assertFalse(map.containsKey("World"));
    }

    @Test
    void removeAbsentKeyReturnsFalse() {
        assertFalse(map.keySet().remove("absent"));
    }

    @Test
    void removeNullKeyChangesSize() {
        assertTrue(map.keySet().remove(null));
        assertFalse(map.containsKey(null));
    }

    @Test
    void removeNonStringKeyChangesSize() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertTrue(m.keySet().remove(42));
        assertFalse(m.containsKey(42));
    }

    @Test
    void removeNonStringAbsentKeyReturnsFalse() {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put(42, "answer");
        assertFalse(m.keySet().remove(43));
    }

    // -----------------------------------------------------------------
    @Test
    void toArraySuppliedArrayLargerThanSetFillsAndAddsNullSentinel() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        String[] supplied = new String[5];
        String[] result = m.keySet().toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new String[] { "Alpha", "Beta", "Gamma", null, null }, result);
    }

    @Test
    void toArraySuppliedArrayExactSize() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        String[] supplied = new String[3];
        String[] result = m.keySet().toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new String[] { "Alpha", "Beta", "Gamma" }, result);
    }

    @Test
    void toArraySuppliedArrayTooSmallAllocatesNewArray() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        String[] supplied = new String[1];
        String[] result = m.keySet().toArray(supplied);
        assertNotSame(supplied, result);
        assertEquals(3, result.length);
        assertArrayEquals(new String[] { "Alpha", "Beta", "Gamma" }, result);
    }

    @Test
    void toArrayArrayStoreExceptionWhenComponentTypeIncompatible() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        Object[] array = new Integer[3];
        assertThrows(ArrayStoreException.class, () -> m.keySet().toArray(array));
    }

    @Test
    void toArrayWithObjectSupertypeWorks() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        Object[] supplied = new Object[3];
        Object[] result = m.keySet().toArray(supplied);
        assertSame(supplied, result);
        assertArrayEquals(new Object[] { "Alpha", "Beta", "Gamma" }, result);
    }

    @Test
    void toArrayNullArrayThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> map.keySet().toArray((Object[]) null));
    }

    // -----------------------------------------------------------------
    @Test
    void retainAllRemovesUnspecifiedElementsAndReturnsTrue() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        boolean changed = m.keySet().retainAll(Arrays.asList("Alpha", "Delta"));
        assertTrue(changed);
        assertEquals(1, m.size());
        assertTrue(m.containsKey("Alpha"));
        assertFalse(m.containsKey("Beta"));
        assertFalse(m.containsKey("Gamma"));
    }

    @Test
    void retainAllWithAllElementsPresentReturnsFalse() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        boolean changed = m.keySet().retainAll(Arrays.asList("Alpha", "Beta", "Gamma"));
        assertFalse(changed);
        assertEquals(3, m.size());
    }

    @Test
    void retainAllWithEmptyCollectionClearsMap() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        boolean changed = m.keySet().retainAll(Collections.emptyList());
        assertTrue(changed);
        assertTrue(m.isEmpty());
    }

    @Test
    void retainAllWithIncompatibleElementTypeThrowsClassCastException() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        // collection contains a String and an Integer
        List<Object> mixed = Arrays.asList("Alpha", 123);
        assertThrows(ClassCastException.class, () -> m.keySet().retainAll(mixed));
    }

    @Test
    void retainAllNullCollectionThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> map.keySet().retainAll(null));
    }

    // -----------------------------------------------------------------
    @Test
    void iteratorRemoveDecreasesMapSize() {
        Set<String> ks = map.keySet();
        int originalSize = ks.size();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        String removedKey = it.next();
        it.remove();
        assertEquals(originalSize - 1, ks.size());
        assertFalse(map.containsKey(removedKey));
    }

    @Test
    void iteratorRemoveBeforeNextThrowsIllegalStateException() {
        Iterator<String> it = map.keySet().iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorDoubleRemoveThrowsIllegalStateException() {
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        it.next();
        // first remove is fine
        it.remove();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iteratorConcurrentModificationThrowsException() {
        Iterator<String> it = map.keySet().iterator();
        assertTrue(it.hasNext());
        // modify the map directly while iterator is alive
        map.put("NewKey", "new");
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    // -----------------------------------------------------------------
    @Test
    void hashCodeReflectsRemoval() {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("One", "1");
        m.put("Two", "2");
        int before = m.keySet().hashCode();
        // remove "One" via case‑insensitive remove
        m.keySet().remove("one");
        int after = m.keySet().hashCode();
        assertNotEquals(before, after);
        assertEquals("Two".hashCode(), after);
    }

    // -----------------------------------------------------------------
    @Test
    void sizeReflectsIteratorRemoval() {
        Set<String> ks = map.keySet();
        int original = ks.size();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        it.next();
        it.remove();
        assertEquals(original - 1, ks.size());
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] contains(''{0}'' ) => {1}")
    @MethodSource("provideContainsCases")
    void parameterizedContains(Object key, boolean expected) {
        // Build a map that contains a mix of String and non‑String keys
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put("HeLLo", "greeting");
        m.put(42, "answer");
        m.put(null, "null");
        assertEquals(expected, m.keySet().contains(key));
    }

    @ParameterizedTest(name = "[{index}] remove(''{0}'' ) => {1}")
    @MethodSource("provideRemoveCases")
    void parameterizedRemove(Object key, boolean expected) {
        CaseInsensitiveMap<Object, String> m = new CaseInsensitiveMap<>();
        m.put("World", "earth");
        m.put(42, "answer");
        m.put(null, "null");
        boolean result = m.keySet().remove(key);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] toArray with supplied array type {0}")
    @MethodSource("provideToArrayTypeCases")
    void parameterizedToArrayType(Object array, Class<?> expectedException) {
        CaseInsensitiveMap<String, String> m = new CaseInsensitiveMap<>();
        m.put("Alpha", "A");
        m.put("Beta", "B");
        m.put("Gamma", "G");
        if (expectedException == null) {
            // No exception expected – just verify the returned array contains the keys
            Object[] result = m.keySet().toArray((Object[]) array);
            assertArrayEquals(new Object[] { "Alpha", "Beta", "Gamma" }, result);
        } else {
            assertThrows((Class<? extends Throwable>) expectedException, () -> m.keySet().toArray((Object[]) array));
        }
    }
}
