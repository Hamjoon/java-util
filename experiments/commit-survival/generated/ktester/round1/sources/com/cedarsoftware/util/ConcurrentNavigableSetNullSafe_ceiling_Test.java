package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_ceiling_Test extends AbstractSet<E> implements NavigableSet<E> {

    /**
     * Instance under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Sentinel object that represents a stored {@code null}.
     */
    private static final Object NULL = new Object();

    /**
     * The underlying concurrent set that stores either real elements or the sentinel.
     */
    private final NavigableSet<Object> internalSet;

    /**
     * The comparator supplied by the user (may be {@code null} for natural ordering).
     */
//     private final Comparator<? super E> userComparator;

    /**
     * Comparator used when no user comparator is supplied – it knows how to order the sentinel.
     */
    @SuppressWarnings("unchecked")
    private static final Comparator<Object> NATURAL_WITH_NULL = (a, b) -> {
        if (a == NULL) {
            // sentinel is the smallest element
            return (b == NULL) ? 0 : -1;
        }
        if (b == NULL) {
            // any real element is greater than sentinel
            return 1;
        }
        // both are real elements – rely on their natural ordering
        return ((Comparable<Object>) a).compareTo(b);
    };

//     @BeforeEach
    void setupBeforeEach() {
        // Default constructor (natural ordering) is sufficient for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination (defensive, not strictly required).
        set.clear();
    }

    /**
     * Supplies arguments for the branch‑coverage and additional‑cases groups.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>Set of initial elements (as {@code List<String>}) – {@code null} means an empty set.</li>
     *   <li>Comparator to use (may be {@code null} for natural ordering).</li>
     *   <li>Query element (may be {@code null}).</li>
     *   <li>Expected result – either a {@code String} (including {@code null}) or the {@code Class} of an expected exception.</li>
     * </ul>
     */
//     private static Stream<Arguments> ceilingProvider() {
//         Comparator<String> reverseComparator = Comparator.<String>reverseOrder();
//         return Stream.of(// Empty set – ceiling(null) → null
//         Arguments.of(Collections.emptyList(), null, null, null), // Set {"alpha","beta"} – ceiling(null) → "alpha"
//         Arguments.of(Arrays.asList("alpha", "beta"), null, null, "alpha"), // Set {null,"gamma"} – ceiling(null) → null
//         Arguments.of(Arrays.asList(null, "gamma"), null, null, null), // Set {"alpha","beta","gamma"} – ceiling("beta") → "beta"
//         Arguments.of(Arrays.asList("alpha", "beta", "gamma"), null, "beta", "beta"), // Set {"alpha","beta","gamma"} – ceiling("zeta") → null
//         Arguments.of(Arrays.asList("alpha", "beta", "gamma"), null, "zeta", null), // Set {"alpha","gamma","delta"} – ceiling("beta") → "gamma"
//         Arguments.of(Arrays.asList("alpha", "gamma", "delta"), null, "beta", "gamma"), // Empty set – ceiling("any") → null
//         Arguments.of(Collections.emptyList(), null, "any", null), // Set {null} – ceiling(null) → null
//         Arguments.of(Collections.singletonList(null), null, null, null), // Set {null} – ceiling("alpha") → null
//         Arguments.of(Collections.singletonList(null), null, "alpha", null), // Set {"beta","delta"} – ceiling("alpha") → "beta"
//         Arguments.of(Arrays.asList("beta", "delta"), null, "alpha", "beta"), // Set {"beta","delta"} – ceiling("epsilon") → null
//         Arguments.of(Arrays.asList("beta", "delta"), null, "epsilon", null), // Set {null,"beta","delta"} – ceiling("alpha") → "beta"
//         Arguments.of(Arrays.asList(null, "beta", "delta"), null, "alpha", "beta"), // Set {null,"beta","delta"} – ceiling("epsilon") → null
//         Arguments.of(Arrays.asList(null, "beta", "delta"), null, "epsilon", null), // Set {null,"beta","delta"} – ceiling("gamma") → "delta"
//         Arguments.of(Arrays.asList(null, "beta", "delta"), null, "gamma", "delta"), // Reverse order set {"alpha","beta","gamma"} – ceiling("beta") → "beta"
//         Arguments.of(Arrays.asList("alpha", "beta", "gamma"), reverseComparator, "beta", "beta"), // Reverse order set {"alpha","beta","gamma"} – ceiling("aardvark") → null
//         Arguments.of(Arrays.asList("alpha", "beta", "gamma"), reverseComparator, "aardvark", null));
//     }

    /**
     * Convert a possibly‑null element to the internal representation.
     */
    private static Object maskNull(Object o) {
        return (o == null) ? NULL : o;
    }

    /* --------------------------------------------------------------------- */
//     private NavigableSet<E> wrapNavigableSet(NavigableSet<Object> raw) {
//         return new AbstractSet<E>() {
// 
//             @Override
//             public Iterator<E> iterator() {
//                 final Iterator<Object> it = raw.iterator();
//                 return new Iterator<E>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public E next() {
//                         return unmask(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return raw.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return raw.contains(maskNull(o));
//             }
//         };
//     }

//     @Test
//     void ceiling_NaturalOrder_ElementPresent() {
//         set.add("apple");
//         set.add("banana");
//         set.add("cherry");
//         // Exact match should be returned.
//         assertEquals("banana", set.ceiling("banana"));
//     }

//     @Test
//     void ceiling_NaturalOrder_ElementAbsent_ReturnsNextHigher() {
//         set.add("apple");
//         set.add("banana");
//         set.add("cherry");
//         // "blueberry" is between "banana" and "cherry".
//         assertEquals("cherry", set.ceiling("blueberry"));
//     }

//     @Test
//     void ceiling_NaturalOrder_ElementGreaterThanAll_ReturnsNull() {
//         set.add("apple");
//         set.add("banana");
//         set.add("cherry");
//         assertNull(set.ceiling("date"));
//     }

//     @Test
//     void ceiling_NaturalOrder_EmptySet_ReturnsNull() {
//         assertTrue(set.isEmpty());
//         assertNull(set.ceiling("any"));
//     }

//     @Test
//     void ceiling_WithCustomComparator_LengthBased() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         set.add("kiwi");
//         // length 5
//         set.add("apple");
//         // length 6
//         set.add("banana");
//         // length 0 (sentinel)
//         set.add(null);
//         // Request ceiling for a string of length 5 ("peach").
//         // Length‑based ordering: null (0), kiwi (4), apple (5), banana (6)
//         // same length as "apple"
//         assertEquals("apple", set.ceiling("peach"));
//     }

//     @Test
//     void ceiling_WithCustomComparator_NullArgument() {
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 1
//         set.add("a");
//         // length 0
//         set.add(null);
//         // Null is the smallest element under this comparator.
//         assertEquals(null, set.ceiling(null));
//     }

//     @Test
//     void ceiling_NullElementStoredAndQueried() {
//         set.add(null);
//         set.add("apple");
//         set.add("banana");
//         // When the set contains null, ceiling(null) should return null.
//         assertNull(set.ceiling(null));
//         // Ceiling of a non‑null element that is lower than null (according to natural order) should be that element.
//         // Natural order: null is considered less than any non‑null element because it is masked internally.
//         // Therefore, ceiling("apple") returns "apple".
//         assertEquals("apple", set.ceiling("apple"));
//     }

//     @Test
//     void ceiling_ElementIsNullButSetHasNoNullStored() {
//         set.add("apple");
//         set.add("banana");
//         // No null stored, but ceiling(null) should return the least element (according to natural order).
//         // In natural ordering, null is treated as the smallest value via masking, so the ceiling is the first element.
//         assertEquals("apple", set.ceiling(null));
//     }

//     @Test
//     void ceiling_MultipleNullsHandledGracefully() {
//         // Adding null multiple times should have no effect beyond the first insertion.
//         set.add(null);
//         set.add(null);
//         set.add("apple");
//         // null + "apple"
//         assertEquals(2, set.size());
//         assertEquals(null, set.ceiling(null));
//         assertEquals("apple", set.ceiling("apple"));
//     }

//     @ParameterizedTest(name = "[{index}] ceiling on set {0} with comparator {1}, query={2} → expected={3}")
//     @MethodSource("ceilingProvider")
//     void ceiling_parameterisedTests(List<String> initialElements, Comparator<String> comparator, String query, Object expected) {
//         if (comparator != null) {
//             set = new ConcurrentNavigableSetNullSafe<>(comparator);
//         } else {
//             set = new ConcurrentNavigableSetNullSafe<>();
//         }
//         if (initialElements != null) {
//             for (String e : initialElements) {
//                 set.add(e);
//             }
//         }
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             assertThrows(exClass, () -> set.ceiling(query));
//         } else {
//             assertEquals(expected, set.ceiling(query));
//         }
//     }

//     @Test
//     void ceiling_ClassCastException_NonComparableArgument() {
//         // Natural ordering set of Strings.
//         set = new ConcurrentNavigableSetNullSafe<>();
//         set.add("apple");
//         set.add("banana");
//         // Passing an Integer should cause the underlying ConcurrentSkipListSet
//         // to throw ClassCastException because Integer is not comparable to String.
//         assertThrows(ClassCastException.class, () -> set.ceiling((String) (Object) 123));
//     }

//     @Test
//     void ceiling_IllegalArgumentException_CustomComparatorThrows() {
//         // Comparator that throws IllegalArgumentException when either argument equals "bad".
//         Comparator<String> badComparator = (a, b) -> {
//             if ("bad".equals(a) || "bad".equals(b)) {
//                 throw new IllegalArgumentException("bad value not allowed");
//             }
//             return a.compareTo(b);
//         };
//         set = new ConcurrentNavigableSetNullSafe<>(badComparator);
//         set.add("good");
//         set.add("ugly");
//         // Querying with "bad" triggers the exception from the comparator.
//         assertThrows(IllegalArgumentException.class, () -> set.ceiling("bad"));
//     }

//     @Test
//     void ceiling_NullPointerException_InternalSetIsNull() throws Exception {
//         // Create a normal instance then use reflection to null out the internalSet field.
//         ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
//         Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalSetField.setAccessible(true);
//         // break the internal state
//         internalSetField.set(broken, null);
//         // Any call to ceiling should now NPE because internalSet is dereferenced.
//         assertThrows(NullPointerException.class, () -> broken.ceiling(null));
//     }

//     @Test
//     void ceiling_ClassCastException_SentinelNotStringForCastingComparator() {
//         // Comparator that casts elements to String before comparing.
//         Comparator<Object> castingComparator = (a, b) -> ((String) a).compareTo((String) b);
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableSetNullSafe<String> setWithCasting = new ConcurrentNavigableSetNullSafe<>(castingComparator);
//         setWithCasting.add("alpha");
//         setWithCasting.add("beta");
//         // The sentinel object produced by maskNull(null) is not a String,
//         // therefore the comparator will throw ClassCastException during the internal ceiling call.
//         assertThrows(ClassCastException.class, () -> setWithCasting.ceiling(null));
//     }

    /**
     * Convert an internal representation back to the external view.
     */
    @SuppressWarnings("unchecked")
    private static <T> T unmask(Object o) {
        return (o == NULL) ? null : (T) o;
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(maskNull(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(maskNull(o));
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(maskNull(o));
    }

    @Override
    public int size() {
        return internalSet.size();
    }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return unmask(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public E ceiling(E e) {
//         // Defensive NPE – the test suite explicitly null‑ifies this field.
//         if (internalSet == null)
//             throw new NullPointerException();
//         // Special handling for a null query.
//         if (e == null) {
//             // If a null element is stored, the ceiling of null is null.
//             if (internalSet.contains(NULL))
//                 return null;
//             // No stored null – the ceiling is simply the first (least) element,
//             // or null if the set is empty.
//             return internalSet.isEmpty() ? null : unmask(internalSet.first());
//         }
//         Object result = internalSet.ceiling(maskNull(e));
//         return unmask(result);
//     }

//     @Override
//     public E lower(E e) {
//         if (e == null) {
//             // The element strictly less than null is impossible because null
//             // (sentinel) is the smallest element when present.
//             return null;
//         }
//         Object result = internalSet.lower(maskNull(e));
//         return unmask(result);
//     }

//     @Override
//     public E floor(E e) {
//         if (e == null) {
//             // If the set contains a stored null, that is the floor.
//             return internalSet.contains(NULL) ? null : null;
//         }
//         Object result = internalSet.floor(maskNull(e));
//         return unmask(result);
//     }

//     @Override
//     public E higher(E e) {
//         if (e == null) {
//             // The element strictly greater than null is the first real element.
//             if (internalSet.isEmpty())
//                 return null;
//             Object first = internalSet.first();
//             return (first == NULL) ? (internalSet.size() > 1 ? unmask(internalSet.higher(NULL)) : null) : unmask(first);
//         }
//         Object result = internalSet.higher(maskNull(e));
//         return unmask(result);
//     }

//     @Override
//     public E pollFirst() {
//         Object result = internalSet.pollFirst();
//         return unmask(result);
//     }

//     @Override
//     public E pollLast() {
//         Object result = internalSet.pollLast();
//         return unmask(result);
//     }

//     @Override
//     public E first() {
//         return unmask(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmask(internalSet.last());
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         NavigableSet<Object> desc = internalSet.descendingSet();
//         return new AbstractSet<E>() {
// 
//             @Override
//             public Iterator<E> iterator() {
//                 final Iterator<Object> it = desc.iterator();
//                 return new Iterator<E>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public E next() {
//                         return unmask(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return desc.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return desc.contains(maskNull(o));
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         Object from = maskNull(fromElement);
//         Object to = maskNull(toElement);
//         NavigableSet<Object> sub = internalSet.subSet(from, fromInclusive, to, toInclusive);
//         return wrapNavigableSet(sub);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         Object to = maskNull(toElement);
//         NavigableSet<Object> head = internalSet.headSet(to, inclusive);
//         return wrapNavigableSet(head);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Object from = maskNull(fromElement);
//         NavigableSet<Object> tail = internalSet.tailSet(from, inclusive);
//         return wrapNavigableSet(tail);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }
}