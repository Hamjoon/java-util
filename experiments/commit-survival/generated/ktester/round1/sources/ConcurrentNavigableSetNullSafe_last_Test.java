package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_last_Test {

    @Test
    void lastReturnsHighestElementWithNaturalOrdering() {
        // GIVEN a set with natural ordering containing several strings and a null
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN the sentinel representing null is considered the greatest element
        // (as observed in the iterator order of the default constructor test)
        assertNull(last, "With natural ordering the last element should be null");
    }

    @Test
    void lastReturnsHighestElementWithCustomComparator() {
        // GIVEN a set ordered by string length (null is treated as length 0 → smallest)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0 → smallest
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN the element with the greatest length should be returned
        assertEquals("banana", last, "With length comparator the last element should be the longest string");
    }

    @Test
    void lastThrowsNoSuchElementExceptionWhenSetIsEmpty() {
        // GIVEN an empty set
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        // WHEN we call last()
        // THEN a NoSuchElementException must be thrown (contract of NavigableSet.last())
        assertThrows(NoSuchElementException.class, set::last);
    }

    @Test
    void lastReflectsChangesAfterRemoval() {
        // GIVEN a set with natural ordering containing several integers and a null
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));
        // null is the greatest element in natural order
        assertTrue(set.add(null));
        // Sanity check: last() currently returns null
        assertNull(set.last());
        // WHEN we remove the null sentinel
        assertTrue(set.remove(null));
        // THEN the new last element should be the greatest non‑null value (30)
        assertEquals(Integer.valueOf(30), set.last());
    }

    @Test
    void lastWorksWhenOnlyNullIsPresent() {
        // GIVEN a set that contains only the null element
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add(null));
        // WHEN we request the last element
        String last = set.last();
        // THEN it should be null
        assertNull(last);
    }

    @Test
    void lastReturnsGreatestElementWhenAllElementsAreNonNull() {
        // GIVEN a set with natural ordering containing only regular (non‑null) strings
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("banana"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("cherry"));
        // WHEN we request the last element
        String last = set.last();
        // THEN the greatest element according to natural ordering is returned
        assertEquals("cherry", last, "The last element should be the greatest string (\"cherry\")");
    }

    @Test
    void lastReturnsNullWhenNullIsGreatestElement() {
        // GIVEN a set that contains a normal element and a null element.
        // The null is masked internally and is considered greater than any non‑null.
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("z"));
        assertTrue(set.add(null));
        // WHEN we call last()
        String last = set.last();
        // THEN the wrapper should unmask the sentinel and return real null
        assertNull(last, "When the greatest element is the null‑mask, last() must return null");
    }

    @Test
    void lastPropagatesClassCastExceptionWhenInternalSetContainsWrongType() throws Exception {
        // GIVEN a mock internal set that returns an Integer as the last element
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = mock(NavigableSet.class);
        // Integer, but the wrapper expects String
        when(mockInternal.last()).thenReturn(123);
        // AND a ConcurrentNavigableSetNullSafe<String> whose internalSet is replaced by the mock
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, mockInternal);
        // WHEN we call last()
        // THEN a ClassCastException is thrown because unmaskNull attempts to cast Integer to String
        assertThrows(ClassCastException.class, set::last);
    }

    @Test
    void lastThrowsNullPointerExceptionWhenInternalSetIsNull() throws Exception {
        // GIVEN a subclass that leaves internalSet as null (we achieve this via reflection)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        // Force internalSet to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(set, null);
        // WHEN we call last()
        // THEN a NullPointerException is expected because the method dereferences internalSet
        assertThrows(NullPointerException.class, set::last);
    }
}
