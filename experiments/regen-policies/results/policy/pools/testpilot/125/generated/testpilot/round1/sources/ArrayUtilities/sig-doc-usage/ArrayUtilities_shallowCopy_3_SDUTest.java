package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SDUTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array of immutable objects (String)
        String[] originalStrings = {"a", "b", "c"};
        String[] copyStrings = ArrayUtilities.shallowCopy(originalStrings);
        assertNotSame("Returned array must be a new instance", originalStrings, copyStrings);
        assertArrayEquals("Contents must be equal", originalStrings, copyStrings);
        assertEquals("Length must be preserved", originalStrings.length, copyStrings.length);

        // 3. Verify that the copy is shallow (same object references) using a mutable object
        StringBuilder sb = new StringBuilder("mutable");
        Object[] originalObjects = { sb };
        Object[] copyObjects = ArrayUtilities.shallowCopy(originalObjects);
        assertNotSame("Array instance must be new", originalObjects, copyObjects);
        assertSame("Elements must be the same reference (shallow copy)", sb, copyObjects[0]);

        // 4. Using a Mockito mock to further prove reference equality
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        Runnable[] originalMocks = { mockRunnable };
        Runnable[] copyMocks = ArrayUtilities.shallowCopy(originalMocks);
        assertNotSame("Array instance must be new", originalMocks, copyMocks);
        assertSame("Mock element must be the same reference", mockRunnable, copyMocks[0]);

        // 5. Ensure that modifying the original array reference does not affect the copy
        originalStrings[0] = "changed";
        assertThat("Copy must remain unchanged after original modification",
                copyStrings[0], is("a"));
    }
}
