package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableList_add_Test {

    /**
     * The list under test.
     */
    private SealableList<Integer> list;

    /**
     * A mutable flag used by the supplier to indicate the sealed state.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that returns the current value of {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts in an un‑sealed state and contains three elements.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up after each test.
        list = null;
    }

    static Stream<Arguments> normalAddProvider() {
        return Stream.of(Arguments.of("Add regular string", "firstElement", false), Arguments.of("Add null element", null, true));
    }

    static Stream<Arguments> sealedAddProvider() {
        return Stream.of(Arguments.of("Add regular element while sealed", "sealedElement"), Arguments.of("Add null while sealed", null));
    }

    /**
     * Verify that a normal add operation works and updates size/contents.
     */
    @Test
    void testAdd_Normal() {
        assertFalse(list.isEmpty(), "List should not be empty after set‑up");
        assertEquals(3, list.size(), "Initial size should be 3");
        list.add(40);
        assertTrue(list.contains(40), "List should contain the newly added element");
        assertEquals(4, list.size(), "Size should increase after add");
    }

    /**
     * Adding an element while the list is sealed must throw {@link UnsupportedOperationException}.
     */
    @Test
    void testAdd_WhenSealed_Throws() {
        // seal the list
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.add(50), "Adding while sealed should throw UnsupportedOperationException");
    }

    /**
     * Adding a null element is allowed (the underlying list permits it).
     */
    @Test
    void testAdd_NullElement() {
        list.add(null);
        assertEquals(4, list.size(), "Size should increase when null is added");
        assertTrue(list.contains(null), "List should contain the null element");
    }

    /**
     * Adding after a previous seal/unseal cycle works as expected.
     */
    @Test
    void testAdd_AfterSealAndUnseal() {
        // Seal, attempt add (fails), then unseal and add (succeeds)
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.add(60));
        // unseal
        sealedState = false;
        list.add(60);
        assertTrue(list.contains(60));
        assertEquals(4, list.size());
    }

    /**
     * Adding via the constructor that receives an existing List works the same way.
     */
    @Test
    void testAdd_WithExistingBackingList() {
        List<Integer> backing = new ArrayList<>();
        backing.add(1);
        backing.add(2);
        SealableList<Integer> custom = new SealableList<>(backing, sealedSupplier);
        custom.add(3);
        assertEquals(3, custom.size());
        assertTrue(custom.containsAll(List.of(1, 2, 3)));
    }

    /**
     * Adding an element while the list is sealed must throw {@link IllegalStateException}.
     */
    @Test
    void testAdd_WhenSealed_ThrowsIllegalStateException() {
        // seal the list
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> list.add(50), "Adding while sealed should throw IllegalStateException");
    }

    /**
     * Group: add(T) – normal operation (list not sealed)
     *
     * Covers:
     *   - adding a regular element,
     *   - adding a null element,
     *   - adding a second element to verify ordering.
     */
    @ParameterizedTest(name = "{index}: add {0}")
    @MethodSource("normalAddProvider")
    void testAdd_NormalOperation(String description, String element, boolean expectNull) {
        // Use a String‑typed SealableList for this group
        SealableList<String> stringList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        assertEquals(0, stringList.size());
        boolean result = stringList.add(element);
        assertTrue(result, "add should return true");
        assertEquals(1, stringList.size(), "Size should be 1 after first add");
        if (expectNull) {
            assertNull(stringList.get(0), "First element should be null");
        } else {
            assertEquals(element, stringList.get(0), "Stored element should match the added value");
        }
        // Add a second element to verify order preservation
        String second = "secondElement";
        result = stringList.add(second);
        assertTrue(result);
        assertEquals(2, stringList.size());
        assertEquals(second, stringList.get(1), "Second element should be at index 1");
    }

    /**
     * Group: add(T) – sealed list throws IllegalStateException
     *
     * The list is sealed before each add attempt; the operation must fail
     * and the list must remain unchanged.
     */
    @ParameterizedTest(name = "{index}: sealed add {0}")
    @MethodSource("sealedAddProvider")
    void testAdd_SealedThrows(String description, Object element) {
        // Use an Object list for the null‑element case; a String list for the other case.
        SealableList<Object> sealedList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        sealedList.add(1);
        sealedList.add(2);
        // seal the list
        sealedState = true;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealedList.add(element), "Adding while sealed must throw IllegalStateException");
        assertNotNull(ex);
        // Verify state unchanged
        assertEquals(2, sealedList.size(), "Size must stay unchanged after exception");
        assertEquals(1, sealedList.get(0));
        assertEquals(2, sealedList.get(1));
    }

    /**
     * Group: add(T) – sealed list state unchanged after exception
     *
     * Pre‑populate with two known elements, seal, attempt add, verify exception
     * and that original elements are untouched.
     */
    @Test
    void testAdd_SealedStateUnchangedAfterException() {
        SealableList<String> sealedList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        sealedList.add("alpha");
        sealedList.add("beta");
        // seal
        sealedState = true;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sealedList.add("newItem"));
        assertNotNull(ex);
        assertEquals(2, sealedList.size());
        assertEquals("alpha", sealedList.get(0));
        assertEquals("beta", sealedList.get(1));
    }

    /**
     * Group: add(T) – underlying unmodifiable list propagates UnsupportedOperationException
     */
    @Test
    void testAdd_UnmodifiableBackingList_PropagatesUOE() {
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        SealableList<String> sealable = new SealableList<>(unmodifiable, sealedSupplier);
        // List is not sealed, so the check passes and the delegate throws UOE.
        assertThrows(UnsupportedOperationException.class, () -> sealable.add("any"), "Underlying unmodifiable list should cause UnsupportedOperationException");
    }

    /**
     * Group: add(T) – add after many successful adds (stress test)
     */
    @Test
    void testAdd_StressLargeList() {
        // Prepare a list with 1000 elements
        List<String> backing = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            backing.add("element-" + i);
        }
        SealableList<String> largeList = new SealableList<>(backing, sealedSupplier);
        assertEquals(1000, largeList.size());
        // Add the 1001st element
        boolean result = largeList.add("element-1000");
        assertTrue(result, "add should return true for large list");
        assertEquals(1001, largeList.size());
        assertEquals("element-1000", largeList.get(1000), "New element must be at the last index");
    }

    /**
     * Group: add(T) – duplicate element handling
     */
    @Test
    void testAdd_DuplicateElement() {
        SealableList<String> dupList = new SealableList<>(new ArrayList<>(), sealedSupplier);
        dupList.add("duplicate");
        // duplicate add
        dupList.add("duplicate");
        assertEquals(2, dupList.size(), "Size should increase even for duplicates");
        assertEquals("duplicate", dupList.get(0));
        assertEquals("duplicate", dupList.get(1), "Second occurrence should be at index 1");
    }

    /**
     * Group: add(T) – incompatible element type causes ClassCastException
     *
     * We create a raw {@link SealableList} that wraps a {@code List<Integer>}
     * and then add a {@code String} via an unchecked cast.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void testAdd_IncompatibleType_ClassCastException() {
        // Use a checked list to enforce runtime type checking
        List<Integer> intBacking = Collections.checkedList(new ArrayList<>(), Integer.class);
        // raw usage
        SealableList rawList = new SealableList(intBacking, sealedSupplier);
        // The following cast bypasses compile‑time generics and should trigger a ClassCastException
        assertThrows(ClassCastException.class, () -> rawList.add("stringValue"), "Adding a String to a List<Integer> should throw ClassCastException");
    }

    /**
     * Group: add(T) – underlying list throws IllegalArgumentException
     *
     * We supply a custom {@link List} implementation whose {@code add}
     * method always throws {@link IllegalArgumentException}.
     */
    @Test
    void testAdd_UnderlyingThrowsIllegalArgumentException() {
        List<String> badList = new List<>() {

            @Override
            public boolean add(String s) {
                throw new IllegalArgumentException("bad");
            }

            // Minimal stub implementation for other methods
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
            public Iterator<String> iterator() {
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
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends String> c) {
                return false;
            }

            @Override
            public boolean addAll(int index, Collection<? extends String> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }

            @Override
            public String get(int index) {
                return null;
            }

            @Override
            public String set(int index, String element) {
                return null;
            }

            @Override
            public void add(int index, String element) {
            }

            @Override
            public String remove(int index) {
                return null;
            }

            @Override
            public int indexOf(Object o) {
                return -1;
            }

            @Override
            public int lastIndexOf(Object o) {
                return -1;
            }

            @Override
            public ListIterator<String> listIterator() {
                return Collections.emptyListIterator();
            }

            @Override
            public ListIterator<String> listIterator(int index) {
                return Collections.emptyListIterator();
            }

            @Override
            public List<String> subList(int fromIndex, int toIndex) {
                return Collections.emptyList();
            }
        };
        SealableList<String> sealable = new SealableList<>(badList, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> sealable.add("any"), "Underlying list's IllegalArgumentException must propagate");
    }

    /**
     * Group: add(T) – null delegate list causes NullPointerException
     *
     * The constructor that accepts a backing list is invoked with {@code null}.
     */
    @Test
    void testAdd_NullBackingList_NullPointerException() {
        SealableList<Integer> nullBacked = new SealableList<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, () -> nullBacked.add(1), "Calling add on a SealableList with a null backing list should throw NPE");
    }
}
