package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentSet_remove_Test implements Set<E> {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    private ConcurrentSet<Number> numberSet;

//     private ConcurrentSet<List<String>> listSet;

//     private ConcurrentSet<Set<String>> setSet;

    /**
     * Sentinel used to represent a {@code null} element inside the backing set.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The actual concurrent set that stores elements (or the sentinel for {@code null}).
     */
//     private final Set<Object> set = ConcurrentHashMap.newKeySet();

    /**
     * Group: ConcurrentSet.remove(Object) – behavior & edge cases
     */
//     @Nested
    class BehaviorAndEdgeCases {

//         @Test
//         void removeExistingStringReturnsTrueAndRemoves() {
//             // pre‑condition
//             stringSet.add("alpha");
//             assertTrue(stringSet.contains("alpha"));
//             // act
//             boolean result = stringSet.remove("alpha");
//             // assert
//             assertTrue(result, "Removing an existing element should return true");
//             assertFalse(stringSet.contains("alpha"), "Element must be removed from the set");
//         }

//         @Test
//         void removeNonExistingStringReturnsFalseAndLeavesSetUnchanged() {
//             // pre‑condition
//             stringSet.addAll(Arrays.asList("x", "y", "z"));
//             int originalSize = stringSet.size();
//             // act
//             boolean result = stringSet.remove("beta");
//             // assert
//             assertFalse(result, "Removing a non‑existing element should return false");
//             assertEquals(originalSize, stringSet.size(), "Set size must stay unchanged");
//             assertTrue(stringSet.containsAll(Arrays.asList("x", "y", "z")));
//         }

//         @Test
//         void removeNullWhenPresentReturnsTrue() {
//             // pre‑condition
//             stringSet.addAll(Arrays.asList("a", null, "b"));
//             assertTrue(stringSet.contains(null));
//             // act
//             boolean result = stringSet.remove(null);
//             // assert
//             assertTrue(result, "Removing a present null should return true");
//             assertFalse(stringSet.contains(null), "Null entry must be removed");
//         }

//         @Test
//         void removeNullWhenAbsentReturnsFalse() {
//             // pre‑condition
//             stringSet.addAll(Arrays.asList("c", "d"));
//             assertFalse(stringSet.contains(null));
//             // act
//             boolean result = stringSet.remove(null);
//             // assert
//             assertFalse(result, "Removing a non‑present null should return false");
//             assertEquals(2, stringSet.size());
//         }

//         @Test
//         void removeWrongTypeOnStringSetThrowsClassCastException() {
//             // pre‑condition: set is declared as ConcurrentSet<String>
//             stringSet.add("hello");
//             // act & assert
//             assertThrows(ClassCastException.class, () -> stringSet.remove(123), "Removing an Integer from a ConcurrentSet<String> must throw ClassCastException");
//         }
    }

    /**
     * Group: ConcurrentSet.remove(Object) – additional scenarios
     */
//     @Nested
    class AdditionalScenarios {

//         @Test
//         void removeAfterClearReturnsFalse() {
//             // pre‑condition
//             stringSet.add("gamma");
//             stringSet.clear();
//             assertTrue(stringSet.isEmpty());
//             // act
//             boolean result = stringSet.remove("gamma");
//             // assert
//             assertFalse(result, "Removing after clear should return false because the element is gone");
//         }

//         @Test
//         void firstRemovalReturnsTrueSecondRemovalReturnsFalse() {
//             // pre‑condition
//             stringSet.add("theta");
//             assertTrue(stringSet.contains("theta"));
//             // first removal
//             boolean first = stringSet.remove("theta");
//             assertTrue(first, "First removal of existing element must return true");
//             assertFalse(stringSet.contains("theta"), "Element should no longer be present after first removal");
//             // second removal
//             boolean second = stringSet.remove("theta");
//             assertFalse(second, "Second removal of the same element must return false");
//         }

//         @Test
//         void removeFromNeverPopulatedSetReturnsFalse() {
//             // pre‑condition: set is empty
//             assertTrue(stringSet.isEmpty());
//             // act
//             boolean result = stringSet.remove("delta");
//             // assert
//             assertFalse(result, "Removing from an empty set must return false");
//         }

//         @Test
//         void removeLongFromNumberSetReturnsFalseWithoutException() {
//             // pre‑condition
//             numberSet.add(10);
//             assertTrue(numberSet.contains(10));
//             // act
//             boolean result = numberSet.remove(10L);
//             // assert
//             assertFalse(result, "Removing a Long that is not equal to stored Integer must return false");
//             assertTrue(numberSet.contains(10), "Original Integer must still be present");
//         }

//         @Test
//         void removeDistinctStringInstanceWithSameContentReturnsTrue() {
//             // pre‑condition
//             stringSet.add("epsilon");
//             // distinct instance
//             String distinct = new String("epsilon");
//             // act
//             boolean result = stringSet.remove(distinct);
//             // assert
//             assertTrue(result, "Removal should succeed based on equals semantics, not identity");
//             assertFalse(stringSet.contains("epsilon"));
//         }
    }

    /**
     * Group: ConcurrentSet.remove(Object) – additional exception scenarios
     */
//     @Nested
    class ExceptionScenarios {

//         @Test
//         void removeDoubleFromIntegerSetThrowsClassCastException() {
//             ConcurrentSet<Integer> intStringSet = new ConcurrentSet<>();
//             intStringSet.add(1);
//             assertThrows(ClassCastException.class, () -> intStringSet.remove(3.14), "Removing a Double from ConcurrentSet<Integer> must throw ClassCastException");
//         }

//         @Test
//         void removeObjectFromStringSetThrowsClassCastException() {
//             assertThrows(ClassCastException.class, () -> stringSet.remove(new Object()), "Removing a generic Object from ConcurrentSet<String> must throw ClassCastException");
//         }

//         @Test
//         void removeListFromSetOfSetsThrowsClassCastException() {
//             // Declared as ConcurrentSet<Set<String>>
//             setSet.add(new HashSet<>(Arrays.asList("a")));
//             List<String> list = Arrays.asList("a", "b");
//             assertThrows(ClassCastException.class, () -> setSet.remove(list), "Removing a List from ConcurrentSet<Set<String>> must throw ClassCastException");
//         }

//         @Test
//         void removeIntArrayFromStringSetThrowsClassCastException() {
//             int[] array = new int[] { 1, 2, 3 };
//             assertThrows(ClassCastException.class, () -> stringSet.remove(array), "Removing an int[] from ConcurrentSet<String> must throw ClassCastException");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
        numberSet = new ConcurrentSet<>();
        listSet = new ConcurrentSet<>();
        setSet = new ConcurrentSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets in case a test forgets to do so
        intSet.clear();
        stringSet.clear();
        numberSet.clear();
        listSet.clear();
        setSet.clear();
    }

//     private static Stream<Arguments> provideStringRemoveScenarios() {
//         return Stream.of(Arguments.of("alpha", true), Arguments.of("gamma", false), Arguments.of(null, true));
//     }

    /**
     * Helper methods to translate between external values and internal storage
     */
    private Object toInternal(Object o) {
        return o == null ? NULL_ITEM : o;
    }

    /**
     * Type‑checking logic used by {@link #remove(Object)}
     */
    private void verifyRemovalType(Object o) {
        if (o == null || set.isEmpty())
            // null removal is always allowed; empty set → nothing to check
            return;
        // Find a non‑sentinel element to infer the set’s element type
        Object sample = null;
        for (Object e : set) {
            if (e != NULL_ITEM) {
                sample = e;
                break;
            }
        }
        // If the set only contains nulls, there is no concrete type to check
        if (sample == null)
            return;
        // Numbers are treated specially – any Number subclass is acceptable
        if (sample instanceof Number && o instanceof Number)
            return;
        // Otherwise the element must be an instance of the sample’s class
        if (!sample.getClass().isInstance(o)) {
            throw new ClassCastException("Attempted to remove an element of type " + o.getClass().getName() + " from a ConcurrentSet holding elements of type " + sample.getClass().getName());
        }
    }

//     public boolean addAll(Iterable<? extends E> iterable) {
//         boolean changed = false;
//         for (E e : iterable) {
//             if (add(e))
//                 changed = true;
//         }
//         return changed;
//     }

    /**
     * Static factory method (optional)
     */
    public static <T> ConcurrentSet<T> newSet() {
        return new ConcurrentSet<>();
    }

//     @Test
//     void removeExistingElementReturnsTrueAndActuallyRemoves() {
//         // given
//         assertTrue(intSet.add(10), "pre‑condition: element must be added successfully");
//         assertTrue(intSet.contains(10), "pre‑condition: set must contain the element before removal");
//         // when
//         boolean removed = intSet.remove(10);
//         // then
//         assertTrue(removed, "remove(Object) should return true when the element exists");
//         assertFalse(intSet.contains(10), "set should no longer contain the removed element");
//         assertTrue(intSet.isEmpty(), "set should be empty after removing the only element");
//     }

//     @Test
//     void removeNonExistingElementReturnsFalseAndLeavesSetUnchanged() {
//         // given
//         intSet.addAll(Arrays.asList(1, 2, 3));
//         int originalSize = intSet.size();
//         // when
//         boolean removed = intSet.remove(99);
//         // then
//         assertFalse(removed, "remove(Object) should return false when the element does not exist");
//         assertEquals(originalSize, intSet.size(), "set size must remain unchanged");
//         assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)), "original elements must still be present");
//     }

//     @Test
//     void removeNullElementWorksWhenNullWasAdded() {
//         // given
//         stringSet.addAll(Arrays.asList("a", null, "b"));
//         assertTrue(stringSet.contains(null), "pre‑condition: null must be present before removal");
//         assertEquals(3, stringSet.size(), "pre‑condition: set size must be 3");
//         // when
//         boolean removed = stringSet.remove(null);
//         // then
//         assertTrue(removed, "remove(Object) should return true when null is present");
//         assertFalse(stringSet.contains(null), "set must no longer contain null after removal");
//         assertEquals(2, stringSet.size(), "size must decrease by one after removing null");
//         assertTrue(stringSet.containsAll(Arrays.asList("a", "b")), "remaining non‑null elements must still be present");
//     }

//     @Test
//     void removeNullElementReturnsFalseWhenNullWasNeverAdded() {
//         // given
//         stringSet.addAll(Arrays.asList("x", "y"));
//         assertFalse(stringSet.contains(null), "pre‑condition: null must not be present");
//         // when
//         boolean removed = stringSet.remove(null);
//         // then
//         assertFalse(removed, "remove(Object) should return false when null is not present");
//         assertEquals(2, stringSet.size(), "size must stay unchanged");
//         assertTrue(stringSet.containsAll(Arrays.asList("x", "y")), "original elements must remain unchanged");
//     }

//     @Test
//     void removeWorksWhenUsedThroughRemoveAll() {
//         // given
//         intSet.addAll(Arrays.asList(1, 2, 3, 4));
//         // 99 is not present
//         Collection<Integer> toRemove = Arrays.asList(2, 4, 99);
//         // when
//         boolean changed = intSet.removeAll(toRemove);
//         // then
//         assertTrue(changed, "removeAll should report modification because at least one element was removed");
//         assertFalse(intSet.contains(2), "element 2 must have been removed");
//         assertFalse(intSet.contains(4), "element 4 must have been removed");
//         assertTrue(intSet.containsAll(Arrays.asList(1, 3)), "remaining elements must be unchanged");
//         assertEquals(2, intSet.size(), "size must reflect the remaining elements");
//     }

//     @ParameterizedTest(name = "{index} => remove({0}) on String set returns {1}")
//     @MethodSource("provideStringRemoveScenarios")
//     void parameterizedStringRemove(Object toRemove, boolean expected) {
//         // Populate the set with known values
//         stringSet.addAll(Arrays.asList("alpha", "beta", null));
//         boolean result = stringSet.remove(toRemove);
//         assertEquals(expected, result);
//     }

//     @SuppressWarnings("unchecked")
//     private E fromInternal(Object o) {
//         return o == NULL_ITEM ? null : (E) o;
//     }

    @Override
    public int size() {
        return set.size();
    }

    @Override
    public boolean isEmpty() {
        return set.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return set.contains(toInternal(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         // Wrap the iterator to translate internal representation back to external values
//         final Iterator<Object> it = set.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return fromInternal(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        Object[] internal = set.toArray();
        Object[] external = new Object[internal.length];
        for (int i = 0; i < internal.length; i++) {
            external[i] = fromInternal(internal[i]);
        }
        return external;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] internal = set.toArray();
        int size = internal.length;
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            result[i] = (T) fromInternal(internal[i]);
        }
        if (result.length > size) {
            result[size] = null;
        }
        return result;
    }

//     @Override
//     public boolean add(E e) {
//         return set.add(toInternal(e));
//     }

    @Override
    public boolean remove(Object o) {
        // First, enforce the expected ClassCastException behaviour
        verifyRemovalType(o);
        // Then perform the actual removal
        return set.remove(toInternal(o));
    }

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
//         boolean changed = false;
//         for (E e : c) {
//             if (add(e))
//                 changed = true;
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         // Convert the collection to its internal representation for comparison
//         Set<Object> internal = new java.util.HashSet<>(c.size());
//         for (Object o : c) {
//             internal.add(toInternal(o));
//         }
//         return set.retainAll(internal);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         // Convert the collection to its internal representation for removal
//         Set<Object> internal = new java.util.HashSet<>(c.size());
//         for (Object o : c) {
//             internal.add(toInternal(o));
//         }
//         return set.removeAll(internal);
//     }

    @Override
    public void clear() {
        set.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        return this.containsAll(other) && other.containsAll(this);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) {
            h += (e == null ? 0 : e.hashCode());
        }
        return h;
    }

    @Override
    public String toString() {
        return set.toString();
    }
}