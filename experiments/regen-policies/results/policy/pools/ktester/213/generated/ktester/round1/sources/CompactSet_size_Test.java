package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class CompactSet_size_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to guarantee isolation
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set – not strictly required but demonstrates cleanup
        set.clear();
    }

    private static Stream<Arguments> basicSizeScenarios() {
        return Stream.of(// 0 – newly created set
        Arguments.of("A newly created CompactSet should be empty, therefore size() must return 0.", (Consumer<CompactSet<String>>) s -> {
        }, /* no mutation */
        0), // 3 – after adding three distinct elements
        Arguments.of("After adding three distinct elements, size() must reflect the number of stored elements (3).", (Consumer<CompactSet<String>>) s -> {
            s.add("one");
            s.add("two");
            s.add("three");
        }, 3), // 2 – add three then remove one
        Arguments.of("Adding three elements then removing one should reduce the size to 2.", (Consumer<CompactSet<String>>) s -> {
            s.add("a");
            s.add("b");
            s.add("c");
            s.remove("b");
        }, 2), // 0 – clear after non‑empty
        Arguments.of("Calling clear() on a non‑empty set must remove all entries; size() should return 0 afterwards.", (Consumer<CompactSet<String>>) s -> {
            s.add("x");
            s.add("y");
            s.clear();
        }, 0));
    }

    @Test
    void sizeIsZeroForNewSet() {
        assertEquals(0, set.size(), "A newly created CompactSet must have size 0");
        assertTrue(set.isEmpty(), "A newly created CompactSet must be empty");
    }

    @Test
    void sizeReflectsAddsAndDuplicates() {
        assertTrue(set.add("foo"));
        assertEquals(1, set.size());
        // Adding a duplicate must not change the size
        assertFalse(set.add("foo"));
        assertEquals(1, set.size());
        assertTrue(set.add("bar"));
        assertEquals(2, set.size());
    }

    @Test
    void sizeReflectsRemovals() {
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals(3, set.size());
        assertTrue(set.remove("beta"));
        assertEquals(2, set.size());
        // Removing a non‑existent element does not affect size
        assertFalse(set.remove("delta"));
        assertEquals(2, set.size());
        // Remove remaining elements
        assertTrue(set.remove("alpha"));
        assertTrue(set.remove("gamma"));
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    void sizeWithCollectionConstructor() {
        List<String> list = Arrays.asList("one", "two", "one", "three");
        CompactSet<String> fromCollection = new CompactSet<>(list);
        // Duplicates are ignored, so size should be 3
        assertEquals(3, fromCollection.size());
        assertTrue(fromCollection.containsAll(Arrays.asList("one", "two", "three")));
    }

    @Test
    void sizeAfterClear() {
        set.add("x");
        set.add("y");
        assertEquals(2, set.size());
        set.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
    }

    @Test
    void sizeWithCaseInsensitiveBuilder() {
        // Builder is part of the public API; caseSensitive(false) makes the set ignore case
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
        assertTrue(ciSet.add("Apple"));
        // Duplicate ignoring case – size must stay 1
        assertFalse(ciSet.add("apple"));
        assertEquals(1, ciSet.size());
        // Adding a distinct value increases size
        assertTrue(ciSet.add("Banana"));
        assertEquals(2, ciSet.size());
    }

    @Test
    void sizeWithSortedOrderBuilder() {
        // Sorted order does not affect size semantics
        CompactSet<String> sortedSet = CompactSet.<String>builder().sortedOrder().build();
        sortedSet.add("c");
        sortedSet.add("a");
        sortedSet.add("b");
        assertEquals(3, sortedSet.size());
        // Adding a duplicate does not change size
        assertFalse(sortedSet.add("a"));
        assertEquals(3, sortedSet.size());
    }

    /**
     * Basic size scenarios: newly created, after adds, after removal,
     * and after clear.  The {@code operation} lambda mutates the set
     * to reach the state described in the JSON case.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("basicSizeScenarios")
    void sizeBasicBehavior(String description, Consumer<CompactSet<String>> operation, int expectedSize) {
        operation.accept(set);
        assertEquals(expectedSize, set.size(), description);
    }

    /**
     * Duplicate addition scenario – adding "A" twice and "B" once.
     */
    @Test
    void sizeWithDuplicateAdditions() {
        // Add "A" twice
        assertTrue(set.add("A"));
        assertFalse(set.add("A"));
        // Add "B" once
        assertTrue(set.add("B"));
        assertEquals(2, set.size(), "Duplicates must not increase size; expected 2.");
    }

    /**
     * addAll that contains duplicates – collection ["x","y","x","z"].
     */
    @Test
    void sizeAfterAddAllContainingDuplicates() {
        Collection<String> coll = Arrays.asList("x", "y", "x", "z");
        assertTrue(set.addAll(coll));
        assertEquals(3, set.size(), "addAll should ignore duplicate entries; expected size 3.");
    }

    /**
     * Removing a non‑existent element – after adding "one","two", attempt to remove "three".
     */
    @Test
    void sizeAfterRemovingNonExistentElement() {
        set.add("one");
        set.add("two");
        assertFalse(set.remove("three"));
        assertEquals(2, set.size(), "Removing a missing element must not change size.");
    }

    /**
     * Null element handling – add null twice.
     */
    @Test
    void sizeWithNullElements() {
        assertTrue(set.add(null), "First null insertion should succeed.");
        assertFalse(set.add(null), "Second null insertion must be reported as duplicate.");
        assertEquals(1, set.size(), "Set should contain exactly one null element.");
    }

    /**
     * Large number of insertions (0‑999) – verifies no overflow and correct count.
     */
    @Test
    void sizeAfterLargeNumberOfInsertions() {
        CompactSet<Integer> intSet = new CompactSet<>();
        for (int i = 0; i < 1000; i++) {
            assertTrue(intSet.add(i));
        }
        assertEquals(1000, intSet.size(), "Size must be 1000 after inserting integers 0‑999.");
    }

    /**
     * Case‑insensitive configuration via builder – add "Apple" and "apple".
     */
    @Test
    void sizeWithCaseInsensitiveConfiguration() {
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(// case‑insensitive
        false).build();
        assertTrue(ciSet.add("Apple"));
        assertFalse(ciSet.add("apple"), "Duplicate ignoring case must not increase size.");
        assertTrue(ciSet.add("Banana"));
        assertEquals(2, ciSet.size(), "Expected size 2 after case‑insensitive handling.");
    }

    /**
     * retainAll reduces elements – keep only "a" and "b".
     */
    @Test
    void sizeAfterRetainAllReducesElements() {
        set.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(set.retainAll(Arrays.asList("a", "b")), "retainAll should succeed.");
        assertEquals(2, set.size(), "After retainAll, size must be 2.");
        assertTrue(set.containsAll(Arrays.asList("a", "b")));
        assertFalse(set.contains("c"));
    }

    /**
     * removeAll clears matching elements – remove "x" and "y".
     */
    @Test
    void sizeAfterRemoveAllClearsMatchingElements() {
        set.addAll(Arrays.asList("x", "y", "z"));
        assertTrue(set.removeAll(Arrays.asList("x", "y")), "removeAll should succeed.");
        assertEquals(1, set.size(), "Only 'z' should remain, size = 1.");
        assertTrue(set.contains("z"));
        assertFalse(set.contains("x"));
        assertFalse(set.contains("y"));
    }

    /**
     * iterator.remove() removes the element returned by the most recent {@code next()} call.
     */
    @Test
    void sizeAfterIteratorRemove() {
        set.addAll(Arrays.asList("p", "q", "r"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        // points to first element (order unspecified)
        it.next();
        assertTrue(it.hasNext());
        // second element
        String second = it.next();
        // remove the second element
        it.remove();
        assertEquals(2, set.size(), "One element removed via iterator.remove(), size must be 2.");
        assertFalse(set.contains(second), "Removed element must no longer be present.");
    }
}