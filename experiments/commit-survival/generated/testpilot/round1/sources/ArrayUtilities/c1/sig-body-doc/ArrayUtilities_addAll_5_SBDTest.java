package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_addAll_5_SBDTest {

    @Test
    public void testAddAll() {
        // both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // first null, second non‑null -> copy of second
        String[] second = {"x", "y"};
        String[] resultFromSecond = ArrayUtilities.addAll(null, second);
        assertArrayEquals(second, resultFromSecond);
        assertNotSame("Result should be a new array, not the original", second, resultFromSecond);

        // first non‑null, second null -> copy of first
        Integer[] first = {1, 2, 3};
        Integer[] resultFromFirst = ArrayUtilities.addAll(first, null);
        assertArrayEquals(first, resultFromFirst);
        assertNotSame("Result should be a new array, not the original", first, resultFromFirst);

        // both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] resultEmpty = ArrayUtilities.addAll(empty1, empty2);
        assertArrayEquals(new String[0], resultEmpty);
        assertNotSame("Result should be a new array, not the original empty array", empty1, resultEmpty);

        // arrays containing null elements
        String[] a = {null};
        String[] b = {null};
        String[] resultNulls = ArrayUtilities.addAll(a, b);
        assertEquals(2, resultNulls.length);
        assertNull(resultNulls[0]);
        assertNull(resultNulls[1]);

        // normal concatenation
        String[] arr1 = {"a", "b", "c"};
        String[] arr2 = {"1", "2", "3"};
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        String[] resultConcat = ArrayUtilities.addAll(arr1, arr2);
        assertArrayEquals(expected, resultConcat);
        // verify the component type of the result matches the first array's component type
        assertEquals("Component type should match first array", arr1.getClass(), resultConcat.getClass());
    }
}
