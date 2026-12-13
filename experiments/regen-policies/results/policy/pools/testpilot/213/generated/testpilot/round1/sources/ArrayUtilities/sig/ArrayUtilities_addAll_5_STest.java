package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_STest {

    @Test
    public void testAddAll() {
        // Normal concatenation
        String[] first = {"alpha", "beta"};
        String[] second = {"gamma", "delta", "epsilon"};
        String[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma", "delta", "epsilon"}, combined);
        // Ensure a new array is returned (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // Concatenation where the first array is empty
        String[] empty = new String[0];
        String[] resultFromEmptyFirst = ArrayUtilities.addAll(empty, first);
        assertArrayEquals(first, resultFromEmptyFirst);
        assertNotSame(first, resultFromEmptyFirst);

        // Concatenation where the second array is empty
        String[] resultFromEmptySecond = ArrayUtilities.addAll(first, empty);
        assertArrayEquals(first, resultFromEmptySecond);
        assertNotSame(first, resultFromEmptySecond);

        // Both arrays empty should yield an empty array (but not null)
        String[] bothEmpty = ArrayUtilities.addAll(empty, empty);
        assertNotNull(bothEmpty);
        assertEquals(0, bothEmpty.length);
    }
}
