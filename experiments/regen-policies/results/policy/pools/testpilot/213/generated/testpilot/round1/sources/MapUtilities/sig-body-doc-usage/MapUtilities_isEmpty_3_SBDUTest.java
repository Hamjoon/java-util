package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class MapUtilities_isEmpty_3_SBDUTest {

    @Test
    public void testIsEmpty() {
        // null map should be considered empty
        assertTrue("null map should be empty", MapUtilities.isEmpty(null));

        // empty map should be considered empty
        Map<String, Integer> empty = new HashMap<>();
        assertTrue("empty map should be empty", MapUtilities.isEmpty(empty));

        // map with one entry should not be empty
        Map<String, Integer> one = new HashMap<>();
        one.put("key", 1);
        assertFalse("map with entries should not be empty", MapUtilities.isEmpty(one));

        // map that becomes empty after clear should be empty
        Map<String, String> mutable = new HashMap<>();
        mutable.put("a", "b");
        mutable.clear();
        assertTrue("cleared map should be empty", MapUtilities.isEmpty(mutable));
    }
}
