package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableList_retainAll_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /* --------------------------------------------------------------
     * Parameterized tests for the "normal (not sealed)" behaviour
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("retainAll – normal (not sealed) behaviour")
    class NormalBehaviour {

        private SealableList<String> stringList;

        @BeforeEach
        void initStringList() {
            // a fresh list for each parameterized execution
            stringList = new SealableList<>(new ArrayList<>(), // never sealed in this group
            () -> false);
            stringList.add("a");
            stringList.add("b");
            stringList.add("c");
        }

        static Stream<Arguments> normalCases() {
            return Stream.of(// retain a subset – list should shrink and method returns true
            Arguments.of(Arrays.asList("a", "c"), true, Arrays.asList("a", "c")), // retain exactly the same elements – no change, returns false
            Arguments.of(Arrays.asList("a", "b", "c"), false, Arrays.asList("a", "b", "c")), // retain empty collection – list becomes empty, returns true
            Arguments.of(Collections.emptyList(), true, Collections.emptyList()), // retain collection with no common elements – list becomes empty, returns true
            Arguments.of(Arrays.asList("x", "y"), true, Collections.emptyList()));
        }

        @ParameterizedTest(name = "retainAll({0}) => changed={1}, result={2}")
        @MethodSource("normalCases")
        void testRetainAllNormalBehaviour(List<String> retainCollection, boolean expectedChanged, List<String> expectedResult) {
            // when
            boolean changed = stringList.retainAll(retainCollection);
            // then
            assertEquals(expectedChanged, changed, "retainAll should return " + expectedChanged + " for collection " + retainCollection);
            assertEquals(expectedResult.size(), stringList.size(), "Resulting list size should match expected");
            assertIterableEquals(expectedResult, stringList, "List contents after retainAll should match expected");
        }

        @Test
        void testRetainAllNullCollectionThrowsNPE() {
            assertThrows(NullPointerException.class, () -> stringList.retainAll(null), "retainAll should propagate NullPointerException when collection is null");
        }
    }

    /* --------------------------------------------------------------
     * Tests for sealed behaviour – expecting IllegalStateException
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("retainAll – sealed behaviour")
    class SealedBehaviour {

        private SealableList<String> sealedStringList;

        @BeforeEach
        void initSealedList() {
            sealedStringList = new SealableList<>(new ArrayList<>(), // always sealed
            () -> true);
            sealedStringList.add("a");
            sealedStringList.add("b");
            sealedStringList.add("c");
        }

        @Test
        void testRetainAllWhenSealedAlwaysThrows() {
            List<String> retain = Arrays.asList("a", "b");
            assertThrows(IllegalStateException.class, () -> sealedStringList.retainAll(retain), "When sealed, retainAll must throw IllegalStateException regardless of collection");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // initialise with a mutable list and the sealed‑state supplier
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @Test
    void testRetainAllRemovesUnwantedElements() {
        // given
        List<Integer> retain = Arrays.asList(20, 30, 40);
        // when
        boolean changed = list.retainAll(retain);
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(2, list.size(), "List should contain only the retained elements");
        assertTrue(list.contains(20));
        assertTrue(list.contains(30));
        assertFalse(list.contains(10));
    }

    @Test
    void testRetainAllNoChangeReturnsFalse() {
        // given
        List<Integer> retain = Arrays.asList(10, 20, 30);
        // when
        boolean changed = list.retainAll(retain);
        // then
        assertFalse(changed, "retainAll should return false when the list is unchanged");
        assertEquals(3, list.size(), "List size should remain unchanged");
        assertTrue(list.containsAll(retain));
    }

    @Test
    void testRetainAllWhenSealedThrows() {
        // given
        // seal the list
        sealedState = true;
        List<Integer> retain = Collections.singletonList(20);
        // when / then
        assertThrows(IllegalStateException.class, () -> list.retainAll(retain), "retainAll should throw IllegalStateException when the list is sealed");
    }

    @Test
    void testRetainAllWithEmptyCollectionClearsList() {
        // given
        List<Integer> empty = Collections.emptyList();
        // when
        boolean changed = list.retainAll(empty);
        // then
        assertTrue(changed, "retainAll should report a change when clearing the list");
        assertTrue(list.isEmpty(), "List should be empty after retaining an empty collection");
    }

    @Test
    void testRetainAllWithNullCollectionThrowsNPE() {
        // given
        List<Integer> nullList = null;
        // when / then
        assertThrows(NullPointerException.class, () -> list.retainAll(nullList), "retainAll should propagate NullPointerException for a null argument");
    }

    /* --------------------------------------------------------------
     * Test for underlying list that does not support modification
     * -------------------------------------------------------------- */
    @Test
    void testRetainAllPropagatesUnsupportedOperationExceptionFromUnderlyingList() {
        // given: an unmodifiable list wrapped by SealableList (still unsealed)
        List<String> base = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("a", "b", "c")));
        SealableList<String> unmodifiableSealable = new SealableList<>(base, () -> false);
        // when / then: attempting to retain a different collection should trigger
        // UnsupportedOperationException from the underlying list implementation
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableSealable.retainAll(Arrays.asList("a", "b")), "retainAll should propagate UnsupportedOperationException from an unmodifiable underlying list");
    }
}
