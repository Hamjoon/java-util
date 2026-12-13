package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array copy – verify new array instance and element equality
        Integer[] originalInts = {1, 2, 3};
        Integer[] copyInts = ArrayUtilities.shallowCopy(originalInts);
        assertNotSame("The returned array must be a different instance", originalInts, copyInts);
        assertArrayEquals("The contents of the copied array must match the original", originalInts, copyInts);

        // Changing the original after copy must not affect the copy (deep copy of the container)
        originalInts[0] = 99;
        assertEquals("Original array should reflect the change", Integer.valueOf(99), originalInts[0]);
        assertEquals("Copy must remain unchanged", Integer.valueOf(1), copyInts[0]);

        // 3. Object array – verify shallow semantics (same element references)
        Object mockElement = Mockito.mock(Object.class);
        Object[] originalObjs = {mockElement, "plainString"};
        Object[] copyObjs = ArrayUtilities.shallowCopy(originalObjs);
        assertNotSame("The returned object array must be a different instance", originalObjs, copyObjs);
        assertSame("Elements must be the same reference (shallow copy)", mockElement, copyObjs[0]);
        assertSame("String literals are interned, reference should be identical", "plainString", copyObjs[1]);

        // Mutating the original container must not affect the copy, but the element references stay the same
        Object anotherMock = Mockito.mock(Object.class);
        originalObjs[0] = anotherMock;
        assertSame("Copy must still hold the original mock reference", mockElement, copyObjs[0]);
    }
}
