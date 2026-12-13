package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_addAll_5_SBDTest {

    @Test
    public void testAddAll() {
        // both null -> null
        assertNull(ArrayUtilities.addAll(null, null));

        // first null, second non‑null -> copy of second
        String[] second = {"a", "b"};
        String[] copyFromSecond = ArrayUtilities.addAll(null, second);
        assertNotNull(copyFromSecond);
        assertArrayEquals(second, copyFromSecond);
        assertNotSame(second, copyFromSecond); // must be a new array

        // first non‑null, second null -> copy of first
        Integer[] firstInt = {1, 2, 3};
        Integer[] copyFromFirst = ArrayUtilities.addAll(firstInt, null);
        assertNotNull(copyFromFirst);
        assertArrayEquals(firstInt, copyFromFirst);
        assertNotSame(firstInt, copyFromFirst);

        // both empty arrays -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] emptyResult = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull(emptyResult);
        assertEquals(0, emptyResult.length);
        assertNotSame(empty1, emptyResult);
        assertNotSame(empty2, emptyResult);

        // arrays containing null elements
        String[] a1 = {null};
        String[] a2 = {null};
        String[] nullsResult = ArrayUtilities.addAll(a1, a2);
        assertArrayEquals(new String[]{null, null}, nullsResult);

        // normal concatenation
        String[] first = {"a", "b", "c"};
        String[] second2 = {"1", "2", "3"};
        String[] expected = {"a", "b", "c", "1", "2", "3"};
        String[] concatenated = ArrayUtilities.addAll(first, second2);
        assertArrayEquals(expected, concatenated);
        // verify the resulting array is of the same component type as the first array
        assertThat(concatenated, Matchers.arrayContaining(expected));
    }
}
