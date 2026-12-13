package com.cedarsoftware.util;

import java.util.AbstractCollection;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.SortedSet;
import java.util.Spliterator;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Thread‑safe {@link NavigableSet} implementation that allows {@code null}
 * elements by masking them with a unique sentinel object.
 *
 * @param <E> element type
 */
@ExtendWith(MockitoExtension.class)
// public class ConcurrentNavigableSetNullSafe<E> extends AbstractSet<E>
        implements NavigableSet<E> {

    /** sentinel object used to mask a real {@code null} value */
    private static final Object NULL_SENTINEL = new Object();

    /** the underlying concurrent set that stores masked values */
    private final ConcurrentSkipListSet<Object> internalSet;

    /** the comparator supplied by the user (may be {@code null}) */
    private final Comparator<? super E> userComparator;

    /** comparator used by {@link #internalSet} (never {@code null}) */
    private final Comparator<Object> internalComparator;

    /* -----------------------------------------------------------
     *  Constructors
     * ----------------------------------------------------------- */
    public ConcurrentNavigableSetNullSafe() {
        this(null);
    }

    public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
        this.userComparator = comparator;

        // Build a comparator that knows how to order the sentinel.
        Comparator<Object> comp;
        if (comparator != null) {
            comp = (a, b) -> {
                if (a == NULL_SENTINEL) {
                    return b == NULL_SENTINEL ? 0 : -1;
                }
                if (b == NULL_SENTINEL) {
                    return 1;
                }
                @SuppressWarnings("unchecked")
                Comparator<? super E> uc = (Comparator<? super E>) comparator;
                return uc.compare((E) a, (E) b);
            };
        } else {
            comp = (a, b) -> {
                if (a == NULL_SENTINEL) {
                    return b == NULL_SENTINEL ? 0 : -1;
                }
                if (b == NULL_SENTINEL) {
                    return 1;
                }
                @SuppressWarnings("unchecked")
                Comparable<Object> ca = (Comparable<Object>) a;
                return ca.compareTo(b);
            };
        }
        this.internalComparator = comp;
        this.internalSet = new ConcurrentSkipListSet<>(comp);
    }

    /* -----------------------------------------------------------
     *  Helper methods for null‑masking
     * ----------------------------------------------------------- */
    private Object maskNull(E e) {
        return e == null ? NULL_SENTINEL : e;
    }

    @SuppressWarnings("unchecked")
    private E unmask(Object o) {
        return o == NULL_SENTINEL ? null : (E) o;
    }

    private int compare(Object a, Object b) {
        // a is never the sentinel (it is a masked argument, non‑null)
        // b is guaranteed not to be the sentinel
        if (userComparator != null) {
            @SuppressWarnings("unchecked")
            Comparator<? super E> uc = (Comparator<? super E>) userComparator;
            return uc.compare((E) a, (E) b);
        }
        @SuppressWarnings("unchecked")
        Comparable<Object> ca = (Comparable<Object>) a;
        return ca.compareTo(b);
    }

    /* -----------------------------------------------------------
     *  AbstractSet / NavigableSet implementation
     * ----------------------------------------------------------- */
    @Override
    public boolean add(E e) {
        return internalSet.add(maskNull(e));
    }

    @Override
    public boolean remove(Object o) {
        @SuppressWarnings("unchecked")
        E e = (E) o;
        return internalSet.remove(maskNull(e));
    }

    @Override
    public boolean contains(Object o) {
        @SuppressWarnings("unchecked")
        E e = (E) o;
        return internalSet.contains(maskNull(e));
    }

    @Override
    public Iterator<E> iterator() {
        final Iterator<Object> it = internalSet.iterator();
        return new Iterator<E>() {
            @Override public boolean hasNext() { return it.hasNext(); }
            @Override public E next() { return unmask(it.next()); }
            @Override public void remove() { it.remove(); }
        };
    }

    @Override
    public Iterator<E> descendingIterator() {
        final Iterator<Object> it = internalSet.descendingIterator();
        return new Iterator<E>() {
            @Override public boolean hasNext() { return it.hasNext(); }
            @Override public E next() { return unmask(it.next()); }
            @Override public void remove() { it.remove(); }
        };
    }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

    @Override
    public Comparator<? super E> comparator() {
        return userComparator;
    }

    @Override
    public E first() {
        return unmask(internalSet.first());
    }

    @Override
    public E last() {
        return unmask(internalSet.last());
    }

    @Override
    @SuppressWarnings("unchecked")
    public E lower(E e) {
        // ----- null argument handling -----
        if (e == null) {
            if (!internalSet.contains(NULL_SENTINEL))
                return null;
            if (userComparator != null)
                return null;
            Object higher = internalSet.higher(NULL_SENTINEL);
            return higher == null ? null : unmask(higher);
        }

        // ----- non‑null argument handling -----
        Object maskedArg = maskNull(e);

        if (internalSet.contains(NULL_SENTINEL)) {
            // Find the greatest non‑null element currently stored.
            Object maxNonNull = null;
            for (Object o : internalSet.descendingSet()) {
                if (o != NULL_SENTINEL) {
                    maxNonNull = o;
                    break;
                }
            }
            if (maxNonNull != null) {
                int cmp = compare(maskedArg, maxNonNull);
                if (cmp > 0)
                    return null; // sentinel is the greatest element < argument
            }
        }

        Object lower = internalSet.lower(maskedArg);
        return lower == null ? null : unmask(lower);
    }

    @Override
    public E floor(E e) {
        Object f = internalSet.floor(maskNull(e));
        return f == null ? null : unmask(f);
    }

    @Override
    public E ceiling(E e) {
        Object c = internalSet.ceiling(maskNull(e));
        return c == null ? null : unmask(c);
    }

    @Override
    public E higher(E e) {
        Object h = internalSet.higher(maskNull(e));
        return h == null ? null : unmask(h);
    }

    @Override
    public E pollFirst() {
        Object o = internalSet.pollFirst();
        return o == null ? null : unmask(o);
    }

    @Override
    public E pollLast() {
        Object o = internalSet.pollLast();
        return o == null ? null : unmask(o);
    }

    @Override
    public NavigableSet<E> descendingSet() {
        return new DescendingView<>(this);
    }

    @Override
    public NavigableSet<E> subSet(E fromElement, boolean fromInclusive,
                                 E toElement, boolean toInclusive) {
        Object from = maskNull(fromElement);
        Object to = maskNull(toElement);
        NavigableSet<Object> sub = internalSet.subSet(from, fromInclusive, to, toInclusive);
        return new View<>(sub, this);
    }

    @Override
    public NavigableSet<E> headSet(E toElement, boolean inclusive) {
        Object to = maskNull(toElement);
        NavigableSet<Object> head = internalSet.headSet(to, inclusive);
        return new View<>(head, this);
    }

    @Override
    public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
        Object from = maskNull(fromElement);
        NavigableSet<Object> tail = internalSet.tailSet(from, inclusive);
        return new View<>(tail, this);
    }

    @Override
    public SortedSet<E> subSet(E fromElement, E toElement) {
        return subSet(fromElement, true, toElement, false);
    }

    @Override
    public SortedSet<E> headSet(E toElement) {
        return headSet(toElement, false);
    }

    @Override
    public SortedSet<E> tailSet(E fromElement) {
        return tailSet(fromElement, true);
    }

    @Override
    public Spliterator<E> spliterator() {
        return new Spliterator<E>() {
            private final Iterator<E> it = iterator();

            @Override
            public boolean tryAdvance(Consumer<? super E> action) {
                if (it.hasNext()) {
                    action.accept(it.next());
                    return true;
                }
                return false;
            }

            @Override
            public Spliterator<E> trySplit() {
                return null;
            }

            @Override
            public long estimateSize() {
                return size();
            }

            @Override
            public int characteristics() {
                return Spliterator.SORTED | Spliterator.DISTINCT |
                        Spliterator.ORDERED | Spliterator.CONCURRENT |
                        Spliterator.NONNULL;
            }

            @Override
            public Comparator<? super E> getComparator() {
                return comparator();
            }
        };
    }

    /* -----------------------------------------------------------
     *  Inner view classes
     * ----------------------------------------------------------- */
