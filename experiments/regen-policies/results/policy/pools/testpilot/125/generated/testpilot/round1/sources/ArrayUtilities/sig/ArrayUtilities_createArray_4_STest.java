package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_STest {

    @Test
    public void testCreateArray() {
        // Integer array
        Integer[] intArray = ArrayUtilities.createArray(1, 2, 3);
        assertNotNull(intArray);
        assertEquals(3, intArray.length);
        assertArrayEquals(new Integer[]{1, 2, 3}, intArray);
        assertEquals(Integer.class, intArray.getClass().getComponentType());

        // String array
        String[] strArray = ArrayUtilities.createArray("foo", "bar");
        assertArrayEquals(new String[]{"foo", "bar"}, strArray);
        assertEquals(String.class, strArray.getClass().getComponentType());

        // Array with a null element
        Object[] mixedArray = ArrayUtilities.createArray((Object) null, "baz");
        assertEquals(2, mixedArray.length);
        assertNull(mixedArray[0]);
        assertEquals("baz", mixedArray[1]);
        assertEquals(Object.class, mixedArray.getClass().getComponentType());
    }
}
