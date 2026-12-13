package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_keySet_Test {

    private CaseInsensitiveMap<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideContainsCases() {
        return Stream.of(Arguments.of("TeSt", true), Arguments.of("TEST", true), Arguments.of("missing", false));
    }

    @Test
    void keySet_contains_isCaseInsensitive() {
        map.put("Key", 10);
        Set<String> ks = map.keySet();
        assertTrue(ks.contains("key"));
        assertTrue(ks.contains("KEY"));
        assertTrue(ks.contains("KeY"));
        assertFalse(ks.contains("other"));
    }

    @Test
    void keySet_remove_isCaseInsensitive() {
        map.put("RemoveMe", 1);
        map.put("Stay", 2);
        Set<String> ks = map.keySet();
        assertTrue(ks.remove("removeme"));
        assertFalse(map.containsKey("RemoveMe"));
        assertEquals(1, map.size());
        assertTrue(ks.contains("Stay"));
    }

    @Test
    void keySet_removeAll_isCaseInsensitive() {
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<String> ks = map.keySet();
        Collection<String> toRemove = Arrays.asList("a", "c");
        assertTrue(ks.removeAll(toRemove));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("B"));
        assertFalse(ks.contains("A"));
        assertFalse(ks.contains("C"));
    }

    @Test
    void keySet_retainAll_isCaseInsensitive() {
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        Set<String> ks = map.keySet();
        Collection<String> toRetain = Arrays.asList("b", "c", "d");
        assertTrue(ks.retainAll(toRetain));
        assertEquals(2, ks.size());
        assertTrue(ks.contains("B"));
        assertTrue(ks.contains("C"));
        assertFalse(ks.contains("A"));
    }

    @Test
    void keySet_toArray_returnsOriginalKeys() {
        map.put("One", 1);
        map.put("Two", 2);
        Set<String> ks = map.keySet();
        Object[] array = ks.toArray();
        assertEquals(2, array.length);
        // Order is insertion order because the underlying map is a LinkedHashMap
        assertEquals("One", array[0]);
        assertEquals("Two", array[1]);
    }

    @Test
    void keySet_iterator_remove_isCaseInsensitive() {
        map.put("Hello", 1);
        map.put("World", 2);
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        while (it.hasNext()) {
            String key = it.next();
            if ("hello".equalsIgnoreCase(key)) {
                it.remove();
            }
        }
        assertFalse(map.containsKey("Hello"));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("World"));
    }

    @Test
    void keySet_hashCode_usesLowerCaseForStringKeys() {
        map.put("a", 1);
        map.put("B", 2);
        Set<String> ks = map.keySet();
        // The internal CaseInsensitiveString hashes using lower‑case values.
        int expected = "a".toLowerCase().hashCode() + "B".toLowerCase().hashCode();
        assertEquals(expected, ks.hashCode());
    }

    @Test
    void keySet_clear_emptiesMap() {
        map.put("x", 1);
        map.put("y", 2);
        Set<String> ks = map.keySet();
        ks.clear();
        assertTrue(ks.isEmpty());
        assertTrue(map.isEmpty());
    }

    @Test
    void keySet_size_reflectsUnderlyingMapSize() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        Set<String> ks = map.keySet();
        assertEquals(3, ks.size());
        ks.remove("TWO");
        assertEquals(2, ks.size());
        assertEquals(2, map.size());
    }

    /**
     * contains method – case‑insensitive lookup **
     */
    @ParameterizedTest(name = "contains({0}) should be {1}")
    @CsvSource({ "'TeSt', true", "'TEST', true", "'missing', false" })
    void contains_caseInsensitiveLookup(String query, boolean expected) {
        map.put("test", 42);
        Set<String> ks = map.keySet();
        assertEquals(expected, ks.contains(query));
    }

    /**
     * remove method – size change detection **
     */
    @ParameterizedTest(name = "remove({0}) returns {1}")
    @CsvSource({ "'TeSt', true", "'absent', false" })
    void remove_sizeChangeDetection(String keyToRemove, boolean expectedResult) {
        map.put("test", 1);
        Set<String> ks = map.keySet();
        boolean result = ks.remove(keyToRemove);
        assertEquals(expectedResult, result);
        assertEquals(expectedResult ? 0 : 1, ks.size());
    }

    /**
     * removeAll method – mixed collection **
     */
    @Test
    void removeAll_mixedCollection() {
        map.put("test", 1);
        map.put("keep", 2);
        Set<String> ks = map.keySet();
        // case‑insensitive removal + absent element
        assertTrue(ks.removeAll(Arrays.asList("TeSt", "absent")));
        assertFalse(ks.contains("test"));
        assertTrue(ks.contains("keep"));
        assertEquals(1, ks.size());
        // nothing to remove -> should return false
        assertFalse(ks.removeAll(Arrays.asList("unknown1", "unknown2")));
        assertEquals(1, ks.size());
    }

    /**
     * retainAll method – subset and full retain **
     */
    @Test
    void retainAll_subsetAndFullRetain() {
        map.put("test", 1);
        map.put("another", 2);
        Set<String> ks = map.keySet();
        // Subset retain -> size changes
        assertTrue(ks.retainAll(Collections.singletonList("TeSt")));
        assertEquals(1, ks.size());
        assertTrue(ks.contains("test"));
        assertFalse(ks.contains("another"));
        // Reset map for full retain case
        map.clear();
        map.put("test", 1);
        map.put("another", 2);
        ks = map.keySet();
        // Full retain -> no change
        assertFalse(ks.retainAll(Arrays.asList("TeSt", "Another")));
        assertEquals(2, ks.size());
    }

    /**
     * toArray – conversion of CaseInsensitiveString to plain String **
     */
    @Test
    void toArray_convertsCaseInsensitiveString() {
        map.put("TeSt", 5);
        Set<String> ks = map.keySet();
        Object[] arr = ks.toArray();
        assertEquals(1, arr.length);
        // plain String, not internal wrapper
        assertEquals("TeSt", arr[0]);
    }

    /**
     * iterator – next() conversion and remove() effect **
     */
    @Test
    void iterator_nextConversionAndRemoveEffect() {
        map.put("TeSt", 99);
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        assertTrue(it.hasNext());
        String next = it.next();
        // conversion to plain String
        assertEquals("TeSt", next);
        // should delete the entry
        it.remove();
        assertEquals(0, ks.size());
        assertFalse(map.containsKey("TeSt"));
    }

    /**
     * contains method – null handling **
     */
    @Test
    void contains_nullKey_whenAbsent() {
        Set<String> ks = map.keySet();
        assertFalse(ks.contains(null));
    }

    @Test
    void contains_nullKey_whenPresent() {
        map.put(null, 0);
        Set<String> ks = map.keySet();
        assertTrue(ks.contains(null));
    }

    /**
     * remove method – null key handling **
     */
    @Test
    void remove_nullKey_whenAbsent() {
        Set<String> ks = map.keySet();
        assertFalse(ks.remove(null));
        assertEquals(0, ks.size());
    }

    @Test
    void remove_nullKey_whenPresent() {
        map.put(null, 0);
        Set<String> ks = map.keySet();
        assertTrue(ks.remove(null));
        assertEquals(0, ks.size());
        assertFalse(map.containsKey(null));
    }

    /**
     * removeAll method – collection with duplicate entries **
     */
    @Test
    void removeAll_withDuplicates() {
        map.put("One", 1);
        map.put("Two", 2);
        Set<String> ks = map.keySet();
        // Duplicates should not cause errors; size changes -> true
        assertTrue(ks.removeAll(Arrays.asList("One", "One", "Two")));
        assertTrue(ks.isEmpty());
    }

    @Test
    void removeAll_withDuplicates_noChange() {
        map.put("One", 1);
        Set<String> ks = map.keySet();
        // Removing the same element twice after it is gone -> false
        ks.removeAll(Collections.singletonList("One"));
        assertFalse(ks.removeAll(Arrays.asList("One", "One")));
    }

    /**
     * retainAll method – empty collection clears map **
     */
    @Test
    void retainAll_emptyCollectionClearsMap() {
        map.put("A", 1);
        map.put("B", 2);
        Set<String> ks = map.keySet();
        assertTrue(ks.retainAll(Collections.emptyList()));
        assertTrue(ks.isEmpty());
        assertEquals(0, ks.size());
    }

    /**
     * hashCode method – handling of null key **
     */
    @Test
    void hashCode_handlesNullKey() {
        map.put("a", 1);
        map.put(null, 2);
        Set<String> ks = map.keySet();
        // null contributes 0
        int expected = "a".toLowerCase().hashCode();
        assertEquals(expected, ks.hashCode());
    }

    /**
     * iterator – behavior on empty map **
     */
    @Test
    void iterator_nextOnEmptyMap_throwsNoSuchElementException() {
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iterator_removeBeforeNext_throwsIllegalStateException() {
        map.put("x", 1);
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * iterator – multiple elements order preservation **
     */
    @Test
    void iterator_preservesInsertionOrder() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        Set<String> ks = map.keySet();
        List<String> iterated = new ArrayList<>();
        for (String s : ks) {
            iterated.add(s);
        }
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), iterated);
    }

    @Test
    void iterator_multipleRemovesLeavesOneEntry() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        Set<String> ks = map.keySet();
        Iterator<String> it = ks.iterator();
        // alpha
        it.next();
        // remove alpha
        it.remove();
        // beta
        it.next();
        // remove beta
        it.remove();
        assertEquals(1, ks.size());
        assertTrue(ks.contains("gamma"));
    }

    /**
     * toArray – empty map returns empty array **
     */
    @Test
    void toArray_emptyMap_returnsEmptyArray() {
        Set<String> ks = map.keySet();
        Object[] arr = ks.toArray();
        assertEquals(0, arr.length);
    }

    /**
     * contains method – non‑String key handling **
     */
    @Test
    void contains_nonStringKey() {
        CaseInsensitiveMap<Object, Integer> mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put(42, 100);
        Set<Object> ks = mixedMap.keySet();
        assertTrue(ks.contains(42));
        assertFalse(ks.contains(43));
    }

    /**
     * removeAll method – null collection **
     */
    @Test
    void removeAll_nullCollection_throwsNPE() {
        Set<String> ks = map.keySet();
        assertThrows(NullPointerException.class, () -> ks.removeAll(null));
    }

    /**
     * retainAll method – null collection **
     */
    @Test
    void retainAll_nullCollection_throwsNPE() {
        Set<String> ks = map.keySet();
        assertThrows(NullPointerException.class, () -> ks.retainAll(null));
    }

    /**
     * retainAll method – incompatible element type **
     */
    @Test
    void retainAll_incompatibleElementType_throwsClassCastException() {
        map.put("TeSt", 1);
        Set<String> ks = map.keySet();
        List<Object> mixed = Arrays.asList("TeSt", 123);
        assertThrows(ClassCastException.class, () -> ks.retainAll(mixed));
    }
}