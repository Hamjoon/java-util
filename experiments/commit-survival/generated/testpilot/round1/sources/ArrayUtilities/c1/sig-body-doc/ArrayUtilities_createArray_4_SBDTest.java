package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_SBDTest {

    @Test
    public void testCreateArray() {
        // ----- 1. Direct array argument – should return the same reference -----
        String[] original = new String[] { "alpha", "beta", "gamma" };
        String[] returned = ArrayUtilities.createArray(original);
        // The method must return the exact same array instance
        assertSame("Returned array should be the same instance as the original array", original, returned);
        // And the contents must be unchanged
        assertArrayEquals("Returned array contents must match the original", original, returned);

        // ----- 2. Var‑args call – should produce a new array with correct elements -----
        Integer[] varargsReturned = ArrayUtilities.createArray(1, 2, 3);
        assertNotNull("Var‑args result must not be null", varargsReturned);
        assertEquals("Var‑args result length", 3, varargsReturned.length);
        assertArrayEquals("Var‑args result contents", new Integer[] {1, 2, 3}, varargsReturned);

        // ----- 3. Mixed type with a Mockito mock -----
        Object mockObj = Mockito.mock(Object.class);
        Object[] mixed = ArrayUtilities.createArray("string", 42, mockObj);
        assertThat("Mixed array should contain three elements", mixed, Matchers.arrayWithSize(3));
        assertEquals("First element", "string", mixed[0]);
        assertEquals("Second element", 42, mixed[1]);
        assertSame("Third element should be the mock object", mockObj, mixed[2]);

        // ----- 4. Null argument – should throw NullPointerException -----
        try {
            ArrayUtilities.createArray((Object[]) null);
            fail("Expected NullPointerException when passing a null array");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
