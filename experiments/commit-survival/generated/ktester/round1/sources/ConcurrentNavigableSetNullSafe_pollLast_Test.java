package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollLast_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    @Test
    void pollLast_onEmptySet_returnsNull() {
        assertTrue(set.isEmpty(), "Set should be empty before pollLast");
        assertNull(set.pollLast(), "pollLast on an empty set must return null");
    }

    @Test
    void pollLast_removesAndReturnsHighestElement_naturalOrder() {
        // Insert elements in arbitrary order
        set.add("banana");
        set.add("apple");
        set.add("cherry");
        // null is allowed and should be treated as the lowest element
        set.add(null);
        // The natural order for strings places null (masked) before any non‑null value,
        // so the highest element is "cherry".
        assertEquals("cherry", set.pollLast(), "pollLast should return the greatest element");
        // After removal, size should decrease by one
        assertEquals(3, set.size(), "Size should be reduced after pollLast");
        // The removed element must no longer be present
        assertFalse(set.contains("cherry"), "Removed element must not be present");
        // Remaining ordering should still be correct
        assertEquals("apple", set.first(), "First element should now be 'apple'");
        assertEquals(null, set.last(), "Last element should now be null (masked sentinel)");
    }

    @Test
    void pollLast_handlesNullElementCorrectly() {
        // Add a null element only
        set.add(null);
        // In natural ordering null is the lowest element, so pollLast should also return null
        assertNull(set.pollLast(), "pollLast should return null when null is the only element");
        // Set must be empty afterwards
        assertTrue(set.isEmpty(), "Set should be empty after polling the sole null element");
    }

    @Test
    void pollLast_respectsCustomComparator() {
        // Comparator that orders strings by length, treating null as length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 6
        lengthSet.add("banana");
        // length 0
        lengthSet.add(null);
        // With this comparator the greatest element is "banana"
        assertEquals("banana", lengthSet.pollLast(), "pollLast should respect the custom comparator");
        assertEquals(3, lengthSet.size(), "Size should be reduced after pollLast");
        assertFalse(lengthSet.contains("banana"), "Removed element must not be present");
        // Next greatest is "apple"
        assertEquals("apple", lengthSet.pollLast(), "Second pollLast should return the next greatest");
        assertEquals(2, lengthSet.size());
    }

    @Test
    void pollLast_handlesOnlyNullElementCorrectly() {
        set.add(null);
        // Null is the only element, therefore pollLast returns null
        assertNull(set.pollLast(), "pollLast should return null when null is the only element");
        assertTrue(set.isEmpty(), "Set should be empty after polling the sole null element");
    }

    @Test
    void pollLast_mixedNullAndNonNull_returnsHighestNonNull() {
        set.add("b");
        set.add(null);
        set.add("a");
        // Highest non‑null element is "b"
        assertEquals("b", set.pollLast(), "pollLast should ignore masked null and return highest non‑null");
        assertEquals(2, set.size());
        assertFalse(set.contains("b"));
    }

    @Test
    void pollLast_respectsCustomComparator_reverseOrder() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        reverseSet.add("a");
        reverseSet.add("b");
        reverseSet.add("c");
        // In reverse order, "a" is considered greatest
        assertEquals("a", reverseSet.pollLast(), "pollLast should respect reverse comparator");
        assertEquals(2, reverseSet.size());
        assertFalse(reverseSet.contains("a"));
    }

    @Test
    void pollLast_respectsCustomComparator_byLength() {
        Comparator<String> byLength = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(byLength);
        // length 1
        lengthSet.add("b");
        // length 1
        lengthSet.add("c");
        // length 2
        lengthSet.add("aa");
        // length 0
        lengthSet.add(null);
        // Longest string is "aa"
        assertEquals("aa", lengthSet.pollLast(), "pollLast should return longest string with length comparator");
        assertEquals(3, lengthSet.size());
        assertFalse(lengthSet.contains("aa"));
    }

    @Test
    void pollLast_sequentialRemoval_returnsNextGreatest() {
        set.add("a");
        set.add("b");
        set.add("c");
        // First pollLast removes "c"
        assertEquals("c", set.pollLast(), "First pollLast should return 'c'");
        assertEquals(2, set.size());
        // Second pollLast should now return "b"
        assertEquals("b", set.pollLast(), "Second pollLast should return 'b'");
        assertEquals(1, set.size());
        assertFalse(set.contains("b"));
    }

    @Test
    void pollLast_nullInternalSet_throwsNullPointerException() throws Exception {
        // Use reflection to set the private internalSet field to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, null);
        // Expect NPE when pollLast tries to invoke on a null reference
        assertThrows(NullPointerException.class, () -> set.pollLast(), "Calling pollLast with a null internalSet should throw NullPointerException");
    }

    @Test
    void pollLast_incomparableElements_throwsClassCastException() throws Exception {
        // Prepare a real ConcurrentSkipListSet containing incomparable types
        ConcurrentSkipListSet<Object> rawSet = new ConcurrentSkipListSet<>();
        // Integer
        rawSet.add(1);
        // String – not mutually comparable
        rawSet.add("string");
        // Inject this raw set into a ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(unsafeSet, rawSet);
        // pollLast should propagate the ClassCastException thrown by the underlying set
        assertThrows(ClassCastException.class, unsafeSet::pollLast, "pollLast should propagate ClassCastException for incomparable elements");
    }

    @Test
    void pollLast_wrongElementType_throwsClassCastException() throws Exception {
        // Create a set whose generic type is String but holds an Integer internally
        ConcurrentNavigableSetNullSafe<String> wrongTypeSet = new ConcurrentNavigableSetNullSafe<>();
        ConcurrentSkipListSet<Object> rawSet = new ConcurrentSkipListSet<>();
        // Integer
        rawSet.add(42);
        // Inject the raw set
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(wrongTypeSet, rawSet);
        // pollLast will retrieve the Integer and attempt to cast to String, causing ClassCastException
        assertThrows(ClassCastException.class, wrongTypeSet::pollLast, "pollLast should throw ClassCastException when the stored element type does not match the generic type");
    }

    @Test
    void pollLast_unsupportedOperation_throwsUnsupportedOperationException() throws Exception {
        // Mock a NavigableSet that throws UnsupportedOperationException on pollLast()
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.pollLast()).thenThrow(new UnsupportedOperationException("pollLast not supported"));
        // Inject the mock into a ConcurrentNavigableSetNullSafe instance
        ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(setWithMock, mockSet);
        // Verify that the exception propagates
        assertThrows(UnsupportedOperationException.class, setWithMock::pollLast, "pollLast should propagate UnsupportedOperationException from the underlying set");
    }
}
