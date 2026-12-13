package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class SealableSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<String>();
        set.add("alpha");
        set.add("beta");

        // 1. Pass an array of exact size – should be filled and returned unchanged
        String[] exactSize = new String[2];
        String[] resultExact = set.toArray(exactSize);
        assertSame("When the supplied array is large enough, the same instance must be returned",
                exactSize, resultExact);
        assertArrayEquals("Array contents must match the set elements (order defined by set)",
                new String[]{"alpha", "beta"}, resultExact);

        // 2. Pass an array that is too small – a new array of the same runtime type must be created
        String[] tooSmall = new String[1];
        String[] resultNew = set.toArray(tooSmall);
        assertNotSame("When the supplied array is too small, a new array must be created",
                tooSmall, resultNew);
        assertEquals("The new array must have the same component type as the supplied array",
                String[].class, resultNew.getClass());
        assertArrayEquals("New array must contain all set elements",
                new String[]{"alpha", "beta"}, resultNew);

        // 3. Pass an array of a supertype (Object) – should be filled and returned unchanged
        Object[] objectArray = new Object[2];
        Object[] resultObject = set.toArray(objectArray);
        assertSame("When the supplied array is large enough, the same instance must be returned even for a supertype",
                objectArray, resultObject);
        assertArrayEquals("Object array must contain the set elements",
                new Object[]{"alpha", "beta"}, resultObject);
    }
}
