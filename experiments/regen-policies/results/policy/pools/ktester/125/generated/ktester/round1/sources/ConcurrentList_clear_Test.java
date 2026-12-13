package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_clear_Test {

    /**
     * Fields used by the tests **
     */
    private ConcurrentList<Integer> standaloneList;

    private ConcurrentList<Integer> wrapperList;

    // spy of a real list to verify delegation
    private List<Integer> spyBackingList;

    @BeforeEach
    void setupBeforeEach() {
        // Stand‑alone instance (creates its own internal ArrayList)
        standaloneList = new ConcurrentList<>();
        // Wrapper instance – we spy on a real ArrayList so we can verify that
        // clear() is delegated to the underlying list.
        spyBackingList = spy(new ArrayList<>());
        wrapperList = new ConcurrentList<>(spyBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern clean.
        standaloneList = null;
        wrapperList = null;
        spyBackingList = null;
    }

    @Test
    void clearStandaloneListEmptiesList() {
        // given – populate the list
        standaloneList.add(10);
        standaloneList.add(20);
        standaloneList.add(30);
        assertEquals(3, standaloneList.size(), "Pre‑condition: list should contain three elements");
        // when – clear the list
        standaloneList.clear();
        // then – list must be empty
        assertTrue(standaloneList.isEmpty(), "List should be empty after clear()");
        assertEquals(0, standaloneList.size(), "Size must be zero after clear()");
        assertFalse(standaloneList.contains(10), "Previously added elements must not be present");
    }

    @Test
    void clearWrapperListDelegatesToBackingList() {
        // given – populate via the wrapper; the spy will record calls to the underlying list
        wrapperList.add(1);
        wrapperList.add(2);
        wrapperList.add(3);
        assertEquals(3, wrapperList.size(), "Pre‑condition: wrapper list should have three elements");
        // ensure add was delegated
        verify(spyBackingList, times(3)).add(anyInt());
        // when – clear the wrapper list
        wrapperList.clear();
        // then – verify delegation and final state
        // clear should be called exactly once on the backing list
        verify(spyBackingList, times(1)).clear();
        assertTrue(wrapperList.isEmpty(), "Wrapper list should be empty after clear()");
        assertEquals(0, wrapperList.size(), "Wrapper size must be zero after clear()");
    }

    @Test
    void clearEmptyListDoesNotThrow() {
        // given – a freshly created (empty) list
        assertTrue(standaloneList.isEmpty(), "List should start empty");
        // when – clear is invoked on an already empty list
        assertDoesNotThrow(() -> standaloneList.clear(), "clear() on an empty list must not throw");
        // then – list remains empty
        assertTrue(standaloneList.isEmpty(), "List should still be empty after clear()");
        assertEquals(0, standaloneList.size(), "Size must remain zero after clear()");
    }

    @Test
    void clearOnUnmodifiableListPropagatesUnsupportedOperationException() {
        // given – wrap an unmodifiable list
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<Integer> unmodifiableWrapper = new ConcurrentList<>(unmodifiable);
        // when/then – clear() should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, unmodifiableWrapper::clear, "clear() on an unmodifiable backing list must propagate UnsupportedOperationException");
    }

    @Test
    void clearWhenUnderlyingListIsNullThrowsNullPointerException() throws Exception {
        // given – create a normal wrapper and then force its internal list to null via reflection
        ConcurrentList<Integer> listWithNullBacking = new ConcurrentList<>(new ArrayList<>());
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        // inject null
        listField.set(listWithNullBacking, null);
        // when/then – invoking clear() should result in NullPointerException
        assertThrows(NullPointerException.class, listWithNullBacking::clear, "clear() should throw NullPointerException when internal list reference is null");
    }
}
