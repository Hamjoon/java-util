package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class CaseInsensitiveSet_containsAll_Test {

    private CaseInsensitiveSet<String> caseInsensitiveSet;

    // uses the class's default map (ConcurrentSkipListMap)
    private CaseInsensitiveSet<String> defaultSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set with a few known values (case‑insensitive)
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        caseInsensitiveSet.add("Apple");
        caseInsensitiveSet.add("Banana");
        caseInsensitiveSet.add("Cherry");
        // Initialise the default set (same contents, default map)
        defaultSet = new CaseInsensitiveSet<>();
        defaultSet.add("Apple");
        defaultSet.add("Banana");
        defaultSet.add("Cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid cross‑test contamination
        caseInsensitiveSet.clear();
        defaultSet.clear();
    }

    /* Helper to replace the private 'map' field with a custom implementation */
    private static <E> void setInternalMap(CaseInsensitiveSet<E> set, Map<E, Object> newMap) {
        try {
            Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<E, Object> oldMap = (Map<E, Object>) mapField.get(set);
            // Copy existing entries (if any) into the new map
            if (oldMap != null) {
                for (Map.Entry<E, Object> entry : oldMap.entrySet()) {
                    newMap.put(entry.getKey(), entry.getValue());
                }
            }
            // Swap the map reference
            mapField.set(set, newMap);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set internal map via reflection", e);
        }
    }

    @Test
    void containsAll_AllElementsPresent_ReturnsTrue() {
        Collection<String> query = Arrays.asList("Apple", "Banana");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertTrue(result, "containsAll should return true when every element is present");
    }

    @Test
    void containsAll_ElementMissing_ReturnsFalse() {
        Collection<String> query = Arrays.asList("Apple", "Durian");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertFalse(result, "containsAll should return false when at least one element is missing");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        Collection<String> empty = Collections.emptyList();
        boolean result = caseInsensitiveSet.containsAll(empty);
        assertTrue(result, "containsAll should return true for an empty collection (vacuously true)");
    }

    @Test
    void containsAll_CaseInsensitiveMatch_ReturnsTrue() {
        Collection<String> query = Arrays.asList("apple", "BANANA");
        boolean result = caseInsensitiveSet.containsAll(query);
        assertTrue(result, "containsAll should ignore case when matching string elements");
    }

    @Test
    void containsAll_NonStringElements_MixedTypes() {
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        mixedSet.add("Hello");
        mixedSet.add(42);
        mixedSet.add(true);
        Collection<Object> query = Arrays.asList("hello", 42, true);
        boolean result = mixedSet.containsAll(query);
        assertTrue(result, "containsAll should work with heterogeneous (non‑String) elements as well");
    }

    @Test
    void containsAll_AllElementsPresent_IrrespectiveOfCase_ReturnsTrue() {
        Collection<String> query = Arrays.asList("Apple", "banana");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All elements are present (case‑insensitive) – should return true");
    }

    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        Collection<String> query = Arrays.asList("apple", "orange");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "Missing element should cause method to return false");
    }

    @Test
    void containsAll_NullElementWhenMapAllowsNull_ReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Collections.singletonList(null);
        boolean result = set.containsAll(query);
        assertFalse(result, "Null element not present – should return false");
    }

    @Test
    void containsAll_DuplicateElements_ReturnsTrue() {
        Collection<String> query = Arrays.asList("a", "a");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "Duplicates are allowed – each should be found");
    }

    @Test
    void containsAll_AllMissingElements_ReturnsFalse() {
        Collection<String> query = Arrays.asList("missing", "alsoMissing");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "All elements missing – should return false after first check");
    }

    @Test
    void containsAll_CollectionWithNull_ElementPresent_ReturnsTrue() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add(null);
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Arrays.asList("Apple", null);
        boolean result = set.containsAll(query);
        assertTrue(result, "Both a matching string and null are present – should return true");
    }

    @Test
    void containsAll_CollectionWithNull_ElementAbsent_ReturnsFalse() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        setInternalMap(set, new HashMap<>());
        Collection<String> query = Arrays.asList("Apple", null);
        boolean result = set.containsAll(query);
        assertFalse(result, "Null element missing – should return false");
    }

    @Test
    void containsAll_MixedTypes_ElementMissing_ReturnsFalse() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("apple");
        setInternalMap(set, new HashMap<>());
        Collection<Object> query = Arrays.asList("apple", 123);
        boolean result = set.containsAll(query);
        assertFalse(result, "Integer element not present – should return false");
    }

    @Test
    void containsAll_DifferentConcreteCollectionType_HashSet_ReturnsTrue() {
        Set<String> query = new HashSet<>(Arrays.asList("apple", "BANANA"));
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All elements present in a HashSet – should return true");
    }

    @Test
    void containsAll_LargeCollectionWithDuplicates_AllPresent_ReturnsTrue() {
        Collection<String> query = Arrays.asList("apple", "banana", "APPLE", "Banana", "APPLE", "banana");
        boolean result = defaultSet.containsAll(query);
        assertTrue(result, "All duplicates are present – should return true");
    }

    @Test
    void containsAll_CollectionWithExtraMissingElement_ReturnsFalse() {
        Collection<String> query = Arrays.asList("apple", "banana", "orange", "BANANA");
        boolean result = defaultSet.containsAll(query);
        assertFalse(result, "Missing 'orange' should cause false");
    }

    @Test
    void containsAll_NullCollection_ThrowsNullPointerException() {
        Collection<String> query = null;
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "Passing a null collection should throw NullPointerException");
    }

    @Test
    void containsAll_SetIsEmpty_CollectionHasElement_ReturnsFalse() {
        CaseInsensitiveSet<String> emptySet = new CaseInsensitiveSet<>();
        setInternalMap(emptySet, new HashMap<>());
        Collection<String> query = Collections.singletonList("apple");
        boolean result = emptySet.containsAll(query);
        assertFalse(result, "Empty set cannot contain any elements – should return false");
    }

    @Test
    void containsAll_NullElement_WithConcurrentSkipListMap_ThrowsNullPointerException() {
        Collection<String> query = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "ConcurrentSkipListMap does not permit null keys – should throw NPE");
    }

    @Test
    void containsAll_MixedNullAndValid_WithConcurrentSkipListMap_ThrowsNullPointerException() {
        Collection<String> query = Arrays.asList("apple", null);
        assertThrows(NullPointerException.class, () -> defaultSet.containsAll(query), "Iteration reaches null entry – should throw NPE");
    }

    @Test
    void containsAll_IncompatibleKeyType_Integer_ThrowsClassCastException() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        setInternalMap(set, (Map) treeMap);
        set.add("apple");
        Collection<Object> query = Collections.singletonList(123);
        assertThrows(ClassCastException.class, () -> set.containsAll(query), "TreeMap with String comparator should throw ClassCastException for Integer key");
    }

    @Test
    void containsAll_IncompatibleKeyType_Mixed_ThrowsClassCastException() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        TreeMap<String, Object> treeMap = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        setInternalMap(set, (Map) treeMap);
        set.add("apple");
        Collection<Object> query = Arrays.asList("apple", 456);
        assertThrows(ClassCastException.class, () -> set.containsAll(query), "Mixed types should cause ClassCastException when TreeMap compares an Integer");
    }
}
