package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null.
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Non‑null array of immutable objects – the returned array must be a new instance
        //    but contain equal (identical) elements.
        String[] original = {"alpha", "beta", "gamma"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("The copy must be a different array instance", original, copy);
        assertArrayEquals("Elements must be equal after shallow copy", original, copy);

        // Changing the copy must not affect the original (array is cloned).
        copy[0] = "delta";
        assertEquals("Original array must stay unchanged", "alpha", original[0]);
        assertEquals("Copy reflects its own modification", "delta", copy[0]);

        // 3. Array containing mutable (mock) objects – the copy must reference the same objects
        //    (shallow copy semantics).
        Object mockA = Mockito.mock(Object.class);
        Object mockB = Mockito.mock(Object.class);
        Object[] objArray = {mockA, mockB};

        Object[] objCopy = ArrayUtilities.shallowCopy(objArray);
        assertNotSame("The copy must be a different array instance", objArray, objCopy);
        assertThat("First element must be the same instance as the original", objCopy[0],
                Matchers.sameInstance(mockA));
        assertThat("Second element must be the same instance as the original", objCopy[1],
                Matchers.sameInstance(mockB));

        // Verify that invoking a method through the copied array hits the same mock.
        Mockito.verifyNoInteractions(mockA);
        objCopy[0].toString();               // call a method on the mock via the copy
        Mockito.verify(mockA).toString();   // the interaction should be recorded on the original mock
    }
}
