package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableList_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it
        SealableList<String> list = new SealableList<String>();
        list.add("alpha");
        list.add("bravo");
        list.add("charlie");

        // 1. toArray with a zero‑length array – should allocate a new array of the correct type
        String[] zeroLen = new String[0];
        String[] resultFromZero = list.toArray(zeroLen);
        assertThat(resultFromZero, Matchers.arrayContaining("alpha", "bravo", "charlie"));
        // The returned array must be a new instance (not the same as the supplied zero‑length array)
        assertNotSame(zeroLen, resultFromZero);
        // The runtime component type must be String
        assertEquals(String.class, resultFromZero.getClass().getComponentType());

        // 2. toArray with a pre‑sized array that is exactly the list size – should fill and return it
        String[] exactSize = new String[3];
        String[] resultExact = list.toArray(exactSize);
        assertSame("Should return the supplied array when it fits exactly", exactSize, resultExact);
        assertThat(resultExact, Matchers.arrayContaining("alpha", "bravo", "charlie"));

        // 3. toArray with a larger array – should fill the list portion and set the element after the last to null
        String[] larger = new String[5];
        // pre‑fill with sentinel values to ensure they are overwritten correctly
        for (int i = 0; i < larger.length; i++) larger[i] = "sentinel";
        String[] resultLarger = list.toArray(larger);
        assertSame("Should return the supplied array when it is larger than needed", larger, resultLarger);
        assertThat(resultLarger, Matchers.arrayContaining("alpha", "bravo", "charlie", null, "sentinel"));
        // Verify that the element immediately after the last list element is null
        assertNull("Element after the last populated index must be null", resultLarger[3]);

        // 4. toArray with a different component type (Object) – should return an Object[] with the same contents
        Object[] objArray = list.toArray(new Object[0]);
        assertThat(objArray, Matchers.arrayContaining("alpha", "bravo", "charlie"));
        assertEquals(Object.class, objArray.getClass().getComponentType());
    }
}
