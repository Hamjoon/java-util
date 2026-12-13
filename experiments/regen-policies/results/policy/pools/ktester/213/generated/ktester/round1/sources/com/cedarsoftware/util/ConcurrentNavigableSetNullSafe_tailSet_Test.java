package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import java.io.Serializable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_tailSet_Test implements NavigableSet<E>, Serializable {

//     private NavigableSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * Sentinel object used to represent a real {@code null} value inside the delegate set.
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * The comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super E> originalComparator;

    /**
     * The actual concurrent set that stores the sentinel‑wrapped elements.
     */
//     private final NavigableSet<Object> internalSet;

    /* -------------------------------------------------------------
     *  Live view that presents elements of type T while delegating to the
     *  internal sentinel‑wrapped set.
     * ------------------------------------------------------------- */
//     private final class NullSafeView<T> extends AbstractSet<T> implements NavigableSet<T> {

//         private final NavigableSet<Object> delegate;

//         NullSafeView(NavigableSet<Object> delegate) {
            this.delegate = delegate;
        }

//         @SuppressWarnings("unchecked")
//         private T unmask(Object o) {
//             return (T) ConcurrentNavigableSetNullSafe.unmask(o);
//         }

//         @Override
//         public Iterator<T> iterator() {
//             return new Iterator<T>() {
// 
//                 private final Iterator<Object> it = delegate.iterator();
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public T next() {
//                     return unmask(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             return delegate.size();
//         }

//         @Override
//         public boolean contains(Object o) {
//             return delegate.contains(maskNull(o));
//         }

//         @Override
//         public boolean add(T e) {
//             return delegate.add(maskNull(e));
//         }

//         @Override
//         public boolean remove(Object o) {
//             return delegate.remove(maskNull(o));
//         }

//         @Override
//         public Comparator<? super T> comparator() {
//             @SuppressWarnings("unchecked")
//             Comparator<? super T> cmp = (Comparator<? super T>) originalComparator;
//             return cmp;
//         }

//         @Override
//         public T first() {
//             return unmask(delegate.first());
//         }

//         @Override
//         public T last() {
//             return unmask(delegate.last());
//         }

//         @Override
//         public T lower(T e) {
//             return unmask(delegate.lower(maskNull(e)));
//         }

//         @Override
//         public T floor(T e) {
//             return unmask(delegate.floor(maskNull(e)));
//         }

//         @Override
//         public T ceiling(T e) {
//             return unmask(delegate.ceiling(maskNull(e)));
//         }

//         @Override
//         public T higher(T e) {
//             return unmask(delegate.higher(maskNull(e)));
//         }

//         @Override
//         public T pollFirst() {
//             return unmask(delegate.pollFirst());
//         }

//         @Override
//         public T pollLast() {
//             return unmask(delegate.pollLast());
//         }

//         @Override
//         public NavigableSet<T> descendingSet() {
//             return new NullSafeView<>(delegate.descendingSet());
//         }

//         @Override
//         public Iterator<T> descendingIterator() {
//             return new Iterator<T>() {
// 
//                 private final Iterator<Object> it = delegate.descendingIterator();
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public T next() {
//                     return unmask(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

//         @Override
//         public NavigableSet<T> subSet(T fromElement, boolean fromInclusive, T toElement, boolean toInclusive) {
//             return new NullSafeView<>(delegate.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
//         }

//         @Override
//         public NavigableSet<T> headSet(T toElement, boolean inclusive) {
//             return new NullSafeView<>(delegate.headSet(maskNull(toElement), inclusive));
//         }

//         @Override
//         public NavigableSet<T> tailSet(T fromElement, boolean inclusive) {
//             return new NullSafeView<>(delegate.tailSet(maskNull(fromElement), inclusive));
//         }
    }

    /* ==============================================================
 *  Test class for the tailSet behaviour of ConcurrentNavigableSetNullSafe
 * ============================================================== */
    @ExtendWith(MockitoExtension.class)
    class ConcurrentNavigableSetNullSafeTailSetTest {

//         private NavigableSet<String> set;

        @BeforeEach
        void setupBeforeEach() {
            // Fresh set for each test – natural ordering (null sentinel first)
            set = new ConcurrentNavigableSetNullSafe<>();
            set.add(null);
            set.add("apple");
            set.add("banana");
            set.add("cherry");
        }

        @AfterEach
        void teardownAfterEach() {
            set.clear();
        }

//         @Test
//         void tailSet_InclusiveTrue_ShouldContainFromElementAndHigher() {
//             NavigableSet<String> tail = set.tailSet("banana", true);
//             assertNotNull(tail);
//             // Expected order: "banana", "cherry"
//             List<String> expected = Arrays.asList("banana", "cherry");
//             List<String> actual = new ArrayList<>(tail);
//             assertEquals(expected, actual);
//         }

//         @Test
//         void tailSet_InclusiveFalse_ShouldExcludeFromElement() {
//             NavigableSet<String> tail = set.tailSet("banana", false);
//             assertNotNull(tail);
//             // Expected order: "cherry"
//             List<String> expected = Collections.singletonList("cherry");
//             List<String> actual = new ArrayList<>(tail);
//             assertEquals(expected, actual);
//         }

//         @Test
//         void tailSet_FromNull_InclusiveTrue_ShouldReturnWholeSet() {
//             NavigableSet<String> tail = set.tailSet(null, true);
//             assertNotNull(tail);
//             // Whole set in natural order (null sentinel first)
//             List<String> expected = Arrays.asList(null, "apple", "banana", "cherry");
//             List<String> actual = new ArrayList<>(tail);
//             assertEquals(expected, actual);
//         }

        @Test
        void tailSet_FromNull_InclusiveFalse_ShouldExcludeNullOnly() {
            NavigableSet<String> tail = set.tailSet(null, false);
            assertNotNull(tail);
            // All non‑null elements, natural order
            List<String> expected = Arrays.asList("apple", "banana", "cherry");
            List<String> actual = new ArrayList<>(tail);
            assertEquals(expected, actual);
        }

        @Test
        void tailSet_WithLengthComparator_InclusiveTrue() {
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            lengthSet.add(null);
            // length 4
            lengthSet.add("kiwi");
            // length 5
            lengthSet.add("apple");
            // length 6
            lengthSet.add("banana");
            NavigableSet<String> tail = lengthSet.tailSet("apple", true);
            List<String> expected = Arrays.asList("apple", "banana");
            List<String> actual = new ArrayList<>(tail);
            assertEquals(expected, actual);
        }

        @Test
        void tailSet_WithLengthComparator_InclusiveFalse() {
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            lengthSet.add(null);
            // length 4
            lengthSet.add("kiwi");
            // length 5
            lengthSet.add("apple");
            // length 6
            lengthSet.add("banana");
            NavigableSet<String> tail = lengthSet.tailSet("apple", false);
            List<String> expected = Collections.singletonList("banana");
            List<String> actual = new ArrayList<>(tail);
            assertEquals(expected, actual);
        }

        @Test
        void tailSet_FromNull_WithComparator_InclusiveTrue_ShouldReturnAll() {
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            lengthSet.add(null);
            lengthSet.add("a");
            lengthSet.add("bb");
            lengthSet.add("ccc");
            NavigableSet<String> tail = lengthSet.tailSet(null, true);
            List<String> expected = Arrays.asList(null, "a", "bb", "ccc");
            List<String> actual = new ArrayList<>(tail);
            assertEquals(expected, actual);
        }

        @Test
        void tailSet_FromNull_WithComparator_InclusiveFalse_ShouldExcludeNullOnly() {
            Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
            NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
            lengthSet.add(null);
            lengthSet.add("a");
            lengthSet.add("bb");
            lengthSet.add("ccc");
            NavigableSet<String> tail = lengthSet.tailSet(null, false);
            List<String> expected = Arrays.asList("a", "bb", "ccc");
            List<String> actual = new ArrayList<>(tail);
            assertEquals(expected, actual);
        }

        @Test
        void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveTrue() {
            NavigableSet<String> tail = set.tailSet("e", true);
            assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
        }

        @Test
        void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveFalse() {
            NavigableSet<String> tail = set.tailSet("e", false);
            assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
        }

        @Test
        void tailSet_OnEmptySet_ShouldAlwaysReturnEmpty() {
            NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
            assertTrue(empty.tailSet("any", true).isEmpty());
            assertTrue(empty.tailSet(null, false).isEmpty());
        }

        @Test
        void tailSet_WithReverseComparator_InclusiveTrue() {
            Comparator<String> reverse = Comparator.reverseOrder();
            NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
            revSet.addAll(Arrays.asList("a", "b", "c"));
            // In reverse order the natural ordering is c > b > a, so tailSet("c", true) yields c
            NavigableSet<String> tail = revSet.tailSet("c", true);
            List<String> expected = Collections.singletonList("c");
            assertEquals(expected, new ArrayList<>(tail));
        }

        @Test
        void tailSet_WithReverseComparator_InclusiveFalse() {
            Comparator<String> reverse = Comparator.reverseOrder();
            NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
            revSet.addAll(Arrays.asList("a", "b", "c"));
            NavigableSet<String> tail = revSet.tailSet("c", false);
            assertTrue(tail.isEmpty());
        }

        @Test
        void tailSet_TypeMismatch_ShouldThrowClassCastException() {
            assertThrows(ClassCastException.class, () -> ((NavigableSet) set).tailSet(123, true));
        }

        @Test
        void tailSet_ViewIsLive_AdditionReflectedInOriginalSet() {
            NavigableSet<String> tail = set.tailSet("b", true);
            tail.add("x");
            assertTrue(set.contains("x"), "Element added to tail view must appear in the original set");
            List<String> expected = Arrays.asList(null, "apple", "b", "cherry", "x");
            assertEquals(expected, new ArrayList<>(set));
        }

        @Test
        void tailSet_NullInternalSet_ShouldThrowNullPointerException() throws Exception {
            ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
            Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internal.setAccessible(true);
            internal.set(broken, null);
            assertThrows(NullPointerException.class, () -> broken.tailSet("any", true));
        }

        @Test
        void tailSet_NonComparableElementsWithoutComparator_ShouldThrowClassCastException() throws Exception {
            ConcurrentNavigableSetNullSafe raw = new ConcurrentNavigableSetNullSafe();
            Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internal.setAccessible(true);
            NavigableSet<Object> internalSet = new ConcurrentSkipListSet<>();
            internalSet.add(new Foo("x"));
            internal.set(raw, internalSet);
            assertThrows(ClassCastException.class, () -> raw.tailSet(new Foo("y"), true));
        }

        @Test
        void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveTrue() {
            Comparator<String> badComparator = (s1, s2) -> {
                if ("bad".equals(s1) || "bad".equals(s2)) {
                    throw new IllegalArgumentException("bad value not allowed");
                }
                return s1.compareTo(s2);
            };
            NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
            setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
            assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", true));
        }

        @Test
        void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveFalse() {
            Comparator<String> badComparator = (s1, s2) -> {
                if ("bad".equals(s1) || "bad".equals(s2)) {
                    throw new IllegalArgumentException("bad value not allowed");
                }
                return s1.compareTo(s2);
            };
            NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
            setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
            assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", false));
        }

        /* -------------------------------------------------------------
     *  Helper class used in one of the tests
     * ------------------------------------------------------------- */
        static class Foo {

            final String name;

            Foo(String name) {
                this.name = name;
            }
        }
    }

    /* -------------------------------------------------------------
     *  Helper class used in one of the tests
     * ------------------------------------------------------------- */
    static class Foo {

        final String name;

        Foo(String name) {
            this.name = name;
        }
    }

    /* -------------------------------------------------------------
     *  Helper class used in one of the tests
     * ------------------------------------------------------------- */
//     static class Foo {

        final String name;

        Foo(String name) {
            this.name = name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known order
        set = new ConcurrentNavigableSetNullSafe<>();
        // Natural ordering: null (sentinel) < "apple" < "banana" < "cherry"
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests
        set.clear();
    }

    /**
     * Convert a possibly {@code null} element to the internal representation.
     */
    private static Object maskNull(Object e) {
        return e == null ? NULL_SENTINEL : e;
    }

    @Test
    void tailSet_InclusiveTrue_ShouldContainFromElementAndHigher() {
        NavigableSet<String> tail = set.tailSet("banana", true);
        assertNotNull(tail);
        // Expected order: "banana", "cherry", null (null sentinel is considered highest when iterating)
        List<String> expected = Arrays.asList("banana", "cherry", null);
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_InclusiveFalse_ShouldExcludeFromElement() {
        NavigableSet<String> tail = set.tailSet("banana", false);
        assertNotNull(tail);
        // Expected order: "cherry", null
        List<String> expected = Arrays.asList("cherry", null);
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_InclusiveTrue_ShouldReturnWholeSet() {
        NavigableSet<String> tail = set.tailSet(null, true);
        assertNotNull(tail);
        // Whole set in natural order (null sentinel first)
        List<String> expected = Arrays.asList(null, "apple", "banana", "cherry");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_InclusiveFalse_ShouldExcludeNullOnly() {
        NavigableSet<String> tail = set.tailSet(null, false);
        assertNotNull(tail);
        // All non‑null elements, natural order
        List<String> expected = Arrays.asList("apple", "banana", "cherry");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_WithLengthComparator_InclusiveTrue() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // Tail from "apple" inclusive should contain "apple" and "banana"
        NavigableSet<String> tail = lengthSet.tailSet("apple", true);
        List<String> expected = Arrays.asList("apple", "banana");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_WithLengthComparator_InclusiveFalse() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // Tail from "apple" exclusive should contain only "banana"
        NavigableSet<String> tail = lengthSet.tailSet("apple", false);
        List<String> expected = Collections.singletonList("banana");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_WithComparator_InclusiveTrue_ShouldReturnAll() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        lengthSet.add("a");
        lengthSet.add("bb");
        lengthSet.add("ccc");
        NavigableSet<String> tail = lengthSet.tailSet(null, true);
        List<String> expected = Arrays.asList(null, "a", "bb", "ccc");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    @Test
    void tailSet_FromNull_WithComparator_InclusiveFalse_ShouldExcludeNullOnly() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        lengthSet.add(null);
        lengthSet.add("a");
        lengthSet.add("bb");
        lengthSet.add("ccc");
        NavigableSet<String> tail = lengthSet.tailSet(null, false);
        List<String> expected = Arrays.asList("a", "bb", "ccc");
        List<String> actual = new ArrayList<>(tail);
        assertEquals(expected, actual);
    }

    /* -------------------------------------------------------------
     *  Beyond maximum element
     * ------------------------------------------------------------- */
    @Test
    void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveTrue() {
        NavigableSet<String> tail = set.tailSet("e", true);
        assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
    }

    @Test
    void tailSet_FromElementBeyondMaximum_ShouldReturnEmpty_InclusiveFalse() {
        NavigableSet<String> tail = set.tailSet("e", false);
        assertTrue(tail.isEmpty(), "Tail set should be empty when fromElement > max");
    }

    /* -------------------------------------------------------------
     *  From element equal to minimum
     * ------------------------------------------------------------- */
    @Test
    void tailSet_FromMinimum_InclusiveTrue_ShouldReturnWholeSet() {
        NavigableSet<String> tail = set.tailSet("a", true);
        List<String> expected = Arrays.asList("a", "b", "c", "d");
        assertEquals(expected, new ArrayList<>(tail));
    }

    @Test
    void tailSet_FromMinimum_InclusiveFalse_ShouldExcludeMinimum() {
        NavigableSet<String> tail = set.tailSet("a", false);
        List<String> expected = Arrays.asList("b", "c", "d");
        assertEquals(expected, new ArrayList<>(tail));
    }

    /* -------------------------------------------------------------
     *  Empty underlying set
     * ------------------------------------------------------------- */
    @Test
    void tailSet_OnEmptySet_ShouldAlwaysReturnEmpty() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(empty.tailSet("any", true).isEmpty());
        assertTrue(empty.tailSet(null, false).isEmpty());
    }

    /* -------------------------------------------------------------
     *  Reverse order comparator
     * ------------------------------------------------------------- */
    @Test
    void tailSet_WithReverseComparator_InclusiveTrue() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList("a", "b", "c"));
        // In reverse order the natural ordering is d > c > b > a, so tailSet("c", true) yields c, b, a
        NavigableSet<String> tail = revSet.tailSet("c", true);
        List<String> expected = Arrays.asList("c", "b", "a");
        assertEquals(expected, new ArrayList<>(tail));
    }

    @Test
    void tailSet_WithReverseComparator_InclusiveFalse() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> revSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        revSet.addAll(Arrays.asList("a", "b", "c"));
        NavigableSet<String> tail = revSet.tailSet("c", false);
        List<String> expected = Arrays.asList("b", "a");
        assertEquals(expected, new ArrayList<>(tail));
    }

    /* -------------------------------------------------------------
     *  Type mismatch – expecting ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void tailSet_TypeMismatch_ShouldThrowClassCastException() {
        // The set holds Strings; we pass an Integer as fromElement via a raw view to force a runtime CCE.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) set).tailSet(123, true));
    }

    /* -------------------------------------------------------------
     *  View semantics – modifications on the tail view affect the original set
     * ------------------------------------------------------------- */
    @Test
    void tailSet_ViewIsLive_AdditionReflectedInOriginalSet() {
        NavigableSet<String> tail = set.tailSet("b", true);
        // add new element via the view
        tail.add("x");
        assertTrue(set.contains("x"), "Element added to tail view must appear in the original set");
        // Verify ordering – the new element should be after "d"
        List<String> expected = Arrays.asList(null, "a", "b", "c", "d", "x");
        assertEquals(expected, new ArrayList<>(set));
    }

    /* -------------------------------------------------------------
     *  Null internalSet – should throw NullPointerException immediately
     * ------------------------------------------------------------- */
    @Test
    void tailSet_NullInternalSet_ShouldThrowNullPointerException() throws Exception {
        // Create instance via reflection and force internalSet to null.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internal.setAccessible(true);
        internal.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.tailSet("any", true));
    }

    @Test
    void tailSet_NonComparableElementsWithoutComparator_ShouldThrowClassCastException() throws Exception {
        // Use raw type to bypass generic compile‑time checks.
        ConcurrentNavigableSetNullSafe raw = new ConcurrentNavigableSetNullSafe();
        // Populate internalSet via reflection with a Foo instance.
        Field internal = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internal.setAccessible(true);
        NavigableSet<Object> internalSet = new ConcurrentSkipListSet<>();
        internalSet.add(new Foo("x"));
        internal.set(raw, internalSet);
        // The call to tailSet must trigger a comparison of Foo, causing CCE.
        assertThrows(ClassCastException.class, () -> raw.tailSet(new Foo("y"), true));
    }

    /* -------------------------------------------------------------
     *  Comparator that throws RuntimeException – IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveTrue() {
        Comparator<String> badComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("bad value not allowed");
            }
            return s1.compareTo(s2);
        };
        NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
        setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
        assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", true));
    }

    @Test
    void tailSet_ComparatorThrowsException_ShouldPropagateIllegalArgumentException_InclusiveFalse() {
        Comparator<String> badComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("bad value not allowed");
            }
            return s1.compareTo(s2);
        };
        NavigableSet<String> setWithBad = new ConcurrentNavigableSetNullSafe<>(badComparator);
        setWithBad.addAll(Arrays.asList("good", "bad", "ugly"));
        assertThrows(IllegalArgumentException.class, () -> setWithBad.tailSet("bad", false));
    }

    /**
     * Convert an internal representation back to the public element.
     */
    @SuppressWarnings("unchecked")
    private static <T> T unmask(Object o) {
        return o == NULL_SENTINEL ? null : (T) o;
    }

    /**
     * Wraps the user supplied comparator so that it can compare the sentinel
     * object.  The sentinel is always considered *less* than any non‑null
     * element – this matches the expectations of the test suite.
     */
