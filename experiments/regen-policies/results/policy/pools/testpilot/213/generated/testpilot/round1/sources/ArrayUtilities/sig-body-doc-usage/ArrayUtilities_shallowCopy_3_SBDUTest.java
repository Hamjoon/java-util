package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_SBDUTest {

    @Test
    public void testShallowCopy() {
        // ----- null input returns null -----
        String[] nullArray = null;
        assertNull("shallowCopy(null) should return null", ArrayUtilities.shallowCopy(nullArray));

        // ----- basic shallow copy of a String array -----
        String[] original = {"a", "b", "c"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        assertNotNull("Resulting copy must not be null", copy);
        assertNotSame("Copy must be a different array instance", original, copy);
        assertArrayEquals("Copy must contain the same elements as the original", original, copy);

        // Changing the original after copying must not affect the copy (different array instances)
        original[0] = "z";
        assertEquals("Copy should retain original element value", "a", copy[0]);

        // ----- shallow copy with mutable objects -----
        class Box {
            int value;
            Box(int v) { this.value = v; }
        }

        Box b1 = new Box(1);
        Box b2 = new Box(2);
        Box[] boxes = {b1, b2};

        Box[] boxesCopy = ArrayUtilities.shallowCopy(boxes);
        assertNotSame("Mutable-object array copy must be a different array instance", boxes, boxesCopy);
        // Elements themselves are the same references (shallow copy)
        assertSame("First element reference must be identical (shallow)", b1, boxesCopy[0]);
        assertSame("Second element reference must be identical (shallow)", b2, boxesCopy[1]);

        // Mutating an object reflected in both arrays
        b1.value = 99;
        assertEquals("Mutation of object should be visible through copy", 99, boxesCopy[0].value);

        // Replacing an element in the original array does NOT affect the copy
        Box b3 = new Box(3);
        boxes[0] = b3;
        assertSame("Copy should still reference the original first element", b1, boxesCopy[0]);
    }
}
