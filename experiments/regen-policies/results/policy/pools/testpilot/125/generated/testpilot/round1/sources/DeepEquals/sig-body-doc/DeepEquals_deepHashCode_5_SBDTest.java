package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBDTest {

    @Test
    public void testDeepHashCode() {
        // Primitive wrapper – identical values should yield identical deep hash codes
        Integer a = 5;
        Integer b = 5;
        assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));

        // Primitive arrays – content based hashing
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));

        // Collections – order‑sensitive lists
        List<String> list1 = new ArrayList<>(Arrays.asList("x", "y"));
        List<String> list2 = new ArrayList<>(Arrays.asList("x", "y"));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Maps – order‑insensitive hashing (same entries, different insertion order)
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("b", 2);
        map2.put("a", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // Custom object with overridden hashCode – DeepEquals should honour the overridden value
        class Custom {
            final int x;
            Custom(int x) { this.x = x; }
            @Override public int hashCode() { return x * 31; }
            @Override public boolean equals(Object o) {
                return o instanceof Custom && ((Custom) o).x == this.x;
            }
        }
        Custom c1 = new Custom(7);
        Custom c2 = new Custom(7);
        assertEquals(DeepEquals.deepHashCode(c1), DeepEquals.deepHashCode(c2));

        // Cyclic reference – should not cause StackOverflow and must be repeatable
        List<Object> cyclic = new ArrayList<>();
        cyclic.add("start");
        cyclic.add(cyclic); // self‑reference
        int firstHash = DeepEquals.deepHashCode(cyclic);
        int secondHash = DeepEquals.deepHashCode(cyclic);
        assertEquals(firstHash, secondHash);
    }
}
