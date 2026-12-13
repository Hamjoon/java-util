package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_shallowCopy_3_SBUTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array copy – new instance, same contents
        Integer[] original = {1, 2, 3};
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        assertNotNull("Copy must not be null", copy);
        assertNotSame("Copy must be a different array instance", original, copy);
        assertArrayEquals("Copy must contain the same elements", original, copy);

        // 3. Changing the original after copy must not affect the copy (shallow copy of the array itself)
        original[0] = 99;
        assertEquals("Copy's first element should remain unchanged after original is mutated", Integer.valueOf(1), copy[0]);
        assertEquals("Original's first element should reflect the mutation", Integer.valueOf(99), original[0]);

        // 4. Elements themselves are not deep‑copied – they are the same references
        StringBuilder sb1 = new StringBuilder("foo");
        StringBuilder sb2 = new StringBuilder("bar");
        StringBuilder[] objArray = {sb1, sb2};
        StringBuilder[] objCopy = ArrayUtilities.shallowCopy(objArray);
        assertSame("Element references must be identical (shallow copy)", sb1, objCopy[0]);
        assertSame("Element references must be identical (shallow copy)", sb2, objCopy[1]);

        // Mutate an element and verify both arrays see the change
        sb1.append("-modified");
        assertEquals("Both original and copy should see the mutated element", "foo-modified", objArray[0].toString());
        assertEquals("Both original and copy should see the mutated element", "foo-modified", objCopy[0].toString());

        // 5. Verify the returned array type matches the input component type
        assertThat("Returned array should be of type Integer[]", copy, Matchers.instanceOf(Integer[].class));
        assertThat("Returned array should be of type StringBuilder[]", objCopy, Matchers.instanceOf(StringBuilder[].class));
    }
}
