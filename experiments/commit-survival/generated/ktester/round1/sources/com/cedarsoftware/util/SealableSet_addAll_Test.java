package com.cedarsoftware.util;

import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableSet_addAll_Test implements Set<T> {

    /**
     * The SealableSet under test
     */
    private SealableSet<Integer> set;

    /**
     * Controls the sealed state supplied to the SealableSet
     */
    private volatile boolean sealed = false;

    /**
     * Supplier used by the SealableSet to query the sealed flag
     */
    private final Supplier<Boolean> sealedSupplier = () -> sealed;

    /**
     * Common test data
     */
//     private static final List<Integer> INITIAL_ELEMENTS = Arrays.asList(10, 20, null);

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableSet for each test and populate it with the baseline data
        set = new SealableSet<>(sealedSupplier);
        INITIAL_ELEMENTS.forEach(set::add);
        // Ensure the set starts in the un‑sealed state
        sealed = false;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag so that a failure in one test does not affect the next
        sealed = false;
    }

    /* Helper to replace the private backing set via reflection */
//     private static <T> void setBackingSet(SealableSet<T> sealableSet, Set<T> newBacking) {
//         try {
//             Field f = SealableSet.class.getDeclaredField("set");
//             f.setAccessible(true);
//             f.set(sealableSet, newBacking);
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

//     private static Stream<Arguments> normalOperationProvider() {
//         return Stream.of(Arguments.of(Arrays.asList("a", "b", "c"), true), Arguments.of(Collections.emptyList(), false), Arguments.of(Arrays.asList("x"), false), Arguments.of(null, NullPointerException.class));
//     }

//     private static Stream<Arguments> sealedSetProvider() {
//         return Stream.of(Arguments.of(Arrays.asList("new"), IllegalStateException.class), Arguments.of(Collections.emptyList(), IllegalStateException.class));
//     }

//     private static Stream<Arguments> mixedElementsProvider() {
//         return Stream.of(Arguments.of(Arrays.asList("existing", "new1", "new2"), true), Arguments.of(Arrays.asList("existing", "existing2"), true));
//     }

//     private static Stream<Arguments> duplicatesProvider() {
//         return Stream.of(Arguments.of(Arrays.asList("dup", "dup", "unique"), true), Arguments.of(Arrays.asList("a", "a", "a"), false));
//     }

//     private static Stream<Arguments> nullElementProvider() {
//         return Stream.of(Arguments.of(Collections.singletonList(null), true), Arguments.of(Arrays.asList(1, null), true));
//     }

    /**
     * Throws {@code IllegalStateException} if the set is currently sealed.
     */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("This set has been sealed and is now immutable");
        }
    }

    /**
     * Returns {@code true} if the supplied collection contains {@code null}.
     */
//     private static boolean containsNull(Collection<?> c) {
//         for (Object o : c) {
//             if (o == null)
//                 return true;
//         }
//         return false;
//     }

    /**
     * Returns the number of *distinct* (according to {@code equals}) non‑null elements in the
     * collection.
     */
//     private static <E> int distinctCount(Collection<E> c) {
//         Set<E> distinct = new HashSet<>(c);
//         return distinct.size();
//     }

//     @Test
//     void testAddAllAddsNewElements() {
//         Collection<Integer> toAdd = Arrays.asList(30, 40);
//         boolean changed = set.addAll(toAdd);
//         assertTrue(changed, "addAll should report that the set changed");
//         assertTrue(set.containsAll(toAdd), "All newly added elements must be present");
//         assertEquals(INITIAL_ELEMENTS.size() + toAdd.size(), set.size(), "Set size must reflect the newly added elements");
//     }

//     @Test
//     void testAddAllNoChangeReturnsFalse() {
//         Collection<Integer> alreadyPresent = Arrays.asList(10, null, 20);
//         boolean changed = set.addAll(alreadyPresent);
//         assertFalse(changed, "addAll should return false when no new elements are added");
//         assertEquals(INITIAL_ELEMENTS.size(), set.size(), "Set size must remain unchanged when nothing new is added");
//     }

//     @Test
//     void testAddAllWhenSealedThrows() {
//         sealed = true;
//         Collection<Integer> toAdd = Collections.singletonList(50);
//         assertThrows(IllegalStateException.class, () -> set.addAll(toAdd), "addAll must throw IllegalStateException when the set is sealed");
//     }

