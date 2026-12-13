package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableList_clear_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with a fresh, un‑sealed list containing three elements.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    private static Stream<Arguments> provideNormalUnsealedScenarios() {
        return Stream.of(Arguments.of("list contains several non‑null elements", List.of(1, 2, 3)), Arguments.of("list is already empty", Collections.emptyList()), Arguments.of("list contains null elements mixed with non‑null", List.of(5, null, 7, null)), Arguments.of("multiple clear calls on an already empty list", Collections.emptyList()));
    }

    @Test
    void clearRemovesAllElementsWhenUnsealed() {
        // Pre‑condition: list has three elements.
        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        // Exercise the method under test.
        list.clear();
        // Verify that the list is now empty.
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        // Adding after a clear should still work while unsealed.
        list.add(100);
        assertEquals(1, list.size());
        assertTrue(list.contains(100));
    }

    @Test
    void clearThrowsWhenSealed() {
        // Seal the list.
        sealedState = true;
        // Expect an UnsupportedOperationException when clear() is invoked.
        assertThrows(UnsupportedOperationException.class, () -> list.clear());
        // Verify that the original elements are still present.
        assertEquals(3, list.size());
        assertTrue(list.contains(10));
        assertTrue(list.contains(20));
        assertTrue(list.contains(30));
    }

    @Test
    void clearWorksAfterToggleSealState() {
        // First clear while unsealed.
        list.clear();
        assertTrue(list.isEmpty());
        // Re‑populate the list.
        list.add(1);
        list.add(2);
        assertEquals(2, list.size());
        // Seal the list and attempt clear – should fail.
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.clear());
        // Unseal and clear again – should succeed.
        sealedState = false;
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalUnsealedScenarios")
    void clearNormalUnsealed(String description, List<Integer> initialContent) {
        // Arrange: replace the list's content according to the scenario.
        // ensure empty before we set up the scenario
        list.clear();
        for (Integer i : initialContent) {
            list.add(i);
        }
        // Act
        list.clear();
        // Assert
        assertTrue(list.isEmpty(), "List should be empty after clear()");
        assertEquals(0, list.size(), "Size must be 0 after clear()");
        Iterator<Integer> it = list.iterator();
        assertFalse(it.hasNext(), "Iterator should have no elements after clear()");
    }

    @Test
    void clearThrowsWhenSealedAndNonEmpty() {
        // Arrange: seal the list while it still holds elements.
        sealedState = true;
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.clear(), "clear() must throw IllegalStateException when sealed");
        assertNotNull(ex.getMessage());
        // Verify that the underlying data is untouched.
        assertEquals(3, list.size());
        assertTrue(list.containsAll(List.of(10, 20, 30)));
    }

    @Test
    void clearThrowsWhenSealedAndAlreadyEmpty() {
        // Arrange: make the list empty then seal it.
        list.clear();
        sealedState = true;
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.clear(), "clear() must still throw IllegalStateException when sealed even if empty");
        assertNotNull(ex.getMessage());
        // List must remain empty.
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void clearPropagatesUnsupportedOperationExceptionFromBackingList() {
        // Arrange: construct SealableList with an unmodifiable list.
        List<Integer> backing = Collections.unmodifiableList(new ArrayList<>(List.of(1, 2, 3)));
        SealableList<Integer> unmodifiable = new SealableList<>(backing, sealedSupplier);
        // Act & Assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, unmodifiable::clear, "clear() should propagate UnsupportedOperationException from the backing list");
        assertNotNull(ex.getMessage());
        // Verify that the backing list still contains its elements.
        assertEquals(3, unmodifiable.size());
        assertTrue(unmodifiable.containsAll(List.of(1, 2, 3)));
    }

    @Test
    void clearThrowsNullPointerExceptionWhenInternalListIsNull() throws Exception {
        // Arrange: use reflection to nullify the private 'list' field.
        Field listField = SealableList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(list, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> list.clear(), "clear() should throw NullPointerException when internal list is null");
    }
}