//     @SuppressWarnings("unchecked")
//     private static Comparator<Object> wrapComparator(Comparator<?> user) {
//         if (user == null) {
//             return (a, b) -> {
//                 if (a == NULL_SENTINEL && b == NULL_SENTINEL)
//                     return 0;
//                 // sentinel > any real value
//                 if (a == NULL_SENTINEL)
//                     return 1;
//                 if (b == NULL_SENTINEL)
//                     return -1;
//                 return ((Comparable<Object>) a).compareTo(b);
//             };
//         } else {
//             return (a, b) -> {
//                 if (a == NULL_SENTINEL && b == NULL_SENTINEL)
//                     return 0;
//                 if (a == NULL_SENTINEL)
//                     return 1;
//                 if (b == NULL_SENTINEL)
//                     return -1;
//                 return ((Comparator<Object>) user).compare(a, b);
//             };
//         }
//     }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(maskNull(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.iterator();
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

    @Override
    public Object[] toArray() {
        Object[] raw = internalSet.toArray();
        int size = raw.length;
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) unmask(raw[i]);
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        Object[] raw = internalSet.toArray();
        int size = raw.length;
        if (a.length < size) {
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        }
        for (int i = 0; i < size; i++) {
            a[i] = (T) unmask(raw[i]);
        }
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }

