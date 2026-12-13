package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests for {@link CaseInsensitiveSet#toArray(Object[])}.
 */
public class CaseInsensitiveSet_toArray_8_SDUTest {

    @Test
    public void testToArray() {
        // Prepare a case‑insensitive set with mixed‑case strings.
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");

        // 1. Exact‑size array – should be returned unchanged.
        String[] exact = new String[3];
        String[] resultExact = (String[]) set.toArray(exact);
        assertSame("When the supplied array is exactly the right size, the same instance must be returned",
                exact, resultExact);
        assertThat("Array must contain all set elements (order not guaranteed)",
                Arrays.asList(resultExact),
                Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));

        // 2. Larger array – same instance, extra slots null‑filled.
        String[] larger = new String[5];
        String[] resultLarger = (String[]) set.toArray(larger);
        assertSame("When the supplied array is larger, the same instance must be returned",
                larger, resultLarger);
        assertThat("First part of the array must contain the set elements",
                Arrays.asList(resultLarger).subList(0, 3),
                Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));
        assertNull("Element after the last populated slot must be null", resultLarger[3]);
        assertNull("All remaining slots must be null", resultLarger[4]);

        // 3. Smaller array – a new array of the same runtime type must be allocated.
        String[] smaller = new String[2];
        String[] resultSmaller = (String[]) set.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created",
                smaller, resultSmaller);
        assertEquals("New array must have the exact size of the set", 3, resultSmaller.length);
        assertThat("New array must contain all set elements",
                Arrays.asList(resultSmaller),
                Matchers.containsInAnyOrder("Apple", "banana", "Cherry"));

        // 4. Type mismatch – should throw ArrayStoreException.
        Integer[] intArray = new Integer[3];
        try {
            set.toArray(intArray);
            fail("Expected ArrayStoreException when array component type is incompatible");
        } catch (ArrayStoreException ignored) {
            // Expected exception.
        }

        // 5. Null array – should throw NullPointerException.
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when the supplied array is null");
        } catch (NullPointerException ignored) {
            // Expected exception.
        }
    }
}
