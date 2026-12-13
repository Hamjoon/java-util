package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_toArray_14_SBUTest {

    @Test
    public void testToArray() {
        // Prepare a CompactSet with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. Pass a zero‑length array – a new array of the correct runtime type should be created
        String[] zeroLen = set.toArray(new String[0]);
        assertThat(zeroLen, arrayContainingInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(3, zeroLen.length);

        // 2. Pass an array of exact size – the same array instance should be returned
        String[] exactSize = new String[3];
        String[] returnedExact = set.toArray(exactSize);
        assertSame("Should return the supplied array when it fits exactly", exactSize, returnedExact);
        assertThat(returnedExact, arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // 3. Pass a larger array – the same array instance should be returned,
        //    the element immediately after the collection's last element must be set to null
        String[] larger = new String[5];
        larger[3] = "preserve1";
        larger[4] = "preserve2";
        String[] returnedLarge = set.toArray(larger);
        assertSame("Should return the supplied array when it is larger", larger, returnedLarge);
        assertThat(returnedLarge, arrayContainingInAnyOrder("alpha", "beta", "gamma", null, "preserve2"));
        assertNull("Element after the last collection element must be null", returnedLarge[3]);

        // 4. Pass an array of a different component type – a new array of that type should be created
        Object[] objArray = set.toArray(new Object[0]);
        assertThat(objArray, arrayContainingInAnyOrder("alpha", "beta", "gamma"));
        assertEquals(Object[].class, objArray.getClass());
    }
}
