package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Comparator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

// Mockito not strictly required but kept per template
@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_pollFirst_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to aid GC and to guarantee isolation between tests.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void pollFirstOnEmptySetReturnsNull() {
        assertTrue(set.isEmpty(), "Set should be empty before pollFirst");
        assertNull(set.pollFirst(), "pollFirst on an empty set must return null");
    }

    @Test
    void pollFirstReturnsLowestElement_NaturalOrder() {
        // Insert elements – null is treated as the greatest element in natural order.
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // Verify the internal ordering via iterator (helps confirm expectations).
        // Expected order: apple, banana, cherry, null
        assertEquals("apple", set.iterator().next());
        // First poll should return the smallest element ("apple").
        String first = set.pollFirst();
        assertEquals("apple", first, "pollFirst should return the lowest element");
        // After removal, the next lowest is "banana".
        assertEquals("banana", set.pollFirst(), "Second pollFirst should return the next element");
        // Finally, null should still be the greatest and not be returned by pollFirst.
        assertEquals("cherry", set.pollFirst(), "Third pollFirst should return 'cherry'");
        assertEquals(null, set.pollFirst(), "Fourth pollFirst should return the null sentinel");
        assertTrue(set.isEmpty(), "Set should be empty after polling all elements");
    }

    @Test
    void pollFirstRespectsCustomComparator() {
        // Comparator that orders strings by length; null is considered length 0.
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 0
        assertTrue(set.add(null));
        // length 6
        assertTrue(set.add("banana"));
        // Iterator order should be: null, kiwi, apple, banana
        var it = set.iterator();
        assertNull(it.next(), "First element according to comparator should be null");
        assertEquals("kiwi", it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        // pollFirst should follow the same order.
        assertNull(set.pollFirst(), "pollFirst should return null first (shortest length)");
        assertEquals("kiwi", set.pollFirst(), "Next pollFirst should return 'kiwi'");
        assertEquals("apple", set.pollFirst(), "Next pollFirst should return 'apple'");
        assertEquals("banana", set.pollFirst(), "Final pollFirst should return 'banana'");
        assertTrue(set.isEmpty(), "Set should be empty after all elements are polled");
    }

    @Test
    void pollFirstDoesNotAffectOtherElements() {
        // Populate the set.
        set.add("alpha");
        set.add("beta");
        set.add(null);
        set.add("gamma");
        // Capture size before polling.
        int sizeBefore = set.size();
        // Poll the first element.
        String first = set.pollFirst();
        assertNotNull(first, "First element should not be null in natural order");
        assertEquals("alpha", first, "Expected 'alpha' as the smallest element");
        // Verify that the set still contains the remaining elements.
        assertEquals(sizeBefore - 1, set.size(), "Size should decrease by one after pollFirst");
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains(null));
        assertFalse(set.contains("alpha"));
    }

    @Test
    void pollFirst_NullInternalSet_throwsNullPointerException() throws Exception {
        // Create an instance via the public constructor.
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to replace the final internalSet with null.
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(unsafeSet, null);
        // The call should now throw NPE because internalSet is null.
        assertThrows(NullPointerException.class, unsafeSet::pollFirst, "pollFirst should throw NullPointerException when internalSet is null");
    }

    @Test
    void pollFirst_UnsupportedOperation_throwsUnsupportedOperationException(@Mock NavigableSet<Object> mockInternal) {
        // Configure the mock to throw UnsupportedOperationException on pollFirst().
        when(mockInternal.pollFirst()).thenThrow(new UnsupportedOperationException("pollFirst not supported"));
        // Inject the mock into a fresh instance via reflection.
        ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
        try {
            Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internalField.setAccessible(true);
            internalField.set(setWithMock, mockInternal);
        } catch (Exception e) {
            fail("Reflection failed while injecting mock internal set: " + e);
        }
        // Verify that the exception propagates unchanged.
        assertThrows(UnsupportedOperationException.class, setWithMock::pollFirst, "pollFirst should propagate UnsupportedOperationException from the underlying set");
    }

    @Test
    void pollFirst_UnmaskNullClassCast_throwsClassCastException(@Mock NavigableSet<Object> mockInternal) {
        // Simulate a situation where the underlying set returns an element of the wrong type.
        when(mockInternal.pollFirst()).thenReturn(Integer.valueOf(42));
        // Inject the mock into a fresh instance via reflection.
        ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
        try {
            Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            internalField.setAccessible(true);
            internalField.set(setWithMock, mockInternal);
        } catch (Exception e) {
            fail("Reflection failed while injecting mock internal set: " + e);
        }
        // The cast inside unmaskNull should fail, resulting in ClassCastException.
        assertThrows(ClassCastException.class, setWithMock::pollFirst, "pollFirst should throw ClassCastException when unmaskNull cannot cast the returned object");
    }
}