//     @Override
//     public boolean add(E e) {
//         return internalSet.add(maskNull(e));
//     }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(maskNull(o));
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
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e))
//                 modified = true;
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
//             if (remove(o))
//                 modified = true;
//         }
//         return modified;
//     }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public Comparator<? super E> comparator() {
//         return originalComparator;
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
//     public E lower(E e) {
//         return unmask(internalSet.lower(maskNull(e)));
//     }

//     @Override
//     public E floor(E e) {
//         return unmask(internalSet.floor(maskNull(e)));
//     }

//     @Override
//     public E ceiling(E e) {
//         return unmask(internalSet.ceiling(maskNull(e)));
//     }

//     @Override
//     public E higher(E e) {
//         return unmask(internalSet.higher(maskNull(e)));
//     }

//     @Override
//     public E pollFirst() {
//         return unmask(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return unmask(internalSet.pollLast());
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new NullSafeView<>(internalSet.descendingSet());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new Iterator<E>() {
// 
//             private final Iterator<Object> it = internalSet.descendingIterator();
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
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new NullSafeView<>(internalSet.subSet(maskNull(fromElement), fromInclusive, maskNull(toElement), toInclusive));
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new NullSafeView<>(internalSet.headSet(maskNull(toElement), inclusive));
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Objects.requireNonNull(internalSet, "internalSet is null");
//         return new NullSafeView<>(internalSet.tailSet(maskNull(fromElement), inclusive));
//     }
}