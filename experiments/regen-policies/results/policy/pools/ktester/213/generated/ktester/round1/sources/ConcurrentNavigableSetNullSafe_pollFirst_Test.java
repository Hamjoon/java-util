package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollFirst_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Default constructor – natural ordering (null is treated as the greatest element)
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set in case a test leaves elements behind
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Helper that uses reflection to replace the private {@code internalSet}
     * field of a {@link ConcurrentNavigableSetNullSafe} instance with a supplied mock.
     */
    private static void injectMockInternalSet(ConcurrentNavigableSetNullSafe<?> target, NavigableSet<Object> mockInternal) throws Exception {
        Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        field.setAccessible(true);
        field.set(target, mockInternal);
    }

    @Test
    void pollFirst_NaturalOrder_ReturnsAndRemovesFirstElement() {
        // given
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // when
        String first = set.pollFirst();
        // then
        assertEquals("apple", first, "pollFirst should return the smallest element (natural order)");
        assertEquals(3, set.size());
        assertFalse(set.contains("apple"));
        // subsequent calls should continue to return elements in order
        assertEquals("banana", set.pollFirst());
        assertEquals("cherry", set.pollFirst());
        // null is the greatest element, now removed
        assertNull(set.pollFirst());
        // set is empty – should return null
        assertNull(set.pollFirst());
        assertTrue(set.isEmpty());
    }

    @Test
    void pollFirst_WithLengthComparator_HandlesNullFirst() {
        // given – a comparator that orders strings by length, treating null as length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 (should be first)
        assertTrue(set.add(null));
        // when
        String first = set.pollFirst();
        // then
        assertNull(first, "With the length comparator, null (length 0) is the first element");
        assertEquals(3, set.size());
        assertFalse(set.contains(null));
        // remaining order should be kiwi, apple, banana
        Iterator<String> it = set.iterator();
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void pollFirst_EmptySet_ReturnsNull() {
        // given – an empty set (already created in @BeforeEach)
        // when
        String result = set.pollFirst();
        // then
        assertNull(result, "pollFirst on an empty set should return null");
        assertTrue(set.isEmpty());
    }

    @Test
    void pollFirst_SingleNonNullElement_ReturnsThatElement() {
        // given
        assertTrue(set.add("alpha"));
        // when
        String first = set.pollFirst();
        // then
        assertEquals("alpha", first, "pollFirst should return the only element present");
        assertTrue(set.isEmpty(), "Set must be empty after the element is removed");
    }

    @Test
    void pollFirst_NullElement_ReturnsNull() {
        // given – the class masks null internally
        assertTrue(set.add(null));
        // when
        String first = set.pollFirst();
        // then
        assertNull(first, "pollFirst must return null when the stored element is the masked null");
        assertTrue(set.isEmpty(), "Set must be empty after removing the null element");
    }

    @Test
    void pollFirst_TwoElements_NonNullFirstThenNull() {
        // given – a non‑null element and a masked null
        assertTrue(set.add("first"));
        assertTrue(set.add(null));
        // when – first call should return the natural smallest element ("first")
        String first = set.pollFirst();
        // then
        assertEquals("first", first, "The smallest non‑null element should be returned first");
        assertEquals(1, set.size());
        assertFalse(set.contains("first"));
        // when – second call should now return the masked null
        String second = set.pollFirst();
        // then
        assertNull(second, "After removing the non‑null element, the next pollFirst must return null");
        assertTrue(set.isEmpty(), "Set should be empty after both elements are removed");
    }

    @Test
    void pollFirst_InternalSetThrowsUnsupportedOperationException() throws Exception {
        // given – a mock internalSet that throws on pollFirst()
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        when(mockInternal.pollFirst()).thenThrow(new UnsupportedOperationException("not supported"));
        // create a fresh instance and replace its private internalSet field
        ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
        injectMockInternalSet(spySet, mockInternal);
        // when / then – the exception must propagate unchanged
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, spySet::pollFirst, "pollFirst should propagate UnsupportedOperationException from internalSet");
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void pollFirst_InternalSetReturnsWrongType_ThrowsClassCastException() throws Exception {
        // given – internalSet returns an Integer while the generic type is String
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        // Integer
        when(mockInternal.pollFirst()).thenReturn(42);
        ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
        injectMockInternalSet(spySet, mockInternal);
        // when / then – a ClassCastException must be thrown when unmaskNull casts
        assertThrows(ClassCastException.class, spySet::pollFirst, "pollFirst should throw ClassCastException when internalSet returns an element of the wrong type");
    }
}
