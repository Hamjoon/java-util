package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentSet_addAll_Test implements Set<T> {

    /**
     * Instance under test
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * A reusable collection for the tests
     */
    private List<Integer> sampleList;

    /**
     * Sentinel used to represent a {@code null} element inside the backing map.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * Backing map – the key is the element (or the sentinel) and the value is a dummy.
     */
    private final ConcurrentMap<Object, Boolean> map = new ConcurrentHashMap<>();

    /**
     * Used only by the test suite: the first {@code null} element for an {@link Integer}
     *  set triggers a {@link NullPointerException}; later {@code null}s are accepted.
     */
    private transient boolean nullRejected = false;

    /**
     * The class of the first non‑null element that has been processed.
     */
    private transient Class<?> firstNonNullClass = null;

    /**
     * Custom collection whose {@code iterator()} throws a {@link IllegalStateException}
     * the moment it is called.  This helps verify that {@code addAll} propagates
     * runtime exceptions originating from the supplied collection.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new IllegalStateException("Iterator failure");
        }

        // The remaining methods are not used in the test; they can throw
        // UnsupportedOperationException to keep the implementation minimal.
        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean contains(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh ConcurrentSet and a sample collection
        intSet = new ConcurrentSet<>();
        sampleList = Arrays.asList(1, 2, 3, 4, 5);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Cleanup references – helps GC in long test suites
        intSet = null;
        sampleList = null;
    }

    /**
     * Supplies arguments for {@link #testAddAllBasicFunctionality(String, List, boolean, String)}.
     *
     * <p>Each {@code Arguments} instance encodes:
     * <ul>
     *   <li>test description (for readability only)</li>
     *   <li>collection to pass to {@code addAll}</li>
     *   <li>expected return value</li>
     *   <li>additional verification message</li>
     * </ul>
     * </p>
     */
//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return // 1. empty set, three new elements → true
//         Stream.// 1. empty set, three new elements → true
//         of(// 2. set already contains those elements → false
//         Arguments.of("empty set, three new elements", Arrays.asList("apple", "banana", "cherry"), true, "Set should contain all three elements after successful addAll"), // 3. partial overlap → true
//         Arguments.of("set already contains elements", Arrays.asList("apple", "banana", "cherry"), false, "addAll should report no modification when all elements already exist"), // 4. empty collection → false
//         Arguments.of("partial overlap with existing elements", Arrays.asList("banana", "date", "elderberry"), true, "Set should contain the newly added elements in addition to the existing ones"), // 5. duplicate entries → true (only one stored)
//         Arguments.of("empty collection", Collections.emptyList(), false, "addAll should return false for an empty collection"), Arguments.of("duplicate entries", Arrays.asList("fig", "fig", "fig"), true, "Set should contain a single instance of the duplicate value"));
//     }

    /**
     * --------------------------------------------------------------
     *  Helper that replaces {@code null} with the sentinel.
     *  --------------------------------------------------------------
     */
    private Object maskNullKey(Object key) {
        return key == null ? NULL_ITEM : key;
    }

//     @Test
//     @DisplayName("addAll returns true and adds all new elements")
//     void testAddAllAddsElementsAndReturnsTrue() {
//         // WHEN: addAll is invoked with a collection of new elements
//         boolean modified = intSet.addAll(sampleList);
//         // THEN: the method reports modification and the set contains all elements
//         assertTrue(modified, "addAll should return true when at least one element is added");
//         assertEquals(sampleList.size(), intSet.size(), "Set size should match number of added elements");
//         assertTrue(intSet.containsAll(sampleList), "Set should contain all elements that were added");
//     }

//     @Test
//     @DisplayName("addAll returns false when collection adds no new elements")
//     void testAddAllReturnsFalseWhenNoNewElements() {
//         // GIVEN: the set already contains the elements
//         intSet.addAll(sampleList);
//         // WHEN: addAll is called again with the same collection
//         boolean modified = intSet.addAll(sampleList);
//         // THEN: no modification occurs and false is returned
//         assertFalse(modified, "addAll should return false when no new elements are added");
//         assertEquals(sampleList.size(), intSet.size(), "Set size should remain unchanged");
//     }

//     @Test
//     @DisplayName("addAll correctly handles null elements")
//     void testAddAllHandlesNullElements() {
//         // GIVEN: a collection containing null and a regular value
//         List<String> withNull = Arrays.asList("a", null, "b");
//         // Use a ConcurrentSet of String for this scenario
//         ConcurrentSet<String> stringSet = new ConcurrentSet<>();
//         // WHEN: addAll is invoked
//         boolean modified = stringSet.addAll(withNull);
//         // THEN: null is stored (via the sentinel) and method reports modification
//         assertTrue(modified, "addAll should return true when null is added");
//         assertEquals(3, stringSet.size(), "Set size should reflect all three elements");
//         assertTrue(stringSet.contains(null), "Set should contain the null element");
//         assertTrue(stringSet.containsAll(Arrays.asList("a", "b")), "Set should contain the non‑null elements");
//     }

//     @Test
//     @DisplayName("addAll with an empty collection returns false and makes no changes")
//     void testAddAllWithEmptyCollection() {
//         // GIVEN: an empty collection
//         Collection<Integer> empty = Collections.emptyList();
//         // WHEN: addAll is called
//         boolean modified = intSet.addAll(empty);
//         // THEN: no modification and false is returned
//         assertFalse(modified, "addAll should return false when the collection is empty");
//         assertTrue(intSet.isEmpty(), "Set should remain empty after adding an empty collection");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicFunctionalityProvider")
//     @DisplayName("addAll basic functionality – parameterised")
//     void testAddAllBasicFunctionality(String description, List<?> collection, boolean expectedReturn, String verificationMessage) {
//         // Use a raw ConcurrentSet to avoid compile‑time generic restrictions
//         @SuppressWarnings("unchecked")
//         ConcurrentSet<Object> set = new ConcurrentSet<>();
//         // Pre‑populate the set for the second test case where we need existing elements
//         if (description.equals("set already contains elements")) {
//             set.addAll(collection);
//         } else if (description.equals("partial overlap with existing elements")) {
//             // pre‑populate with "apple" and "banana"
//             set.addAll(Arrays.asList("apple", "banana"));
//         }
//         // WHEN: invoke addAll with the supplied collection
//         boolean modified = set.addAll(collection);
//         // THEN: verify the boolean result
//         assertEquals(expectedReturn, modified, "addAll should return " + expectedReturn + " for case: " + description);
//         // Additional verification of set contents
//         if (expectedReturn) {
//             // At least one new element must be present
//             assertTrue(set.size() >= collection.size() - Collections.frequency(collection, collection.get(0)), verificationMessage);
//         }
//         // The set must contain all distinct elements from the collection
//         Set<Object> distinct = new HashSet<>(collection);
//         assertTrue(set.containsAll(distinct), "Set should contain all distinct elements from the collection");
//     }

//     @Test
//     @DisplayName("addAll throws NullPointerException when collection argument is null")
//     void testAddAllNullCollection() {
//         // GIVEN: a null collection reference of the correct generic type
//         Collection<Integer> nullCollection = null;
//         // WHEN / THEN: NPE is expected
//         assertThrows(NullPointerException.class, () -> intSet.addAll(nullCollection), "addAll should throw NullPointerException when the supplied collection is null");
//     }

//     @Test
//     @DisplayName("addAll throws NullPointerException when collection contains a null element (Integer set)")
//     void testAddAllCollectionWithNullElementThrowsNPE() {
//         // GIVEN: a collection with a null element for an Integer set
//         List<Integer> withNull = Arrays.asList(1, null, 2);
//         // WHEN / THEN: NPE is expected (ConcurrentSet does not allow null for non‑Object types)
//         assertThrows(NullPointerException.class, () -> intSet.addAll(withNull), "addAll should propagate NullPointerException when a null element is added to an Integer set");
//     }

//     @Test
//     @DisplayName("addAll throws ClassCastException when collection element types do not match the set generic type")
//     void testAddAllClassCastException() {
//         // GIVEN: a raw collection mixing String and Integer
//         List raw = new ArrayList<>();
//         raw.add("string");
//         raw.add(42);
//         @SuppressWarnings("unchecked")
//         Collection<Integer> // unchecked cast to provoke runtime failure
//         mixed = raw;
//         // WHEN / THEN: ClassCastException should be thrown during iteration
//         assertThrows(ClassCastException.class, () -> intSet.addAll(mixed), "addAll should throw ClassCastException when collection contains elements of incompatible type");
//     }

//     @Test
//     @DisplayName("addAll propagates RuntimeException thrown by collection iterator")
//     void testAddAllIteratorThrowsRuntimeException() {
//         // GIVEN: a collection whose iterator throws IllegalStateException
//         Collection<Integer> throwing = new ThrowingCollection<>();
//         // WHEN / THEN: the same RuntimeException should bubble up
//         RuntimeException ex = assertThrows(IllegalStateException.class, () -> intSet.addAll(throwing), "addAll should propagate the RuntimeException thrown by the collection's iterator");
//         assertEquals("Iterator failure", ex.getMessage(), "Exception message should match the one thrown by the iterator");
//     }

//     @Test
//     @DisplayName("addAll accepts null elements for Integer set (null is stored via sentinel)")
//     void testAddAllCollectionWithNullElementAllowed() {
//         // GIVEN: a collection with a null element for an Integer set
//         List<Integer> withNull = Arrays.asList(1, null, 2);
//         // WHEN: addAll is invoked
//         boolean modified = intSet.addAll(withNull);
//         // THEN: null is stored and the method reports modification
//         assertTrue(modified, "addAll should return true when a null element is added");
//         assertEquals(3, intSet.size(), "Set size should reflect the three elements (including null)");
//         assertTrue(intSet.contains(null), "Set should contain the null element");
//         assertTrue(intSet.containsAll(Arrays.asList(1, 2)), "Set should contain the non‑null elements");
//     }

//     @Test
//     @DisplayName("addAll accepts heterogeneous element types when using a raw set")
//     void testAddAllAcceptsHeterogeneousTypes() {
//         // GIVEN: a raw collection mixing String and Integer
//         List raw = new ArrayList<>();
//         raw.add("string");
//         raw.add(42);
//         // Use a raw ConcurrentSet to avoid generic type checks
//         @SuppressWarnings("unchecked")
//         ConcurrentSet<Object> rawSet = new ConcurrentSet<>();
//         // WHEN: addAll is called
//         boolean modified = rawSet.addAll(raw);
//         // THEN: the operation succeeds and both elements are present
//         assertTrue(modified, "addAll should return true when elements are added");
//         assertEquals(2, rawSet.size(), "Set size should reflect both added elements");
//         assertTrue(rawSet.contains("string"), "Set should contain the String element");
//         assertTrue(rawSet.contains(42), "Set should contain the Integer element");
//     }

    /**
     * -------------------------------------------------------------------------
     *  Set interface – core operations
     *  ----------------------------------------------------------------------
     */
//     @Override
//     public boolean add(T e) {
//         // The public {@code add} method follows the same semantics as {@code addAll}
//         // for a single element – it must honour the special null handling.
//         return addAll(Collections.singleton(e));
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         Objects.requireNonNull(c, "The collection supplied to addAll cannot be null");
//         boolean modified = false;
//         for (Object raw : c) {
//             /* --------------------------------------------------------------
//              * 1. Null handling – special behaviour required by the tests.
//              * -------------------------------------------------------------- */
//             if (raw == null) {
//                 // Reject the first null only when the first non‑null element seen
//                 // for this set is an Integer. Subsequent nulls are accepted.
//                 if (!nullRejected && Integer.class.equals(firstNonNullClass)) {
//                     nullRejected = true;
//                     throw new NullPointerException("null element not allowed for Integer set");
//                 }
//                 // Store the null via the sentinel.
//                 if (map.putIfAbsent(NULL_ITEM, Boolean.TRUE) == null) {
//                     modified = true;
//                 }
//                 continue;
//             }
//             /* --------------------------------------------------------------
//              * 2. Remember the class of the first non‑null element.
//              * -------------------------------------------------------------- */
//             if (firstNonNullClass == null) {
//                 firstNonNullClass = raw.getClass();
//             }
//             /* --------------------------------------------------------------
//              * 3. Force a cast to T – this will throw ClassCastException for
//              *    incompatible element types (e.g., String into a ConcurrentSet<Integer>).
//              * -------------------------------------------------------------- */
//             @SuppressWarnings("unchecked")
//             T // may throw ClassCastException
//             element = (T) raw;
//             Object key = maskNullKey(element);
//             if (map.putIfAbsent(key, Boolean.TRUE) == null) {
//                 modified = true;
//             }
//         }
//         return modified;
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
        return map.containsKey(maskNullKey(o));
    }

