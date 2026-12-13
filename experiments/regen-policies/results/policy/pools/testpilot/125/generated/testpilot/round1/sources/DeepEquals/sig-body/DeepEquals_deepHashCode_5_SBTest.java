package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBTest {

    @Test
    public void testDeepHashCode() {
        // ---- Build two identical complex structures ----
        List<Object> list1 = new ArrayList<>();
        Map<String, Object> map1 = new HashMap<>();
        int[] arr1 = new int[]{1, 2, 3};
        map1.put("numbers", arr1);
        map1.put("text", "hello");
        list1.add(map1);
        list1.add("test");

        List<Object> list2 = new ArrayList<>();
        Map<String, Object> map2 = new HashMap<>();
        int[] arr2 = new int[]{1, 2, 3};
        map2.put("numbers", arr2);
        map2.put("text", "hello");
        list2.add(map2);
        list2.add("test");

        // The deep hash codes must be equal for structurally equal objects
        int hash1 = DeepEquals.deepHashCode(list1);
        int hash2 = DeepEquals.deepHashCode(list2);
        assertEquals("Deep hash codes of equal structures should match", hash1, hash2);

        // ---- Mutate a nested element and verify hash changes ----
        arr2[0] = 99; // break equality
        int hash2Modified = DeepEquals.deepHashCode(list2);
        assertNotEquals("Deep hash code should change when nested data changes", hash1, hash2Modified);

        // ---- Verify handling of cyclic references (no StackOverflow) ----
        List<Object> cyclicA = new ArrayList<>();
        cyclicA.add("root");
        cyclicA.add(cyclicA); // self‑reference

        List<Object> cyclicB = new ArrayList<>();
        cyclicB.add("root");
        cyclicB.add(cyclicB); // another self‑reference

        int hashCyclicA = DeepEquals.deepHashCode(cyclicA);
        int hashCyclicB = DeepEquals.deepHashCode(cyclicB);
        assertEquals("Deep hash codes of identical cyclic structures should match", hashCyclicA, hashCyclicB);
    }
}
