package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SDUTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Simple immutable array (String) – new array instance, same element references
        String[] original = {"a", "b", "c"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotNull("Copy of non‑null array must not be null", copy);
        assertNotSame("Copy must be a different array instance", original, copy);
        assertArrayEquals("Copy must contain the same elements", original, copy);
        for (int i = 0; i < original.length; i++) {
            assertSame("Elements must be the same reference (shallow copy)", original[i], copy[i]);
        }

        // Changing the original array reference must not affect the copy's contents
        original[0] = "z";
        assertEquals("Copy must retain original element value after source array is modified", "a", copy[0]);

        // 3. Array of mutable objects – verify shallow semantics (same object references)
        class Box {
            int value;
            Box(int v) { this.value = v; }
        }
        Box b1 = new Box(1);
        Box b2 = new Box(2);
        Box[] boxes = {b1, b2};
        Box[] boxesCopy = ArrayUtilities.shallowCopy(boxes);
        assertNotSame("Copy must be a different array instance", boxes, boxesCopy);
        assertArrayEquals("Copy must contain the same object references", boxes, boxesCopy);
        assertSame("First element reference must be identical", b1, boxesCopy[0]);
        assertSame("Second element reference must be identical", b2, boxesCopy[1]);

        // Mutate an object through the original array and verify the change is visible via the copy
        b1.value = 99;
        assertEquals("Shallow copy must reflect mutations to the underlying objects", 99, boxesCopy[0].value);
    }
}
