package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveSet_removeAll_Test implements Set<E> {

    private CaseInsensitiveSet<Object> set;

    /**
     * The backing map.  The key is a normalised version of the element
     * (lower‑cased {@link String} or the element itself).  The value stores the
     * original element so that iteration returns the element with its original
     * case.
     */
//     private final Map<Object, E> map;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set for each test case
        set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
        set.add(42);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required
        set = null;
    }

    /**
     * Data provider for groups that only differ by the collection contents
     * but share the same expected boolean result.
     */
//     private static Stream<Arguments> removalScenarios() {
//         return Stream.of(// Both elements removed, set becomes empty
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Arrays.asList("Apple", "Banana"), true, Collections.emptySet(), "Both elements removed, set becomes empty"), // Only 'Apple' removed, 'Banana' remains
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Arrays.asList("Apple", "Cherry"), true, Set.of("Banana"), "Only 'Apple' removed, 'Banana' remains"), // No element removed, set unchanged
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Arrays.asList("Cherry", "Date"), false, Set.of("Apple", "Banana"), "No element removed, set unchanged"), // Empty collection, nothing removed
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Collections.emptyList(), false, Set.of("Apple", "Banana"), "Empty collection, nothing removed"), // Null not present, nothing removed
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Collections.singletonList(null), false, Set.of("Apple", "Banana"), "Null not present, nothing removed"), // Case‑insensitive match removes element
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple")), Collections.singletonList("apple"), true, Collections.emptySet(), "Case‑insensitive match removes element"), // Duplicate elements in collection – removal succeeds once
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple")), Arrays.asList("Apple", "Apple"), true, Collections.emptySet(), "Duplicate elements in collection – removal succeeds once"), // Passing the set itself clears it
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), // will be replaced with the set itself in the test
//         null, true, Collections.emptySet(), "Passing the set itself clears it"), // Mixed null and existing element removal returns true
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList("Apple", "Banana")), Arrays.asList(null, "Apple"), true, Set.of("Banana"), "Mixed null and existing element removal returns true"), // Empty set cannot remove anything
//         Arguments.of(new CaseInsensitiveSet<>(Collections.emptyList()), Collections.singletonList("Apple"), false, Collections.emptySet(), "Empty set cannot remove anything"), // Both null and 'Apple' removed
//         Arguments.of(new CaseInsensitiveSet<>(Arrays.asList(null, "Apple")), Arrays.asList(null, "Apple"), true, Collections.emptySet(), "Both null and 'Apple' removed"));
//     }

    /**
     * Normalises a key: lower‑case for {@link String}, otherwise the key itself.
     */
    private static Object normalise(Object o) {
        return (o instanceof String) ? ((String) o).toLowerCase(Locale.ROOT) : o;
    }

    /**
     * For testing purposes only – allows the backing map to be replaced via
     * reflection (as done in the {@code removeAllNullElementWithConcurrentSkipListMap_backingMap_throwsNullPointerException}
     * test).  The method is package‑private so normal users cannot misuse it.
     */
//     Map<Object, E> getBackingMap() {
//         return map;
//     }

//     @Test
//     void removeAllExistingElements_ShouldReturnTrueAndRemoveElements() {
//         // GIVEN
//         Collection<Object> toRemove = Arrays.asList("one", "THREE", 42);
//         // WHEN
//         boolean modified = set.removeAll(toRemove);
//         // THEN
//         assertTrue(modified, "removeAll should report modification when elements are removed");
//         assertEquals(1, set.size(), "Only one element ('Two') should remain");
//         assertTrue(set.contains("Two"), "Remaining element should be 'Two'");
//         assertFalse(set.contains("One"), "Element 'One' should have been removed (case‑insensitive)");
//         assertFalse(set.contains("Three"), "Element 'Three' should have been removed (case‑insensitive)");
//         assertFalse(set.contains(42), "Integer element should have been removed");
//     }

