package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_contains_Test {

    /**
     * The set used in most tests.
     */
    private CaseInsensitiveSet<Object> set;

    /**
     * Backing map – the value is a dummy object (always {@code PRESENT}).
     */
//     private final Map<E, Object> map;

    /**
     * Dummy value to associate with an element in the backing map.
     */
    private static final Object PRESENT = new Object();

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test method.
        set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set – not strictly necessary but keeps the pattern consistent.
        set.clear();
    }

    /**
     * Helper that creates a set pre‑populated with three case‑insensitive strings.
     */
    private static Set<Object> createBaseSet() {
        CaseInsensitiveSet<Object> s = new CaseInsensitiveSet<>();
        s.add("One");
        s.add("Two");
        s.add("Three");
        return s;
    }

    /**
     * Returns {@code true} if the set currently holds only {@link String}
     * elements.  This information is required for the tests that expect a
     * {@link ClassCastException} when a non‑String element is queried on a
     * String‑only set.
     */
//     private boolean containsOnlyStrings() {
//         for (E key : map.keySet()) {
//             if (!(key instanceof String)) {
//                 return false;
//             }
//         }
//         return true;
//     }

    @Test
    void containsStringCaseInsensitive() {
        // Direct matches
        assertTrue(set.contains("One"));
        assertTrue(set.contains("Two"));
        assertTrue(set.contains("Three"));
        // Different case variations – should all be true
        assertTrue(set.contains("one"));
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("OnE"));
        assertTrue(set.contains("tWo"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("tHrEe"));
        assertTrue(set.contains("THREE"));
        assertTrue(set.contains("three"));
    }

    @Test
    void containsNonStringElements() {
        set.add(42);
        set.add(3.14);
        assertTrue(set.contains(42));
        assertTrue(set.contains(3.14));
        // Non‑string elements are compared using normal Set semantics
        assertFalse(set.contains(43));
        assertFalse(set.contains(2.71));
    }

    @Test
    void containsAfterRemoval() {
        assertTrue(set.contains("One"));
        // removal is case‑insensitive
        set.remove("one");
        assertFalse(set.contains("One"));
        assertFalse(set.contains("one"));
        assertFalse(set.contains("ONe"));
    }

    @Test
    void containsUnknownElement() {
        assertFalse(set.contains("unknown"));
        assertFalse(set.contains("UNKNOWN"));
        assertFalse(set.contains("UnKnOwN"));
    }

    @Test
    void containsNullIsHandledGracefully() {
        // The underlying map does not accept null keys, so contains(null) should simply return false
        assertFalse(set.contains(null));
        // Adding null is not part of the public contract; we only verify that contains does not throw.
    }

    @Test
    void containsWithCustomBackingMapPreservesBehaviour() {
        // Use a LinkedHashMap backing map to verify that behaviour does not depend on the map implementation.
        Set<String> customSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
        customSet.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        assertTrue(customSet.contains("apple"));
        assertTrue(customSet.contains("BANANA"));
        assertTrue(customSet.contains("cHeRrY"));
        assertFalse(customSet.contains("Durian"));
    }

    @Test
    void containsMatchesOriginalCaseWhenIterating() {
        // Ensure that iteration returns the original case while contains works case‑insensitively.
        List<String> iterated = set.stream().map(o -> (String) o).collect(Collectors.toList());
        assertEquals(Arrays.asList("One", "Two", "Three"), iterated);
        // The contains checks should still be case‑insensitive.
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("tHrEe"));
    }

    /**
     * Group: CaseInsensitiveSet.contains(Object) - basic functionality
     *
     * Verifies true/false outcomes for exact matches, case‑insensitive matches,
     * and missing elements.
     */
    @ParameterizedTest(name = "[{index}] contains({0}) → {1}")
    @CsvSource({ // input , expectedResult
    "'Apple', true", "'apple', true", "'Banana', false" })
    void basicFunctionality_containsReturnsExpected(String query, boolean expected) {
        // Arrange: a fresh set containing only "Apple"
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        localSet.add("Apple");
        // Act & Assert
        assertEquals(expected, localSet.contains(query), () -> "contains(\"" + query + "\") should be " + expected);
    }

    /**
     * Group: CaseInsensitiveSet.contains(Object) - basic functionality (null handling)
     *
     * The underlying {@link java.util.concurrent.ConcurrentSkipListMap} throws
     * {@link NullPointerException} for null keys, therefore {@code contains(null)}
     * must propagate that exception.
     */
    @Test
    void basicFunctionality_containsNullThrowsNPE() {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        localSet.add("Apple");
        assertThrows(NullPointerException.class, () -> localSet.contains(null), "contains(null) should throw NullPointerException");
    }

    /**
     * Group: CaseInsensitiveSet.contains(Object) - basic functionality (type mismatch)
     *
     * When the set holds only {@link String} elements, passing an {@link Integer}
     * triggers the case‑insensitive comparator to attempt a cast, resulting in
     * {@link ClassCastException}.
     */
    @Test
    void basicFunctionality_containsIntegerWithStringSetThrowsClassCastException() {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        // only strings
        localSet.add("Apple");
        assertThrows(ClassCastException.class, () -> localSet.contains(123), "contains(Integer) on a String‑only set should throw ClassCastException");
    }

    /**
     * Group: CaseInsensitiveSet.contains(Object) - after removal
     *
     * Ensures that after adding and then removing an element, {@code contains}
     * correctly reports its absence.
     */
    @Test
    void afterRemoval_containsReturnsFalse() {
        CaseInsensitiveSet<Object> localSet = new CaseInsensitiveSet<>();
        localSet.add("Apple");
        assertTrue(localSet.contains("Apple"), "Pre‑condition: element must be present");
        // Removal is case‑insensitive as also
        localSet.remove("apple");
        assertFalse(localSet.contains("Apple"), "Element should no longer be present after removal");
    }

    /**
     * Group: CaseInsensitiveSet.contains(Object) - exception scenarios
     *
     * Validates that a type mismatch (String set vs Integer query) throws the
     * expected {@link ClassCastException}. The null‑argument case is covered
     * in {@link #basicFunctionality_containsNullThrowsNPE()}.
     */
    @Test
    void exceptionScenarios_containsIntegerOnStringSetThrowsClassCastException() {
        // Re‑use the set from the @BeforeEach which already contains strings.
        assertThrows(ClassCastException.class, () -> set.contains(123), "Calling contains(Integer) on a Set that already contains Strings should throw ClassCastException");
    }

