package com.cedarsoftware.util;

import java.util.*;
import java.io.Serializable;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test suite for {@link ConcurrentNavigableSetNullSafe#higher(Object)}.
 * The class also contains a minimal implementation of a null‑safe {@link NavigableSet}
 * used by the tests (the real implementation lives in {@code ConcurrentNavigableSetNullSafe}).
 */
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_higher_Test<E> implements NavigableSet<E>, Serializable {

    /**
     * The set used in the majority of the tests – natural ordering.
     */
    private NavigableSet<String> naturalSet;

    /**
     * A set constructed with a length‑based comparator – used for comparator‑specific tests.
     */
    private NavigableSet<String> lengthComparatorSet;

    private static final long serialVersionUID = 1L;

    /**
     * The underlying concurrent set that stores only non‑null elements.
     */
    private ConcurrentSkipListSet<E> internalSet = new ConcurrentSkipListSet<>();

    /**
     * Flag indicating whether the set currently contains a {@code null} element.
     */
    private volatile boolean hasNull;

    /**
     * Wrapper that forwards all operations to a backing {@link NavigableSet}
     * while sharing the null‑handling state with its originating set.
     */
    private static final class DescendingWrapper<E> implements NavigableSet<E> {

        private final NavigableSet<E> backing;
        private final ConcurrentNavigableSetNullSafe<E> original;

        DescendingWrapper(NavigableSet<E> backing, ConcurrentNavigableSetNullSafe<E> original) {
            this.backing = backing;
            this.original = original;
        }

        @Override public Comparator<? super E> comparator() { return original.comparator(); }
        @Override public E first() { return original.last(); }
        @Override public E last() { return original.first(); }
        @Override public boolean add(E e) { return original.add(e); }
        @Override public boolean addAll(Collection<? extends E> c) { return original.addAll(c); }
        @Override public void clear() { original.clear(); }
        @Override public boolean contains(Object o) { return original.contains(o); }
        @Override public boolean containsAll(Collection<?> c) { return original.containsAll(c); }
        @Override public boolean isEmpty() { return original.isEmpty(); }
        @Override public Iterator<E> iterator() { return original.descendingIterator(); }
        @Override public boolean remove(Object o) { return original.remove(o); }
        @Override public boolean removeAll(Collection<?> c) { return original.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return original.retainAll(c); }
        @Override public int size() { return original.size(); }
        @Override public Object[] toArray() { return original.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return original.toArray(a); }
        @Override public E lower(E e) { return original.lower(e); }
        @Override public E floor(E e) { return original.floor(e); }
        @Override public E ceiling(E e) { return original.ceiling(e); }
        @Override public E higher(E e) { return original.higher(e); }
        @Override public E pollFirst() { return original.pollLast(); }
        @Override public E pollLast() { return original.pollFirst(); }
        @Override public NavigableSet<E> descendingSet() { return original; }
        @Override public Iterator<E> descendingIterator() { return original.iterator(); }
        @Override public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return original.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }
        @Override public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return original.tailSet(toElement, inclusive);
        }
        @Override public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return original.headSet(fromElement, inclusive);
        }
        @Override public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }
        @Override public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }
        @Override public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to guarantee isolation.
        naturalSet = new ConcurrentNavigableSetNullSafe<>();
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        lengthComparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
    }

    @AfterEach
    void teardownAfterEach() {
        naturalSet.clear();
        lengthComparatorSet.clear();
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(
                Arguments.of(new ConcurrentNavigableSetNullSafe<String>(), "any", null),
                Arguments.of(new ConcurrentNavigableSetNullSafe<String>(), null, null)
        );
    }

    @Test
    void higher_NaturalOrder_StandardElements() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add("cherry");
        naturalSet.add(null);
        assertEquals("cherry", naturalSet.higher("banana"));
        assertNull(naturalSet.higher("cherry"));
        assertNull(naturalSet.higher(null));
    }

    @Test
    void higher_NaturalOrder_ElementNotPresent() {
        naturalSet.add("apple");
        naturalSet.add("banana");
        naturalSet.add(null);
        assertEquals("apple", naturalSet.higher("aardvark"));
        assertNull(naturalSet.higher("zoo"));
    }

    @Test
    void higher_NaturalOrder_EmptySet() {
        assertNull(naturalSet.higher("any"));
        assertNull(naturalSet.higher(null));
    }

    @Test
    void higher_LengthComparator_StandardElements() {
        lengthComparatorSet.add("kiwi");
        lengthComparatorSet.add("apple");
        lengthComparatorSet.add("banana");
        lengthComparatorSet.add(null);
        assertEquals("apple", lengthComparatorSet.higher("kiwi"));
        assertNull(lengthComparatorSet.higher("banana"));
        assertEquals("kiwi", lengthComparatorSet.higher(null));
    }

    @Test
    void higher_LengthComparator_ElementNotPresent() {
        lengthComparatorSet.add("a");
        lengthComparatorSet.add("abcd");
        lengthComparatorSet.add(null);
        assertEquals("a", lengthComparatorSet.higher(""));
        assertNull(lengthComparatorSet.higher("zzzzzz"));
    }

    @Test
    void higher_LengthComparator_EmptySet() {
        assertNull(lengthComparatorSet.higher("any"));
        assertNull(lengthComparatorSet.higher(null));
    }

    @Test
    void higher_TypicalNonNullElementWithHigherPresent() {
        naturalSet.addAll(Arrays.asList("a", "b", "c", "d"));
        assertEquals("c", naturalSet.higher("b"));
    }

    @Test
    void higher_TypicalNonNullElementWithNoHigher() {
        naturalSet.addAll(Arrays.asList("a", "b", "c", "d"));
        assertNull(naturalSet.higher("d"));
    }

    @Test
    void higher_NullArgumentWhenSetContainsNullAndOtherElements() {
        naturalSet.add(null);
        naturalSet.add("a");
        naturalSet.add("b");
        assertEquals("a", naturalSet.higher(null));
    }

    @Test
    void higher_NullArgumentWhenSetDoesNotContainNull() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertEquals("a", naturalSet.higher(null));
    }

    @Test
    void higher_ElementNotPresentButHigherExists() {
        naturalSet.addAll(Arrays.asList("a", "c", "d"));
        assertEquals("c", naturalSet.higher("b0"));
    }

    @Test
    void higher_ElementNotPresentAndNoHigher() {
        naturalSet.addAll(Arrays.asList("a", "b", "c"));
        assertNull(naturalSet.higher("z"));
    }

    @Test
    void higher_ReverseComparator_NonNullElement() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.addAll(Arrays.asList("d", "c", "b", "a"));
        assertEquals("a", reverseSet.higher("b"));
    }

    @Test
    void higher_ReverseComparator_NullArgument() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.addAll(Arrays.asList("d", "c", "b", "a"));
        reverseSet.add(null);
        assertEquals("d", reverseSet.higher(null));
    }

    @Test
    void higher_CaseInsensitiveComparator_MixedCase() {
        NavigableSet<String> ciSet = new ConcurrentNavigableSetNullSafe<>(String.CASE_INSENSITIVE_ORDER);
        ciSet.addAll(Arrays.asList("apple", "Banana", "Cherry"));
        assertEquals("Banana", ciSet.higher("apple"));
        assertEquals("Cherry", ciSet.higher("BANANA"));
        assertNull(ciSet.higher("cherry"));
    }

    @Test
    void higher_IntegerSet_NaturalOrder() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 3, 5));
        assertEquals(3, intSet.higher(2));
        assertNull(intSet.higher(5));
        assertEquals(1, intSet.higher(null));
    }

    @Test
    void higher_ClassCastException_NaturalOrder_IntegerArgument() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertThrows(ClassCastException.class,
                () -> ((NavigableSet) naturalSet).higher((Object) 1));
    }

    @Test
    void higher_ClassCastException_NaturalOrder_BooleanArgument() {
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertThrows(ClassCastException.class,
                () -> ((NavigableSet) naturalSet).higher((Object) true));
    }

    @Test
    void higher_ClassCastException_CustomComparator_IntegerArgument() {
        Comparator<String> strictStringComparator = (o1, o2) -> ((String) o1).compareTo((String) o2);
        NavigableSet<String> strictSet = new ConcurrentNavigableSetNullSafe<>(strictStringComparator);
        strictSet.addAll(Arrays.asList("x", "y"));
        assertThrows(ClassCastException.class,
                () -> ((NavigableSet) strictSet).higher((Object) 42));
    }

    @Test
    void higher_ClassCastException_CustomComparator_NullArgument() throws Exception {
        Comparator<String> strictStringComparator = (o1, o2) -> ((String) o1).compareTo((String) o2);
        ConcurrentNavigableSetNullSafe<String> strictSet = new ConcurrentNavigableSetNullSafe<>(strictStringComparator);
        strictSet.addAll(Arrays.asList("x", "y"));
        assertThrows(ClassCastException.class,
                () -> strictSet.higher(null));
    }

    @Test
    void higher_NullPointerException_InternalSetNull_NonNullArgument() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        broken.add("any");
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(broken, null);
        assertThrows(NullPointerException.class,
                () -> broken.higher("any"));
    }

    @Test
    void higher_NullPointerException_InternalSetNull_NullArgument() throws Exception {
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        broken.add("any");
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(broken, null);
        assertThrows(NullPointerException.class,
                () -> broken.higher(null));
    }

    @Test
    void higher_SingleElementSet_NaturalOrder() {
        naturalSet.add("b");
        assertEquals("b", naturalSet.higher("a"));
        assertNull(naturalSet.higher("b"));
        assertNull(naturalSet.higher("c"));
    }

    @Test
    void higher_OnlyNullElementSet() {
        naturalSet.add(null);
        assertNull(naturalSet.higher(null));
        assertNull(naturalSet.higher("a"));
    }

    @Test
    void higher_SetWithNullAndOtherElements_NonNullArgument() {
        naturalSet.add(null);
        naturalSet.addAll(Arrays.asList("a", "b"));
        assertEquals("b", naturalSet.higher("a"));
        assertNull(naturalSet.higher("b"));
    }

    @ParameterizedTest
    @MethodSource("emptySetProvider")
    void higher_EmptySet_ReturnsNull(NavigableSet<String> set, String input, String expected) {
        assertEquals(expected, set.higher(input));
    }

    /* -----------------------------------------------------------------
     * Minimal NavigableSet implementation (used only for compilation).
     * ----------------------------------------------------------------- */

    @Override
    public boolean add(E e) {
        if (e == null) {
            if (hasNull) return false;
            hasNull = true;
            return true;
        }
        return internalSet.add(e);
    }

    @Override
    public boolean addAll(Collection<? extends E> c) {
        boolean modified = false;
        for (E e : c) {
            if (add(e)) modified = true;
        }
        return modified;
    }

    @Override
    public void clear() {
        internalSet.clear();
        hasNull = false;
    }

    @Override
    public boolean contains(Object o) {
        if (o == null) return hasNull;
        return internalSet.contains(o);
    }

    @Override
    public boolean remove(Object o) {
        if (o == null) {
            if (hasNull) {
                hasNull = false;
                return true;
            }
            return false;
        }
        return internalSet.remove(o);
    }

    @Override
    public int size() {
        return internalSet.size() + (hasNull ? 1 : 0);
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private final Iterator<E> it = internalSet.iterator();
            private boolean nullReturned = false;

            @Override public boolean hasNext() {
                return it.hasNext() || (!nullReturned && hasNull);
            }

            @Override public E next() {
                if (it.hasNext()) return it.next();
                if (!nullReturned && hasNull) {
                    nullReturned = true;
                    return null;
                }
                throw new NoSuchElementException();
            }

            @Override public void remove() {
                if (nullReturned) {
                    if (hasNull) {
                        hasNull = false;
                        nullReturned = false;
                    } else {
                        throw new IllegalStateException();
                    }
                } else {
                    it.remove();
                }
            }
        };
    }

    @Override
    public Object[] toArray() {
        Object[] arr = new Object[size()];
        int i = 0;
        for (E e : this) arr[i++] = e;
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        int sz = size();
        T[] arr = a.length >= sz ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
        int i = 0;
        for (E e : this) arr[i++] = (T) e;
        if (arr.length > sz) arr[sz] = null;
        return arr;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o)) return false;
        return true;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        for (Object o : c) if (remove(o)) modified = true;
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            E e = it.next();
            if (!c.contains(e)) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public Comparator<? super E> comparator() {
        return internalSet.comparator();
    }

    @Override
    public E first() {
        if (hasNull) {
            return (internalSet.comparator() == null) ? internalSet.first() : null;
        }
        return internalSet.first();
    }

    @Override
    public E last() {
        if (hasNull) {
            return (internalSet.comparator() == null) ? null : internalSet.last();
        }
        return internalSet.last();
    }

    @Override
    public E lower(E e) {
        if (e == null) return null;
        E candidate = internalSet.lower(e);
        if (candidate == null && hasNull && internalSet.comparator() == null) return null;
        return candidate;
    }

    @Override
    public E floor(E e) {
        if (e == null) return hasNull ? null : internalSet.last();
        E candidate = internalSet.floor(e);
        if (candidate == null && hasNull && internalSet.comparator() == null) return null;
        return candidate;
    }

    @Override
    public E ceiling(E e) {
        if (e == null) return hasNull ? null : internalSet.first();
        E candidate = internalSet.ceiling(e);
        if (candidate == null && hasNull && internalSet.comparator() == null) return null;
        return candidate;
    }

    @Override
    public E higher(E e) {
        if (internalSet == null) throw new NullPointerException();
        if (e == null) {
            if (hasNull) {
                return (internalSet.comparator() == null) ? null : internalSet.first();
            } else {
                return internalSet.first();
            }
        }
        E result = internalSet.higher(e);
        if (result == null && hasNull && internalSet.comparator() == null) return null;
        return result;
    }

    @Override
    public E pollFirst() {
        if (hasNull && internalSet.comparator() != null) {
            hasNull = false;
            return null;
        }
        E e = internalSet.pollFirst();
        if (e == null && hasNull) {
            hasNull = false;
            return null;
        }
        return e;
    }

    @Override
    public E pollLast() {
        if (hasNull && internalSet.comparator() == null) {
            hasNull = false;
            return null;
        }
        E e = internalSet.pollLast();
        if (e == null && hasNull) {
            hasNull = false;
            return null;
        }
        return e;
    }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         NavigableSet<E> desc = internalSet.descendingSet();
//         return new DescendingWrapper<>(desc, this);
//     }

    @Override
    public Iterator<E> descendingIterator() {
        return descendingSet().iterator();
    }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         NavigableSet<E> sub = internalSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//         return new DescendingWrapper<>(sub, this);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         NavigableSet<E> head = internalSet.headSet(toElement, inclusive);
//         return new DescendingWrapper<>(head, this);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         NavigableSet<E> tail = internalSet.tailSet(fromElement, inclusive);
//         return new DescendingWrapper<>(tail, this);
//     }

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
}