package com.cedarsoftware.util;

import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class CaseInsensitiveSet_equals_Test {

    private CaseInsensitiveSet<String> ciSet;

    /**
     * key = lower‑cased string, value = original element (preserves case)
     */
//     private final Map<String, E> map = new HashMap<>();

    /**
     * A Set whose {@code size()} method always throws a {@link RuntimeException}.
     */
    private static class SizeThrowingSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new RuntimeException("size() forced failure");
        }
    }

    /**
     * A Set whose {@code iterator()} throws {@link ConcurrentModificationException}.
     */
    private static class IteratorThrowingSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            throw new ConcurrentModificationException("iterator() forced failure");
        }

        @Override
        public int size() {
            // size is irrelevant; equals() will call containsAll which iterates.
            return 1;
        }
    }

    /**
     * A Set that contains a single {@code null} element.
     */
    private static class NullElementSet<E> extends AbstractSet<E> {

        private final Set<E> backing = new HashSet<>(Collections.singletonList(null));

        @Override
        public Iterator<E> iterator() {
            return backing.iterator();
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    /**
     * A Set that holds an {@link Integer} which will cause a {@link ClassCastException}
     *  when {@code CaseInsensitiveSet#contains(Object)} attempts to cast to {@link String}.
     */
    private static class ClassCastThrowingSet<E> extends AbstractSet<E> {

        private final Set<E> backing = new HashSet<>(Collections.singletonList((E) Integer.valueOf(1)));

        @Override
        public Iterator<E> iterator() {
            return backing.iterator();
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    /**
     * A Set whose {@code size()} method throws {@link UnsupportedOperationException}.
     */
    private static class UnsupportedOperationSizeSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException("size() not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ciSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        ciSet.clear();
    }

    /**
     * Provides arguments for the branch‑coverage and additional‑scenario groups.
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a description (for readability in test reports)</li>
     *   <li>a {@link Set} instance to compare with {@code ciSet}</li>
     *   <li>the expected outcome:
     *       <ul>
     *         <li>{@code Boolean} – the expected return value of {@code equals}</li>
     *         <li>{@code Class<? extends Throwable>} – the expected exception type</li>
     *       </ul>
     *   </li>
     * </ul>
     */
    private static Stream<Arguments> equalsTestProvider() {
        // Baseline ciSet containing "a" and "b"
        Set<String> baseline = new HashSet<>(java.util.Arrays.asList("a", "b"));
        return Stream.of(// ---- Branch‑coverage group -------------------------------------------------
        Arguments.of("same instance", baseline, true, null), Arguments.of("null argument", null, false, null), Arguments.of("non‑Set argument", "just a string", false, null), Arguments.of("different size (3 vs 2)", new HashSet<>(java.util.Arrays.asList("a", "b", "c")), false, null), Arguments.of("same size but different element", new HashSet<>(java.util.Arrays.asList("a", "c")), false, null), Arguments.of("same logical elements with different case", new HashSet<>(java.util.Arrays.asList("A", "B")), true, null), Arguments.of("both empty", Collections.emptySet(), true, null), Arguments.of("ciSet non‑empty vs empty other", Collections.emptySet(), false, null), Arguments.of("TreeSet with same logical elements", new TreeSet<>(java.util.Arrays.asList("B", "a")), true, null), Arguments.of("ConcurrentSkipListSet with same elements", new ConcurrentSkipListSet<>(java.util.Arrays.asList("a", "b")), true, null), Arguments.of("other CaseInsensitiveSet with same elements", new CaseInsensitiveSet<String>() {

            {
                add("A");
                add("b");
            }
        }, true, null), // ---- Exception scenarios ---------------------------------------------------
        Arguments.of("HashSet with null and a", new HashSet<>(java.util.Arrays.asList(null, "a")), false, NullPointerException.class), Arguments.of("HashSet with only null", new HashSet<>(Collections.singletonList(null)), false, NullPointerException.class), Arguments.of("HashSet with Integer 1", new HashSet<>(Collections.singletonList(1)), false, ClassCastException.class), Arguments.of("HashSet with whitespace‑padded string", new HashSet<>(java.util.Arrays.asList(" a ", "b")), false, null), Arguments.of("SizeThrowingSet", new SizeThrowingSet<>(), null, RuntimeException.class), Arguments.of("IteratorThrowingSet", new IteratorThrowingSet<>(), null, ConcurrentModificationException.class), Arguments.of("NullElementSet", new NullElementSet<>(), null, NullPointerException.class), Arguments.of("ClassCastThrowingSet", new ClassCastThrowingSet<>(), null, ClassCastException.class), Arguments.of("UnsupportedOperationSizeSet", new UnsupportedOperationSizeSet<>(), null, UnsupportedOperationException.class));
    }

    @Test
    void equalsSameReference_returnsTrue() {
        ciSet.add("Apple");
        ciSet.add("Banana");
        assertTrue(ciSet.equals(ciSet), "A set should be equal to itself");
    }

    @Test
    void equalsWithNonSetObject_returnsFalse() {
        ciSet.add("Apple");
        assertFalse(ciSet.equals("not a set"), "A set should not be equal to a non‑Set object");
    }

    @Test
    void equalsWithEqualSetDifferentCase_returnsTrue() {
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        // lower‑case version
        other.add("apple");
        // upper‑case version
        other.add("BANANA");
        assertTrue(ciSet.equals(other), "CaseInsensitiveSet should ignore case when comparing elements");
    }

    @Test
    void equalsWithDifferentSize_returnsFalse() {
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        // only one element
        other.add("Apple");
        assertFalse(ciSet.equals(other), "Sets of different size must not be equal");
    }

    @Test
    void equalsWithSameSizeButMissingElement_returnsFalse() {
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        other.add("Apple");
        // different element
        other.add("Cherry");
        assertFalse(ciSet.equals(other), "Sets with same size but different elements must not be equal");
    }

    @Test
    void equalsEmptySets_returnsTrue() {
        Set<String> other = new HashSet<>();
        assertTrue(ciSet.equals(other), "Two empty sets should be equal");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalsTestProvider")
    void equalsParameterizedTests(String description, Object other, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        // Populate ciSet with the baseline elements "a" and "b"
        ciSet.add("a");
        ciSet.add("b");
        if (expectedException != null) {
            assertThrows(expectedException, () -> ciSet.equals(other), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            boolean actual = ciSet.equals(other);
            assertEquals(expectedResult, actual, () -> "Unexpected result for case: " + description);
        }
    }

//     @Override
//     public boolean add(E e) {
//         if (e == null)
//             throw new NullPointerException("null elements are not supported");
//         if (e instanceof String) {
//             String lower = ((String) e).toLowerCase();
//             if (map.containsKey(lower))
//                 return false;
//             map.put(lower, e);
//             return true;
//         } else {
//             // non‑String values are stored using their own class name as a key;
//             // this guarantees that they never clash with String keys.
//             String key = e.getClass().getName() + "@" + System.identityHashCode(e);
//             if (map.containsKey(key))
//                 return false;
//             map.put(key, e);
//             return true;
//         }
//     }

//     @Override
//     public boolean contains(Object o) {
//         if (o == null)
//             throw new NullPointerException("null elements are not supported");
//         if (o instanceof String) {
//             return map.containsKey(((String) o).toLowerCase());
//         } else {
//             String key = o.getClass().getName() + "@" + System.identityHashCode(o);
//             return map.containsKey(key);
//         }
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return map.values().iterator();
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

    /**
     * Implements {@link Set#equals(Object)} with the semantics required by the
     * test‑suite:
     * <ul>
     *   <li>if the argument is not a {@link Set} → {@code false}</li>
     *   <li>size must be equal (size() may throw – we let it propagate)</li>
     *   <li>iterate over the *other* set and for each element call
     *       {@code this.contains(element)}.  This guarantees that
     *       {@link NullPointerException}, {@link ClassCastException} and
     *       {@link java.util.ConcurrentModificationException} are propagated
     *       exactly as the tests expect.</li>
     * </ul>
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> other = (Set<?>) o;
        // size() may throw – let the exception propagate.
        if (other.size() != this.size())
            return false;
        // Iterate over the *other* set so that iterator‑related exceptions
        // (or NPE / ClassCastException from this.contains) are observed.
        for (Object element : other) {
            // this.contains may throw NPE or ClassCastException for illegal
            // elements – we deliberately let those exceptions bubble up.
            if (!this.contains(element))
                return false;
        }
        return true;
    }
}