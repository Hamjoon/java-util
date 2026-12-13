package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_SDUTest {

    @Test
    public void testCreateArray() {
        // ----- Normal usage with inferred type -----
        String[] strings = ArrayUtilities.createArray("a", "b", "c");
        assertArrayEquals(new String[]{"a", "b", "c"}, strings);
        assertEquals(3, strings.length);
        assertSame(String.class, strings.getClass().getComponentType());

        Integer[] ints = ArrayUtilities.createArray(1, 2, 3, 4);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, ints);
        assertEquals(4, ints.length);
        assertSame(Integer.class, ints.getClass().getComponentType());

        // ----- Verify that the returned array is a distinct object -----
        // (the var‑args array created by the compiler should not be the same reference
        // as any pre‑existing array we compare against)
        String[] source = {"x", "y"};
        String[] result = ArrayUtilities.createArray(source[0], source[1]);
        assertNotSame(source, result);
        assertArrayEquals(source, result);

        // ----- Null handling: passing a null var‑args array should return null -----
        // The implementation of ArrayUtilities.createArray simply returns the supplied
        // var‑args array, so a null argument yields a null result rather than throwing.
        String[] nullResult = ArrayUtilities.<String>createArray((String[]) null);
        assertNull("When a null var‑args array is supplied, the result should be null", nullResult);

        // ----- Null element is allowed (should appear in the resulting array) -----
        String[] withNull = ArrayUtilities.createArray("first", null, "third");
        assertArrayEquals(new String[]{"first", null, "third"}, withNull);
        assertEquals(3, withNull.length);
    }
}
