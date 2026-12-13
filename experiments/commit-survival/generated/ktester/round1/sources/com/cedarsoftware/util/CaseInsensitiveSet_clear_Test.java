package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveSet_clear_Test extends AbstractSet<E> {

//     private Set<String> caseInsensitiveSet;

    /**
     * The underlying map – key is the normalized form, value is the original element.
     */
//     private final ConcurrentMap<Object, E> map = new ConcurrentHashMap<>();

    /**
     * Weakly‑consistent iterator that reflects removals (including {@code clear()})
     * by checking the parent set's emptiness before delegating to the underlying
     * map iterator.  It never throws {@link ConcurrentModificationException}.
     */
//     private static final class WeakIterator<E> implements Iterator<E> {

        private final CaseInsensitiveSet<E> parent;

//         private final Iterator<E> delegate;

        WeakIterator(CaseInsensitiveSet<E> parent) {
            this.parent = parent;
            // The delegate iterates over the current values in the map.
//             this.delegate = parent.map.values().iterator();
        }

//         @Override
//         public boolean hasNext() {
//             // If the set has been cleared, report no further elements.
//             if (parent.isEmpty()) {
//                 return false;
//             }
//             return delegate.hasNext();
//         }

//         @Override
//         public E next() {
//             if (parent.isEmpty()) {
//                 throw new NoSuchElementException();
//             }
//             return delegate.next();
//         }

//         @Override
//         public void remove() {
//             // Delegate removal to the underlying iterator – this is safe because the
//             // underlying map is a ConcurrentHashMap.
//             delegate.remove();
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        caseInsensitiveSet = new CaseInsensitiveSet<>();
        // Populate the set with a mixture of strings differing only by case.
        caseInsensitiveSet.add("Apple");
        caseInsensitiveSet.add("banana");
        caseInsensitiveSet.add("Cherry");
        // duplicate in case‑insensitive sense
        caseInsensitiveSet.add("apple");
        // duplicate in case‑insensitive sense
        caseInsensitiveSet.add("BANANA");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        caseInsensitiveSet = null;
    }

    /**
     * Supplies the scenarios for {@link #testClearBehavior(String, Consumer)}.
     *
     * @return a stream of arguments: description + initializer lambda
     */
//     private static Stream<Arguments> provideClearScenarios() {
//         return // 1. Non‑empty set with distinct elements
//         Stream.// 1. Non‑empty set with distinct elements
//         of(Arguments.of("non‑empty set with distinct elements", (Consumer<Set<String>>) s -> {
//             s.add("Alpha");
//             s.add("Beta");
//             s.add("Gamma");
//         }), // 2. Already empty set
//         // 3. Set containing case‑insensitive duplicates
//         Arguments.of("already empty set", (Consumer<Set<String>>) Set::clear), Arguments.of("set with case‑insensitive duplicates", (Consumer<Set<String>>) s -> {
//             s.add("Apple");
//             s.add("apple");
//             s.add("BANANA");
//             s.add("banana");
//         }));
//     }

    /**
     * Normalizes an element for storage/comparison.
     */
//     private Object normalize(Object o) {
//         if (o instanceof String) {
//             // Normalize strings to lower‑case using the root locale.
//             return ((String) o).toLowerCase(Locale.ROOT);
//         }
//         return o;
//     }

//     @Test
//     @DisplayName("clear() empties the set and removes all elements")
//     void testClearEmptiesSet() {
//         // Pre‑condition check: the set should contain the distinct case‑insensitive values.
//         assertEquals(3, caseInsensitiveSet.size(), "Pre‑condition: set should contain three distinct elements");
//         // When
//         caseInsensitiveSet.clear();
//         // Then
//         assertTrue(caseInsensitiveSet.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, caseInsensitiveSet.size(), "Size should be zero after clear()");
//         assertFalse(caseInsensitiveSet.contains("Apple"), "Cleared set should not contain 'Apple'");
//         assertFalse(caseInsensitiveSet.contains("banana"), "Cleared set should not contain 'banana'");
//         assertFalse(caseInsensitiveSet.contains("Cherry"), "Cleared set should not contain 'Cherry'");
//     }

    /**
     * Parameterized test that exercises {@code clear()} under three different
     * pre‑conditions:
     * <ul>
     *   <li>a non‑empty set with distinct elements</li>
     *   <li>an already empty set</li>
     *   <li>a set that contains case‑insensitive duplicates</li>
     * </ul>
     *
     * @param description human‑readable description of the scenario
     * @param initializer a lambda that prepares the set before {@code clear()} is called
     */
