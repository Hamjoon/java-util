package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SBTest {

    @Test
    public void testDeepHashCode() {
        // 1. Null handling – should return 0 (the implementation returns 0 for null)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // 2. Simple immutable objects – equal values must have equal deep hash codes
        String a = "testString";
        String b = new String("testString");
        assertEquals(DeepEquals.deepHashCode(a), DeepEquals.deepHashCode(b));

        // 3. Collections with same content – order matters for List, not for Set
        List<Integer> list1 = Arrays.asList(1, 2, 3);
        List<Integer> list2 = new ArrayList<>(list1);
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        Set<String> set1 = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> set2 = new LinkedHashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals(DeepEquals.deepHashCode(set1), DeepEquals.deepHashCode(set2));

        // Different content should give different hash codes (not guaranteed but highly likely)
        List<Integer> listDiff = Arrays.asList(1, 2, 4);
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(listDiff));

        // 4. Maps with identical entries
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("one", 1);
        map1.put("two", 2);
        Map<String, Integer> map2 = new HashMap<>();
        map2.put("one", 1);
        map2.put("two", 2);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // 5. Custom object with fields
        class Point {
            int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
        }
        Point p1 = new Point(5, 10);
        Point p2 = new Point(5, 10);
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));

        // 6. Cyclic structure – a map that contains itself as a value.
        // The method must not recurse infinitely; it should return a deterministic hash.
        Map<String, Object> cyclic = new HashMap<>();
        cyclic.put("self", cyclic);
        // Compute twice to ensure deterministic result and no StackOverflowError
        int hash1 = DeepEquals.deepHashCode(cyclic);
        int hash2 = DeepEquals.deepHashCode(cyclic);
        assertEquals(hash1, hash2);
    }
}
