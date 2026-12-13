package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepHashCode_5_SDTest {

    @Test
    public void testDeepHashCode() {
        // null handling – should return 0 (the conventional hash for null)
        assertEquals(0, DeepEquals.deepHashCode(null));

        // primitive wrapper equality – same logical value yields same deep hash
        assertEquals(DeepEquals.deepHashCode(5), DeepEquals.deepHashCode(Integer.valueOf(5)));

        // simple arrays – equal contents produce equal deep hash codes
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));

        // complex nested structure: List -> Map -> int[]
        Map<String, Object> map1 = new HashMap<>();
        map1.put("key", new int[]{4, 5});
        List<Object> list1 = new ArrayList<>();
        list1.add(map1);
        list1.add("test");

        Map<String, Object> map2 = new HashMap<>();
        map2.put("key", new int[]{4, 5});
        List<Object> list2 = new ArrayList<>();
        list2.add(map2);
        list2.add("test");

        // deep hash codes must be equal for deep‑equal structures
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // mutate a nested element – deep hash codes must diverge
        ((int[]) map2.get("key"))[0] = 99;
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // cyclic reference handling – should not overflow and must be consistent
        class Node {
            Node next;
            final int value;
            Node(int v) { this.value = v; }
            @Override public boolean equals(Object o) {
                return o instanceof Node && ((Node) o).value == value;
            }
            @Override public int hashCode() {
                return Integer.hashCode(value);
            }
        }

        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // creates a cycle

        Node m1 = new Node(1);
        Node m2 = new Node(2);
        m1.next = m2;
        m2.next = m1; // identical cycle structure

        assertEquals(DeepEquals.deepHashCode(n1), DeepEquals.deepHashCode(m1));
    }
}
