package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SUTest {

    @Test
    public void testDeepHashCode() {
        // Build first complex object
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", new int[]{1, 2, 3});

        List<String> list1 = new ArrayList<>();
        list1.add("alpha");
        list1.add("beta");
        map1.put("list", list1);

        Map<String, String> innerMap1 = new HashMap<>();
        innerMap1.put("innerKey", "innerValue");
        map1.put("nestedMap", innerMap1);

        // Build second complex object with identical content
        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", new int[]{1, 2, 3});

        List<String> list2 = new ArrayList<>();
        list2.add("alpha");
        list2.add("beta");
        map2.put("list", list2);

        Map<String, String> innerMap2 = new HashMap<>();
        innerMap2.put("innerKey", "innerValue");
        map2.put("nestedMap", innerMap2);

        // Verify that deepHashCode returns the same value for equal structures
        int hash1 = DeepEquals.deepHashCode(map1);
        int hash2 = DeepEquals.deepHashCode(map2);
        assertEquals("Hashes of equal deep structures should match", hash1, hash2);

        // Modify the second object slightly and ensure the hash changes
        map2.put("extra", "different");
        int hash3 = DeepEquals.deepHashCode(map2);
        assertNotEquals("Hashes should differ after structural change", hash1, hash3);

        // Verify that calling deepHashCode repeatedly on the same object yields a stable result
        int hash1Again = DeepEquals.deepHashCode(map1);
        assertEquals("Hash code should be stable across multiple invocations", hash1, hash1Again);

        // Verify handling of null (expected to be 0, as per DeepEquals implementation)
        assertEquals("Hash code for null should be 0", 0, DeepEquals.deepHashCode(null));
    }
}
