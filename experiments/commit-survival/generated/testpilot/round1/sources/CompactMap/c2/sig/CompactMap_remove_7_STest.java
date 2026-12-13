package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class CompactMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a CompactMap and populate it with a few entries
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("Initial size should be 3", 3, map.size());

        // Remove an existing key and verify the returned value and map state
        Integer removedValue = map.remove("two");
        assertEquals("Removed value should be the previous mapping for 'two'", Integer.valueOf(2), removedValue);
        assertFalse("Map should no longer contain key 'two' after removal", map.containsKey("two"));
        assertEquals("Size should decrease after removal", 2, map.size());

        // Attempt to remove a key that is not present and verify the result
        Integer missingValue = map.remove("four");
        assertNull("Removing a non‑existent key should return null", missingValue);
        assertEquals("Size should remain unchanged when removing a missing key", 2, map.size());

        // Verify that null keys are handled (CompactMap mirrors HashMap behaviour)
        map.put(null, 0);
        assertTrue("Map should contain a null key after insertion", map.containsKey(null));
        Integer nullRemoved = map.remove(null);
        assertEquals("Removed value for null key should be the previously associated value", Integer.valueOf(0), nullRemoved);
        assertFalse("Map should no longer contain the null key after removal", map.containsKey(null));
        assertEquals("Final size should be back to 2", 2, map.size());
    }
}
