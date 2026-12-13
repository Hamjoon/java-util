package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_toArray_11_STest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet and populate it with unsorted elements
        SealableNavigableSet set = new SealableNavigableSet();
        set.add(3);
        set.add(1);
        set.add(2);

        // Verify that toArray returns the elements in natural (sorted) order
        Object[] array = set.toArray();
        Object[] expected = new Object[]{1, 2, 3};
        assertArrayEquals("Array should contain elements in sorted order", expected, array);

        // Changing the returned array must not affect the set
        array[0] = 99;
        assertTrue("Original element 1 should still be present in the set", set.contains(1));
        assertFalse("Modified value 99 must not be present in the set", set.contains(99));

        // If the implementation provides a seal() method, invoke it via reflection
        // and verify that toArray still works after sealing.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
            Object[] sealedArray = set.toArray();
            assertArrayEquals("Array after sealing should still contain sorted elements", expected, sealedArray);
        } catch (NoSuchMethodException ignored) {
            // The current version of SealableNavigableSet does not expose a seal() method.
            // The test still validates the core toArray behavior.
        } catch (Exception e) {
            fail("Unexpected exception while attempting to seal the set: " + e);
        }
    }
}
