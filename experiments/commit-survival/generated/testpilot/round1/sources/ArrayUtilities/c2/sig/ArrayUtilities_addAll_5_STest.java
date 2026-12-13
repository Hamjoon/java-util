package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_STest {

    @Test
    public void testAddAll() {
        // Normal concatenation
        Integer[] first = {1, 2, 3};
        Integer[] second = {4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // Empty first array
        Integer[] empty = new Integer[0];
        Integer[] combined2 = ArrayUtilities.addAll(empty, first);
        assertArrayEquals(first, combined2);
        assertNotSame(first, combined2);

        // Empty second array
        Integer[] combined3 = ArrayUtilities.addAll(first, empty);
        assertArrayEquals(first, combined3);
        assertNotSame(first, combined3);

        // Both arrays empty
        Integer[] combined4 = ArrayUtilities.addAll(empty, empty);
        assertArrayEquals(new Integer[0], combined4);
        assertNotSame(empty, combined4);

        // Null handling – expect NullPointerException
        try {
            ArrayUtilities.addAll(null, second);
            fail("Expected NullPointerException when first array is null");
        } catch (NullPointerException e) {
            // expected
        }

        try {
            ArrayUtilities.addAll(first, null);
            fail("Expected NullPointerException when second array is null");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
