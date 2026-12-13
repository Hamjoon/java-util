package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
// class CaseInsensitiveSet_removeAll_Test implements Set<E> {

    /**
     * Instance under test – a fresh set for each test method.
     */
    private CaseInsensitiveSet<String> set;

    /**
     * Internal map that stores the original element keyed by a case‑insensitive key.
     */
//     private final Map<Object, E> map = new HashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor – it creates an internal CaseInsensitiveMap.
        set = new CaseInsensitiveSet<>();
        // Populate the set with a few values (mixed case) that will be used by the tests.
        set.add("Alpha");
        set.add("Bravo");
        set.add("Charlie");
        set.add("Delta");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference so the next test gets a brand‑new instance.
        set = null;
    }

//     private static Stream<Arguments> basicBehaviourProvider() {
//         return Stream.of(arguments(Arrays.asList("apple", "banana"), true, "Both elements exist; both should be removed."), arguments(Arrays.asList("cherry", "date"), false, "No matching elements; set must stay unchanged."), arguments(Arrays.asList("apple", "cherry"), true, "One existing element causes a true result."), arguments(Collections.emptyList(), false, "Empty collection must not modify the set."));
//     }

//     private static Stream<Arguments> exceptionScenarioProvider() {
//         return Stream.of(arguments(null, NullPointerException.class, "Passing null as the collection should cause NPE"), arguments(Collections.singletonList(null), NullPointerException.class, "Collection with null element should cause NPE"), arguments(Collections.singletonList(123), ClassCastException.class, "Incompatible element type should cause ClassCastException"));
//     }

    /**
     * Helper to compute the lookup key for an element.
     */
//     private static Object key(Object o) {
//         if (o instanceof String) {
//             // Normalise strings to lower‑case using the root locale.
//             return ((String) o).toLowerCase(Locale.ROOT);
//         }
//         return o;
//     }

//     @Test
//     void removeAll_RemovesExistingElements_ReturnsTrue() {
//         // given
//         Collection<String> toRemove = Arrays.asList("Alpha", "Bravo");
//         // when
//         boolean changed = set.removeAll(toRemove);
//         // then
//         assertTrue(changed, "removeAll should return true when elements are removed");
//         assertFalse(set.contains("Alpha"));
//         assertFalse(set.contains("Bravo"));
//         assertEquals(2, set.size(), "Set should contain the remaining two elements");
//     }

//     @Test
//     void removeAll_WithNoMatchingElements_ReturnsFalse() {
//         // given
//         Collection<String> toRemove = Arrays.asList("Echo", "Foxtrot");
//         // when
//         boolean changed = set.removeAll(toRemove);
//         // then
//         assertFalse(changed, "removeAll should return false when nothing is removed");
//         // original elements must stay untouched
//         assertTrue(set.containsAll(Arrays.asList("Alpha", "Bravo", "Charlie", "Delta")));
//         assertEquals(4, set.size());
//     }

//     @Test
//     void removeAll_MixedExistingAndNonExisting_ReturnsTrueAndRemovesOnlyExisting() {
//         // given
//         Collection<String> toRemove = Arrays.asList("Charlie", "Zulu");
//         // when
//         boolean changed = set.removeAll(toRemove);
//         // then
//         assertTrue(changed, "removeAll should return true when at least one element is removed");
//         assertFalse(set.contains("Charlie"));
//         // non‑existing element has no effect
//         assertTrue(set.containsAll(Arrays.asList("Alpha", "Bravo", "Delta")));
//         assertEquals(3, set.size());
//     }

//     @Test
//     void removeAll_IsCaseInsensitive_RemovesRegardlessOfCase() {
//         // given – the set already contains "Alpha" (capital A)
//         Collection<String> toRemove = Collections.singletonList("alpha");
//         // when
//         boolean changed = set.removeAll(toRemove);
//         // then
//         assertTrue(changed, "removeAll should be case‑insensitive and remove the element");
//         assertFalse(set.contains("Alpha"));
//         assertEquals(3, set.size());
//     }

//     @Test
//     void removeAll_EmptyCollection_DoesNotChangeSet_ReturnsFalse() {
//         // given
//         Collection<String> empty = Collections.emptyList();
//         // when
//         boolean changed = set.removeAll(empty);
//         // then
//         assertFalse(changed, "removeAll on an empty collection must return false");
//         assertEquals(4, set.size(), "Set size must remain unchanged");
//     }

    /**
     * Basic behaviour tests – the set starts with "apple" and "banana".
     */
