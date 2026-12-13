package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Unit tests for {@link ConcurrentNavigableSetNullSafe#isEmpty()}.
 *
 * The tests cover:
 * <ul>
 *   <li>empty and non‑empty internal sets</li>
 *   <li>removal of all elements</li>
 *   <li>presence of a {@code null} element</li>
 *   <li>clear(), pollFirst() and pollLast() behaviours</li>
 *   <li>concurrent modifications</li>
 *   <li>exceptional situations (null internalSet, internalSet throwing)</li>
 * </ul>
 *
 * No private members are accessed directly except where a test deliberately
 * manipulates them via reflection to simulate error conditions.
 */
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_isEmpty_Test {

    /** Instance created with the default (natural‑order) constructor. */
    private NavigableSet<String> defaultSet;

    /** Instance created with a custom comparator (allows null). */
    private NavigableSet<String> comparatorSet;

    /** Instance created from an existing collection. */
    private NavigableSet<Integer> collectionSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test method to guarantee isolation.
        defaultSet = new ConcurrentNavigableSetNullSafe<>();

        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        comparatorSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);

        Collection<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
        collectionSet = new ConcurrentNavigableSetNullSafe<>(numbers);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the sets in case a test fails before cleanup.
        defaultSet.clear();
        comparatorSet.clear();
        collectionSet.clear();
    }

    /* --------------------------------------------------------------------- */
    /*  Basic empty / non‑empty scenarios                                    */
    /* --------------------------------------------------------------------- */

    @Test
    void testIsEmptyEmptyInternalSet() {
        // The newly created set must be empty.
        assertTrue(defaultSet.isEmpty(),
                "A newly created default set must report empty");
    }

    @Test
    void testIsEmptyNonEmptyInternalSet() {
        defaultSet.add("alpha");
        defaultSet.add("beta");
        assertFalse(defaultSet.isEmpty(),
                "Set containing elements must report non‑empty");
    }

    @Test
    void testIsEmptyAfterAllElementsRemoved() {
        defaultSet.add("one");
        defaultSet.add("two");
        assertFalse(defaultSet.isEmpty(), "Pre‑condition: set is non‑empty");

        defaultSet.remove("one");
        defaultSet.remove("two");
        assertTrue(defaultSet.isEmpty(),
                "After removing all elements the set must be empty");
    }

    @Test
    void testIsEmptyWithNullElement() {
        // Null is allowed via the null‑safe implementation.
        defaultSet.add(null);
        assertFalse(defaultSet.isEmpty(),
                "Set containing a null sentinel must be non‑empty");
        assertTrue(defaultSet.contains(null),
                "The set should report that it contains null");
    }

    @Test
    void testIsEmptyAfterClear() {
        defaultSet.add("x");
        defaultSet.add("y");
        defaultSet.clear();
        assertTrue(defaultSet.isEmpty(),
                "After clear() the set must be empty");
    }

    /* --------------------------------------------------------------------- */
    /*  pollFirst / pollLast scenarios                                        */
    /* --------------------------------------------------------------------- */

    @Test
    void testIsEmptyAfterPollFirstRemovesLastElement() {
        defaultSet.add("only");
        assertEquals("only", defaultSet.pollFirst(),
                "pollFirst should return the sole element");
        assertTrue(defaultSet.isEmpty(),
                "Set must be empty after pollFirst removes the last element");
    }

    @Test
    void testIsEmptyAfterPollLastRemovesLastElement() {
        defaultSet.add("only");
        assertEquals("only", defaultSet.pollLast(),
                "pollLast should return the sole element");
        assertTrue(defaultSet.isEmpty(),
                "Set must be empty after pollLast removes the last element");
    }

    /* --------------------------------------------------------------------- */
    /*  Constructor‑based tests                                               */
    /* --------------------------------------------------------------------- */

    @Test
    void testIsEmptyWithComparatorConstructor() {
        assertTrue(comparatorSet.isEmpty(),
                "Comparator‑based set should start empty");
        comparatorSet.add("short");
        comparatorSet.add("muchLonger");
        comparatorSet.add(null);
        assertFalse(comparatorSet.isEmpty(),
                "After adding elements (including null) the set must be non‑empty");
        assertEquals(3, comparatorSet.size(),
                "Size must reflect all added elements");
    }

    @Test
    void testIsEmptyWithCollectionConstructor() {
        // The collection constructor pre‑populates the set.
        assertFalse(collectionSet.isEmpty(),
                "Set built from a non‑empty collection must not be empty");
        assertEquals(5, collectionSet.size(),
                "Size must match the source collection");

        collectionSet.clear();
        assertTrue(collectionSet.isEmpty(),
                "After clear() the collection‑based set must be empty");
    }

    /* --------------------------------------------------------------------- */
    /*  Concurrency test                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    void testIsEmptyConcurrentModification() throws InterruptedException {
        final NavigableSet<Integer> concurrentSet = new ConcurrentNavigableSetNullSafe<>();

        Thread writer = new Thread(() -> {
            for (int i = 0; i < 1_000; i++) {
                concurrentSet.add(i);
            }
        });

        Thread reader = new Thread(() -> {
            // Initially empty.
            assertTrue(concurrentSet.isEmpty(),
                    "Set should be empty before writer starts");
            try {
                // Give writer a chance to add at least one element.
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
            }
            // After a short pause the writer most likely added something.
            assertFalse(concurrentSet.isEmpty(),
                    "Set should be non‑empty after writer added elements");
        });

        writer.start();
        reader.start();

        writer.join();
        reader.join();

        // Final sanity check.
        assertEquals(1_000, concurrentSet.size(),
                "All elements must have been added");
    }

    /* --------------------------------------------------------------------- */
    /*  Error‑handling scenarios (reflection / mocking)                     */
    /* --------------------------------------------------------------------- */

    @Test
    void testIsEmptyWhenInternalSetIsNull() throws Exception {
        // Use reflection to set the private final field to null.
        setInternalSetViaReflection(defaultSet, null);
        // The method dereferences internalSet, so a NPE is expected.
        assertThrows(NullPointerException.class, defaultSet::isEmpty,
                "Calling isEmpty() when internalSet is null must throw NPE");
    }

    @Test
    void testIsEmptyPropagatesInternalSetException() throws Exception {
        // Create a mock NavigableSet that throws an IllegalStateException on isEmpty().
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = mock(NavigableSet.class);
        when(mockSet.isEmpty()).thenThrow(new IllegalStateException("boom"));

        // Inject the mock into a fresh instance.
        ConcurrentNavigableSetNullSafe<String> victim = new ConcurrentNavigableSetNullSafe<>();
        setInternalSetViaReflection(victim, mockSet);

        IllegalStateException ex = assertThrows(IllegalStateException.class, victim::isEmpty,
                "Exception from internalSet.isEmpty() must be propagated");
        assertEquals("boom", ex.getMessage(),
                "Propagated exception message must match the original");
    }

    /* --------------------------------------------------------------------- */
    /*  Helper method for reflection manipulation                             */
    /* --------------------------------------------------------------------- */

    /**
     * Sets the private {@code internalSet} field of a {@link ConcurrentNavigableSetNullSafe}
     * instance via reflection. This method is used only in tests that need to
     * simulate abnormal internal state.
     *
     * @param target the instance whose field should be modified
     * @param newValue the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setInternalSetViaReflection(Object target, Object newValue) throws Exception {
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(target, newValue);
    }
}