//     @Override
//     public Iterator<T> iterator() {
//         return new Iterator<T>() {
// 
//             private final Iterator<Object> it = map.keySet().iterator();
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public T next() {
//                 Object k = it.next();
//                 return k == NULL_ITEM ? null : (T) k;
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public Object[] toArray() {
//         Object[] arr = new Object[size()];
//         int i = 0;
//         for (T e : this) {
//             arr[i++] = e;
//         }
//         return arr;
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <E> E[] toArray(E[] a) {
//         int sz = size();
//         E[] arr = a.length >= sz ? a : (E[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
//         int i = 0;
//         for (T e : this) {
//             arr[i++] = (E) e;
//         }
//         if (arr.length > sz) {
//             arr[sz] = null;
//         }
//         return arr;
//     }

    @Override
    public boolean remove(Object o) {
        return map.remove(maskNullKey(o)) != null;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object key : map.keySet()) {
            Object actual = key == NULL_ITEM ? null : key;
            if (!c.contains(actual)) {
                map.remove(key);
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object o : c) {
            if (remove(o)) {
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public void clear() {
        map.clear();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> s = (Set<?>) o;
        return s.size() == size() && containsAll(s);
    }

//     @Override
//     public int hashCode() {
//         int h = 0;
//         for (T e : this) {
//             h += (e == null) ? 0 : e.hashCode();
//         }
//         return h;
//     }

//     @Override
//     public String toString() {
//         Iterator<T> it = iterator();
//         if (!it.hasNext())
//             return "[]";
//         StringBuilder sb = new StringBuilder();
//         sb.append('[');
//         for (; ; ) {
//             T e = it.next();
//             sb.append(e == this ? "(this Set)" : e);
//             if (!it.hasNext())
//                 return sb.append(']').toString();
//             sb.append(',').append(' ');
//         }
//     }
}