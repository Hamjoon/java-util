package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Set;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_toArray_Test{

    /** The CompactSet instance used by the tests. */
    private Set<String> set;

    /* -------------------------------------------------------------
     *  Lifecycle methods – they do not need any special handling for
     *  this simple test class, but they are kept to follow the template.
     * ------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a normal (unordered) set.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that each test starts fresh.
        set.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
    }

    /* -------------------------------------------------------------
     *  Tests for Object[] toArray()
     * ------------------------------------------------------------- */

    @Test
    void toArray_EmptySet_ReturnsEmptyArray() {
        // Given an empty CompactSet (already created in setup)

        // When
        Object[] array = set.toArray();

        // Then
        assertNotNull(array, "Array must not be null");
        assertEquals(0, array.length, "Array length must be 0 for an empty set");
    }

    @Test
    void toArray_NonEmptySet_ReturnsArrayWithAllElements() {
        // Given
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // When
        Object[] array = set.toArray();

        // Then
        assertNotNull(array);
        assertEquals(3, array.length, "Array length must match set size");

        // The order of elements is unspecified for the default unordered set,
        // therefore we compare contents irrespective of order.
        List<Object> list = Arrays.asList(array);
        assertTrue(list.containsAll(set), "Array must contain all set elements");
        assertTrue(set.containsAll(list), "Set must contain all array elements");
    }

    /* -------------------------------------------------------------
     *  Tests for generic <T> T[] toArray(T[] a)
     * ------------------------------------------------------------- */

    @Test
    void toArray_Generic_EmptySet_ReturnsEmptyArray() {
        // Given an empty set

        // When
        String[] array = set.toArray(new String[0]);

        // Then
        assertNotNull(array);
        assertEquals(0, array.length);
    }

    @Test
    void toArray_Generic_NonEmptySet_ReturnsArrayWithAllElements() {
        // Given
        set.add("one");
        set.add("two");
        set.add("three");

        // When
        String[] array = set.toArray(new String[0]);

        // Then
        assertNotNull(array);
        assertEquals(3, array.length);
        // Verify content irrespective of order
        List<String> list = Arrays.asList(array);
        assertTrue(list.containsAll(set), "Returned array must contain all set elements");
        assertTrue(set.containsAll(list), "Set must contain all elements of the returned array");
    }

    @Test
    void toArray_Generic_ProvidedArrayLargeEnough_ReturnsSameArrayInstance() {
        // Given
        set.add("x");
        set.add("y");
        String[] supplied = new String[2]; // exactly the size needed

        // When
        String[] result = set.toArray(supplied);

        // Then
        assertSame(supplied, result, "When the supplied array is large enough, the same instance must be returned");
        // Verify that the array now holds the set's elements (order not guaranteed)
        List<String> list = Arrays.asList(result);
        assertTrue(list.containsAll(set));
        assertTrue(set.containsAll(list));
    }

    @Test
    void toArray_Generic_ProvidedArrayTooSmall_ReturnsNewArrayInstance() {
        // Given
        set.add("a");
        set.add("b");
        set.add("c");
        String[] supplied = new String[1]; // too small

        // When
        String[] result = set.toArray(supplied);

        // Then
        assertNotSame(supplied, result, "When the supplied array is too small, a new array must be created");
        assertEquals(3, result.length);
        List<String> list = Arrays.asList(result);
        assertTrue(list.containsAll(set));
        assertTrue(set.containsAll(list));
    }
}