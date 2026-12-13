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
        // Integer varargs
        Integer[] ints = ArrayUtilities.createArray(1, 2, 3);
        assertNotNull(ints);
        assertEquals(3, ints.length);
        assertArrayEquals(new Integer[]{1, 2, 3}, ints);
        assertThat(ints.getClass().getComponentType(), Matchers.equalTo(Integer.class));

        // String varargs
        String[] strs = ArrayUtilities.createArray("a", "b");
        assertNotNull(strs);
        assertEquals(2, strs.length);
        assertArrayEquals(new String[]{"a", "b"}, strs);
        assertThat(strs.getClass().getComponentType(), Matchers.equalTo(String.class));

        // Empty varargs
        Object[] empty = ArrayUtilities.createArray();
        assertNotNull(empty);
        assertEquals(0, empty.length);
        assertThat(empty.getClass().getComponentType(), Matchers.equalTo(Object.class));

        // Varargs containing a null element
        String[] withNull = ArrayUtilities.createArray("x", null, "y");
        assertNotNull(withNull);
        assertEquals(3, withNull.length);
        assertEquals("x", withNull[0]);
        assertNull(withNull[1]);
        assertEquals("y", withNull[2]);
        assertThat(withNull.getClass().getComponentType(), Matchers.equalTo(String.class));
    }
}
