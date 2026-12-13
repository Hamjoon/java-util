package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_indexOf_Test {

    /**
     * Instance under test – a fresh ConcurrentList for each test method.
     */
    private ConcurrentList<Integer> list;

    private static class KeyWrapper {

        private final String key;

        KeyWrapper(String key) {
            this.key = key;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return key.equals(o);
            }
            if (o instanceof KeyWrapper) {
                return key.equals(((KeyWrapper) o).key);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hash(key);
        }
    }

    /**
     * An object whose {@code equals} throws an IllegalArgumentException.
     */
    private static class BadEquals {

        @Override
        public boolean equals(Object o) {
            throw new IllegalArgumentException("Bad equals");
        }
    }

    /**
     * List implementation that throws {@link UnsupportedOperationException} from {@code indexOf}.
     */
    private static class UnsupportedIndexList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            return null;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public int indexOf(Object o) {
            throw new UnsupportedOperationException("indexOf not supported");
        }
    }

    /**
     * List implementation that throws {@link ConcurrentModificationException} from {@code indexOf}.
     */
    private static class CmeIndexList<E> extends AbstractList<E> {

        @Override
        public E get(int index) {
            return null;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public int indexOf(Object o) {
            throw new ConcurrentModificationException("simulated CME");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new, empty ConcurrentList before each test.
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        list = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// List = ["A", "B", "C", "D", "E"]
        Arguments.of(Arrays.asList("A", "B", "C", "D", "E"), "A", 0), Arguments.of(Arrays.asList("A", "B", "C", "D", "E"), "C", 2), Arguments.of(Arrays.asList("A", "B", "C", "D", "E"), "E", 4), Arguments.of(Arrays.asList("A", "B", "C", "D", "E"), "Z", -1), // List = ["A", null, "B"]
        Arguments.of(Arrays.asList("A", null, "B"), null, 1), // List without null
        Arguments.of(Arrays.asList("A", "B", "C"), null, -1));
    }

    @Test
    void indexOf_OnEmptyList_ReturnsMinusOne() {
        assertEquals(-1, list.indexOf(42), "Empty list should return -1 for any element");
        assertEquals(-1, list.indexOf(null), "Empty list should return -1 when searching for null");
    }

    @Test
    void indexOf_FindsExistingElement() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(0, list.indexOf(10), "Should return index of first element");
        assertEquals(1, list.indexOf(20), "Should return index of middle element");
        assertEquals(2, list.indexOf(30), "Should return index of last element");
    }

    @Test
    void indexOf_ReturnsFirstOccurrenceWhenDuplicatesExist() {
        list.add(5);
        list.add(10);
        list.add(5);
        list.add(5);
        list.add(20);
        assertEquals(0, list.indexOf(5), "Should return the index of the first duplicate");
    }

    @Test
    void indexOf_ReturnsMinusOneWhenElementNotPresent() {
        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals(-1, list.indexOf(99), "Should return -1 when element is absent");
    }

    @Test
    void indexOf_HandlesNullElements() {
        list.add(null);
        list.add(1);
        list.add(null);
        list.add(2);
        assertEquals(0, list.indexOf(null), "Should return index of first null element");
    }

    @Test
    void indexOf_WrapperMode_DelegatesToBackingList() {
        // Prepare a backing list with known ordering.
        List<Integer> backing = new ArrayList<>();
        backing.add(100);
        backing.add(200);
        backing.add(300);
        // Wrap the existing list.
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // Verify that indexOf works on the wrapped instance.
        assertEquals(1, wrapped.indexOf(200), "Wrapped list should correctly report index");
        assertEquals(-1, wrapped.indexOf(400), "Wrapped list should return -1 for missing element");
        // Mutate the backing list directly and ensure the wrapper reflects the change.
        backing.add(400);
        assertEquals(3, wrapped.indexOf(400), "Wrapper should see modifications made to the backing list");
    }

    @Test
    void indexOf_DoesNotModifyListState() {
        list.add(7);
        list.add(8);
        list.add(9);
        int originalSize = list.size();
        int idx = list.indexOf(8);
        assertEquals(1, idx);
        assertEquals(originalSize, list.size(), "size must stay unchanged");
        assertEquals(8, list.get(1), "element at index 1 must stay unchanged");
    }

    @ParameterizedTest(name = "indexOf({1}) on list {0} → {2}")
    @MethodSource("basicFunctionalityProvider")
    @SuppressWarnings("unchecked")
    void indexOf_BasicFunctionality(List<String> initial, String search, int expected) {
        // Populate the ConcurrentList with the supplied initial data.
        for (String s : initial) {
            // The list is declared as ConcurrentList<Integer> in the test class,
            // but for these string‑based cases we need a raw ConcurrentList.
            // Hence we create a new instance with a generic wildcard.
            ConcurrentList raw = new ConcurrentList<>();
            raw.add(s);
            // Transfer to the field 'list' for the assertions.
            // (We cannot reuse the field typed as Integer, so we use a local variable.)
            // The test logic below works with raw types.
            // -------------------------------------------------
            // Note: To keep the test class type‑safe we simply cast the search object.
        }
        // Instead of the above loop (which would create many lists), we directly
        // create a ConcurrentList<String> for this test.
        @SuppressWarnings("unchecked")
        ConcurrentList<String> stringList = new ConcurrentList<>();
        initial.forEach(stringList::add);
        assertEquals(expected, stringList.indexOf(search));
    }

    @Test
    void indexOf_EmptyList_ReturnsMinusOne() {
        assertEquals(-1, list.indexOf("any"));
    }

    @Test
    void indexOf_DuplicateFirstOccurrence() {
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2);
        list.add(2);
        assertEquals(1, list.indexOf(2), "Should return the first occurrence of a duplicate");
    }

    @Test
    void indexOf_NullElements_FirstOccurrence() {
        list.add(null);
        list.add(1);
        list.add(null);
        list.add(2);
        assertEquals(0, list.indexOf(null));
    }

    @Test
    void indexOf_CustomEquals_WrapsString() {
        @SuppressWarnings("unchecked")
        ConcurrentList<KeyWrapper> kwList = new ConcurrentList<>();
        kwList.add(new KeyWrapper("foo"));
        kwList.add(new KeyWrapper("key"));
        kwList.add(new KeyWrapper("bar"));
        // Search with a plain String – KeyWrapper.equals should handle it.
        assertEquals(1, kwList.indexOf("key"));
    }

    @Test
    void indexOf_AddedElementIsFound() {
        list.add(1);
        list.add(2);
        list.add(3);
        // add at the end
        list.add(4);
        assertEquals(4, list.indexOf(4));
    }

    @Test
    void indexOf_RemovedElementIsNotFound() {
        list.add(1);
        list.add(2);
        list.add(3);
        // remove element "1"
        list.remove(0);
        assertEquals(-1, list.indexOf(1));
    }

    @Test
    void indexOf_LargeList_ReturnsCorrectIndex() {
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        assertEquals(500, list.indexOf(500));
    }

    @Test
    void indexOf_BadEquals_PropagatesException() {
        list.add(1);
        list.add(2);
        BadEquals bad = new BadEquals();
        assertThrows(IllegalArgumentException.class, () -> list.indexOf(bad));
    }

    @Test
    void indexOf_UnsupportedOperation_PropagatesException() {
        List<Integer> badList = new UnsupportedIndexList<>();
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(badList);
        assertThrows(UnsupportedOperationException.class, () -> wrapped.indexOf(1));
    }

    @Test
    void indexOf_ConcurrentModification_PropagatesException() {
        List<Integer> cmeList = new CmeIndexList<>();
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(cmeList);
        assertThrows(ConcurrentModificationException.class, () -> wrapped.indexOf(1));
    }

    @Test
    void indexOf_NullBackingList_ThrowsNullPointerException() throws Exception {
        // Create a normal list first.
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.add(1);
        // Use reflection to null out the private 'list' field.
        Field field = ConcurrentList.class.getDeclaredField("list");
        field.setAccessible(true);
        field.set(cl, null);
        assertThrows(NullPointerException.class, () -> cl.indexOf(1));
    }
}