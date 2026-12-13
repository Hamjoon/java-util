package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_addAll_5_SBTest {

    @Test
    public void testAddAll() {
        // Normal concatenation
        Integer[] first = {1, 2};
        Integer[] second = {3, 4, 5};
        Integer[] combined = ArrayUtilities.addAll(first, second);
        assertNotNull(combined);
        assertEquals(5, combined.length);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, combined);
        // Ensure a new array is created (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // First array null – should return a shallow copy of the second
        Integer[] copyFromSecond = ArrayUtilities.addAll(null, second);
        assertNotNull(copyFromSecond);
        assertArrayEquals(second, copyFromSecond);
        assertNotSame(second, copyFromSecond);

        // Second array null – should return a shallow copy of the first
        Integer[] copyFromFirst = ArrayUtilities.addAll(first, null);
        assertNotNull(copyFromFirst);
        assertArrayEquals(first, copyFromFirst);
        assertNotSame(first, copyFromFirst);

        // Both arrays null – expected to return null (shallowCopy(null) returns null)
        Integer[] bothNull = ArrayUtilities.addAll(null, null);
        assertNull(bothNull);
    }
}
