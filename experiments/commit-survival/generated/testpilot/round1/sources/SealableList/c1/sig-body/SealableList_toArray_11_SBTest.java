package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SealableList_toArray_11_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableList and populate it with known values
        SealableList<String> list = new SealableList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify that toArray returns an array with the same elements in order
        Object[] array = list.toArray();
        assertEquals("Array length should match list size", 3, array.length);
        assertEquals("first", array[0]);
        assertEquals("second", array[1]);
        assertEquals("third", array[2]);

        // Changing the returned array must not affect the original list
        array[0] = "modified";
        assertEquals("first", list.get(0));

        // After sealing the list, toArray should still produce the same snapshot
        list.seal();
        Object[] sealedArray = list.toArray();
        assertThat(sealedArray, Matchers.arrayContaining("first", "second", "third"));
    }
}
