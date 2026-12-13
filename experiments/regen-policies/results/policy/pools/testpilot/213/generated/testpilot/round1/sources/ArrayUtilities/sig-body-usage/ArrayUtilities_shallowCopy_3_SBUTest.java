package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBUTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Immutable element array (String) – clone should be a different array instance but equal contents
        String[] originalStrings = {"a", "b", "c"};
        String[] copyStrings = ArrayUtilities.shallowCopy(originalStrings);
        assertNotSame("The returned array must be a different instance", originalStrings, copyStrings);
        assertArrayEquals("The contents of the shallow copy must match the original", originalStrings, copyStrings);

        // Changing the copy's reference should not affect the original
        copyStrings[0] = "z";
        assertEquals("Original array must remain unchanged after modifying the copy", "a", originalStrings[0]);
        assertEquals("Copy array should reflect the new value", "z", copyStrings[0]);

        // 3. Mutable element array – the copy is shallow, so element references are shared
        StringBuilder sb1 = new StringBuilder("one");
        StringBuilder sb2 = new StringBuilder("two");
        StringBuilder[] originalBuilders = {sb1, sb2};
        StringBuilder[] copyBuilders = ArrayUtilities.shallowCopy(originalBuilders);

        assertNotSame("The returned array must be a different instance", originalBuilders, copyBuilders);
        // Verify that the element references are the same (shallow copy)
        assertSame("Element references must be shared in a shallow copy", sb1, copyBuilders[0]);
        assertSame("Element references must be shared in a shallow copy", sb2, copyBuilders[1]);

        // Mutate an element through the copy and ensure the original sees the change
        copyBuilders[0].append("-modified");
        assertEquals("Original element must reflect mutation performed via the copy", "one-modified", originalBuilders[0].toString());
        assertEquals("Copy element must reflect the same mutation", "one-modified", copyBuilders[0].toString());

        // Ensure that reassigning an element in the copy does not affect the original's reference
        StringBuilder sbNew = new StringBuilder("new");
        copyBuilders[1] = sbNew;
        assertSame("Original second element must still be sb2", sb2, originalBuilders[1]);
        assertSame("Copy second element must now be sbNew", sbNew, copyBuilders[1]);
    }
}
