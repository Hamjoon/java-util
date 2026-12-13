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
        // Test with String elements
        String[] stringResult = ArrayUtilities.createArray("Apple", "Banana", "Cherry");
        assertArrayEquals(new String[]{"Apple", "Banana", "Cherry"}, stringResult);
        assertThat(stringResult, Matchers.arrayContaining("Apple", "Banana", "Cherry"));

        // Test with Integer elements
        Integer[] intResult = ArrayUtilities.createArray(1, 2, 3, 4);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, intResult);
        assertThat(intResult, Matchers.arrayContaining(1, 2, 3, 4));

        // Test with null elements mixed with non‑null
        Object[] mixedResult = ArrayUtilities.createArray((Object) null, "x", null);
        assertArrayEquals(new Object[]{null, "x", null}, mixedResult);
        assertThat(mixedResult, Matchers.arrayContaining(null, "x", null));

        // Test with no arguments (empty array)
        String[] emptyResult = ArrayUtilities.createArray();
        assertEquals(0, emptyResult.length);
        assertThat(emptyResult, Matchers.emptyArray());
    }
}
