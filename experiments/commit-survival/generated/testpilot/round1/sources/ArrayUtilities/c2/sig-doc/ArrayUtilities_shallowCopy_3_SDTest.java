package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array – new array instance, same element references
        String[] original = {"alpha", "beta", "gamma"};
        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("Returned array must be a different instance", original, copy);
        assertArrayEquals("Elements must be equal after shallow copy", original, copy);

        // Changing the reference in the original array must NOT affect the copy
        original[0] = "delta";
        assertEquals("Copy must retain original element reference", "alpha", copy[0]);

        // 3. Mutable element – modifications to the element affect both arrays (shallow)
        StringBuilder mutable = new StringBuilder("start");
        Object[] srcMutable = {mutable};
        Object[] copyMutable = ArrayUtilities.shallowCopy(srcMutable);
        assertSame("Element reference must be the same (shallow copy)", mutable, copyMutable[0]);

        mutable.append("-end");
        assertEquals("Modification of mutable element must be visible through copy",
                "start-end", ((StringBuilder) copyMutable[0]).toString());

        // 4. Mockito mock – ensure reference is preserved
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        Runnable[] srcMock = {mockRunnable};
        Runnable[] copyMock = ArrayUtilities.shallowCopy(srcMock);
        assertSame("Mock object reference must be preserved", mockRunnable, copyMock[0]);
    }
}
