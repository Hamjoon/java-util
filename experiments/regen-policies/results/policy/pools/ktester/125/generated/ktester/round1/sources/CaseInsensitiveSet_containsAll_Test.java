package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_containsAll_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private CaseInsensitiveSet<Object> caseSet;

    /**
     * A collection that will be reused as the “expected” collection in several tests.
     */
    private List<Object> mixedCollection;

    /**
     * A collection whose iterator throws a RuntimeException immediately.
     */
    private static class ExceptionThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public void remove() {
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * A collection that modifies its internal list after the first element has been
     * retrieved, causing the iterator to throw {@link ConcurrentModificationException}.
     */
    private static class SelfModifyingCollection<E> implements Collection<E> {

        private final List<E> delegate;

        private boolean modified = false;

        SelfModifyingCollection(Collection<E> source) {
            this.delegate = new ArrayList<>(source);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = delegate.iterator();

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (!modified) {
                        // On the first call, mutate the underlying list.
                        delegate.add((E) "newElement");
                        modified = true;
                    }
                    // This will now detect concurrent modification.
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a set that contains a mixture of String (case‑insensitive) and non‑String elements.
        caseSet = new CaseInsensitiveSet<>();
        caseSet.add("One");
        caseSet.add("Two");
        caseSet.add("Three");
        caseSet.add(42);
        caseSet.add(true);
        // A collection that mirrors the above elements but uses different capitalisation for strings.
        mixedCollection = new ArrayList<>();
        // different case
        mixedCollection.add("one");
        // different case
        mixedCollection.add("TWO");
        // different case
        mixedCollection.add("three");
        mixedCollection.add(42);
        mixedCollection.add(true);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help the GC; not strictly required.
        caseSet.clear();
        mixedCollection.clear();
    }

    /**
     * Data provider for the basic‑functionality group.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), true, "empty collection"), Arguments.of(Arrays.asList("Apple", "Banana"), true, "all elements present"), Arguments.of(Arrays.asList("Apple", "Cherry"), false, "missing element"), Arguments.of(Arrays.asList("Apple", "Apple"), true, "duplicate entries"));
    }

    /**
     * Data provider for the case‑insensitivity group.
     */
    private static Stream<Arguments> caseInsensitivityProvider() {
        return Stream.of(Arguments.of(Arrays.asList("apple", "BANANA"), true, "different case, all present"), Arguments.of(Arrays.asList("Apple", "banana", "Cherry"), false, "missing element with mixed case"));
    }

    /**
     * Data provider for early‑termination scenarios.
     */
    private static Stream<Arguments> earlyTerminationProvider() {
        return Stream.of(Arguments.of(Arrays.asList("Apple", "Apple", "Cherry"), false, "duplicate present then missing"), Arguments.of(Arrays.asList("Apple", "Banana", "Apple", "Banana", "Cherry", "Apple"), false, "many present then missing"));
    }

    @Test
    void containsAll_AllElementsPresent_IgnoresStringCase() {
        // The set contains the strings with original case; the collection uses varied case.
        assertTrue(caseSet.containsAll(mixedCollection), "containsAll should return true when all elements are present, ignoring string case");
    }

    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        // add an element that is not in the set
        mixedCollection.add("Missing");
        assertFalse(caseSet.containsAll(mixedCollection), "containsAll should return false when at least one element is missing");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        assertTrue(caseSet.containsAll(Collections.emptyList()), "containsAll must return true for an empty collection (Set contract)");
    }

    @Test
    void containsAll_NullElement_OnlyTrueIfSetContainsNull() {
        // Case 1 – set does NOT contain null
        List<Object> withNull = Collections.singletonList(null);
        assertFalse(caseSet.containsAll(withNull), "containsAll should be false when collection has null and set does not");
        // Case 2 – set DOES contain null
        caseSet.add(null);
        assertTrue(caseSet.containsAll(withNull), "containsAll should be true when both set and collection contain null");
    }

    @Test
    void containsAll_WithDifferentBackingMap_UsesSameLogic() {
        // Create a set whose backing map is a TreeMap (SortedSet constructor path)
        SortedSet<String> source = new TreeSet<>(Arrays.asList("Alpha", "Beta", "Gamma"));
        CaseInsensitiveSet<String> treeBackedSet = new CaseInsensitiveSet<>(source);
        // Collection with different case
        Collection<String> query = Arrays.asList("alpha", "BETA", "gamma");
        assertTrue(treeBackedSet.containsAll(query), "containsAll must work correctly regardless of the underlying backing map");
    }

    @Test
    void containsAll_MixedTypesAndCaseInsensitiveStrings() {
        // Verify that non‑String elements are compared using normal equality
        // and that strings are compared case‑insensitively.
        List<Object> query = Arrays.asList("ONE", 42, false, true);
        // false is not present, true is present
        assertFalse(caseSet.containsAll(query), "containsAll should be false because the collection contains an element (false) not in the set");
        // Remove the offending element and test again
        query = Arrays.asList("ONE", 42, true);
        assertTrue(caseSet.containsAll(query), "containsAll should be true when all present elements match (strings case‑insensitively, others by normal equality)");
    }

    @ParameterizedTest(name = "containsAll_basic_{2}")
    @MethodSource("basicFunctionalityProvider")
    void containsAll_BasicFunctionality(Collection<?> collection, boolean expected, String description) {
        // Prepare a set that contains only "Apple" and "Banana"
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        if (expected) {
            assertTrue(set.containsAll(collection), "Expected true for: " + description);
        } else {
            assertFalse(set.containsAll(collection), "Expected false for: " + description);
        }
    }

    @ParameterizedTest(name = "containsAll_caseInsensitive_{2}")
    @MethodSource("caseInsensitivityProvider")
    void containsAll_CaseInsensitivity(Collection<?> collection, boolean expected, String description) {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        if (expected) {
            assertTrue(set.containsAll(collection), "Expected true for: " + description);
        } else {
            assertFalse(set.containsAll(collection), "Expected false for: " + description);
        }
    }

    @ParameterizedTest(name = "containsAll_earlyTermination_{2}")
    @MethodSource("earlyTerminationProvider")
    void containsAll_EarlyTermination(Collection<?> collection, boolean expected, String description) {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        assertEquals(expected, set.containsAll(collection), "Early termination test: " + description);
    }

    /**
     * Large homogeneous collection test.
     */
    @Test
    void containsAll_LargeHomogeneousCollection_ReturnsTrue() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        // 1000 references to the same element
        List<String> manyApples = new ArrayList<>(Collections.nCopies(1000, "Apple"));
        assertTrue(set.containsAll(manyApples), "Large homogeneous collection should return true");
    }

    /**
     * Empty set vs non‑empty collection.
     */
    @Test
    void containsAll_EmptySetNonEmptyCollection_ReturnsFalse() {
        CaseInsensitiveSet<Object> emptySet = new CaseInsensitiveSet<>();
        assertFalse(emptySet.containsAll(Collections.singletonList("Apple")), "Empty set cannot contain any non‑empty collection");
    }

    /**
     * Passing a null collection must throw NPE (as documented).
     */
    @Test
    void containsAll_NullCollection_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> caseSet.containsAll(null), "containsAll should throw NullPointerException when the argument collection is null");
    }

    /**
     * A collection that throws a RuntimeException from its iterator.
     */
    @Test
    void containsAll_CustomCollectionThrowsRuntimeException_Propagates() {
        Collection<Object> badCollection = new ExceptionThrowingCollection<>();
        assertThrows(RuntimeException.class, () -> caseSet.containsAll(badCollection), "Exception from collection iterator must propagate unchanged");
    }

    /**
     * Simulate a backing map that throws ClassCastException for non‑String keys.
     */
    @Test
    void containsAll_MapThrowsClassCastException_Propagates() throws Exception {
        // Create a real set with a couple of String entries.
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        // Replace the private 'map' field with a Mockito mock.
        @SuppressWarnings("unchecked")
        Map<Object, Object> mockMap = Mockito.mock(Map.class);
        // Existing String keys behave normally.
        Mockito.when(mockMap.containsKey("Apple")).thenReturn(true);
        Mockito.when(mockMap.containsKey("Banana")).thenReturn(true);
        // Any non‑String key causes a ClassCastException.
        Mockito.when(mockMap.containsKey(Mockito.argThat(o -> !(o instanceof String)))).thenThrow(ClassCastException.class);
        // Inject the mock via reflection.
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(set, mockMap);
        // Collection contains an Integer which triggers the exception.
        Collection<Object> coll = Arrays.asList("Apple", 123);
        assertThrows(ClassCastException.class, () -> set.containsAll(coll), "ClassCastException from underlying map must propagate");
    }

    /**
     * TreeMap‑backed set does not allow null keys – NPE is expected.
     */
    @Test
    void containsAll_TreeMapBackedSetWithNullElement_ThrowsNullPointerException() {
        // TreeMap based constructor (via SortedSet) uses a map that rejects null keys.
        SortedSet<String> source = new TreeSet<>(Arrays.asList("Alpha", "Beta"));
        CaseInsensitiveSet<String> treeSet = new CaseInsensitiveSet<>(source);
        // Add null to the collection – the map will reject it.
        Collection<String> coll = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> treeSet.containsAll(coll), "TreeMap‑backed set should throw NPE when checking containsKey(null)");
    }

    /**
     * Collection that self‑modifies during iteration → ConcurrentModificationException.
     */
    @Test
    void containsAll_CollectionModifiesDuringIteration_ThrowsConcurrentModificationException() {
        Collection<Object> modifiable = new SelfModifyingCollection<>(Arrays.asList("One", "Two"));
        assertThrows(ConcurrentModificationException.class, () -> caseSet.containsAll(modifiable), "ConcurrentModificationException must propagate from iterator");
    }
}