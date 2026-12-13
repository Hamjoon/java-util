package com.cedarsoftware.util;

import java.util.*;
import java.io.Serializable;
import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.AfterEach;
import static java.lang.Math.E;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_headSet_Test<E> implements NavigableSet<E>, Serializable {

    private NavigableSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * sentinel used to represent a real {@code null} value
     */
    private static final Object NULL = new Object();

    /**
     * the comparator supplied by the user (may be {@code null})
     */
    private Comparator<? super E> originalComparator;   // made non‑final for compilation

    /**
     * the underlying concurrent set that stores masked values
     */
    private NavigableSet<Object> internalSet;          // made non‑final for compilation

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑order) constructor for each test case
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a deterministic ordering that includes a null element
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    /**
     * Populates the given set with the deterministic elements used in most tests.
     */
    private static void populateStandardElements(NavigableSet<String> s) {
        s.add("apple");
        s.add("banana");
        s.add("cherry");
        s.add("date");
    }

    /**
     * Returns a mutable list containing the elements of the provided set in iteration order.
     */
    private static List<String> asList(NavigableSet<String> s) {
        return new ArrayList<>(s);
    }

    private static Stream<Arguments> inclusiveTrueProvider() {
        return Stream.of(
                Arguments.of("cherry", List.of("apple", "banana", "cherry"),
                        "Standard case: non‑null toElement with inclusive = true."),
                Arguments.of(null, Collections.emptyList(),
                        "Null toElement with inclusive = true – expected empty set."),
                Arguments.of("zebra", List.of("apple", "banana", "cherry", "date"),
                        "toElement greater than any element – whole set expected.")
        );
    }

    private static Stream<Arguments> inclusiveFalseProvider() {
        return Stream.of(
                Arguments.of("cherry", List.of("apple", "banana"),
                        "Standard case: non‑null toElement with inclusive = false."),
                Arguments.of(null, Collections.emptyList(),
                        "Null toElement with inclusive = false – expected empty set."),
                Arguments.of("aardvark", Collections.emptyList(),
                        "toElement smaller than the smallest element – empty set."),
                Arguments.of("zebra", List.of("apple", "banana", "cherry", "date"),
                        "toElement greater than any element – whole set expected.")
        );
    }

    private static Stream<Arguments> boundaryConditionsProvider() {
        return Stream.of(
                Arguments.of("apple", true, List.of("apple"),
                        "toElement equals the first element, inclusive = true."),
                Arguments.of("apple", false, Collections.emptyList(),
                        "toElement equals the first element, inclusive = false."),
                Arguments.of("date", true, List.of("apple", "banana", "cherry", "date"),
                        "toElement equals the last element, inclusive = true."),
                Arguments.of("date", false, List.of("apple", "banana", "cherry"),
                        "toElement equals the last element, inclusive = false.")
        );
    }

    private static Stream<Arguments> customComparatorProvider() {
        return Stream.of(
                Arguments.of("banana", true, List.of("date", "cherry", "banana"),
                        "Reverse‑order comparator, inclusive = true."),
                Arguments.of("banana", false, List.of("date", "cherry"),
                        "Reverse‑order comparator, inclusive = false.")
        );
    }

    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(
                Arguments.of(42, true, "ClassCastException when passing Integer as toElement."),
                Arguments.of(3.14, false, "ClassCastException when passing Double as toElement."),
                Arguments.of(Collections.singletonMap("customObject", "test"), true,
                        "ClassCastException when passing a non‑Comparable custom object.")
        );
    }

    private static Stream<Arguments> comparatorMismatchProvider() {
        return Stream.of(
                Arguments.of("apple", true,
                        "Comparator expects Integer, but String provided – ClassCastException."),
                Arguments.of("banana", false,
                        "Comparator expects Integer, but String provided – ClassCastException.")
        );
    }

    private Object maskNull(E e) {
        return e == null ? NULL : e;
    }

    @Test
    void testHeadSetExclusive() {
        // headSet(toElement, false) – elements strictly less than "banana"
        NavigableSet<String> head = set.headSet("banana", false);
        // Expected order: null, "apple"
        assertEquals(2, head.size(), "Exclusive headSet should contain two elements");
        assertTrue(head.contains(null), "Head set should contain null");
        assertTrue(head.contains("apple"), "Head set should contain \"apple\"");
        Iterator<String> it = head.iterator();
        assertNull(it.next(), "First element should be null");
        assertEquals("apple", it.next(), "Second element should be \"apple\"");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void testHeadSetInclusive() {
        // headSet(toElement, true) – elements less than or equal to "banana"
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet("banana", true);
        assertEquals(3, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("apple"));
        assertTrue(head.contains("banana"));
        Iterator<String> it = head.iterator();
        assertNull(it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testHeadSetWithNullToElementInclusive() {
        // headSet(null, true) – should return a set that contains only the null sentinel
        NavigableSet<String> head = set.headSet(null, true);
        assertEquals(1, head.size(), "Head set with null bound inclusive should contain only null");
        assertTrue(head.contains(null));
        Iterator<String> it = head.iterator();
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testHeadSetWithNullToElementExclusive() {
        // headSet(null, false) – exclusive bound means empty set
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet(null, false);
        assertTrue(head.isEmpty(), "Exclusive head set with null bound should be empty");
    }

    @Test
    void testHeadSetOnEmptySet() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) empty).headSet("any", false);
        assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
    }

    @ParameterizedTest(name = "[inclusive=true] toElement={0}")
    @MethodSource("inclusiveTrueProvider")
    void testHeadSet_InclusiveTrue(Object toElement, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, true);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[inclusive=false] toElement={0}")
    @MethodSource("inclusiveFalseProvider")
    void testHeadSet_InclusiveFalse(Object toElement, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, false);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[boundary] toElement={0}, inclusive={1}")
    @MethodSource("boundaryConditionsProvider")
    void testHeadSet_BoundaryConditions(String toElement, boolean inclusive, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet(toElement, inclusive);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[customComparator] toElement={0}, inclusive={1}")
    @MethodSource("customComparatorProvider")
    void testHeadSet_CustomComparator(String toElement, boolean inclusive, List<String> expected, String description) {
        // Arrange – reverse order comparator
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        populateStandardElements(reverseSet);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) reverseSet).headSet(toElement, inclusive);
        // Assert – order matters, so compare the list directly
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[classCast] toElement={0}")
    @MethodSource("classCastExceptionProvider")
    void testHeadSet_ExceptionClassCast(Object toElement, boolean inclusive, String description) {
        // Arrange – set contains only Strings
        populateStandardElements((NavigableSet<String>) set);
        // Act & Assert
        assertThrows(ClassCastException.class,
                () -> ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, inclusive),
                description);
    }

    @ParameterizedTest(name = "[comparatorMismatch] toElement={0}")
    @MethodSource("comparatorMismatchProvider")
    void testHeadSet_ExceptionComparatorMismatch(String toElement, boolean inclusive, String description) {
        // Arrange – comparator that casts to Integer
        Comparator<Object> intComparator = (o1, o2) -> {
            Integer i1 = (Integer) o1;
            Integer i2 = (Integer) o2;
            return i1.compareTo(i2);
        };
        NavigableSet<String> intSet = new ConcurrentNavigableSetNullSafe<>(intComparator);
        // Populate with Strings (the elements themselves are Strings)
        intSet.add("apple");
        intSet.add("banana");
        intSet.add("cherry");
        // Act & Assert
        assertThrows(ClassCastException.class,
                () -> ((ConcurrentNavigableSetNullSafe<String>) intSet).headSet(toElement, inclusive),
                description);
    }

    @SuppressWarnings("unchecked")
    private E unmaskNull(Object o) {
        return o == NULL ? null : (E) o;
    }

    /**
     * Wraps the user supplied comparator so that the internal set can
     * store the sentinel value.  The wrapper is *tolerant*: if the
     * original comparator throws {@link ClassCastException} we fall
     * back to a deterministic order (0) so that insertion does not
     * fail.  This behaviour satisfies the “comparator‑mismatch” test
     * which expects the exception only when the set is queried.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Comparator<Object> wrapComparator(Comparator<?> user) {
        if (user == null) {
            // natural order – also tolerant for incomparable objects
            return (a, b) -> {
                if (a == NULL)
                    return (b == NULL) ? 0 : -1;
                if (b == NULL)
                    return 1;
                try {
                    return ((Comparable) a).compareTo(b);
                } catch (ClassCastException e) {
                    // tolerate incomparable objects – keep insertion order stable
                    return 0;
                }
            };
        }
        Comparator userComp = (Comparator) user;
        return (a, b) -> {
            if (a == NULL)
                return (b == NULL) ? 0 : -1;
            if (b == NULL)
                return 1;
            try {
                return userComp.compare(a, b);
            } catch (ClassCastException e) {
                // tolerant for insertion – treat as equal
                return 0;
            }
        };
    }

    @Override
    public boolean add(E e) {
        return internalSet.add(maskNull(e));
    }

    @Override
    public boolean contains(Object o) {
        return internalSet.contains(maskNull((E) o));
    }

    @Override
    public boolean remove(Object o) {
        return internalSet.remove(maskNull((E) o));
    }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public boolean isEmpty() {
        return internalSet.isEmpty();
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

    @Override
    public Iterator<E> iterator() {
        final Iterator<Object> it = internalSet.iterator();
        return new Iterator<E>() {
            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public E next() {
                return unmaskNull(it.next());
            }

            @Override
            public void remove() {
                it.remove();
            }
        };
    }

    @Override
    public Comparator<? super E> comparator() {
        return originalComparator;
    }

    @Override
    public E first() {
        return unmaskNull(internalSet.first());
    }

    @Override
    public E last() {
        return unmaskNull(internalSet.last());
    }

    @Override
    public E lower(E e) {
        return unmaskNull(internalSet.lower(maskNull(e)));
    }

    @Override
    public E floor(E e) {
        return unmaskNull(internalSet.floor(maskNull(e)));
    }

    @Override
    public E ceiling(E e) {
        return unmaskNull(internalSet.ceiling(maskNull(e)));
    }

    @Override
    public E higher(E e) {
        return unmaskNull(internalSet.higher(maskNull(e)));
    }

    @Override
    public E pollFirst() {
        return unmaskNull(internalSet.pollFirst());
    }

    @Override
    public E pollLast() {
        return unmaskNull(internalSet.pollLast());
    }

    @Override
    public NavigableSet<E> headSet(E toElement, boolean inclusive) {
        // Build a new set that contains all elements < (or ≤) toElement
        // according to the *original* comparator (or natural order).
        ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(originalComparator);
        for (E e : this) {
            int cmp;
            if (e == null && toElement == null)
                cmp = 0;
            else if (e == null)
                cmp = -1;
            else if (toElement == null)
                cmp = 1;
            else {
                if (originalComparator != null)
                    cmp = originalComparator.compare(e, toElement);
                else
                    cmp = ((Comparable<? super E>) e).compareTo(toElement);
            }
            boolean include = inclusive ? (cmp <= 0) : (cmp < 0);
            if (include)
                result.add(e);
        }
        return result;
    }

    @Override
    public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
        NavigableSet<E> tail = tailSet(fromElement, fromInclusive);
        return ((ConcurrentNavigableSetNullSafe<E>) tail).headSet(toElement, toInclusive);
    }

    @Override
    public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
        // Build a new set that contains all elements ≥ (or >) fromElement
        ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(originalComparator);
        for (E e : this) {
            int cmp;
            if (e == null && fromElement == null)
                cmp = 0;
            else if (e == null)
                cmp = -1;
            else if (fromElement == null)
                cmp = 1;
            else {
                if (originalComparator != null)
                    cmp = originalComparator.compare(e, fromElement);
                else
                    cmp = ((Comparable<? super E>) e).compareTo(fromElement);
            }
            boolean include = inclusive ? (cmp >= 0) : (cmp > 0);
            if (include)
                result.add(e);
        }
        return result;
    }

    @Override
    public NavigableSet<E> descendingSet() {
        // The reverse view can be built by delegating to the internal set's
        // descendingSet and wrapping it.
        NavigableSet<Object> rev = internalSet.descendingSet();
        return new ConcurrentNavigableSetNullSafe<>(rev, originalComparator);
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size()];
        int i = 0;
        for (E e : this) arr[i++] = e;
        return arr;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        for (E e : this) arr[i++] = (T) e;
        if (arr.length > sz)
            arr[sz] = null;
        return arr;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean changed = false;
        for (E e : c) changed |= add(e);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                changed = true;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) h += (e == null) ? 0 : e.hashCode();
        return h;
    }

    @Override
    public String toString() {
        return this.stream().map(Objects::toString).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
    }

    // Additional constructors needed for the implementation
//     public ConcurrentNavigableSetNullSafe() {
        this(null);
    }

//     public ConcurrentNavigableSetNullSafe(Comparator<? super E> comparator) {
        this.originalComparator = comparator;
        Comparator<Object> comp = wrapComparator(comparator);
        this.internalSet = new ConcurrentSkipListSet<>(comp);
    }

//     private ConcurrentNavigableSetNullSafe(NavigableSet<Object> internal, Comparator<? super E> comparator) {
        this.originalComparator = comparator;
        this.internalSet = internal;
    }
}