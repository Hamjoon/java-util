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
        // Normal usage: verify the returned array contains the supplied elements in order
        String first = "Apple";
        String second = "Banana";
        String third = "Cherry";

        String[] array = ArrayUtilities.createArray(first, second, third);

        assertNotNull("Resulting array should not be null", array);
        assertEquals("Array length should match number of arguments", 3, array.length);
        assertSame("First element should be the same instance as supplied", first, array[0]);
        assertSame("Second element should be the same instance as supplied", second, array[1]);
        assertSame("Third element should be the same instance as supplied", third, array[2]);

        // Edge case: passing a null varargs array should throw NullPointerException
        try {
            ArrayUtilities.createArray((String[]) null);
            fail("Expected NullPointerException when passing a null varargs array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