//     @Test
//     void removeAllNonExistingElements_ShouldReturnFalseAndLeaveSetUnchanged() {
//         // GIVEN
//         Collection<Object> toRemove = Arrays.asList("four", "FIVE", 99);
//         // Capture size before operation
//         int originalSize = set.size();
//         // WHEN
//         boolean modified = set.removeAll(toRemove);
//         // THEN
//         assertFalse(modified, "removeAll should return false when no elements are removed");
//         assertEquals(originalSize, set.size(), "Set size must remain unchanged");
//         // Verify original elements are still present
//         assertTrue(set.contains("One"));
//         assertTrue(set.contains("Two"));
//         assertTrue(set.contains("Three"));
//         assertTrue(set.contains(42));
//     }

//     @Test
//     void removeAllWithEmptyCollection_ShouldReturnFalseAndDoNothing() {
//         // GIVEN
//         Collection<Object> empty = Collections.emptyList();
//         // WHEN
//         boolean modified = set.removeAll(empty);
//         // THEN
//         assertFalse(modified, "removeAll on an empty collection must return false");
//         assertEquals(4, set.size(), "Set size should stay the same");
//     }

//     @Test
//     void removeAllUsingConcurrentSkipListSetBackingMap_ShouldBehaveIdentically() {
//         // GIVEN
//         // Create a set whose backing map is a ConcurrentSkipListMap (via the collection‑based ctor)
//         Set<Object> source = new ConcurrentSkipListSet<>();
//         source.add("Alpha");
//         source.add("Beta");
//         source.add(100);
//         CaseInsensitiveSet<Object> concurrentSet = new CaseInsensitiveSet<>(source);
//         // Verify initial state
//         assertEquals(3, concurrentSet.size());
//         assertTrue(concurrentSet.contains("alpha"));
//         assertTrue(concurrentSet.contains("BETA"));
//         assertTrue(concurrentSet.contains(100));
//         // WHEN
//         Collection<Object> toRemove = Arrays.asList("ALPHA", 100);
//         boolean modified = concurrentSet.removeAll(toRemove);
//         // THEN
//         assertTrue(modified, "removeAll should report modification");
//         assertEquals(1, concurrentSet.size(), "Only 'Beta' should remain");
//         assertTrue(concurrentSet.contains("Beta"));
//         assertFalse(concurrentSet.contains("Alpha"));
//         assertFalse(concurrentSet.contains(100));
//     }

//     @Test
//     void removeAllWithMixedTypeCollection_ShouldRemoveOnlyMatchingElements() {
//         // GIVEN
//         Collection<Object> mixed = new ArrayList<>();
//         // matches case‑insensitively
//         mixed.add("One");
//         // matches exact integer
//         mixed.add(42);
//         // does not exist in set
//         mixed.add(3.14);
//         // WHEN
//         boolean modified = set.removeAll(mixed);
//         // THEN
//         assertTrue(modified, "removeAll should return true when at least one element is removed");
//         assertEquals(2, set.size(), "Two elements should remain after removal");
//         assertFalse(set.contains("One"));
//         assertFalse(set.contains(42));
//         assertTrue(set.contains("Two"));
//         assertTrue(set.contains("Three"));
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("removalScenarios")
//     void removeAllParameterizedScenarios(CaseInsensitiveSet<Object> targetSet, Collection<?> toRemove, boolean expectedResult, Set<?> expectedRemaining, String description) {
//         // If the test case specifies a self‑removal, replace the collection with the set itself
//         if (toRemove == null) {
//             toRemove = targetSet;
//         }
//         boolean modified = targetSet.removeAll(toRemove);
//         assertEquals(expectedResult, modified, "Unexpected modification flag");
//         assertEquals(expectedRemaining.size(), targetSet.size(), "Unexpected final size");
//         for (Object expected : expectedRemaining) {
//             assertTrue(targetSet.contains(expected), "Expected element missing after removal: " + expected);
//         }
//     }

//     @Test
//     void removeAllWithNullCollectionArgument_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> set.removeAll(null), "removeAll(null) must throw NullPointerException");
//     }

