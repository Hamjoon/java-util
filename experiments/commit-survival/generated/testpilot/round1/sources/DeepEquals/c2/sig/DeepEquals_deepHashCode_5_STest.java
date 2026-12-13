package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_STest {

    @Test
    public void testDeepHashCode() {
        // null handling – should return 0 (the default for Objects.hashCode(null))
        assertEquals(0, DeepEquals.deepHashCode(null));

        // primitive wrapper equality
        Integer intObj1 = 5;
        Integer intObj2 = 5;
        assertEquals(DeepEquals.deepHashCode(intObj1), DeepEquals.deepHashCode(intObj2));

        // array equality
        int[] arr1 = {1, 2, 3};
        int[] arr2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr2));

        // different arrays should produce different hashes
        int[] arr3 = {1, 2, 4};
        assertNotEquals(DeepEquals.deepHashCode(arr1), DeepEquals.deepHashCode(arr3));

        // collection equality (order matters for List)
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = new ArrayList<>(list1);
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // map equality (order independent)
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 1);
        map1.put("y", 2);
        Map<String, Integer> map2 = new LinkedHashMap<>();
        map2.put("y", 2);
        map2.put("x", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // custom POJO equality – DeepEquals uses reflection to compare fields
        class Point {
            int x, y;
            Point(int x, int y) { this.x = x; this.y = y; }
        }
        Point p1 = new Point(1, 2);
        Point p2 = new Point(1, 2);
        assertEquals(DeepEquals.deepHashCode(p1), DeepEquals.deepHashCode(p2));

        // cyclic structure – should not cause StackOverflow and be repeatable
        List<Object> cyclic = new ArrayList<>();
        cyclic.add(cyclic);
        int cyclicHash = DeepEquals.deepHashCode(cyclic);
        assertEquals(cyclicHash, DeepEquals.deepHashCode(cyclic));
    }
}