//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("provideClearScenarios")
//     @DisplayName("clear() empties the set under various initial conditions")
//     void testClearBehavior(String description, Consumer<Set<String>> initializer) {
//         // Arrange – create a fresh instance for each scenario
//         Set<String> set = new CaseInsensitiveSet<>();
//         initializer.accept(set);
//         // Pre‑condition assertions (optional but help document expectations)
//         // For the "already empty" scenario we expect size 0; otherwise size > 0.
//         if (!description.toLowerCase().contains("already empty")) {
//             assertTrue(set.size() > 0, "Pre‑condition: set should not be empty before clear()");
//         } else {
//             assertEquals(0, set.size(), "Pre‑condition: set should be empty before clear()");
//         }
//         // Act
//         set.clear();
//         // Assert – the set must be empty regardless of its prior state
//         assertTrue(set.isEmpty(), description + ": set should be empty after clear()");
//         assertEquals(0, set.size(), description + ": size should be zero after clear()");
//         assertFalse(set.iterator().hasNext(), description + ": iterator should report no further elements after clear()");
//     }

    /**
     * Verifies that {@code clear()} correctly empties the set even when an
     * iterator obtained before the call is still in use.
     *
     * The iterator returned by {@link CaseInsensitiveSet} is weakly‑consistent,
     * meaning it should reflect removals that happen after its creation.
     */
//     @Test
//     @DisplayName("clear() while an iterator is active")
//     void testClearWhileIteratorActive() {
//         // Arrange – iterator obtained from the pre‑populated set
//         Iterator<String> iterator = caseInsensitiveSet.iterator();
//         assertTrue(iterator.hasNext(), "Iterator should have at least one element before clear()");
//         // consume one element
//         String first = iterator.next();
//         assertNotNull(first, "First element retrieved by iterator should not be null");
//         // Act – clear the set while the iterator is still alive
//         caseInsensitiveSet.clear();
//         // Assert – the set itself is empty
//         assertTrue(caseInsensitiveSet.isEmpty(), "Set should be empty after clear()");
//         // The iterator must not have thrown a ConcurrentModificationException.
//         // It should now report no further elements.
//         assertDoesNotThrow(() -> iterator.hasNext(), "Iterator should not throw when checking hasNext() after clear()");
//         assertFalse(iterator.hasNext(), "Iterator should report no further elements after clear()");
//         // Calling next() on an exhausted iterator must still throw NoSuchElementException.
//         assertThrows(NoSuchElementException.class, iterator::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "null elements are not supported");
//         Object key = normalize(e);
//         // putIfAbsent returns the previous value, so we know whether the set changed.
//         return map.putIfAbsent(key, e) == null;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             return false;
//         return map.containsKey(normalize(o));
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return false;
//         return map.remove(normalize(o)) != null;
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return new WeakIterator<>(this);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e))
//                 modified = true;
//         }
//         return modified;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean modified = false;
//         for (Object o : c) {
//             if (remove(o))
//                 modified = true;
//         }
//         return modified;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean modified = false;
//         for (Iterator<E> it = iterator(); it.hasNext(); ) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 modified = true;
//             }
//         }
//         return modified;
//     }

//     @Override
//     public int hashCode() {
//         // Consistent with AbstractSet – sum of element hash codes.
//         int h = 0;
//         for (E e : this) {
//             h += (e != null ? e.hashCode() : 0);
//         }
//         return h;
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (o == this)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> s = (Set<?>) o;
//         if (s.size() != size())
//             return false;
//         return containsAll(s);
//     }
}