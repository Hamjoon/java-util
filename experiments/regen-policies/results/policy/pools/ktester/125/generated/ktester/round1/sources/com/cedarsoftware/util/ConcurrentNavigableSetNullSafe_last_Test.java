package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_last_Test {

    /**
     * Instance used by the tests that need a fresh set for each test method.
     */
    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // By default we use the natural‑ordering constructor.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid accidental cross‑test contamination.
        if (set != null) {
            set.clear();
        }
    }

    private static Stream<Arguments> provideNonNullElements() {
        return Stream.of(// natural ordering: a < b < c → last() = "c"
        Arguments.of(null, List.of("a", "b", "c"), "c", "Natural order – last element should be \"c\""), // reverse order comparator: ordering is z < y < x → greatest according to comparator is \"x\"
        Arguments.of(Comparator.<String>reverseOrder(), List.of("x", "y", "z"), "x", "Reverse comparator – last element should be \"x\" (greatest in reverse order)"));
    }

    private static Stream<Arguments> provideEmptySetScenarios() {
        return Stream.of(Arguments.of(false, "Calling last() on a freshly created empty set should throw NoSuchElementException"), Arguments.of(true, "Calling last() after clearing a previously populated set should throw NoSuchElementException"));
    }

    @Test
    void lastReturnsHighestElementWithNaturalOrder() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        // natural order: apple < banana < cherry
        assertEquals("cherry", set.last());
    }

    @Test
    void lastReturnsHighestElementWithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(lengthSet.add("kiwi"));
        // length 5
        assertTrue(lengthSet.add("apple"));
        // length 6
        assertTrue(lengthSet.add("banana"));
        // length 0 (sentinel)
        assertTrue(lengthSet.add(null));
        // Highest according to length is "banana"
        assertEquals("banana", lengthSet.last());
    }

    @Test
    void lastHandlesNullElementWhenItIsHighest() {
        // Using a comparator that puts null at the end.
        Comparator<String> nullLastComparator = (a, b) -> {
            if (a == null && b == null)
                return 0;
            // null greater than any non‑null
            if (a == null)
                return 1;
            if (b == null)
                return -1;
            return a.compareTo(b);
        };
        NavigableSet<String> setWithNullLast = new ConcurrentNavigableSetNullSafe<>(nullLastComparator);
        assertTrue(setWithNullLast.add("apple"));
        assertTrue(setWithNullLast.add("banana"));
        assertTrue(setWithNullLast.add(null));
        // Null should be reported as the last element.
        assertNull(setWithNullLast.last());
    }

    @Test
    void lastThrowsNoSuchElementExceptionWhenSetIsEmpty() {
        // The set created in @BeforeEach is empty.
        assertTrue(set.isEmpty());
        assertThrows(NoSuchElementException.class, () -> set.last());
    }

    @Test
    void lastWorksAfterRemovingElements() {
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add("gamma"));
        // Remove the current highest element.
        assertEquals("gamma", set.pollLast());
        // Now the highest should be "beta".
        assertEquals("beta", set.last());
        // Remove everything.
        set.clear();
        assertThrows(NoSuchElementException.class, () -> set.last());
    }

    /**
     * Test {@code last()} with various non‑null element configurations.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>Natural ordering – the greatest element should be returned.</li>
     *   <li>Reverse ordering – the comparator defines a descending order;
     *       the element considered greatest by that comparator is verified.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNonNullElements")
    void lastWithNonNullElements(Comparator<String> comparator, List<String> elements, String expected, String description) {
        NavigableSet<String> testSet = (comparator == null) ? new ConcurrentNavigableSetNullSafe<>() : new ConcurrentNavigableSetNullSafe<>(comparator);
        elements.forEach(e -> assertTrue(testSet.add(e), "Failed to add element: " + e));
        assertEquals(expected, testSet.last(), description);
    }

    /**
     * Test {@code last()} on empty sets.
     *
     * <p>Two situations are verified:
     * <ul>
     *   <li>An instance that never received any elements.</li>
     *   <li>An instance that had elements added and then cleared.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideEmptySetScenarios")
    void lastOnEmptySet(boolean clearAfterInsert, String description) {
        NavigableSet<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        if (clearAfterInsert) {
            // Populate then clear to simulate the second JSON case.
            emptySet.add("temp1");
            emptySet.add("temp2");
            emptySet.clear();
        }
        assertTrue(emptySet.isEmpty(), "Set should be empty before invoking last()");
        assertThrows(NoSuchElementException.class, emptySet::last, description);
    }

    /**
     * Verify that {@code last()} correctly delegates to the internal {@code NavigableSet}
     * and that the masking/unmasking logic returns the element unchanged when it is
     * not {@code null}.
     *
     * <p>This test injects a Mockito mock for the private {@code internalSet} field.
     */
    @Test
    void lastDelegatesToInternalSetAndUnmasksProperly(@Mock NavigableSet<Object> mockInternal) {
        // Arrange: mock internalSet.last() to return a specific non‑null object.
        String mockedElement = "mocked-value";
        when(mockInternal.last()).thenReturn(mockedElement);
        // Create a real instance using the default constructor.
        ConcurrentNavigableSetNullSafe<String> spySet = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to replace the private internalSet with our mock.
        try {
            Field field = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            field.setAccessible(true);
            field.set(spySet, mockInternal);
        } catch (ReflectiveOperationException e) {
            fail("Failed to inject mock internalSet via reflection", e);
        }
        // Act: invoke the method under test.
        String result = spySet.last();
        // Assert: the result should be the same object returned by the mock.
        assertEquals(mockedElement, result, "last() should return the element supplied by internalSet.last()");
        // Verify that internalSet.last() was indeed called exactly once.
        verify(mockInternal, times(1)).last();
    }
}