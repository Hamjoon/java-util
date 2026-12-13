package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SUTest {

    @Test
    public void testShallowCopy() {
        // ----- Test normal array -----
        // Use a mutable type to verify that the copy is shallow (same element references)
        class Dummy {
            int value;
            Dummy(int v) { this.value = v; }
        }

        Dummy d1 = new Dummy(1);
        Dummy d2 = new Dummy(2);
        Dummy d3 = new Dummy(3);
        Dummy[] original = new Dummy[] { d1, d2, d3 };

        // Perform shallow copy
        Dummy[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different instance
        assertNotSame("shallowCopy should return a new array instance", original, copy);
        // Length must be identical
        assertEquals("shallowCopy should preserve array length", original.length, copy.length);
        // Elements must be equal (by equals) and must be the exact same object references
        for (int i = 0; i < original.length; i++) {
            assertEquals("Element values must be equal", original[i].value, copy[i].value);
            assertSame("Elements must be the same reference (shallow copy)", original[i], copy[i]);
        }

        // Mutating an element through the copy must affect the original (prove shallow nature)
        copy[0].value = 99;
        assertEquals("Changing an element via the copy should affect the original", 99, original[0].value);

        // ----- Test null input -----
        assertNull("shallowCopy(null) should return null", ArrayUtilities.shallowCopy(null));
    }
}
