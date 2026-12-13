package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class CollectionUtilities_listOf_4_STest {

    @Test
    public void testListOf() {
        // 1. Normal usage with several elements
        List<String> list = CollectionUtilities.listOf("alpha", "beta", "gamma");
        assertEquals("List should contain 3 elements", 3, list.size());
        assertEquals("First element should be 'alpha'", "alpha", list.get(0));
        assertEquals("Second element should be 'beta'", "beta", list.get(1));
        assertEquals("Third element should be 'gamma'", "gamma", list.get(2));

        // 2. Verify the returned list is *unmodifiable* (the original test expected mutability,
        //    but CollectionUtilities.listOf returns an unmodifiable list)
        try {
            list.add("delta");
            fail("Adding to the list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 3. Handling of null elements
        List<Integer> listWithNull = CollectionUtilities.listOf(10, null, 30);
        assertEquals("List with null should contain 3 elements", 3, listWithNull.size());
        assertEquals("First element should be 10", Integer.valueOf(10), listWithNull.get(0));
        assertNull("Second element should be null", listWithNull.get(1));
        assertEquals("Third element should be 30", Integer.valueOf(30), listWithNull.get(2));

        // 4. Empty var‑args call returns an empty list, not null
        List<Object> empty = CollectionUtilities.listOf();
        assertNotNull("Empty call should never return null", empty);
        assertTrue("Empty list should have size 0", empty.isEmpty());

        // 5. Ensure the list is a copy of the supplied array (modifying the original array does not affect the list)
        String[] sourceArray = {"one", "two"};
        List<String> listFromArray = CollectionUtilities.listOf(sourceArray);
        sourceArray[0] = "changed";
        assertEquals("List should retain original value 'one' despite array mutation", "one", listFromArray.get(0));
    }
}
