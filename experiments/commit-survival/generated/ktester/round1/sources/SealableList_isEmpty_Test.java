package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableList_isEmpty_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the sealed flag before each test and create a fresh, empty SealableList.
        sealedState = false;
        sealedSupplier = () -> sealedState;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and ensure no test leaks state.
        list = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> addAllScenarios() {
        return Stream.of(// Starting empty, adding a non‑empty collection → not empty
        arguments(Collections.emptyList(), Arrays.asList(1, 2, 3), false), // Starting empty, adding an empty collection → still empty
        arguments(Collections.emptyList(), Collections.emptyList(), true));
    }

    @Test
    void isEmptyOnNewList() {
        assertTrue(list.isEmpty(), "A newly created SealableList should be empty");
        assertEquals(0, list.size(), "Size of a new list should be 0");
    }

    @Test
    void isEmptyAfterAddingElements() {
        list.add(1);
        list.add(2);
        assertFalse(list.isEmpty(), "List should not be empty after adding elements");
        assertEquals(2, list.size(), "Size should reflect the number of added elements");
    }

    @Test
    void isEmptyAfterClear() {
        list.add(10);
        list.add(20);
        assertFalse(list.isEmpty(), "List should not be empty before clear");
        list.clear();
        assertTrue(list.isEmpty(), "List should be empty after clear");
        assertEquals(0, list.size(), "Size should be 0 after clear");
    }

    @Test
    void isEmptyWhenSealed() {
        // Populate the list first.
        list.add(100);
        list.add(200);
        assertFalse(list.isEmpty(), "Pre‑condition: list is not empty");
        // Seal the list and verify isEmpty still reports correctly.
        sealedState = true;
        assertFalse(list.isEmpty(), "isEmpty must work even when the list is sealed");
        assertEquals(2, list.size(), "Size must remain unchanged when sealed");
        // Remove all elements via a sub‑list (which respects sealing) after unsealing.
        sealedState = false;
        list.clear();
        assertTrue(list.isEmpty(), "After clearing an unsealed list, isEmpty should be true");
    }

    @Test
    void isEmptyAfterRemovingAllElementsIndividually() {
        list.add(5);
        list.add(6);
        list.add(7);
        assertFalse(list.isEmpty());
        // Remove each element one by one.
        assertTrue(list.remove(Integer.valueOf(5)));
        assertTrue(list.remove(Integer.valueOf(6)));
        assertTrue(list.remove(Integer.valueOf(7)));
        assertTrue(list.isEmpty(), "List should be empty after removing all elements");
    }

    @ParameterizedTest(name = "[{index}] initial={0}, addAll={1} => empty={2}")
    @MethodSource("addAllScenarios")
    void isEmptyAfterAddAll(List<Integer> initialElements, Collection<Integer> addAllCollection, boolean expectedEmpty) {
        // Populate with the initial elements (if any)
        if (!initialElements.isEmpty()) {
            list.addAll(initialElements);
        }
        // Apply the addAll operation under test
        list.addAll(addAllCollection);
        // Verify the contract
        assertEquals(expectedEmpty, list.isEmpty(), () -> String.format("After addAll, expected isEmpty() == %s", expectedEmpty));
    }

    @Test
    void isEmptyThrowsWhenBackingListIsNull() throws Exception {
        // Construct a SealableList via reflection with a null backing list.
        Constructor<SealableList> ctor = SealableList.class.getDeclaredConstructor(List.class, Supplier.class);
        ctor.setAccessible(true);
        SealableList<Integer> nullBacked = ctor.newInstance(null, sealedSupplier);
        // The contract of the underlying list is that a null reference leads to NPE.
        assertThrows(NullPointerException.class, nullBacked::isEmpty, "Calling isEmpty() on a SealableList with a null backing list should throw NPE");
    }

    @Test
    void isEmptyPropagatesUnsupportedOperationExceptionFromBackingList() {
        // Mock a List that throws UOE from isEmpty()
        @SuppressWarnings("unchecked")
        List<Integer> mockList = mock(List.class);
        when(mockList.isEmpty()).thenThrow(new UnsupportedOperationException("unsupported"));
        SealableList<Integer> wrapper = new SealableList<>(mockList, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, wrapper::isEmpty, "UnsupportedOperationException from the backing list must propagate");
    }

    @Test
    void isEmptyPropagatesCustomRuntimeExceptionFromBackingList() {
        // Mock a List that throws a generic RuntimeException from isEmpty()
        @SuppressWarnings("unchecked")
        List<Integer> mockList = mock(List.class);
        when(mockList.isEmpty()).thenThrow(new RuntimeException("boom"));
        SealableList<Integer> wrapper = new SealableList<>(mockList, sealedSupplier);
        assertThrows(RuntimeException.class, wrapper::isEmpty, "RuntimeException from the backing list must propagate");
    }

    @Test
    void isEmptyAfterAddingNullElement() {
        // Adding a null element should make the list non‑empty.
        list.add(null);
        assertFalse(list.isEmpty(), "Adding a null element must make isEmpty() return false");
        assertEquals(1, list.size(), "Size should be 1 after adding a null element");
    }

    @Test
    void isEmptyAfterRemovingSoleNullElement() {
        list.add(null);
        assertFalse(list.isEmpty(), "Pre‑condition: list is not empty after adding null");
        // Remove the null element via remove(Object)
        assertTrue(list.remove(null), "Removing the null element should succeed");
        assertTrue(list.isEmpty(), "After removing the sole null element, the list must be empty");
    }

    @Test
    void isEmptyAfterRemovingOnlyElementViaIndex() {
        list.add(42);
        assertFalse(list.isEmpty(), "Pre‑condition: list contains one element");
        // Remove using the index‑based remove method.
        Integer removed = list.remove(0);
        assertEquals(42, removed, "Removed element should be the one we added");
        assertTrue(list.isEmpty(), "List should be empty after removing the only element by index");
    }
}
