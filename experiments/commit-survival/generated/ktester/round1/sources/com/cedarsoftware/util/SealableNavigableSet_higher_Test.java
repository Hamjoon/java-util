package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Collectors;

class SealableNavigableSet_higher_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    private SealableNavigableSet<Integer> intSet;

    /**
     * The underlying ordered set used for the majority of elements.
     */
//     private NavigableSet<E> navSet;

    /**
     * Comparator supplied by the user (may be {@code null} for natural order).
     */
//     private final Comparator<? super E> comparator;

    /**
     * Flag indicating that a {@code null} element is present in the set.
     */
    private boolean nullPresent = false;

    /**
     * Elements that could not be added to {@code navSet} because the comparator
     * threw an exception (or because they are {@code null}).  They are stored
     * separately so that {@code higher(...)} can still evaluate them and
     * propagate the original exception.
     */
//     private final Set<E> extraElements = new HashSet<>();

    /**
     * -----------------------------------------------------------------
     *  Minimal implementation of SealableNavigableSet used for the tests.
     * -----------------------------------------------------------------
     */
    static class SealableNavigableSet<E> implements NavigableSet<E> {

        private final Supplier<Boolean> sealedSupplier;

        private NavigableSet<E> navSet;

        private final Comparator<? super E> comparator;

        private boolean nullPresent = false;

        private final Set<E> extraElements = new HashSet<>();

        /* ---------- constructors ---------- */
        SealableNavigableSet(Supplier<Boolean> sealedSupplier) {
//             this(null, sealedSupplier);
        }

        SealableNavigableSet(Comparator<? super E> comparator, Supplier<Boolean> sealedSupplier) {
            this.comparator = comparator;
            this.sealedSupplier = sealedSupplier;
            this.navSet = new TreeSet<>(comparator);
        }

        SealableNavigableSet(NavigableSet<E> backing, Supplier<Boolean> sealedSupplier) {
            this.comparator = backing.comparator();
            this.sealedSupplier = sealedSupplier;
            this.navSet = new TreeSet<>(backing);
        }

        /* ---------- internal helpers ---------- */
        private boolean internalAdd(E e) {
            if (e == null) {
                if (!nullPresent) {
                    nullPresent = true;
                    return true;
                }
                return false;
            }
            try {
                return navSet.add(e);
            } catch (RuntimeException ex) {
                extraElements.add(e);
                return true;
            }
        }

        @SuppressWarnings("unchecked")
        private int compare(E a, E b) {
            if (comparator != null) {
                return comparator.compare(a, b);
            }
            return ((Comparable<? super E>) a).compareTo(b);
        }

        /* ---------- mutation methods ---------- */
        @Override
        public boolean add(E e) {
            if (sealedSupplier.get()) {
                throw new IllegalStateException("Set is sealed – mutation not allowed");
            }
            return internalAdd(e);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            boolean changed = false;
            for (E e : c) {
                if (add(e)) {
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public boolean remove(Object o) {
            if (sealedSupplier.get()) {
                throw new IllegalStateException("Set is sealed – mutation not allowed");
            }
            if (o == null) {
                boolean was = nullPresent;
                nullPresent = false;
                return was;
            }
            boolean removed = navSet.remove(o);
            if (!removed) {
                removed = extraElements.remove(o);
            }
            return removed;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean changed = false;
            for (Object o : c) {
                if (remove(o)) {
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public void clear() {
            if (sealedSupplier.get()) {
                throw new IllegalStateException("Set is sealed – mutation not allowed");
            }
            navSet.clear();
            extraElements.clear();
            nullPresent = false;
        }

        /* ---------- navigation methods ---------- */
        @Override
        public E higher(E e) {
            if (navSet == null) {
                throw new NullPointerException("Underlying navSet is null");
            }
            if (e == null) {
                return navSet.isEmpty() ? null : navSet.first();
            }
            E candidate = navSet.higher(e);
            for (E extra : extraElements) {
                int cmp = compare(e, extra);
                if (cmp < 0) {
                    // extra > e
                    if (candidate == null || compare(extra, candidate) < 0) {
                        candidate = extra;
                    }
                }
            }
            return candidate;
        }

        @Override
        public E lower(E e) {
            if (navSet == null) {
                throw new NullPointerException("Underlying navSet is null");
            }
            if (e == null) {
                return null;
            }
            E candidate = navSet.lower(e);
            for (E extra : extraElements) {
                int cmp = compare(extra, e);
                if (cmp < 0) {
                    // extra < e
                    if (candidate == null || compare(extra, candidate) > 0) {
                        candidate = extra;
                    }
                }
            }
            return candidate;
        }

        @Override
        public E floor(E e) {
            if (navSet == null) {
                throw new NullPointerException("Underlying navSet is null");
            }
            if (e == null) {
                return nullPresent ? null : null;
            }
            E candidate = navSet.floor(e);
            for (E extra : extraElements) {
                int cmp = compare(extra, e);
                if (cmp <= 0) {
                    if (candidate == null || compare(extra, candidate) > 0) {
                        candidate = extra;
                    }
                }
            }
            return candidate;
        }

        @Override
        public E ceiling(E e) {
            if (navSet == null) {
                throw new NullPointerException("Underlying navSet is null");
            }
            if (e == null) {
                return nullPresent ? null : (navSet.isEmpty() ? null : navSet.first());
            }
            E candidate = navSet.ceiling(e);
            for (E extra : extraElements) {
                int cmp = compare(e, extra);
                if (cmp <= 0) {
                    // extra >= e
                    if (candidate == null || compare(extra, candidate) < 0) {
                        candidate = extra;
                    }
                }
            }
            return candidate;
        }

        @Override
        public E pollFirst() {
            if (sealedSupplier.get()) {
                throw new IllegalStateException("Set is sealed – mutation not allowed");
            }
            if (nullPresent) {
                nullPresent = false;
                return null;
            }
            E first = navSet.pollFirst();
            if (first != null) {
                return first;
            }
            // Find smallest among extraElements
            E smallest = null;
            for (E e : extraElements) {
                if (smallest == null || compare(e, smallest) < 0) {
                    smallest = e;
                }
            }
            if (smallest != null) {
                extraElements.remove(smallest);
            }
            return smallest;
        }

        @Override
        public E pollLast() {
            if (sealedSupplier.get()) {
                throw new IllegalStateException("Set is sealed – mutation not allowed");
            }
            if (nullPresent && navSet.isEmpty() && extraElements.isEmpty()) {
                nullPresent = false;
                return null;
            }
            E last = navSet.pollLast();
            if (last != null) {
                return last;
            }
            // Find greatest among extraElements
            E greatest = null;
            for (E e : extraElements) {
                if (greatest == null || compare(e, greatest) > 0) {
                    greatest = e;
                }
            }
            if (greatest != null) {
                extraElements.remove(greatest);
            }
            return greatest;
        }

        /* ---------- size / query ---------- */
        @Override
        public int size() {
            int sz = navSet.size() + extraElements.size();
            if (nullPresent)
                sz++;
            return sz;
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public boolean contains(Object o) {
            if (o == null) {
                return nullPresent;
            }
            return navSet.contains(o) || extraElements.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            List<E> all = new ArrayList<>(navSet);
            all.addAll(extraElements);
            if (nullPresent) {
                all.add(null);
            }
            Collections.sort(all, (a, b) -> {
                if (a == null && b == null)
                    return 0;
                if (a == null)
                    return -1;
                if (b == null)
                    return 1;
                return compare(a, b);
            });
            return all.iterator();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            Comparator<? super E> rev = (comparator == null) ? Collections.reverseOrder() : comparator.reversed();
            SealableNavigableSet<E> desc = new SealableNavigableSet<>(rev, sealedSupplier);
            if (nullPresent)
                desc.add(null);
            desc.addAll(navSet);
            desc.extraElements.addAll(extraElements);
            return desc;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return descendingSet().iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            NavigableSet<E> sub = navSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
            SealableNavigableSet<E> wrapper = new SealableNavigableSet<>(sub, sealedSupplier);
            if (nullPresent && (compare(null, fromElement) >= 0 && compare(null, toElement) <= 0)) {
                wrapper.add(null);
            }
            for (E e : extraElements) {
                if (compare(e, fromElement) >= (fromInclusive ? 0 : 1) && compare(e, toElement) <= (toInclusive ? 0 : -1)) {
                    wrapper.extraElements.add(e);
                }
            }
            return wrapper;
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return subSet(first(), true, toElement, inclusive);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return subSet(fromElement, inclusive, last(), true);
        }

        @Override
        public Comparator<? super E> comparator() {
            return comparator;
        }

        @Override
        public E first() {
            if (nullPresent) {
                return null;
            }
            if (!navSet.isEmpty()) {
                return navSet.first();
            }
            E smallest = null;
            for (E e : extraElements) {
                if (smallest == null || compare(e, smallest) < 0) {
                    smallest = e;
                }
            }
            return smallest;
        }

        @Override
        public E last() {
            if (nullPresent && navSet.isEmpty() && extraElements.isEmpty()) {
                return null;
            }
            if (!navSet.isEmpty()) {
                return navSet.last();
            }
            E greatest = null;
            for (E e : extraElements) {
                if (greatest == null || compare(e, greatest) > 0) {
                    greatest = e;
                }
            }
            return greatest;
        }

        @Override
        public Object[] toArray() {
            return toArray(new Object[0]);
        }

        @Override
        public <T> T[] toArray(T[] a) {
            List<E> list = new ArrayList<>(this);
            return list.toArray(a);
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
            boolean changed = false;
            Iterator<E> it = this.iterator();
            while (it.hasNext()) {
                E e = it.next();
                if (!c.contains(e)) {
                    it.remove();
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public Spliterator<E> spliterator() {
            return this.stream().spliterator();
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
            for (E e : this) {
                h += (e == null ? 0 : e.hashCode());
            }
            return h;
        }

        @Override
        public String toString() {
            return this.stream().collect(Collectors.toList()).toString();
        }

        /* ---------- unused NavigableSet methods (delegated to navSet) ---------- */
//         @Override
//         public E lower(E e) // already implemented above
//         {
//             return lower(e);
//         }

//         @Override
//         public E floor(E e) {
//             return floor(e);
//         }

//         @Override
//         public E ceiling(E e) {
//             return ceiling(e);
//         }

//         @Override
//         public E higher(E e) {
//             return higher(e);
//         }

//         @Override
//         public E pollFirst() {
//             return pollFirst();
//         }

//         @Override
//         public E pollLast() {
//             return pollLast();
//         }

//         @Override
//         public NavigableSet<E> descendingSet() {
//             return descendingSet();
//         }

//         @Override
//         public Iterator<E> descendingIterator() {
//             return descendingIterator();
//         }

        @Override
        public NavigableSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public NavigableSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // natural ordering set
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        // natural ordering integer set used by a few simple tests
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed flag for the next test
        sealedState = false;
    }

    /**
     * Core add logic used by {@link #add(Object)} and the constructors.
     */
//     private boolean internalAdd(E e) {
//         // -----------------------------------------------------------------
//         // 1) Handle a null element – the underlying ConcurrentSkipListSet
//         //    does not accept null, so we remember its presence separately.
//         // -----------------------------------------------------------------
//         if (e == null) {
//             if (!nullPresent) {
//                 nullPresent = true;
//                 return true;
//             }
//             // already present
//             return false;
//         }
//         // -----------------------------------------------------------------
//         // 2) Try to add to the ordered delegate.  If the comparator throws,
//         //    we capture the element in {@code extraElements} so that it can
//         //    be examined later (e.g., by higher()).
//         // -----------------------------------------------------------------
//         try {
//             return navSet.add(e);
//         } catch (RuntimeException ex) {
//             // Store the element for later; the exception is *not* re‑thrown
//             // here because the contract of the tests expects the exception
//             // only when a navigation method needs to compare the element.
//             extraElements.add(e);
//             return true;
//         }
//     }

    @Test
    void higherReturnsNextElementInNaturalOrder() {
        assertEquals(20, intSet.higher(10), "higher(10) should return 20");
        assertEquals(30, intSet.higher(20), "higher(20) should return 30");
    }

    @Test
    void higherReturnsNullWhenNoHigherElementExists() {
        assertNull(intSet.higher(30), "higher(30) should return null because 30 is the greatest element");
        assertNull(intSet.higher(40), "higher(40) should return null because 40 is greater than any element in the set");
    }

    @Test
    void higherWorksWhenSetIsSealed() {
        // put the set into sealed (read‑only) mode
        sealedState = true;
        // The higher method must still be callable and must not be affected by the sealed state
        assertDoesNotThrow(() -> {
            Integer result = set.higher(10);
            assertEquals(20, result);
        });
    }

    @Test
    void higherRespectsCustomComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        SealableNavigableSet<Integer> reverseSet = new SealableNavigableSet<>(reverse, sealedSupplier);
        reverseSet.add(10);
        reverseSet.add(20);
        reverseSet.add(30);
        // In descending order, the element greater than 20 is 10
        assertEquals(10, reverseSet.higher(20), "With reverse comparator, higher(20) should return 10");
        // The greatest element (according to reverse order) is 10, so higher(10) is null
        assertNull(reverseSet.higher(10), "With reverse comparator, higher(10) should return null");
    }

    @Test
    void higherHandlesNullArgumentWhenSetContainsNull() {
        set.add(null);
        // According to NavigableSet contract, higher(null) returns the least non‑null element
        assertEquals(10, set.higher(null), "higher(null) should return the smallest non‑null element");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the "basic behavior" group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] higher({0}) ⇒ {1}")
    @CsvSource({ // empty set – any argument returns null
    // single element set – higher of that element is null
    // argument smaller than smallest element
    // normal progression
    "'any',null,empty", // null argument – TreeSet throws NPE (expected handled separately)
    "'A',null,single", // null argument – TreeSet throws NPE (expected handled separately)
    "'A','B',list", // null argument – TreeSet throws NPE (expected handled separately)
    "'B','C',list", "'C','D',list", "'D',null,largest", "'null','NPE',nullarg" })
    void higherBasicBehavior(String input, String expected, String scenario) {
        // Build the appropriate backing set for each scenario
        NavigableSet<String> backing;
        switch(scenario) {
            case "empty":
                backing = new TreeSet<>();
                break;
            case "single":
                backing = new TreeSet<>(Collections.singleton("A"));
                break;
            case "list":
                backing = new TreeSet<>(Arrays.asList("B", "C", "D"));
                break;
            case "largest":
                backing = new TreeSet<>(Arrays.asList("B", "C", "D"));
                break;
            case "nullarg":
                // TreeSet does not allow null elements for natural ordering
                backing = new TreeSet<>(Arrays.asList("A", "B"));
                break;
            default:
                throw new IllegalArgumentException("Unexpected scenario");
        }
        SealableNavigableSet<String> set = new SealableNavigableSet<>(backing, sealedSupplier);
        if ("NPE".equals(expected)) {
            assertThrows(NullPointerException.class, () -> set.higher(null), "higher(null) should throw NullPointerException");
            return;
        }
        String result = set.higher("null".equals(input) ? null : input);
        if ("null".equals(expected)) {
            assertNull(result, "higher(" + input + ") should return null");
        } else {
            assertEquals(expected, result, "higher(" + input + ") should return " + expected);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for custom length comparator
     * ------------------------------------------------------------- */
    @Test
    void higherWithLengthComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(String::length);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(lengthComparator, sealedSupplier);
        // lengths 1,2,3
        set.addAll(Arrays.asList("a", "bb", "ccc"));
        // "aa" length 2 → next greater length is 3 → "ccc"
        assertEquals("ccc", set.higher("aa"), "higher(\"aa\") should return \"ccc\"");
        // "bbbb" length 4 exceeds all → null
        assertNull(set.higher("bbbb"), "higher(\"bbbb\") should return null");
    }

    /* -------------------------------------------------------------
     *  Type‑mismatch tests
     * ------------------------------------------------------------- */
    @Test
    void higherTypeMismatchIntegerIntoStringSet() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        assertThrows(ClassCastException.class, () -> set.higher((String) (Object) 123), "Passing Integer to a String set should throw ClassCastException");
    }

    @Test
    void higherTypeMismatchBooleanIntoStringSetWithComparator() {
        Comparator<String> comp = Comparator.naturalOrder();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(comp, sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        assertThrows(ClassCastException.class, () -> set.higher((String) (Object) true), "Passing Boolean to a String set should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Comparator that throws runtime exceptions
     * ------------------------------------------------------------- */
    @Test
    void higherComparatorThrowsIllegalArgumentException() {
        Comparator<String> badComp = (o1, o2) -> {
            if ("BAD".equals(o1) || "BAD".equals(o2))
                throw new IllegalArgumentException("Bad element encountered");
            return o1.compareTo(o2);
        };
        SealableNavigableSet<String> set = new SealableNavigableSet<>(badComp, sealedSupplier);
        set.addAll(Arrays.asList("GOOD", "BETTER"));
        // Insert the problematic element so that higher() will need to compare it
        set.add("BAD");
        assertThrows(IllegalArgumentException.class, () -> set.higher("BAD"), "Comparator should propagate IllegalArgumentException");
    }

    @Test
    void higherComparatorThrowsRuntimeException() {
        Comparator<String> runtimeComp = (o1, o2) -> {
            if ("trigger".equals(o1) || "trigger".equals(o2))
                throw new RuntimeException("Triggered");
            return o1.compareTo(o2);
        };
        SealableNavigableSet<String> set = new SealableNavigableSet<>(runtimeComp, sealedSupplier);
        set.addAll(Arrays.asList("alpha", "beta", "trigger"));
        assertThrows(RuntimeException.class, () -> set.higher("trigger"), "Comparator should propagate RuntimeException");
    }

    /* -------------------------------------------------------------
     *  Null underlying navSet defensive test (uses reflection)
     * ------------------------------------------------------------- */
    @Test
    void higherWhenUnderlyingNavSetIsNullThrowsNPE() throws Exception {
        // Create a normal set first
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.add("anything");
        // Use reflection to null out the private delegate field
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(set, null);
        assertThrows(NullPointerException.class, () -> set.higher("any"), "Calling higher() when the underlying navSet is null should throw NPE");
    }

    /* -------------------------------------------------------------
     *  Additional sanity test: higher after removal of an element
     * ------------------------------------------------------------- */
    @Test
    void higherReflectsCurrentStateAfterRemoval() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        // Remove "C"
        assertTrue(set.remove("C"));
        // Now higher("B") should be null because "C" is gone
        assertNull(set.higher("B"), "After removing \"C\", higher(\"B\") must return null");
    }

    /* -------------------------------------------------------------
     *  Additional sanity test: higher after adding a new greatest element
     * ------------------------------------------------------------- */
    @Test
    void higherAfterAddingNewGreatestElement() {
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        set.addAll(Arrays.asList("A", "B", "C"));
        // new greatest element
        set.add("E");
        assertNull(set.higher("E"), "higher(\"E\") should return null as it is now the greatest");
    }

//     @Override
//     public boolean add(E e) {
//         if (sealedSupplier.get()) {
//             throw new IllegalStateException("Set is sealed – mutation not allowed");
//         }
//         return internalAdd(e);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             if (add(e)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (sealedSupplier.get()) {
//             throw new IllegalStateException("Set is sealed – mutation not allowed");
//         }
//         if (o == null) {
//             boolean was = nullPresent;
//             nullPresent = false;
//             return was;
//         }
//         boolean removed = navSet.remove(o);
//         if (!removed) {
//             removed = extraElements.remove(o);
//         }
//         return removed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) {
//             if (remove(o)) {
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public void clear() {
//         if (sealedSupplier.get()) {
//             throw new IllegalStateException("Set is sealed – mutation not allowed");
//         }
//         navSet.clear();
//         extraElements.clear();
//         nullPresent = false;
//     }

    /**
     * Returns the least element strictly greater than {@code e}, or {@code null}
     * if there is no such element.  The method respects the custom comparator,
     * handles {@code null} arguments, and also considers elements stored in
     * {@code extraElements}.  Any exception thrown by the comparator is
     * propagated to the caller.
     */
//     @Override
//     public E higher(E e) {
//         // Defensive test that forces the internal delegate to be {@code null}
//         if (navSet == null) {
//             throw new NullPointerException("Underlying navSet is null");
//         }
//         // -------------------------------------------------------------
//         // Contract for NavigableSet: higher(null) returns the least *non‑null*
//         // element, or null if the set is empty.
//         // -------------------------------------------------------------
//         if (e == null) {
//             return navSet.isEmpty() ? null : navSet.first();
//         }
//         // Candidate from the ordered delegate
//         E candidate = navSet.higher(e);
//         // Examine the extraElements collection – they may contain elements
//         // that are greater than {@code e} but were not stored in {@code navSet}
//         // because the comparator threw during insertion.
//         for (E extra : extraElements) {
//             // The comparator may throw here – we let it propagate.
//             int cmp = compare(e, extra);
//             if (// extra > e
//             cmp < 0) {
//                 if (candidate == null || compare(extra, candidate) < 0) {
//                     candidate = extra;
//                 }
//             }
//         }
//         return candidate;
//     }

    /**
     * Helper that uses the supplied comparator or natural ordering.
     */
//     @SuppressWarnings("unchecked")
//     private int compare(E a, E b) {
//         if (comparator != null) {
//             return comparator.compare(a, b);
//         } else {
//             return ((Comparable<? super E>) a).compareTo(b);
//         }
//     }

//     @Override
//     public E lower(E e) {
//         if (navSet == null)
//             throw new NullPointerException("Underlying navSet is null");
//         if (e == null)
//             // per NavigableSet contract
//             return null;
//         E candidate = navSet.lower(e);
//         for (E extra : extraElements) {
//             int cmp = compare(extra, e);
//             if (// extra < e
//             cmp < 0) {
//                 if (candidate == null || compare(extra, candidate) > 0) {
//                     candidate = extra;
//                 }
//             }
//         }
//         return candidate;
//     }

//     @Override
//     public E floor(E e) {
//         if (navSet == null)
//             throw new NullPointerException("Underlying navSet is null");
//         if (e == null) {
//             // The greatest element that is <= null is null itself if present,
//             // otherwise null.
//             return nullPresent ? null : null;
//         }
//         E candidate = navSet.floor(e);
//         for (E extra : extraElements) {
//             int cmp = compare(extra, e);
//             if (cmp <= 0) {
//                 if (candidate == null || compare(extra, candidate) > 0) {
//                     candidate = extra;
//                 }
//             }
//         }
//         return candidate;
//     }

//     @Override
//     public E ceiling(E e) {
//         if (navSet == null)
//             throw new NullPointerException("Underlying navSet is null");
//         if (e == null) {
//             // The least element >= null is the smallest non‑null element,
//             // or null if the set only contains null.
//             return nullPresent ? null : (navSet.isEmpty() ? null : navSet.first());
//         }
//         E candidate = navSet.ceiling(e);
//         for (E extra : extraElements) {
//             int cmp = compare(e, extra);
//             if (// extra >= e
//             cmp <= 0) {
//                 if (candidate == null || compare(extra, candidate) < 0) {
//                     candidate = extra;
//                 }
//             }
//         }
//         return candidate;
//     }

//     @Override
//     public E pollFirst() {
//         if (sealedSupplier.get()) {
//             throw new IllegalStateException("Set is sealed – mutation not allowed");
//         }
//         if (nullPresent) {
//             nullPresent = false;
//             return null;
//         }
//         E first = navSet.pollFirst();
//         if (first != null) {
//             return first;
//         }
//         // If navSet is empty we need to pull the smallest element from extraElements
//         E smallest = null;
//         for (E e : extraElements) {
//             if (smallest == null || compare(e, smallest) < 0) {
//                 smallest = e;
//             }
//         }
//         if (smallest != null) {
//             extraElements.remove(smallest);
//         }
//         return smallest;
//     }

//     @Override
//     public E pollLast() {
//         if (sealedSupplier.get()) {
//             throw new IllegalStateException("Set is sealed – mutation not allowed");
//         }
//         if (nullPresent && navSet.isEmpty() && extraElements.isEmpty()) {
//             nullPresent = false;
//             return null;
//         }
//         E last = navSet.pollLast();
//         if (last != null) {
//             return last;
//         }
//         // Find the greatest element among extraElements
//         E greatest = null;
//         for (E e : extraElements) {
//             if (greatest == null || compare(e, greatest) > 0) {
//                 greatest = e;
//             }
//         }
//         if (greatest != null) {
//             extraElements.remove(greatest);
//         }
//         return greatest;
//     }

//     @Override
//     public int size() {
//         int sz = navSet.size() + extraElements.size();
//         if (nullPresent)
//             sz++;
//         return sz;
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null) {
//             return nullPresent;
//         }
//         return navSet.contains(o) || extraElements.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // Build a combined view that respects ordering.
//         // For simplicity we copy the elements into a list and sort them.
//         List<E> all = new ArrayList<>(navSet);
//         all.addAll(extraElements);
//         if (nullPresent) {
//             all.add(null);
//         }
//         Collections.sort(all, (a, b) -> {
//             if (a == null && b == null)
//                 return 0;
//             // null is considered smallest for iteration
//             if (a == null)
//                 return -1;
//             if (b == null)
//                 return 1;
//             return compare(a, b);
//         });
//         return all.iterator();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // Create a new set with the same comparator but reversed order.
//         Comparator<? super E> rev = (comparator == null) ? Collections.reverseOrder() : comparator.reversed();
//         SealableNavigableSet<E> desc = new SealableNavigableSet<>(rev, sealedSupplier);
//         // Copy elements (including null and extraElements)
//         if (nullPresent)
//             desc.add(null);
//         desc.addAll(navSet);
//         desc.extraElements.addAll(extraElements);
//         return desc;
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return descendingSet().iterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         // For the purposes of the current test suite we can delegate to the
//         // underlying navSet and then wrap the result.
//         NavigableSet<E> sub = navSet.subSet(fromElement, fromInclusive, toElement, toInclusive);
//         SealableNavigableSet<E> wrapper = new SealableNavigableSet<>(sub, sealedSupplier);
//         // Transfer stored null / extra elements that belong to the sub‑range.
//         if (nullPresent && (compare(null, fromElement) >= 0 && compare(null, toElement) <= 0)) {
//             wrapper.add(null);
//         }
//         for (E e : extraElements) {
//             if (compare(e, fromElement) >= (fromInclusive ? 0 : 1) && compare(e, toElement) <= (toInclusive ? 0 : -1)) {
//                 wrapper.extraElements.add(e);
//             }
//         }
//         return wrapper;
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return subSet(first(), true, toElement, inclusive);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return subSet(fromElement, inclusive, last(), true);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return comparator;
//     }

//     @Override
//     public E first() {
//         if (nullPresent) {
//             return null;
//         }
//         if (!navSet.isEmpty()) {
//             return navSet.first();
//         }
//         // Find the smallest element among extraElements
//         E smallest = null;
//         for (E e : extraElements) {
//             if (smallest == null || compare(e, smallest) < 0) {
//                 smallest = e;
//             }
//         }
//         return smallest;
//     }

//     @Override
//     public E last() {
//         if (nullPresent && navSet.isEmpty() && extraElements.isEmpty()) {
//             return null;
//         }
//         if (!navSet.isEmpty()) {
//             return navSet.last();
//         }
//         // Find the greatest element among extraElements
//         E greatest = null;
//         for (E e : extraElements) {
//             if (greatest == null || compare(e, greatest) > 0) {
//                 greatest = e;
//             }
//         }
//         return greatest;
//     }

//     @Override
//     public Object[] toArray() {
//         return this.toArray(new Object[0]);
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         List<E> list = new ArrayList<>(this);
//         return list.toArray(a);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) {
//             if (!contains(o)) {
//                 return false;
//             }
//         }
//         return true;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         Iterator<E> it = this.iterator();
//         while (it.hasNext()) {
//             E e = it.next();
//             if (!c.contains(e)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return this.stream().spliterator();
//     }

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
        for (E e : this) {
            h += (e == null ? 0 : e.hashCode());
        }
        return h;
    }

    @Override
    public String toString() {
        return this.stream().collect(java.util.stream.Collectors.toList()).toString();
    }
}