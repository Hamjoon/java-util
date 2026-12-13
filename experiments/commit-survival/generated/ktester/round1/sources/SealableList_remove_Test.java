package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableList_remove_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the list starts in an un‑sealed, known state.
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean slate for the next test.
        list = null;
    }

    @Test
    @DisplayName("remove(Object) removes an existing element and returns true")
    void testRemoveExistingElement() {
        // given
        assertTrue(list.contains(20));
        assertEquals(3, list.size());
        // when
        boolean removed = list.remove(Integer.valueOf(20));
        // then
        assertTrue(removed, "remove should return true for a present element");
        assertFalse(list.contains(20), "element should no longer be present");
        assertEquals(2, list.size(), "size should decrease by one");
    }

    @Test
    @DisplayName("remove(Object) returns false when element is not present")
    void testRemoveNonExistingElement() {
        // given
        assertFalse(list.contains(99));
        // when
        boolean removed = list.remove(Integer.valueOf(99));
        // then
        assertFalse(removed, "remove should return false for a missing element");
        assertEquals(3, list.size(), "size must stay unchanged");
    }

    @Test
    @DisplayName("remove(Object) throws UnsupportedOperationException when sealed")
    void testRemoveWhenSealed() {
        // given
        // seal the list
        sealedState = true;
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> list.remove(Integer.valueOf(10)), "remove must fail when the list is sealed");
    }

    @Test
    @DisplayName("remove(Object) works after sealing then unsealing")
    void testRemoveAfterSealToggle() {
        // seal first – operation should fail
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> list.remove(Integer.valueOf(10)));
        // unseal – operation should succeed
        sealedState = false;
        assertTrue(list.remove(Integer.valueOf(10)));
        assertFalse(list.contains(10));
        assertEquals(2, list.size());
    }

    @Test
    @DisplayName("remove(null) when null is present returns true")
    void testRemoveNullWhenPresent() {
        SealableList<String> s = new SealableList<>(new ArrayList<>(), sealedSupplier);
        s.add(null);
        s.add("foo");
        assertTrue(s.remove(null), "remove(null) should return true when null is present");
        assertFalse(s.contains(null), "null should have been removed");
        assertEquals(1, s.size());
    }

    @Test
    @DisplayName("remove(null) when null is absent returns false")
    void testRemoveNullWhenAbsent() {
        SealableList<String> s = new SealableList<>(new ArrayList<>(), sealedSupplier);
        s.add("foo");
        s.add("bar");
        assertFalse(s.remove(null), "remove(null) should return false when no null entry exists");
        assertEquals(2, s.size());
    }

    @Test
    @DisplayName("remove from empty list returns false")
    void testRemoveFromEmptyList() {
        SealableList<String> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        assertFalse(empty.remove("anyValue"));
        assertEquals(0, empty.size());
    }

    @Test
    @DisplayName("remove first of duplicate elements")
    void testRemoveFirstDuplicate() {
        SealableList<String> dup = new SealableList<>(new ArrayList<>(), sealedSupplier);
        dup.add("dup");
        dup.add("dup");
        dup.add("other");
        assertTrue(dup.remove("dup"));
        assertEquals(2, dup.size());
        // only one "dup" should remain
        assertEquals(1, Collections.frequency(dup, "dup"));
    }

    @Test
    @DisplayName("remove second duplicate after first removed")
    void testRemoveSecondDuplicate() {
        SealableList<String> dup = new SealableList<>(new ArrayList<>(), sealedSupplier);
        dup.add("dup");
        dup.add("dup");
        dup.add("other");
        // first removal
        assertTrue(dup.remove("dup"));
        // second removal
        assertTrue(dup.remove("dup"));
        assertEquals(1, dup.size());
        assertFalse(dup.contains("dup"));
    }

    @Test
    @DisplayName("remove null when multiple nulls present removes only first")
    void testRemoveNullMultiplePresent() {
        SealableList<String> s = new SealableList<>(new ArrayList<>(), sealedSupplier);
        s.add(null);
        s.add(null);
        s.add("x");
        assertTrue(s.remove(null));
        assertEquals(2, s.size());
        // one null should still be present
        assertTrue(s.contains(null));
    }

    @Test
    @DisplayName("remove element of different type with same logical value returns false")
    void testRemoveDifferentTypeSameValue() {
        SealableList<Integer> nums = new SealableList<>(new ArrayList<>(), sealedSupplier);
        nums.add(1);
        nums.add(2);
        // attempt to remove a Long with value 1L
        assertFalse(nums.remove(1L));
        assertEquals(2, nums.size());
        assertTrue(nums.contains(1));
    }

    @Test
    @DisplayName("remove from unmodifiable underlying list propagates UnsupportedOperationException")
    void testRemoveFromUnmodifiableList() {
        List<String> backing = Collections.unmodifiableList(new ArrayList<>(List.of("a", "b")));
        SealableList<String> s = new SealableList<>(backing, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> s.remove("a"), "remove should propagate UnsupportedOperationException from the delegate");
    }

    @Test
    @DisplayName("remove when underlying list is null throws NullPointerException")
    void testRemoveWhenUnderlyingListIsNull() {
        SealableList<String> s = new SealableList<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, () -> s.remove("anyValue"), "remove should throw NPE when backing list is null");
    }

    @Test
    @DisplayName("remove when underlying list throws ClassCastException is propagated")
    void testRemoveUnderlyingThrowsClassCastException() {
        @SuppressWarnings("unchecked")
        List<String> mockList = mock(List.class);
        when(mockList.remove(any())).thenThrow(ClassCastException.class);
        SealableList<String> s = new SealableList<>(mockList, sealedSupplier);
        assertThrows(ClassCastException.class, () -> s.remove("stringValue"), "ClassCastException from delegate should be propagated");
    }

    @Test
    @DisplayName("remove when underlying list throws IllegalArgumentException is propagated")
    void testRemoveUnderlyingThrowsIllegalArgumentException() {
        @SuppressWarnings("unchecked")
        List<String> mockList = mock(List.class);
        when(mockList.remove(any())).thenThrow(IllegalArgumentException.class);
        SealableList<String> s = new SealableList<>(mockList, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> s.remove("invalid"), "IllegalArgumentException from delegate should be propagated");
    }
}
