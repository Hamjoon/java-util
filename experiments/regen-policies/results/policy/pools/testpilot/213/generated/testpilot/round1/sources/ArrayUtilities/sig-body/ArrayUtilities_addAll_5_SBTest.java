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
        // 1. Both arrays non‑null – normal concatenation
        String[] first = {"a", "b"};
        String[] second = {"c", "d"};
        String[] combined = ArrayUtilities.addAll(first, second);
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, combined);
        // ensure a new array is created (not the same reference as either input)
        assertNotSame(first, combined);
        assertNotSame(second, combined);

        // 2. First array is null – should return a shallow copy of the second
        String[] copyFromSecond = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, copyFromSecond);
        assertNotSame(second, copyFromSecond);

        // 3. Second array is null – should return a shallow copy of the first
        String[] copyFromFirst = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, copyFromFirst);
        assertNotSame(first, copyFromFirst);

        // 4. Both arrays are null – method should return null (shallowCopy(null) yields null)
        String[] bothNull = ArrayUtilities.addAll(null, null);
        assertNull(bothNull);
    }
}
