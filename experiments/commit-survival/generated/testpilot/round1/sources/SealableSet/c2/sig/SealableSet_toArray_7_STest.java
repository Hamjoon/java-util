package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;

/**
 * Tests for {@link SealableSet#toArray()}.
 */
public class SealableSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it
        SealableSet<Integer> set = new SealableSet<>();
        set.add(3);
        set.add(1);
        set.add(2);

        // First call to toArray()
        Object[] array1 = set.toArray();
        // Verify size
        assertEquals("Array length should match set size", 3, array1.length);
        // Verify contents (order is not guaranteed)
        assertThat("Array should contain exactly the set elements",
                Arrays.asList(array1), Matchers.containsInAnyOrder(1, 2, 3));

        // Ensure the returned array is a copy – mutating it must not affect the set
        array1[0] = 99;
        assertFalse("Mutating the returned array must not affect the set",
                set.contains(99));

        // Second call should return a new array instance
        Object[] array2 = set.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array1, array2);
        // Contents must still be correct
        assertThat("Second array should still contain the original elements",
                Arrays.asList(array2), Matchers.containsInAnyOrder(1, 2, 3));

        // Seal the set and verify toArray still works correctly
        set.seal();
        Object[] sealedArray = set.toArray();
        assertEquals("Sealed set array length should still match set size", 3, sealedArray.length);
        assertThat("Sealed set array should contain the same elements",
                Arrays.asList(sealedArray), Matchers.containsInAnyOrder(1, 2, 3));
    }
}
