package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;

class CaseInsensitiveSet_equals_Test {

    private CaseInsensitiveSet<String> ciSet;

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
        // Ensure the instance is cleared between tests.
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
        // Prepare a baseline ciSet containing "a" and "b"
        Set<String> baseline = new HashSet<>(Arrays.asList("a", "b"));
        return Stream.of(// ---- Branch coverage group -------------------------------------------------
        Arguments.of("same instance", baseline, true, null), Arguments.of("null argument", null, false, null), Arguments.of("non‑Set argument", "just a string", false, null), Arguments.of("different size (3 vs 2)", new HashSet<>(Arrays.asList("a", "b", "c")), false, null), Arguments.of("same size but different element", new HashSet<>(Arrays.asList("a", "c")), false, null), Arguments.of("same logical elements with different case", new HashSet<>(Arrays.asList("A", "B")), true, null), // ---- Additional scenarios --------------------------------------------------
        Arguments.of("both empty", Collections.emptySet(), true, null), Arguments.of("ciSet non‑empty vs empty other", Collections.emptySet(), false, null), Arguments.of("TreeSet with same logical elements", new TreeSet<>(Arrays.asList("B", "a")), true, null), Arguments.of("ConcurrentSkipListSet with same elements", new ConcurrentSkipListSet<>(Arrays.asList("a", "b")), true, null), Arguments.of("other CaseInsensitiveSet with same elements", new CaseInsensitiveSet<String>() {

            {
                add("A");
                add("b");
            }
        }, true, null), Arguments.of("HashSet with null and a", new HashSet<>(Arrays.asList(null, "a")), false, null), Arguments.of("HashSet with only null", new HashSet<>(Collections.singletonList(null)), false, null), Arguments.of("HashSet with Integer 1", new HashSet<>(Collections.singletonList(1)), false, null), Arguments.of("HashSet with whitespace‑padded string", new HashSet<>(Arrays.asList(" a ", "b")), false, null), // ---- Exception scenarios ---------------------------------------------------
        Arguments.of("SizeThrowingSet", new SizeThrowingSet<>(), null, RuntimeException.class), Arguments.of("IteratorThrowingSet", new IteratorThrowingSet<>(), null, ConcurrentModificationException.class), Arguments.of("NullElementSet", new NullElementSet<>(), null, NullPointerException.class), Arguments.of("ClassCastThrowingSet", new ClassCastThrowingSet<>(), null, ClassCastException.class), Arguments.of("UnsupportedOperationSizeSet", new UnsupportedOperationSizeSet<>(), null, UnsupportedOperationException.class));
    }

    @Test
    void equalsSameReference_returnsTrue() {
        // given
        ciSet.add("Apple");
        ciSet.add("Banana");
        // when / then
        assertTrue(ciSet.equals(ciSet), "A set should be equal to itself");
    }

    @Test
    void equalsWithNonSetObject_returnsFalse() {
        // given
        ciSet.add("Apple");
        // when / then
        assertFalse(ciSet.equals("not a set"), "A set should not be equal to a non‑Set object");
    }

    @Test
    void equalsWithEqualSetDifferentCase_returnsTrue() {
        // given
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        // lower‑case version
        other.add("apple");
        // upper‑case version
        other.add("BANANA");
        // when / then
        assertTrue(ciSet.equals(other), "CaseInsensitiveSet should ignore case when comparing elements");
    }

    @Test
    void equalsWithDifferentSize_returnsFalse() {
        // given
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        // only one element
        other.add("Apple");
        // when / then
        assertFalse(ciSet.equals(other), "Sets of different size must not be equal");
    }

    @Test
    void equalsWithSameSizeButMissingElement_returnsFalse() {
        // given
        ciSet.add("Apple");
        ciSet.add("Banana");
        Set<String> other = new HashSet<>();
        other.add("Apple");
        // different element
        other.add("Cherry");
        // when / then
        assertFalse(ciSet.equals(other), "Sets with same size but different elements must not be equal");
    }

    @Test
    void equalsEmptySets_returnsTrue() {
        // given: both sets are empty
        Set<String> other = new HashSet<>();
        // when / then
        assertTrue(ciSet.equals(other), "Two empty sets should be equal");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalsTestProvider")
    void equalsParameterizedTests(String description, Object other, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        // Populate ciSet with the baseline elements "a" and "b"
        ciSet.add("a");
        ciSet.add("b");
        if (expectedException != null) {
            // When an exception is expected we verify that it propagates.
            assertThrows(expectedException, () -> ciSet.equals(other), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            // Normal boolean outcome
            boolean actual = ciSet.equals(other);
            assertEquals(expectedResult, actual, () -> "Unexpected result for case: " + description);
        }
    }
}