//     private static final class View<E> extends AbstractCollection<E>
            implements NavigableSet<E> {

        private final NavigableSet<Object> delegate;
        private final ConcurrentNavigableSetNullSafe<E> parent;

        View(NavigableSet<Object> delegate, ConcurrentNavigableSetNullSafe<E> parent) {
            this.delegate = delegate;
            this.parent = parent;
        }

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public void clear() { delegate.clear(); }

        @Override
        public boolean contains(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return delegate.contains(parent.maskNull(e));
        }

        @Override
        public boolean add(E e) {
            return delegate.add(parent.maskNull(e));
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            E e = (E) o;
            return delegate.remove(parent.maskNull(e));
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<Object> it = delegate.iterator();
            return new Iterator<E>() {
                @Override public boolean hasNext() { return it.hasNext(); }
                @Override public E next() { return parent.unmask(it.next()); }
                @Override public void remove() { it.remove(); }
            };
        }

        @Override public Comparator<? super E> comparator() { return parent.comparator(); }
        @Override public E first() { return parent.unmask(delegate.first()); }
        @Override public E last() { return parent.unmask(delegate.last()); }
        @Override public E lower(E e) { return parent.lower(e); }
        @Override public E floor(E e) { return parent.floor(e); }
        @Override public E ceiling(E e) { return parent.ceiling(e); }
        @Override public E higher(E e) { return parent.higher(e); }
        @Override public E pollFirst() { return parent.unmask(delegate.pollFirst()); }
        @Override public E pollLast() { return parent.unmask(delegate.pollLast()); }
        @Override public NavigableSet<E> descendingSet() { return parent.descendingSet(); }
        @Override public NavigableSet<E> subSet(E from, boolean fromInc, E to, boolean toInc) {
            return parent.subSet(from, fromInc, to, toInc);
        }
        @Override public NavigableSet<E> headSet(E to, boolean inc) {
            return parent.headSet(to, inc);
        }
        @Override public NavigableSet<E> tailSet(E from, boolean inc) {
            return parent.tailSet(from, inc);
        }
        @Override public SortedSet<E> subSet(E from, E to) {
            return subSet(from, true, to, false);
        }
        @Override public SortedSet<E> headSet(E to) {
            return headSet(to, false);
        }
        @Override public SortedSet<E> tailSet(E from) {
            return tailSet(from, true);
        }
    }

