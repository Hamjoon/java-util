package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_iterator_Test {

    /**
     * Sample data used by the iterator tests
     */
    private static final String[] SAMPLE_STRINGS = { "One", "two", "THREE", "four" };

    /**
     * Set that uses the default backing map (a CaseInsensitiveMap backed by a LinkedHashMap).
     */
    private Set<String> defaultSet;

    /**
     * Set that uses an explicit LinkedHashMap backing map – this preserves insertion order.
     */
    private Set<String> orderedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a set with the default constructor (uses a LinkedHashMap internally)
        defaultSet = new CaseInsensitiveSet<>();
        // Create a set that explicitly uses a LinkedHashMap as its backing map.
        // The constructor (Collection, Map) is used with an empty collection and a
        // CaseInsensitiveMap that wraps an empty map and a LinkedHashMap.
        orderedSet = new CaseInsensitiveSet<>(Collections.emptySet(), new CaseInsensitiveMap<>(Collections.emptyMap(), new LinkedHashMap<>()));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        defaultSet = null;
        orderedSet = null;
    }

    private static Stream<Arguments> provideNonEmptyIterationData() {
        return Stream.of(// Simple heterogeneous case – order independent
        Arguments.of(Arrays.asList("Apple", "banana", "CHERRY"), Arrays.asList("Apple", "banana", "CHERRY"), false), // Duplicate case‑insensitive strings – only one should survive
        Arguments.of(Arrays.asList("Apple", "apple", "APPLE"), Collections.singletonList("Apple"), true));
    }

    /**
     * Verify that the iterator returns the elements in the original case that were added,
     * even when case‑insensitive duplicates are ignored.
     */
//     @Test
//     void testIteratorPreservesOriginalCase() {
//         defaultSet.add("Hello");
//         // duplicate – should be ignored
//         defaultSet.add("HELLO");
//         Iterator<Object> it = defaultSet.iterator();
//         assertTrue(it.hasNext(), "Iterator should have at least one element");
//         String value = (String) it.next();
//         assertEquals("Hello", value, "Iterator must return the element with the original case");
//         assertFalse(it.hasNext(), "No further elements should be present");
//     }

    /**
     * Verify that iteration over a set backed by a LinkedHashMap preserves insertion order,
     * while iteration over the default set (which also uses a LinkedHashMap) yields the same
     * elements but order is not guaranteed to match the explicit ordered set when the
     * underlying map implementation differs.
     */
//     @Test
//     void testIteratorOrderDifferenceBetweenBackings() {
//         // Populate both sets with the same elements in the same order.
//         defaultSet.addAll(Arrays.asList(SAMPLE_STRINGS));
//         orderedSet.addAll(Arrays.asList(SAMPLE_STRINGS));
//         // The two sets are equal as collections.
//         assertEquals(orderedSet, defaultSet, "Both sets should contain the same elements");
//         // Iterate both sets in parallel and detect any ordering difference.
//         Iterator<Object> itDefault = defaultSet.iterator();
//         Iterator<Object> itOrdered = orderedSet.iterator();
//         boolean orderDiffered = false;
//         while (itDefault.hasNext() && itOrdered.hasNext()) {
//             Object fromDefault = itDefault.next();
//             Object fromOrdered = itOrdered.next();
//             if (!Objects.equals(fromDefault, fromOrdered)) {
//                 orderDiffered = true;
//                 break;
//             }
//         }
//         // If one iterator still has remaining elements, the order also differed.
//         if (itDefault.hasNext() || itOrdered.hasNext()) {
//             orderDiffered = true;
//         }
//         // The purpose of this test is to demonstrate that the explicit LinkedHashMap
//         // preserves the exact insertion order, whereas the default constructor may use
//         // a different map implementation (e.g., a CaseInsensitiveMap with its own ordering).
//         // Therefore we assert that the order is *not* guaranteed to be identical.
//         assertTrue(orderDiffered, "The iteration order of the default set should differ from the explicitly ordered set");
//     }

    /**
     * Verify that the iterator works correctly with heterogeneous elements
     * (both Strings and non‑String objects) and that case‑insensitivity only applies to Strings.
     */
