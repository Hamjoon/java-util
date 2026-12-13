package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SBTest {

    @Test
    public void testDeepHashCode() {
        // null handling – two nulls must have the same hash
        assertEquals(DeepEquals.deepHashCode(null), DeepEquals.deepHashCode(null));

        // Simple immutable objects – equal values must yield equal hashes
        assertEquals(DeepEquals.deepHashCode("abc"), DeepEquals.deepHashCode(new String("abc")));

        // Primitive arrays – content based hashing
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));

        // Collections – order‑sensitive lists
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = new ArrayList<>(list1);
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // Maps – order‑insensitive, deep traversal of values
        Map<String, Object> map1 = new HashMap<>();
        map1.put("a", 1);
        map1.put("b", list1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("b", new ArrayList<>(list1));
        map2.put("a", Integer.valueOf(1));

        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // Changing the structure must change the hash
        map2.put("c", "extra");
        assertNotEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // Cyclic structures – should not cause infinite recursion
        List<Object> cyclic = new ArrayList<>();
        cyclic.add("start");
        cyclic.add(cyclic); // self‑reference

        int cyclicHash = DeepEquals.deepHashCode(cyclic);
        // Re‑computing must give the same result
        assertEquals(cyclicHash, DeepEquals.deepHashCode(cyclic));
    }
}
