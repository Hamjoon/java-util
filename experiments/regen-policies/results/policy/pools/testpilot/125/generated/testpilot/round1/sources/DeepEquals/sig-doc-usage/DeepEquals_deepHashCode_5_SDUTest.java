package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class DeepEquals_deepHashCode_5_SDUTest {

    /** Simple class that overrides {@code hashCode()} and {@code equals()}. */
    static class Custom {
        int x;
        Custom(int x) { this.x = x; }

        @Override public int hashCode() { return 999; }

        @Override public boolean equals(Object o) {
            return o instanceof Custom && ((Custom) o).x == x;
        }
    }

    /** Simple node class used to create a cyclic object graph. */
    static class Node {
        Node next;
        int val;
        Node(int v) { this.val = v; }
    }

    @Test
    public void testDeepHashCode() {
        // -----------------------------------------------------------------
        // 1. Null handling – should return 0 (the conventional hash for null)
        // -----------------------------------------------------------------
        assertEquals(0, DeepEquals.deepHashCode(null));

        // -----------------------------------------------------------------
        // 2. Simple wrapper objects – deepHashCode should delegate to the
        //    object's own hashCode()
        // -----------------------------------------------------------------
        Integer i = 42;
        assertEquals(i.hashCode(), DeepEquals.deepHashCode(i));

        // -----------------------------------------------------------------
        // 3. Primitive arrays – the method must handle arrays without throwing
        //    and must be deterministic
        // -----------------------------------------------------------------
        int[] arr = {1, 2, 3};
        int hashArr1 = DeepEquals.deepHashCode(arr);
        int hashArr2 = DeepEquals.deepHashCode(arr);
        assertEquals(hashArr1, hashArr2);

        // -----------------------------------------------------------------
        // 4. Collections – two collections that are deep‑equal must produce the
        //    same deep hash code
        // -----------------------------------------------------------------
        List<String> list1 = Arrays.asList("a", "b", "c");
        List<String> list2 = new ArrayList<>(list1);
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // -----------------------------------------------------------------
        // 5. Maps – deep‑equal maps (regardless of concrete type) must have the
        //    same deep hash code
        // -----------------------------------------------------------------
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 1);
        map1.put("y", 2);
        Map<String, Integer> map2 = new LinkedHashMap<>(map1);
        assertTrue(DeepEquals.deepEquals(map1, map2));
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // -----------------------------------------------------------------
        // 6. Objects with an overridden hashCode – DeepEquals must honour the
        //    custom hashCode implementation when no deeper structure is present
        // -----------------------------------------------------------------
        Custom custom = new Custom(5);
        assertEquals(999, custom.hashCode());
        assertEquals(999, DeepEquals.deepHashCode(custom));

        // -----------------------------------------------------------------
        // 7. Cyclic references – the algorithm must detect cycles and avoid an
        //    infinite recursion (no StackOverflowError).  Any int result is
        //    acceptable as long as the call completes.
        // -----------------------------------------------------------------
        Node n1 = new Node(1);
        Node n2 = new Node(2);
        n1.next = n2;
        n2.next = n1; // creates a cycle
        int cycleHash = DeepEquals.deepHashCode(n1);
        // Verify that a hash value was produced (any int is fine)
        assertThat(cycleHash, Matchers.any(Integer.class));
    }
}