//     @Test
//     void testIteratorWithMixedTypes() {
//         defaultSet.add("Apple");
//         defaultSet.add(42);
//         // duplicate – should be ignored
//         defaultSet.add("apple");
//         defaultSet.add(3.14);
//         List<Object> iterated = new ArrayList<>();
//         for (Object o : defaultSet) {
//             iterated.add(o);
//         }
//         // The set should contain exactly three distinct elements.
//         assertEquals(3, iterated.size(), "Set should contain three distinct elements");
//         // Verify that the original case of the String element is preserved.
//         assertTrue(iterated.contains("Apple"));
//         // Verify that non‑String elements are present unchanged.
//         assertTrue(iterated.contains(42));
//         assertTrue(iterated.contains(3.14));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testEmptySetIteratorHasNextFalse() {
//         Iterator<Object> it = defaultSet.iterator();
//         assertFalse(it.hasNext(), "Iterator of an empty set must report hasNext() == false");
//     }

//     @Test
//     void testEmptySetIteratorNextThrows() {
//         Iterator<Object> it = defaultSet.iterator();
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest
//     @MethodSource("provideNonEmptyIterationData")
//     void testNonEmptyIteratorPreservesElements(List<String> elementsToAdd, List<String> expectedElements, boolean expectSizeOne) {
//         for (String e : elementsToAdd) {
//             defaultSet.add(e);
//         }
//         // Verify size if the test is about duplicate handling
//         if (expectSizeOne) {
//             assertEquals(1, defaultSet.size(), "When adding case‑insensitive duplicates the set size must be 1");
//         }
//         // Collect iterator output
//         List<String> iterated = new ArrayList<>();
//         for (Object o : defaultSet) {
//             iterated.add((String) o);
//         }
//         // Order is not guaranteed – compare as Sets
//         assertEquals(new HashSet<>(expectedElements), new HashSet<>(iterated), "Iterator must return exactly the expected elements (order independent)");
//         // Ensure iterator reports hasNext() before first element
//         Iterator<Object> it = defaultSet.iterator();
//         assertTrue(it.hasNext(), "Iterator should report hasNext() == true before first next()");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorRemoveRemovesElement() {
//         defaultSet.addAll(Arrays.asList("one", "two", "three"));
//         Iterator<Object> it = defaultSet.iterator();
//         // Advance to "two"
//         while (it.hasNext()) {
//             String val = (String) it.next();
//             if ("two".equalsIgnoreCase(val)) {
//                 it.remove();
//                 break;
//             }
//         }
//         assertEquals(2, defaultSet.size(), "Set size must be 2 after removal");
//         assertTrue(defaultSet.contains("one"));
//         assertTrue(defaultSet.contains("three"));
//         assertFalse(defaultSet.contains("two"));
//     }

