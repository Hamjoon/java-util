package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactSet_add_Test {

    private TestCompactSet<String> set;

    // threshold = 10 for bulk‑add tests
    private TestCompactSet<String> largeSet;

    /**
     * A concrete subclass that lets us control the compactSize threshold.
     */
    private static class TestCompactSet<E> extends CompactSet<E> {

        private final int threshold;

        TestCompactSet(int threshold) {
            this.threshold = threshold;
        }

        @Override
        protected int compactSize() {
            return threshold;
        }

        @Override
        protected Set<E> getNewSet() {
            return new HashSet<>();
        }

        @Override
        protected Set<E> getNewSet(int size) {
            return new HashSet<>(size);
        }
    }

    /**
     * Sub‑class used for the “null Set from getNewSet(int)” scenario.
     */
    private static class NullSetCompactSet<E> extends TestCompactSet<E> {

        NullSetCompactSet(int threshold) {
            super(threshold);
        }

        @Override
        protected Set<E> getNewSet(int size) {
            // Force a null Set to trigger NPE during transition.
            return null;
        }
    }

    /**
     * Simple Set implementation that always throws UnsupportedOperationException on add().
     */
    private static class ExplodingSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Small threshold to test array‑to‑Set transition quickly.
        set = new TestCompactSet<>(2);
        // Larger threshold for tests that need many array inserts without transition.
        largeSet = new TestCompactSet<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        set = null;
    }

    /**
     * Parameter source for the “Add elements until just before compactSize threshold” group.
     */
    private static Stream<String> arrayGrowthItems() {
        return Stream.of("e1", "e2", "e3", "e4");
    }

    @Test
    void addToEmptyCreatesArrayAndReturnsTrue() {
        assertTrue(set.add("first"));
        assertEquals(1, set.size());
        assertTrue(set.contains("first"));
    }

    @Test
    void addDuplicateReturnsFalseAndDoesNotChangeSize() {
        assertTrue(set.add("dup"));
        assertFalse(set.add("dup"));
        assertEquals(1, set.size());
    }

    @Test
    void addWhenArrayBelowCompactSizeExpandsArray() {
        assertTrue(set.add("one"));
        // size == compactSize (2) but still array
        assertTrue(set.add("two"));
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
    }

    @Test
    void addWhenArrayAtCompactSizeSwitchesToSet() {
        // Fill up to the compactSize (2) first.
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        // The third distinct element forces a switch to a Set.
        assertTrue(set.add("c"));
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        // Adding a duplicate after the switch must still return false.
        assertFalse(set.add("b"));
        assertEquals(3, set.size());
    }

    @ParameterizedTest(name = "add ''{0}'' to array storage (threshold 10) – expect true")
    @MethodSource("arrayGrowthItems")
    void addMultipleElementsWhileStayingInArray(String item) {
        // Using largeSet with a high threshold ensures we stay in array storage.
        assertTrue(largeSet.add(item), "Adding " + item + " should succeed");
        assertTrue(largeSet.contains(item), "Set must contain " + item);
    }

    @Test
    void addElementCausingTransitionToSetStorage() {
        // Populate up to compactSize (2) using the default small‑threshold set.
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        // Adding the third distinct element triggers transition to a Set.
        assertTrue(set.add("c"));
        assertEquals(3, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
    }

    @Test
    void addDuplicateWhenUsingSetStorage() {
        // Force transition first.
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        // now internal val is a Set
        assertTrue(set.add("z"));
        // Duplicate add should be delegated to Set.add and return false.
        assertFalse(set.add("z"));
        assertEquals(3, set.size());
    }

    @Test
    void addNullElementHandling() {
        assertTrue(set.add(null), "First null insertion should succeed");
        assertFalse(set.add(null), "Second null insertion should be detected as duplicate");
        assertEquals(1, set.size());
        assertTrue(set.contains(null), "Set must contain null");
    }

    @Test
    void addAfterClearBehavesLikeEmpty() {
        assertTrue(set.add("temp"));
        assertEquals(1, set.size());
        // internal storage reset to EMPTY_SET
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear");
        assertTrue(set.add("new"));
        assertEquals(1, set.size());
        assertTrue(set.contains("new"));
    }

    @Test
    void addWithCorruptedInternalStorageThrowsClassCastException() throws Exception {
        // Force the private field 'val' to an illegal type (String).
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(set, "corrupted");
        // The next call to add() will attempt to treat 'val' as an Object[] and fail.
        assertThrows(ClassCastException.class, () -> set.add("any"));
    }

    @Test
    void addWhenUnderlyingSetThrowsExceptionPropagates() throws Exception {
        // Replace internal val with an ExplodingSet instance.
        Field valField = CompactSet.class.getDeclaredField("val");
        valField.setAccessible(true);
        valField.set(set, new ExplodingSet<>());
        // The exception should bubble up unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.add("trigger"));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void addTriggersTransitionToNullSetResultsInNullPointerException() {
        // Use the subclass that returns null from getNewSet(int).
        NullSetCompactSet<String> nullSet = new NullSetCompactSet<>(2);
        // Fill up to compactSize (2) – still array storage.
        assertTrue(nullSet.add("first"));
        assertTrue(nullSet.add("second"));
        // The next addition forces transition; getNewSet(int) returns null.
        assertThrows(NullPointerException.class, () -> nullSet.add("third"));
    }
}
