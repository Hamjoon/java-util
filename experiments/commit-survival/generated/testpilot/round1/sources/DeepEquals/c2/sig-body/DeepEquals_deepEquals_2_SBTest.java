package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link DeepEquals#deepEquals(Object, Object, Map)}.
 */
public class DeepEquals_deepEquals_2_SBTest {

    @Test
    public void testDeepEquals() {
        // Prepare two identical nested structures
        List<Integer> listA = Arrays.asList(1, 2, 3);
        Map<String, Object> mapA = new HashMap<>();
        mapA.put("numbers", listA);
        mapA.put("text", "hello");

        List<Integer> listB = Arrays.asList(1, 2, 3);
        Map<String, Object> mapB = new HashMap<>();
        mapB.put("numbers", listB);
        mapB.put("text", "hello");

        // Empty options map – the default behaviour
        Map<String, ?> options = Collections.emptyMap();

        // The two structures are deeply equal
        assertTrue("Identical nested structures should be equal",
                DeepEquals.deepEquals(mapA, mapB, options));

        // Modify one element – they should no longer be equal
        mapB.put("text", "goodbye");
        assertFalse("Structures differing by a leaf value should not be equal",
                DeepEquals.deepEquals(mapA, mapB, options));

        // Restore equality and change collection order – should be unequal without special options
        mapB.put("text", "hello");
        mapB.put("numbers", Arrays.asList(3, 2, 1));
        assertFalse("Different collection order should be considered unequal by default",
                DeepEquals.deepEquals(mapA, mapB, options));
    }
}