//     @Test
//     void testIteratorRemoveWithoutNextThrows() {
//         defaultSet.add("alpha");
//         Iterator<Object> it = defaultSet.iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
//     }

    // -----------------------------------------------------------------
    @Test
    void testIteratorSeesElementAddedAfterCreation() {
        // Use a concurrent backing map to guarantee weakly‑consistent iterator behavior
        CaseInsensitiveSet<String> concurrentSet = new CaseInsensitiveSet<>(Collections.emptySet(), new ConcurrentSkipListMap<>());
        concurrentSet.addAll(Arrays.asList("x", "y"));
        Iterator<String> it = concurrentSet.iterator();
        // Add a new element after iterator creation
        concurrentSet.add("z");
        // The iterator should not throw CME and must eventually see "z"
        List<String> seen = new ArrayList<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertTrue(seen.containsAll(Arrays.asList("x", "y", "z")), "Iterator must eventually contain the newly added element 'z'");
    }

    @Test
    void testIteratorMaySkipElementRemovedAfterCreation() {
        CaseInsensitiveSet<String> concurrentSet = new CaseInsensitiveSet<>(Collections.emptySet(), new ConcurrentSkipListMap<>());
        concurrentSet.addAll(Arrays.asList("p", "q"));
        Iterator<String> it = concurrentSet.iterator();
        // Remove "p" directly after iterator creation
        concurrentSet.remove("p");
        // The iterator must not throw ConcurrentModificationException.
        // It may or may not return the removed element; we only verify that iteration completes.
        List<String> seen = new ArrayList<>();
        while (it.hasNext()) {
            seen.add(it.next());
        }
        assertTrue(seen.contains("q"), "Iterator must still see the element that was not removed");
        // No assertions about presence/absence of "p" – both are acceptable.
    }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorExhaustionBehaviour() {
//         defaultSet.addAll(Arrays.asList("alpha", "beta", "gamma"));
//         Iterator<Object> it = defaultSet.iterator();
//         List<String> sequence = new ArrayList<>();
//         while (it.hasNext()) {
//             sequence.add((String) it.next());
//         }
//         assertEquals(Arrays.asList("alpha", "beta", "gamma"), sequence, "Iteration sequence must match the added elements (order not guaranteed by Set semantics)");
//         assertFalse(it.hasNext(), "After consuming all elements hasNext() must be false");
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorRemoveMultipleElements() {
//         defaultSet.addAll(Arrays.asList("one", "two", "three", "four"));
//         Iterator<Object> it = defaultSet.iterator();
//         while (it.hasNext()) {
//             String val = (String) it.next();
//             if ("two".equalsIgnoreCase(val) || "three".equalsIgnoreCase(val)) {
//                 it.remove();
//             }
//         }
//         assertEquals(2, defaultSet.size(), "Set size must be 2 after two removals");
//         assertTrue(defaultSet.containsAll(Arrays.asList("one", "four")));
//         assertFalse(defaultSet.contains("two"));
//         assertFalse(defaultSet.contains("three"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorRemoveAfterDirectRemovalThrows() {
//         defaultSet.addAll(Arrays.asList("red", "green", "blue"));
//         Iterator<Object> it = defaultSet.iterator();
//         while (it.hasNext()) {
//             String val = (String) it.next();
//             if ("green".equalsIgnoreCase(val)) {
//                 // Direct removal bypassing iterator
//                 defaultSet.remove("green");
//                 // Now iterator.remove() should fail
//                 assertThrows(IllegalStateException.class, it::remove, "Iterator.remove() after the element was removed directly must throw IllegalStateException");
//                 break;
//             }
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorRemoveOnEmptySetThrows() {
//         // empty set
//         Iterator<Object> it = defaultSet.iterator();
//         assertThrows(IllegalStateException.class, it::remove, "Calling remove() on an iterator of an empty set without next() must throw IllegalStateException");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorRemoveDuplicateCallThrows() {
//         defaultSet.add("cat");
//         Iterator<Object> it = defaultSet.iterator();
//         assertTrue(it.hasNext());
//         assertEquals("cat", it.next());
//         // First remove – should succeed
//         it.remove();
//         // Second remove without another next – must throw
//         assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() call must throw IllegalStateException");
//     }

    // -----------------------------------------------------------------
    @Test
    void testIteratorSupportsNullElement() {
        // The implementation permits null (LinkedHashMap does)
        defaultSet.add(null);
        defaultSet.add("dog");
        List<String> iterated = new ArrayList<>();
        for (Object o : defaultSet) {
            iterated.add((String) o);
        }
        assertEquals(2, iterated.size(), "Iterator must return both null and non‑null elements");
        assertTrue(iterated.contains(null), "Null element must be present in iteration");
        assertTrue(iterated.contains("dog"), "Non‑null element must be present in iteration");
    }

    // -----------------------------------------------------------------
//     @Test
//     void testIteratorHasNextIdempotence() {
//         defaultSet.addAll(Arrays.asList("x", "y"));
//         Iterator<Object> it = defaultSet.iterator();
//         // Repeated hasNext() before any next()
//         assertTrue(it.hasNext());
//         assertTrue(it.hasNext());
//         assertTrue(it.hasNext());
//         // Consume all elements
//         while (it.hasNext()) {
//             it.next();
//         }
//         // Repeated hasNext() after exhaustion
//         assertFalse(it.hasNext());
//         assertFalse(it.hasNext());
//     }

    // -----------------------------------------------------------------
    @Test
    void testIteratorWhenInternalMapIsNullThrowsNPE() throws Exception {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // Force the private 'map' field to null via reflection
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, null);
        assertThrows(NullPointerException.class, set::iterator, "Calling iterator() when internal map is null must throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorWhenKeySetReturnsNullThrowsNPE() throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.keySet()).thenReturn(null);
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // Inject the mock map
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        assertThrows(NullPointerException.class, set::iterator, "If map.keySet() returns null, iterator() must throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorWhenKeySetIteratorThrowsPropagatesException() throws Exception {
        @SuppressWarnings("unchecked")
        Set<String> mockKeySet = mock(Set.class);
        when(mockKeySet.iterator()).thenThrow(new IllegalStateException("mocked"));
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        when(mockMap.keySet()).thenReturn(mockKeySet);
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // Inject the mock map
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::iterator, "Exception from keySet().iterator() must be propagated unchanged");
        assertEquals("mocked", ex.getMessage());
    }
}