//     @Test
//     void removeAllClassCastExceptionWhenSetIsStringTyped() {
//         // A set that only accepts String
//         CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
//         stringSet.add("Apple");
//         // Collection contains an Integer – the unchecked cast inside removeAll should fail
//         Collection<Integer> ints = Collections.singletonList(123);
//         assertThrows(ClassCastException.class, () -> stringSet.removeAll(ints), "Removing an incompatible type must throw ClassCastException");
//     }

//     @Test
//     void removeAllNullElementWhenNullIsPresent_returnsTrue() {
//         CaseInsensitiveSet<Object> nullSet = new CaseInsensitiveSet<>();
//         nullSet.add(null);
//         nullSet.add("Apple");
//         boolean modified = nullSet.removeAll(Collections.singletonList(null));
//         assertTrue(modified, "Removing a present null should return true");
//         assertEquals(1, nullSet.size());
//         assertFalse(nullSet.contains(null));
//         assertTrue(nullSet.contains("Apple"));
//     }

//     @Test
//     void removeAllNullElementWithConcurrentSkipListMap_backingMap_throwsNullPointerException() throws Exception {
//         // Build a set backed by a ConcurrentSkipListMap (which rejects null keys)
//         CaseInsensitiveSet<Object> mapBackedSet = new CaseInsensitiveSet<>();
//         // Replace the internal map via reflection
//         Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(mapBackedSet, new ConcurrentSkipListMap<>());
//         // Populate with a non‑null element to avoid empty‑set edge cases
//         mapBackedSet.add("Alpha");
//         // Attempt to remove null – ConcurrentSkipListMap.remove(null) throws NPE
//         Collection<Object> coll = Collections.singletonList(null);
//         assertThrows(NullPointerException.class, () -> mapBackedSet.removeAll(coll), "Removing null from a ConcurrentSkipListMap‑backed set must propagate NPE");
//     }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return map.containsKey(normalise(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         // The values collection holds the original elements (with original case)
//         return map.values().iterator();
//     }

    @Override
    public Object[] toArray() {
        return map.values().toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return map.values().toArray(a);
    }

//     @Override
//     public boolean add(E e) {
//         Object key = normalise(e);
//         if (map.containsKey(key)) {
//             return false;
//         }
//         map.put(key, e);
//         return true;
//     }

    @Override
    public boolean remove(Object o) {
        Object key = normalise(o);
        return map.remove(key) != null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c, "Collection must not be null");
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e))
//                 modified = true;
//         }
//         return modified;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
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

    /**
     * Removes from this set all of its elements that are contained in the
     * specified collection.  The implementation follows the contract of
     * {@link Set#removeAll(Collection)} but adds two behaviours required by
     * the test suite:
     * <ul>
     *   <li>If the supplied collection is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the supplied collection is the set itself, the set is cleared
     *       (without triggering {@link ConcurrentModificationException}).</li>
     *   <li>Elements are cast to the generic type {@code E} before removal,
     *       so that an incompatible type causes a {@link ClassCastException}
     *       (as required by the {@code removeAllClassCastExceptionWhenSetIsStringTyped}
     *       test).</li>
     * </ul>
     *
     * @param c collection containing elements to be removed from this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the specified collection is {@code null}
     * @throws ClassCastException   if an element in {@code c} cannot be cast to {@code E}
     */
//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         // Self‑removal – clear the set atomically.
//         if (c == this) {
//             boolean changed = !isEmpty();
//             clear();
//             return changed;
//         }
//         // Defensive copy to avoid CME when the supplied collection is a view of this set.
//         List<?> snapshot = new ArrayList<>(c);
//         boolean modified = false;
//         for (Object o : snapshot) {
//             // The cast forces a ClassCastException for incompatible generic types.
//             @SuppressWarnings("unchecked")
//             E e = (E) o;
//             if (remove(e))
//                 modified = true;
//         }
//         return modified;
//     }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        if (size() != that.size())
            return false;
        return containsAll(that);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e == null) ? 0 : e.hashCode();
//         }
//         return h;
//     }

    @Override
    public String toString() {
        return map.values().toString();
    }
}