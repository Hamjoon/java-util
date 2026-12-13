package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import static java.lang.Math.E;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
// class CompactSet implements Set<E> {

    /**
     * The backing map – keys are the set elements, values are a dummy object.
     */
//     private final Map<E, Object> map;

    /**
     * Dummy value stored for each key – we only care about the keys.
     */
    private static final Object DUMMY = new Object();

    /**
     * Whether the set should treat {@link String} values case‑sensitively.
     */
    private final boolean caseSensitive;

    /**
     * Simple custom Set that delegates to a HashSet. It does not add any special
     * behaviour, allowing us to verify that {@code CompactSet.equals} works with
     * user‑defined Set implementations.
     */
    private static class CustomSet<E> extends AbstractSet<E> {

        private final Set<E> delegate;

        CustomSet(Collection<E> c) {
            this.delegate = new HashSet<>(c);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }
    }

    /**
     * A Set that throws a RuntimeException from {@code containsAll}. This is used
     * to test that exceptions from the delegated {@code keySet().equals} call are
     * propagated correctly.
     */
    private static class BadSet<E> implements Set<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new RuntimeException("Intentional failure in containsAll");
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Set && ((Set<?>) o).isEmpty();
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Builder used to configure a {@link CompactSet}.
     */
    public static class Builder<E> {

        private boolean caseSensitive = true;

        private boolean sorted = false;

        private boolean reverse = false;

        private boolean insertion = false;

        /**
         * Use case‑sensitive {@link String} handling (default).
         */
        public Builder<E> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

        /**
         * Order elements according to their natural ordering (uses {@link TreeMap}).
         */
        public Builder<E> sortedOrder() {
            this.sorted = true;
            this.insertion = false;
            return this;
        }

        /**
         * Order elements according to their natural ordering, reversed.
         */
        public Builder<E> reverseOrder() {
            this.sorted = true;
            this.reverse = true;
            this.insertion = false;
            return this;
        }

        /**
         * Preserve insertion order (uses {@link LinkedHashMap}).
         */
        public Builder<E> insertionOrder() {
            this.insertion = true;
            this.sorted = false;
            return this;
        }

        /**
         * Build the configured {@link CompactSet}.
         */
//         @SuppressWarnings("unchecked")
//         public CompactSet<E> build() {
//             Map<E, Object> backing;
//             if (sorted) {
//                 Comparator<E> cmp = (Comparator<E>) naturalComparator();
//                 if (reverse)
//                     cmp = cmp.reversed();
//                 backing = new TreeMap<>(cmp);
//             } else if (insertion) {
//                 backing = new LinkedHashMap<>();
//             } else {
//                 backing = new HashMap<>();
//             }
//             return new CompactSet<>(backing, caseSensitive);
//         }

        /**
         * Returns a comparator that is case‑insensitive for {@link String} keys.
         */
        @SuppressWarnings("unchecked")
        private Comparator<E> naturalComparator() {
            return (o1, o2) -> {
                if (o1 == null && o2 == null)
                    return 0;
                if (o1 == null)
                    throw new NullPointerException();
                if (o2 == null)
                    throw new NullPointerException();
                if (!caseSensitive && o1 instanceof String && o2 instanceof String) {
                    return ((String) o1).compareToIgnoreCase((String) o2);
                }
                return ((Comparable<Object>) o1).compareTo(o2);
            };
        }
    }

    /**
     * Shortcut to obtain a default builder.
     */
    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> branchCoverageProvider() {
//         // Reflexive
//         CompactSet<String> reflexive = new CompactSet<>();
//         reflexive.add("x");
//         // Same elements, different order
//         CompactSet<String> shuffledA = new CompactSet<>();
//         CompactSet<String> shuffledB = new CompactSet<>();
//         shuffledA.addAll(Arrays.asList("a", "b", "c"));
//         shuffledB.addAll(Arrays.asList("c", "a", "b"));
//         // Different elements
//         CompactSet<String> diffA = new CompactSet<>();
//         CompactSet<String> diffB = new CompactSet<>();
//         diffA.addAll(Arrays.asList("a", "b", "c"));
//         diffB.addAll(Arrays.asList("a", "b", "d"));
//         // HashSet same elements
//         CompactSet<Integer> csHash = new CompactSet<>();
//         csHash.addAll(Arrays.asList(1, 2, 3));
//         Set<Integer> hashSame = new HashSet<>(Arrays.asList(3, 2, 1));
//         // TreeSet same elements
//         CompactSet<Integer> csTree = CompactSet.<Integer>builder().sortedOrder().build();
//         csTree.addAll(Arrays.asList(5, 6, 7));
//         Set<Integer> treeSame = new TreeSet<>(Arrays.asList(7, 5, 6));
//         // List (non‑Set) with same elements
//         CompactSet<String> csList = new CompactSet<>();
//         csList.addAll(Arrays.asList("l", "m"));
//         List<String> arrayListSame = Arrays.asList("m", "l");
//         // Null argument
//         CompactSet<String> csWithElem = new CompactSet<>();
//         csWithElem.add("any");
//         // Unrelated type
//         CompactSet<String> csString = new CompactSet<>();
//         csString.add("s");
//         // Case‑insensitive config
//         CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
//         ciSet.add("a");
//         Set<String> ciOther = new HashSet<>(Collections.singletonList("A"));
//         return Stream.of(arguments("Reflexive test – a CompactSet must be equal to itself.", reflexive, reflexive, true), arguments("Two different CompactSet instances containing the same elements (order shuffled) must be equal.", shuffledA, shuffledB, true), arguments("Two CompactSet instances with different element collections must not be equal.", diffA, diffB, false), arguments("A CompactSet must be equal to a standard java.util.HashSet when both contain the same elements.", csHash, hashSame, true), arguments("A CompactSet must be equal to a java.util.TreeSet with the same elements.", csTree, treeSame, true), arguments("Equality must fail when the argument is a List (or any non‑Set collection) even if it holds the same elements.", csList, arrayListSame, false), arguments("A CompactSet must not be equal to null.", csWithElem, null, false), arguments("A CompactSet must not be equal to an object of an unrelated type (e.g., String).", csString, "someString", false), arguments("When the CompactSet is configured as case‑insensitive, it must consider \"a\" and \"A\" as the same key; therefore it should be equal to another Set containing the same logical elements with different letter case.", ciSet, ciOther, true));
//     }

//     private static Stream<Arguments> additionalCasesProvider() {
//         // Empty CompactSet vs empty HashSet
//         CompactSet<Object> emptyCompact = new CompactSet<>();
//         Set<Object> emptyHash = new HashSet<>();
//         // Empty CompactSet vs non‑empty HashSet
//         Set<Integer> nonEmptyHash = new HashSet<>(Arrays.asList(1, 2));
//         // Both contain null
//         CompactSet<String> nullCompact = new CompactSet<>();
//         nullCompact.add(null);
//         Set<String> nullHash = new HashSet<>(Collections.singletonList(null));
//         // CompactSet contains null, other does not
//         CompactSet<String> nullOnlyCompact = new CompactSet<>();
//         nullOnlyCompact.add(null);
//         Set<String> hashWithoutNull = new HashSet<>(Collections.singletonList("x"));
//         // Case‑sensitive default set with different case
//         CompactSet<String> caseSensitive = new CompactSet<>();
//         caseSensitive.add("a");
//         Set<String> hashDiffCase = new HashSet<>(Collections.singletonList("A"));
//         // LinkedHashSet same elements
//         CompactSet<String> linkedCompact = new CompactSet<>();
//         linkedCompact.addAll(Arrays.asList("x", "y"));
//         Set<String> linkedHash = new LinkedHashSet<>(Arrays.asList("y", "x"));
//         // UnmodifiableSet same elements
//         CompactSet<Integer> unmodCompact = new CompactSet<>();
//         unmodCompact.addAll(Arrays.asList(10, 20));
//         Set<Integer> unmodSet = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(20, 10)));
//         // HashSet with extra element
//         CompactSet<Integer> subsetCompact = new CompactSet<>();
//         subsetCompact.addAll(Arrays.asList(1, 2));
//         Set<Integer> supersetHash = new HashSet<>(Arrays.asList(1, 2, 3));
//         // Two CompactSets with different case‑sensitivity configs
//         CompactSet<String> caseSensitiveSet = new CompactSet<>();
//         caseSensitiveSet.add("a");
//         CompactSet<String> caseInsensitiveSet = CompactSet.<String>builder().caseSensitive(false).build();
//         caseInsensitiveSet.add("A");
//         // Custom Set that correctly implements equals
//         CompactSet<String> customCompact = new CompactSet<>();
//         customCompact.addAll(Arrays.asList("c1", "c2"));
//         Set<String> customSet = new CustomSet<>(Arrays.asList("c2", "c1"));
//         return Stream.of(arguments("Both the CompactSet and a standard java.util.HashSet are empty; equality should be true.", emptyCompact, emptyHash, true), arguments("CompactSet is empty while the provided HashSet contains elements; equality must be false.", emptyCompact, nonEmptyHash, false), arguments("Both sets contain a single null element; CompactSet should consider null as a valid member and be equal to a HashSet with null.", nullCompact, nullHash, true), arguments("CompactSet contains null while the compared HashSet does not; equality must be false.", nullOnlyCompact, hashWithoutNull, false), arguments("CompactSet is case‑sensitive (default) and holds \"a\"; the HashSet holds \"A\". Because case differs, equality must be false.", caseSensitive, hashDiffCase, false), arguments("CompactSet and a java.util.LinkedHashSet contain the same elements (order irrelevant for Set equality); equality should be true.", linkedCompact, linkedHash, true), arguments("CompactSet compared to Collections.unmodifiableSet wrapping a Set with identical elements; equality must succeed.", unmodCompact, unmodSet, true), arguments("CompactSet contains a subset of the elements present in the provided HashSet (extra element present); equality must be false.", subsetCompact, supersetHash, false), arguments("Two CompactSet instances with identical logical elements but one configured case‑insensitive and the other case‑sensitive; underlying keySet equality differs, so result is false.", caseSensitiveSet, caseInsensitiveSet, false), arguments("CompactSet compared to a custom Set implementation that correctly implements Set.equals and contains the same elements; equality should be true.", customCompact, customSet, true));
//     }

//     private static Stream<Arguments> exceptionScenariosProvider() {
//         // Tree‑ordered CompactSet vs HashSet with incompatible type (String vs Integer)
//         CompactSet<String> treeCompact = CompactSet.<String>builder().sortedOrder().build();
//         treeCompact.add("a");
//         Set<Integer> hashIncompatible = new HashSet<>(Collections.singletonList(1));
//         // Tree‑ordered CompactSet vs HashSet containing null (null not allowed in TreeMap)
//         CompactSet<String> treeCompactNull = CompactSet.<String>builder().sortedOrder().build();
//         treeCompactNull.add("x");
//         Set<String> hashWithNull = new HashSet<>(Arrays.asList("x", null));
//         // Custom Set that throws RuntimeException during containsAll
//         CompactSet<String> normalCompact = new CompactSet<>();
//         normalCompact.add("z");
//         Set<String> badSet = new BadSet<>();
//         return Stream.of(arguments("CompactSet is configured with a TreeMap backing (ordering=\"Tree\"). Comparing it to a HashSet that contains an element of a different, non‑compatible type forces a ClassCastException.", treeCompact, hashIncompatible, ClassCastException.class), arguments("CompactSet uses a TreeMap (ordering=\"Tree\") which does not permit null keys. When equals is delegated to map.keySet().equals(o) and the argument Set contains a null element, a NullPointerException is thrown.", treeCompactNull, hashWithNull, NullPointerException.class), arguments("A custom Set implementation overrides containsAll (or iterator) to deliberately throw a RuntimeException. The equals delegation invokes containsAll on the CompactSet's keySet, propagating the RuntimeException.", normalCompact, badSet, RuntimeException.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void equalsSameElementsDifferentOrder() {
//         CompactSet<String> setA = new CompactSet<>();
//         CompactSet<String> setB = new CompactSet<>();
//         // Insert in different orders
//         setA.add("alpha");
//         setA.add("beta");
//         setA.add("gamma");
//         setB.add("gamma");
//         setB.add("alpha");
//         setB.add("beta");
//         assertTrue(setA.equals(setB), "CompactSet should be equal to another CompactSet with the same elements regardless of insertion order");
//         assertTrue(setB.equals(setA), "Symmetry of equals");
//         assertEquals(setA.hashCode(), setB.hashCode(), "Equal sets must have identical hash codes");
//     }

//     @Test
//     void equalsDifferentSetImplementation() {
//         CompactSet<Integer> compact = new CompactSet<>();
//         Set<Integer> hash = new HashSet<>();
//         compact.addAll(Arrays.asList(1, 2, 3));
//         hash.addAll(Arrays.asList(3, 2, 1));
//         assertTrue(compact.equals(hash), "CompactSet should be equal to any other Set with the same elements");
//         assertTrue(hash.equals(compact), "Symmetry with other Set implementations");
//     }

//     @Test
//     void equalsNonSetObject() {
//         CompactSet<String> set = new CompactSet<>();
//         set.add("test");
//         String notASet = "test";
//         assertFalse(set.equals(notASet), "CompactSet should not be equal to an object that is not a Set");
//     }

//     @Test
//     void equalsNull() {
//         CompactSet<String> set = new CompactSet<>();
//         set.add("anything");
//         assertFalse(set.equals(null), "CompactSet should not be equal to null");
//     }

//     @Test
//     void notEqualsDifferentElements() {
//         CompactSet<String> setA = new CompactSet<>();
//         CompactSet<String> setB = new CompactSet<>();
//         setA.addAll(Arrays.asList("a", "b", "c"));
//         // different element
//         setB.addAll(Arrays.asList("a", "b", "d"));
//         assertFalse(setA.equals(setB), "Sets with different elements must not be equal");
//     }

//     @Test
//     void caseSensitiveEquality() {
//         CompactSet<String> set = new CompactSet<>();
//         set.add("Foo");
//         Set<String> other = new HashSet<>();
//         // lower‑case version
//         other.add("foo");
//         assertFalse(set.equals(other), "Default CompactSet is case‑sensitive, so \"Foo\" != \"foo\"");
//     }

//     @Test
//     void emptySetsAreEqual() {
//         CompactSet<Object> empty1 = new CompactSet<>();
//         CompactSet<Object> empty2 = new CompactSet<>();
//         assertTrue(empty1.equals(empty2), "Two empty CompactSet instances must be equal");
//         assertTrue(empty1.equals(new HashSet<>()), "Empty CompactSet must be equal to an empty HashSet");
//         assertEquals(empty1.hashCode(), empty2.hashCode(), "Hash codes of empty sets must match");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("branchCoverageProvider")
//     void testEqualsBranchCoverage(String description, CompactSet<?> compactSet, Object other, boolean expected) {
//         if (expected) {
//             assertTrue(compactSet.equals(other), description);
//         } else {
//             assertFalse(compactSet.equals(other), description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("additionalCasesProvider")
//     void testEqualsAdditionalCases(String description, CompactSet<?> compactSet, Object other, boolean expected) {
//         if (expected) {
//             assertTrue(compactSet.equals(other), description);
//         } else {
//             assertFalse(compactSet.equals(other), description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionScenariosProvider")
//     void testEqualsExceptionScenarios(String description, CompactSet<?> compactSet, Object other, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> compactSet.equals(other), description);
//     }

    /**
     * Normalises a key according to the case‑sensitivity setting.
     */
//     @SuppressWarnings("unchecked")
//     private E normalise(E e) {
//         if (!caseSensitive && e instanceof String) {
//             return (E) ((String) e).toLowerCase(Locale.ROOT);
//         }
//         return e;
//     }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

//     @Override
//     public boolean contains(Object o) {
//         @SuppressWarnings("unchecked")
//         E key = (E) o;
//         return map.containsKey(normalise(key));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.keySet().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return map.keySet().toArray(a);
//     }

    @Override
    public <T> T[] toArray(T[] a) {
        return map.keySet().toArray(a);
    }

//     @Override
//     public boolean add(E e) {
//         return map.put(normalise(e), DUMMY) == null;
//     }

//     @Override
//     public boolean remove(Object o) {
//         @SuppressWarnings("unchecked")
//         E key = (E) o;
//         return map.remove(normalise(key)) != null;
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             changed |= add(e);
//         }
//         return changed;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         Objects.requireNonNull(c);
//         boolean changed = false;
//         Iterator<E> it = iterator();
//         while (it.hasNext()) {
//             if (!c.contains(it.next())) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean changed = false;
        for (Object o : c) {
            changed |= remove(o);
        }
        return changed;
    }

    @Override
    public void clear() {
        map.clear();
    }

    /**
     * Equality is defined by delegating to the backing {@code keySet()} of the
     * internal map, but we deliberately invoke {@code other.containsAll(this)}
     * so that any exception thrown by the {@code other} collection is
     * propagated to the caller – this matches the contract verified by the
     * unit tests.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        @SuppressWarnings("unchecked")
        Set<Object> other = (Set<Object>) o;
        if (other.size() != this.size())
            return false;
        // Delegate to the other set – this allows exceptions to bubble up.
        return other.containsAll(this);
    }

    @Override
    public int hashCode() {
        // Consistent with Set contract – sum of element hash codes.
        return map.keySet().hashCode();
    }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}