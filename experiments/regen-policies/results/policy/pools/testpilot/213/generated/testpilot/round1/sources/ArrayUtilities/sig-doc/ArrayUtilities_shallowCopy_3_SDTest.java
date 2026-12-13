package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull(ArrayUtilities.shallowCopy(null));

        // 2. Empty array – should return a new empty array, not the same instance
        Integer[] empty = new Integer[0];
        Integer[] emptyCopy = ArrayUtilities.shallowCopy(empty);
        assertNotNull(emptyCopy);
        assertEquals(0, emptyCopy.length);
        assertNotSame(empty, emptyCopy);

        // 3. Normal array of immutable objects (String)
        String[] strings = {"alpha", "beta", "gamma"};
        String[] stringsCopy = ArrayUtilities.shallowCopy(strings);
        assertNotSame(strings, stringsCopy);               // different array objects
        assertArrayEquals(strings, stringsCopy);           // same content
        for (int i = 0; i < strings.length; i++) {
            assertSame(strings[i], stringsCopy[i]);       // shallow – same element references
        }

        // 4. Array containing a Mockito mock – verifies reference is preserved
        Object mock = Mockito.mock(Object.class);
        Object[] mixed = {mock, new Object()};
        Object[] mixedCopy = ArrayUtilities.shallowCopy(mixed);
        assertNotSame(mixed, mixedCopy);
        assertSame(mixed[0], mixedCopy[0]);                // mock reference unchanged
        assertSame(mixed[1], mixedCopy[1]);                // other element reference unchanged

        // 5. Changing the original array reference must not affect the copy (shallow copy of the container only)
        mixed[0] = new Object();                         // reassign original slot
        assertNotSame(mixed[0], mixedCopy[0]);            // copy still holds the original mock reference
    }
}
