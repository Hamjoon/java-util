package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class CollectionUtilities_listOf_4_STest {

    @Test
    public void testListOf() {
        // Test normal usage with several elements
        Integer[] ints = {1, 2, 3};
        List<Integer> intList = CollectionUtilities.listOf(ints);
        assertEquals("List should contain three elements", 3, intList.size());
        assertThat("Elements should be in the same order as the array",
                intList, Matchers.contains(1, 2, 3));

        // Verify the returned list is mutable
        intList.add(4);
        assertEquals("List should be mutable and grow to four elements", 4, intList.size());
        assertEquals(Integer.valueOf(4), intList.get(3));

        // Test empty var‑args call
        List<String> emptyList = CollectionUtilities.listOf();
        assertTrue("Empty var‑args should produce an empty list", emptyList.isEmpty());

        // Test handling of null elements inside the var‑args
        List<String> withNull = CollectionUtilities.listOf("a", null, "b");
        assertEquals("List should contain three elements even when one is null", 3, withNull.size());
        assertEquals("First element should be 'a'", "a", withNull.get(0));
        assertNull("Second element should be null", withNull.get(1));
        assertEquals("Third element should be 'b'", "b", withNull.get(2));
    }
}
