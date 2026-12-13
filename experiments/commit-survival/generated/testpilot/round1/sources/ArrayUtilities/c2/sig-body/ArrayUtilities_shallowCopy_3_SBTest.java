package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBTest {

    // Simple POJO to verify reference equality in the shallow copy
    private static class Foo {
        final int id;
        Foo(int id) { this.id = id; }
    }

    @Test
    public void testShallowCopy() {
        // 1. Verify that a null input returns null
        Foo[] nullResult = ArrayUtilities.shallowCopy(null);
        assertNull("shallowCopy(null) should return null", nullResult);

        // 2. Verify that a non‑null array is cloned (different array instance)
        Foo[] original = { new Foo(1), new Foo(2) };
        Foo[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("The returned array should be a different instance", original, copy);
        assertEquals("The returned array should have the same length", original.length, copy.length);

        // 3. Verify that the elements are the same references (shallow copy semantics)
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " should be the same reference", original[i], copy[i]);
        }

        // 4. Verify that modifying the original array reference does not affect the copy's structure
        original[0] = new Foo(99);
        assertNotSame("After changing original[0], copy[0] should still reference the old object",
                original[0], copy[0]);

        // 5. Verify that primitive wrapper arrays also behave correctly
        Integer[] ints = {1, 2, 3};
        Integer[] intsCopy = ArrayUtilities.shallowCopy(ints);
        assertNotSame("Wrapper array copy should be a different instance", ints, intsCopy);
        assertArrayEquals("Wrapper array contents should be equal", ints, intsCopy);
        // Reference equality for wrapper objects (cached small integers) is not guaranteed,
        // so we only check value equality here.
    }
}
