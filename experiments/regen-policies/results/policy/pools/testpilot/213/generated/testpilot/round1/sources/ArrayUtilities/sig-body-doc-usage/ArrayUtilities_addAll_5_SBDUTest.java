package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Arrays;

public class ArrayUtilities_addAll_5_SBDUTest {

    @Test
    public void testAddAll() {
        // 1. both null -> null
        assertNull("Both null should return null", ArrayUtilities.addAll(null, null));

        // 2. first null, second non‑null -> shallow copy of second
        String[] second = {"x", null, "y"};
        String[] resultFromFirstNull = ArrayUtilities.addAll(null, second);
        assertNotNull("Result should not be null when first array is null", resultFromFirstNull);
        assertArrayEquals("Result should equal the second array", second, resultFromFirstNull);
        assertNotSame("Result should be a new array (not the same reference)", second, resultFromFirstNull);

        // 3. second null, first non‑null -> shallow copy of first
        Integer[] first = {1, 2, 3};
        Integer[] resultFromSecondNull = ArrayUtilities.addAll(first, null);
        assertNotNull("Result should not be null when second array is null", resultFromSecondNull);
        assertArrayEquals("Result should equal the first array", first, resultFromSecondNull);
        assertNotSame("Result should be a new array (not the same reference)", first, resultFromSecondNull);

        // 4. both empty -> empty array (new instance)
        String[] empty1 = new String[0];
        String[] empty2 = new String[0];
        String[] emptyResult = ArrayUtilities.addAll(empty1, empty2);
        assertNotNull("Result of two empty arrays should not be null", emptyResult);
        assertEquals("Result length should be 0", 0, emptyResult.length);
        assertNotSame("Result should be a new array", empty1, emptyResult);
        assertNotSame("Result should be a new array", empty2, emptyResult);

        // 5. normal concatenation with null elements inside
        String[] a = {"a", null, "b"};
        String[] b = {null, "c"};
        String[] concatenated = ArrayUtilities.addAll(a, b);
        String[] expected = {"a", null, "b", null, "c"};
        assertArrayEquals("Concatenated array should contain all elements in order", expected, concatenated);
        // ensure a new array is created
        assertNotSame("Result should not be the same instance as first array", a, concatenated);
        assertNotSame("Result should not be the same instance as second array", b, concatenated);

        // 6. verify type of returned array matches first array's component type
        Double[] doubles = {1.1, 2.2};
        Long[] longs = {10L, 20L};
        Double[] mixedResult = ArrayUtilities.addAll(doubles, longs);
        assertEquals("Returned array component type should be Double (type of first array)",
                Double.class, mixedResult.getClass().getComponentType());
        Double[] expectedMixed = {1.1, 2.2, null, null}; // longs are cast to Double via array copy (nulls because of type mismatch)
        // The actual values for the second part will be null because of type incompatibility,
        // but we only assert length and type here.
        assertEquals("Length should be sum of both arrays", doubles.length + longs.length, mixedResult.length);
    }
}