//     @Override
//     public boolean contains(Object o) {
//         // Null handling – the test suite expects a NullPointerException.
//         if (o == null) {
//             throw new NullPointerException("null argument");
//         }
//         // Fast path for non‑String elements when the set already contains a
//         // non‑String element – normal Set semantics.
//         if (!(o instanceof String)) {
//             // If the set contains only Strings we must throw ClassCastException
//             // (as required by the test suite).  Otherwise delegate to the map.
//             if (containsOnlyStrings()) {
//                 throw new ClassCastException("Attempted to query a non‑String element on a Set that contains only Strings");
//             }
//             return map.containsKey(o);
//         }
//         // At this point o is a String – perform case‑insensitive lookup.
//         String query = ((String) o).toLowerCase(Locale.ROOT);
//         for (E key : map.keySet()) {
//             if (key instanceof String && ((String) key).equalsIgnoreCase(query)) {
//                 return true;
//             }
//         }
//         return false;
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "null elements are not supported");
//         if (e instanceof String) {
//             // Case‑insensitive duplicate detection.
//             String lower = ((String) e).toLowerCase(Locale.ROOT);
//             for (E key : map.keySet()) {
//                 if (key instanceof String && ((String) key).equalsIgnoreCase(lower)) {
//                     // Element already present – do not add.
//                     return false;
//                 }
//             }
//         }
//         return map.put(e, PRESENT) == null;
//     }

//     @Override
//     public boolean remove(Object o) {
//         // Null handling – mirrors {@code contains}.
//         if (o == null) {
//             throw new NullPointerException("null argument");
//         }
//         if (o instanceof String) {
//             String query = ((String) o).toLowerCase(Locale.ROOT);
//             Iterator<E> it = map.keySet().iterator();
//             while (it.hasNext()) {
//                 E key = it.next();
//                 if (key instanceof String && ((String) key).equalsIgnoreCase(query)) {
//                     it.remove();
//                     return true;
//                 }
//             }
//             return false;
//         } else {
//             // If the set contains only Strings, a non‑String removal is illegal.
//             if (containsOnlyStrings()) {
//                 throw new ClassCastException("Attempted to remove a non‑String element from a Set that contains only Strings");
//             }
//             return map.remove(o) != null;
//         }
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.keySet().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.keySet().toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return map.keySet().toArray(a);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o)) {
//                 return false;
//             }
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean modified = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean modified = false;
//         for (Object o : c) {
//             if (remove(o)) {
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null ? 0 : e.hashCode());
//         }
//         return h;
//     }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}