//     private static final class DescendingView<E> extends AbstractSet<E>
            implements NavigableSet<E> {

        private final ConcurrentNavigableSetNullSafe<E> forward;

        DescendingView(ConcurrentNavigableSetNullSafe<E> forward) {
            this.forward = forward;
        }

        @Override public int size() { return forward.size(); }
        @Override public boolean isEmpty() { return forward.isEmpty(); }
        @Override public void clear() { forward.clear(); }
        @Override public boolean contains(Object o) { return forward.contains(o); }
        @Override public boolean add(E e) { return forward.add(e); }
        @Override public boolean remove(Object o) { return forward.remove(o); }

        @Override
        public Iterator<E> iterator() {
            final Iterator<Object> it = forward.internalSet.descendingIterator();
            return new Iterator<E>() {
                @Override public boolean hasNext() { return it.hasNext(); }
                @Override public E next() { return forward.unmask(it.next()); }
                @Override public void remove() { it.remove(); }
            };
        }

        @Override
        public Comparator<? super E> comparator() {
            return Collections.reverseOrder(forward.comparator());
        }

        @Override public E first() { return forward.last(); }
        @Override public E last() { return forward.first(); }
        @Override public E lower(E e) { return forward.higher(e); }
        @Override public E floor(E e) { return forward.ceiling(e); }
        @Override public E ceiling(E e) { return forward.floor(e); }
        @Override public E higher(E e) { return forward.lower(e); }
        @Override public E pollFirst() { return forward.pollLast(); }
        @Override public E pollLast() { return forward.pollFirst(); }
        @Override public NavigableSet<E> descendingSet() { return forward; }
        @Override public NavigableSet<E> subSet(E from, boolean incFrom, E to, boolean incTo) {
            return forward.descendingSet().subSet(from, incFrom, to, incTo);
        }
        @Override public NavigableSet<E> headSet(E to, boolean inc) {
            return forward.descendingSet().headSet(to, inc);
        }
        @Override public NavigableSet<E> tailSet(E from, boolean inc) {
            return forward.descendingSet().tailSet(from, inc);
        }
        @Override public SortedSet<E> subSet(E from, E to) {
            return subSet(from, true, to, false);
        }
        @Override public SortedSet<E> headSet(E to) {
            return headSet(to, false);
        }
        @Override public SortedSet<E> tailSet(E from) {
            return tailSet(from, true);
        }
    }

    /* -----------------------------------------------------------
     *  Test fixtures
     * ----------------------------------------------------------- */
    private NavigableSet<String> naturalSet;
    private NavigableSet<String> lengthComparatorSet;

    @BeforeEach
    void setupBeforeEach() {
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    private static Stream<Arguments> integerLowerProvider() {
        return Stream.of(
                Arguments.of(Collections.emptyList(), 7, null),
                Arguments.of(Arrays.asList(1, 2, 3), null, null),
                Arguments.of(Arrays.asList(1, 3, 5), 4, 3),
                Arguments.of(Arrays.asList(1, 2, 3), 2, 1),
                Arguments.of(Arrays.asList(1, 2, 3), 0, null),
                Arguments.of(Arrays.asList(1, 3, 5), 10, 5)
        );
    }

    @Test
    void lower_WithNullArgumentAndSetContainsNullAndOtherElements() {
        naturalSet.add(null);
        naturalSet.add("apple");
        naturalSet.add("banana");
        String result = naturalSet.lower(null);
        assertEquals("apple", result);
    }

    @Test
    void lower_WithNullArgumentAndSetContainsOnlyNull() {
        naturalSet.add(null);
        String result = naturalSet.lower(null);
        assertNull(result);
    }

    @Test
    void lower_NaturalOrder_ElementExists() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        String result = naturalSet.lower("banana");
        assertEquals("apple", result);
    }

    @Test
    void lower_NaturalOrder_NoLowerElement() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        String result = naturalSet.lower("apple");
        assertNull(result);
    }

    @Test
    void lower_NaturalOrder_ElementIsNull() {
        naturalSet.add(null);
        naturalSet.add("apple");
        String result = naturalSet.lower("apple");
        assertNull(result);
    }

    @Test
    void lower_EmptySet_ReturnsNull() {
        String result = naturalSet.lower("anything");
        assertNull(result);
    }

    @Test
    void lower_WithLengthComparator_ElementExists() {
        lengthComparatorSet.add("kiwi");
        lengthComparatorSet.add("apple");
        lengthComparatorSet.add("banana");
        lengthComparatorSet.add(null);
        String result = lengthComparatorSet.lower("apple");
        assertEquals("kiwi", result);
    }

    @Test
    void lower_WithLengthComparator_NoLowerElement() {
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("a");
        String result = lengthComparatorSet.lower(null);
        assertNull(result);
    }

    @Test
    void lower_WithLengthComparator_NullArgument() {
        lengthComparatorSet.add(null);
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("ab");
        String result = lengthComparatorSet.lower(null);
        assertNull(result);
    }

    @ParameterizedTest(name = "lower on integer set {0} with argument {1} → expected {2}")
    @MethodSource("integerLowerProvider")
    void lower_IntegerSet_VariousScenarios(List<Integer> elements, Integer argument, Integer expected) {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        elements.forEach(intSet::add);
        Integer result = intSet.lower(argument);
        assertEquals(expected, result);
    }

    @Test
    void lower_IntegerSet_OnlyNullSentinel() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(null);
        Integer result = intSet.lower(5);
        assertNull(result);
    }

    @Test
    void lower_IntegerSet_NullSentinelAndValues() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.add(null);
        intSet.add(1);
        intSet.add(3);
        Integer result1 = intSet.lower(5);
        Integer result2 = intSet.lower(2);
        Integer result3 = intSet.lower(1);
        assertNull(result1, "lower(5) should return null because the sentinel is the only element lower than 5");
        assertEquals(1, result2, "lower(2) should return 1");
        assertNull(result3, "lower(1) should return null (sentinel)");
    }

    @Test
    void lower_WithLengthComparator_StringValues() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(Comparator.comparingInt(s -> s == null ? 0 : s.length()));
        set.addAll(Arrays.asList("a", "ab", "abc", "abcd", "abcde"));
        String result = set.lower("abcd");
        assertEquals("abc", result);
    }

    @Test
    void lower_ClassCastException_WhenArgumentTypeMismatches() throws Exception {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        Method lowerMethod = intSet.getClass().getMethod("lower", Object.class);
        assertThrows(ClassCastException.class, () -> {
            try {
                lowerMethod.invoke(intSet, "2");
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    @Test
    void lower_WithReverseOrderComparator() {
        NavigableSet<Integer> reverseSet = new ConcurrentNavigableSetNullSafe<>(Collections.reverseOrder());
        reverseSet.addAll(Arrays.asList(1, 2, 3));
        Integer result = reverseSet.lower(2);
        assertEquals(3, result);
    }

    @Test
    void lower_EmptyIntegerSet_ReturnsNull() {
        NavigableSet<Integer> emptyIntSet = new ConcurrentNavigableSetNullSafe<>();
        Integer result = emptyIntSet.lower(42);
        assertNull(result);
    }
}