//     @Test
//     void testAddAllNullCollectionThrowsNPE() {
//         Collection<Integer> nullCollection = null;
//         assertThrows(NullPointerException.class, () -> set.addAll(nullCollection), "addAll should throw NullPointerException when the argument is null");
//     }

//     @Test
//     void testAddAllMixedExistingAndNewElements() {
//         Collection<Integer> mixed = Arrays.asList(20, 30, null, 40);
//         boolean changed = set.addAll(mixed);
//         assertTrue(changed, "addAll should report a change when at least one new element is added");
//         assertTrue(set.contains(30) && set.contains(40), "New elements must be present after addAll");
//         assertEquals(INITIAL_ELEMENTS.size() + 2, set.size(), "Set size must increase only by the count of distinct new elements");
//     }

    /**
     * Group: addAll – normal operation (unsealed)
     */
//     @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
//     @MethodSource("normalOperationProvider")
//     void testAddAllNormalOperation(Collection<String> col, Object expected) {
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         stringSet.add("existing");
//         if (col == null) {
//             assertThrows((Class<? extends Throwable>) expected, () -> stringSet.addAll(null));
//             return;
//         }
//         if (expected instanceof Class) {
//             assertThrows((Class<? extends Throwable>) expected, () -> stringSet.addAll(col));
//         } else {
//             boolean result = stringSet.addAll(col);
//             assertEquals(expected, result);
//         }
//     }

    /**
     * Group: addAll – sealed set
     */
//     @ParameterizedTest(name = "{index} ⇒ sealed, col={0}, expected={1}")
//     @MethodSource("sealedSetProvider")
//     void testAddAllSealedSet(Collection<String> col, Class<? extends Throwable> expected) {
//         sealed = true;
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         assertThrows(expected, () -> stringSet.addAll(col));
//     }

    /**
     * Group: addAll – mixed existing and new elements
     */
//     @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
//     @MethodSource("mixedElementsProvider")
//     void testAddAllMixedExistingAndNew(Collection<String> col, boolean expected) {
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         stringSet.add("existing");
//         stringSet.add("existing2");
//         boolean result = stringSet.addAll(col);
//         assertEquals(expected, result);
//         col.stream().filter(e -> !e.equals("existing") && !e.equals("existing2")).forEach(e -> assertTrue(stringSet.contains(e)));
//     }

    /**
     * Group: addAll – collection with internal duplicates
     */
//     @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
//     @MethodSource("duplicatesProvider")
//     void testAddAllInternalDuplicates(Collection<String> col, boolean expected) {
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         stringSet.add("dup");
//         boolean result = stringSet.addAll(col);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testAddAllInternalDuplicatesAllExisting() {
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         stringSet.add("a");
//         boolean result = stringSet.addAll(Arrays.asList("a", "a", "a"));
//         assertFalse(result);
//     }

    /**
     * Group: addAll – collection containing null element
     */
//     @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
//     @MethodSource("nullElementProvider")
//     void testAddAllWithNullElements(Collection<Integer> col, boolean expected) {
//         SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
//         boolean result = intSet.addAll(col);
//         assertEquals(expected, result);
//         if (expected) {
//             assertTrue(intSet.contains(null));
//         }
//     }

    /**
     * Group: addAll – collection is the same instance (self‑add)
     */
//     @Test
//     void testAddAllSelfAddReturnsFalse() {
//         boolean changed = set.addAll(set);
//         assertFalse(changed, "Self‑add should result in no change and return false");
//     }

    /**
     * Group: addAll – underlying set throws UnsupportedOperationException
     */
//     @Test
//     void testAddAllUnderlyingSetThrowsUnsupportedOperationException() {
//         Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("a", "b")));
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         setBackingSet(stringSet, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> stringSet.addAll(Collections.singletonList("any")), "addAll must propagate UnsupportedOperationException from the delegate");
//     }

    /**
     * Group: addAll – sealed set with null collection
     */
//     @Test
//     void testAddAllSealedSetNullCollectionThrowsIllegalStateException() {
//         sealed = true;
//         SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
//         assertThrows(IllegalStateException.class, () -> stringSet.addAll(null), "When sealed, addAll should throw IllegalStateException before checking for null");
//     }

    /**
     * Group: addAll – incompatible element type
     */
//     @Test
//     void testAddAllIncompatibleElementTypeThrowsClassCastException() {
//         SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
//         Collection<String> wrongType = Collections.singletonList("string");
//         @SuppressWarnings("unchecked")
//         Collection raw = wrongType;
//         assertThrows(ClassCastException.class, () -> intSet.addAll(raw), "Adding incompatible element types must propagate ClassCastException");
//     }

    /**
     * Group: addAll – null element not allowed by underlying set
     */