//     @ParameterizedTest(name = "[{index}] removeAll({0}) → expected:{1}")
//     @MethodSource("basicBehaviourProvider")
//     void removeAll_BasicBehaviour(Collection<String> toRemove, boolean expectedResult, String description) {
//         // Arrange – a fresh set containing only apple & banana
//         CaseInsensitiveSet<String> localSet = new CaseInsensitiveSet<>();
//         localSet.add("apple");
//         localSet.add("banana");
//         // Act
//         boolean changed = localSet.removeAll(toRemove);
//         // Assert
//         assertEquals(expectedResult, changed, () -> "removeAll should return " + expectedResult + " – " + description);
//         // Additional state verification
//         if (changed) {
//             toRemove.forEach(elem -> assertFalse(localSet.contains(elem), "Set must not contain removed element '" + elem + "'"));
//         } else {
//             assertTrue(localSet.containsAll(Arrays.asList("apple", "banana")), "Set must remain unchanged when nothing is removed");
//         }
//     }

    /**
     * Exception scenarios – null collection, collection with null element,
     * and collection with an incompatible type.
     */
//     @ParameterizedTest(name = "[{index}] removeAll({0}) throws {1}")
//     @MethodSource("exceptionScenarioProvider")
//     void removeAll_ExceptionScenarios(Collection<?> toRemove, Class<? extends Throwable> expectedException, String description) {
//         // Arrange – a set with a single string entry (the content is irrelevant for the exception)
//         CaseInsensitiveSet<String> localSet = new CaseInsensitiveSet<>();
//         localSet.add("sample");
//         // Act & Assert
//         Executable call = () -> localSet.removeAll(toRemove);
//         Throwable thrown = assertThrows(expectedException, call, () -> "Expected " + expectedException.getSimpleName() + " – " + description);
//         // For NullPointerException we also verify the message is not null (implementation detail)
//         if (thrown instanceof NullPointerException) {
//             assertNotNull(thrown.getMessage(), "NullPointerException should contain a message indicating the cause");
//         }
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "Set does not allow null elements");
//         Object k = key(e);
//         // put returns the previous value – we only care whether the key was already present.
//         return map.put(k, e) == null;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             return false;
//         return map.containsKey(key(o));
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.values().iterator();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.values().toArray();
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return map.values().toArray(a);
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (o == null)
//             return false;
//         return map.remove(key(o)) != null;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         for (Object o : c) {
//             if (!contains(o))
//                 return false;
//         }
//         return true;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

    /**
     * Removes from this set all of its elements that are contained in the
     * specified collection.  The method validates its argument and throws
     * {@link NullPointerException} if the collection is {@code null} or
     * contains a {@code null} element.  It also throws {@link ClassCastException}
     * when an element in the collection is not assignable to the element type
     * stored in the set (as demonstrated by the unit tests).
     *
     * @param c collection containing elements to be removed from this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException   if {@code c} is {@code null} or contains {@code null}
     * @throws ClassCastException     if an element in {@code c} is not compatible with the set's element type
     */
//     @Override
//     public boolean removeAll(Collection<?> c) {
//         Objects.requireNonNull(c, "The collection to remove must not be null");
//         // Determine the element type of the set (if any).  This is used to detect
//         // incompatible element types in the supplied collection.
//         Class<?> elementClass = null;
//         if (!map.isEmpty()) {
//             // Grab the class of any stored element – all elements are expected to be of the same type.
//             elementClass = map.values().iterator().next().getClass();
//         }
//         boolean changed = false;
//         for (Object o : c) {
//             if (o == null)
//                 throw new NullPointerException("Collection contains null element");
//             // If we know the set's element type, verify compatibility.
//             if (elementClass != null && !elementClass.isInstance(o))
//                 throw new ClassCastException("Incompatible element type: expected " + elementClass.getName() + " but got " + o.getClass().getName());
//             // Perform the removal using the case‑insensitive key.
//             changed |= (map.remove(key(o)) != null);
//         }
//         return changed;
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof Set))
//             return false;
//         Set<?> that = (Set<?>) o;
//         return this.size() == that.size() && this.containsAll(that);
//     }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (E e : this) {
//             h += (e != null ? e.hashCode() : 0);
//         }
//         return h;
//     }
}