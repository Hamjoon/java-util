package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.ConcurrentSkipListSet;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_add_Test {

    private NavigableSet<String> set;

    @Mock
    Comparator<String> // Used for the comparator‑based constructor test
    mockComparator;

    @BeforeEach
    void setupBeforeEach() {
        // By default use the no‑arg constructor (natural ordering).
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to aid GC; the set itself does not hold external resources.
        set = null;
    }

    @Test
    void addReturnsTrueWhenElementIsNew() {
        assertTrue(set.add("apple"), "Adding a new element should return true");
        assertTrue(set.contains("apple"));
        assertEquals(1, set.size());
    }

    @Test
    void addReturnsFalseWhenElementAlreadyExists() {
        assertTrue(set.add("banana"));
        assertFalse(set.add("banana"), "Adding a duplicate element should return false");
        assertEquals(1, set.size(), "Size must not increase when adding a duplicate");
    }

    @Test
    void addHandlesNullElementCorrectly() {
        assertTrue(set.add(null), "First addition of null should return true");
        assertTrue(set.contains(null), "Set must contain null after addition");
        assertEquals(1, set.size());
        // Adding null a second time must return false and not change size
        assertFalse(set.add(null), "Adding null a second time should return false");
        assertEquals(1, set.size());
    }

    @Test
    void addPreservesNavigableOrder_NaturalOrdering() {
        set.add("banana");
        set.add("apple");
        set.add("cherry");
        // null is treated as the smallest element in natural order
        set.add(null);
        Iterator<String> it = set.iterator();
        assertNull(it.next(), "Null should be the first element in natural order");
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addRespectsProvidedComparator() {
        // Comparator that orders strings by length, null being the shortest.
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0, should be first
        assertTrue(set.add(null));
        Iterator<String> it = set.iterator();
        assertNull(it.next(), "Null (length 0) must appear first");
        assertEquals("kiwi", it.next(), "Next element should be the shortest non‑null string");
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addInvokesComparatorOnlyWhenNecessary() {
        // Configure mock to behave like the length comparator used above.
        when(mockComparator.compare(any(), any())).thenAnswer(invocation -> {
            String a = (String) invocation.getArgument(0);
            String b = (String) invocation.getArgument(1);
            int lenA = a == null ? 0 : a.length();
            int lenB = b == null ? 0 : b.length();
            return Integer.compare(lenA, lenB);
        });
        set = new ConcurrentNavigableSetNullSafe<>(mockComparator);
        // Adding elements triggers comparator calls for ordering.
        // length 1
        set.add("a");
        // length 2
        set.add("bb");
        // length 0
        set.add(null);
        // Verify that the comparator was consulted at least once.
        verify(mockComparator, atLeastOnce()).compare(any(), any());
        // Confirm ordering via iterator.
        Iterator<String> it = set.iterator();
        assertNull(it.next());
        assertEquals("a", it.next());
        assertEquals("bb", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void addCustomComparatorEquality_TreatsSameLengthAsDuplicate() {
        // Comparator that only looks at string length (null = length 0)
        Comparator<String> lengthOnly = (a, b) -> {
            int lenA = a == null ? 0 : a.length();
            int lenB = b == null ? 0 : b.length();
            return Integer.compare(lenA, lenB);
        };
        set = new ConcurrentNavigableSetNullSafe<>(lengthOnly);
        // First element of length 2 -> accepted
        assertTrue(set.add("ab"));
        // Second element of same length -> considered duplicate (compare == 0)
        assertFalse(set.add("cd"));
        assertEquals(1, set.size());
    }

    @Test
    void addNonComparableElementWithoutComparator_throwsClassCastException() {
        // No comparator supplied, internal set is a ConcurrentSkipListSet which requires Comparable.
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> set.add((String) nonComparable));
    }

    @Test
    void addAfterClear_allowsReinsertion() {
        assertTrue(set.add("beta"));
        set.clear();
        assertTrue(set.add("beta"), "After clear, the same element should be addable again");
        assertEquals(1, set.size());
    }

    @Test
    void addDistinctObjectsWithSameEqualsValue() {
        // distinct instance, equals() true
        String distinct = new String("gamma");
        assertTrue(set.add(distinct));
        // Adding a literal with same content should be seen as duplicate
        assertFalse(set.add("gamma"));
        assertEquals(1, set.size());
    }

    @Test
    void addDifferentTypeElementWhenGenericIsObject() {
        // Raw type (or <Object>) allows any Object; we use the generic type Object explicitly.
        ConcurrentNavigableSetNullSafe<Object> objSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(objSet.add(5), "Adding an Integer to a raw/Object set should succeed");
        assertTrue(objSet.contains(5));
        assertEquals(1, objSet.size());
    }

    @Test
    void addToUnmodifiableUnderlyingSet_throwsUnsupportedOperationException() throws Exception {
        // Create a normal instance then replace its internalSet with an unmodifiable view.
        ConcurrentNavigableSetNullSafe<String> mutable = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        NavigableSet<Object> unmodifiable = Collections.unmodifiableNavigableSet(new ConcurrentSkipListSet<>());
        internalField.set(mutable, unmodifiable);
        // Any add should now throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> mutable.add("anyValue"));
    }

    @Test
    void addWithComparatorThrowingRuntimeException_propagatesException() {
        Comparator<String> exploding = (a, b) -> {
            if ("trigger".equals(a) || "trigger".equals(b)) {
                throw new IllegalArgumentException("Comparator rejected 'trigger'");
            }
            return a.compareTo(b);
        };
        set = new ConcurrentNavigableSetNullSafe<>(exploding);
        assertThrows(IllegalArgumentException.class, () -> set.add("trigger"));
    }

    @Test
    void addWhenInternalSetIsNull_throwsNullPointerException() throws Exception {
        // Construct instance then null out the internalSet via reflection.
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        assertThrows(NullPointerException.class, () -> broken.add("foo"));
    }
}
