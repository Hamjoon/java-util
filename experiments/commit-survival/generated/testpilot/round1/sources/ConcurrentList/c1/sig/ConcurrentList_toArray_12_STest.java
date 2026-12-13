package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentList#toArray()}.
 */
public class ConcurrentList_toArray_12_STest {

    @Test
    public void testToArray() {
        // Create a list and populate it with a known sequence
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // First conversion to array
        Object[] firstArray = list.toArray();
        assertNotNull("toArray should not return null", firstArray);
        assertEquals("Array length should match list size", 3, firstArray.length);
        assertArrayEquals("Array contents should reflect list order", new Object[]{10, 20, 30}, firstArray);

        // Modifying the returned array must not affect the original list
        firstArray[0] = 999;
        assertEquals("List element at index 0 should remain unchanged after array mutation", Integer.valueOf(10), list.get(0));

        // A second call must return a new array instance (no caching)
        Object[] secondArray = list.toArray();
        assertNotSame("Each call to toArray should return a new array instance", firstArray, secondArray);
        assertArrayEquals("Second array should still contain the original values", new Object[]{10, 20, 30}, secondArray);

        // Verify behavior on an empty list
        ConcurrentList<String> empty = new ConcurrentList<>();
        Object[] emptyArray = empty.toArray();
        assertNotNull("toArray on empty list should not return null", emptyArray);
        assertEquals("Empty list should produce an array of length 0", 0, emptyArray.length);
    }
}