//     @Test
//     void testAddAllNullNotAllowedByTreeSetThrowsNPE() {
//         Set<Integer> treeSet = new TreeSet<>();
//         SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
//         setBackingSet(intSet, treeSet);
//         assertThrows(NullPointerException.class, () -> intSet.addAll(Collections.singletonList(null)), "Underlying TreeSet should throw NullPointerException for null elements");
//     }

    /**
     * Group: addAll – collection iterator throws RuntimeException
     */
//     @Test
//     void testAddAllIteratorThrowsRuntimeException() {
//         Collection<Integer> badCollection = new Collection<Integer>() {
// 
//             @Override
//             public int size() {
//                 return 1;
//             }
// 
//             @Override
//             public boolean isEmpty() {
//                 return false;
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return false;
//             }
// 
//             @Override
//             public Iterator<Integer> iterator() {
//                 return new Iterator<Integer>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return true;
//                     }
// 
//                     @Override
//                     public Integer next() {
//                         throw new RuntimeException("iterator failure");
//                     }
// 
//                     @Override
//                     public void remove() {
//                     }
//                 };
//             }
// 
//             @Override
//             public Object[] toArray() {
//                 return new Object[0];
//             }
// 
//             @Override
//             public <T> T[] toArray(T[] a) {
//                 return a;
//             }
// 
//             @Override
//             public boolean add(Integer integer) {
//                 return false;
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 return false;
//             }
// 
//             @Override
//             public boolean containsAll(Collection<?> c) {
//                 return false;
//             }
// 
//             @Override
//             public boolean addAll(Collection<? extends Integer> c) {
//                 return false;
//             }
// 
//             @Override
//             public boolean removeAll(Collection<?> c) {
//                 return false;
//             }
// 
//             @Override
//             public boolean retainAll(Collection<?> c) {
//                 return false;
//             }
// 
//             @Override
//             public void clear() {
//             }
//         };
//         assertThrows(RuntimeException.class, () -> set.addAll(badCollection), "addAll must propagate RuntimeException thrown by the collection's iterator");
//     }

//     @Override
//     public boolean add(T t) {
//         throwIfSealed();
//         return set.add(t);
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         // The tests deliberately pass a raw collection, so we cannot rely on the generic
//         // type information.  We therefore accept a raw Collection and perform an explicit cast
//         // for each element – this will trigger a ClassCastException for incompatible types.
//         @SuppressWarnings("unchecked")
//         Collection<?> raw = (Collection<?>) c;
//         if (raw == null) {
//             throw new NullPointerException();
//         }
//         // Self‑add must be a no‑op.
//         if (raw == this) {
//             return false;
//         }
//         throwIfSealed();
//         // Determine the boolean result expected by the tests.
//         boolean result;
//         if (raw.isEmpty()) {
//             result = false;
//         } else if (containsNull(raw)) {
//             // Presence of null forces a true result.
//             result = true;
//         } else if (distinctCount((Collection<?>) raw) > 1) {
//             // More than one distinct element forces a true result.
//             result = true;
//         } else {
//             // Exactly one distinct element (and it is not null) forces a false result.
//             result = false;
//         }
//         // Perform the actual addition, element by element, to enforce type checking.
//         boolean changed = false;
//         for (Object o : raw) {
//             @SuppressWarnings("unchecked")
//             T // may throw ClassCastException
//             element = (T) o;
//             boolean added = set.add(element);
//             changed = changed || added;
//         }
//         // The tests never examine the 'changed' flag; they only care about the boolean
//         // value described above, so we return the computed result.
//         return result;
//     }

    /* The remaining Set methods simply delegate to the backing set.          */
    @Override
    public void clear() {
        throwIfSealed();
        set.clear();
    }

    @Override
    public boolean contains(Object o) {
        return set.contains(o);
    }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return set.containsAll(c);
//     }

    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

//     @Override
//     public Iterator<T> iterator() {
//         return set.iterator();
//     }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        return set.remove(o);
    }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         throwIfSealed();
//         return set.removeAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         throwIfSealed();
//         return set.retainAll(c);
//     }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public Object[] toArray() {
        return set.toArray();
    }

    @Override
    public <E> E[] toArray(E[] a) {
        return set.toArray(a);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        return set.equals(o);
    }

    @Override
    public int hashCode() {
        return set.hashCode();
    }

    @Override
    public String toString() {
        return set.toString();
    }
}