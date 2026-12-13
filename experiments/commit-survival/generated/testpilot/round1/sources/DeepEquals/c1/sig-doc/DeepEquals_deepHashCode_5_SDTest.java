package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepHashCode_5_SDTest {

    @Test
    public void testDeepHashCode() {
        // null should produce 0
        assertEquals(0, DeepEquals.deepHashCode(null));

        // primitive wrapper equality
        assertEquals(DeepEquals.deepHashCode(123), DeepEquals.deepHashCode(Integer.valueOf(123)));

        // identical primitive arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        assertEquals(DeepEquals.deepHashCode(a1), DeepEquals.deepHashCode(a2));

        // collections with same logical content but different concrete types
        List<String> list1 = new ArrayList<>(Arrays.asList("a", "b"));
        List<String> list2 = new LinkedList<>(Arrays.asList("a", "b"));
        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // maps with same entries but different implementations / order
        Map<String, Integer> map1 = new HashMap<>();
        map1.put("x", 1);
        map1.put("y", 2);
        Map<String, Integer> map2 = new TreeMap<>();
        map2.put("y", 2);
        map2.put("x", 1);
        assertEquals(DeepEquals.deepHashCode(map1), DeepEquals.deepHashCode(map2));

        // custom object that overrides hashCode – deepHashCode should use that value
        class Custom {
            final int id;
            Custom(int id) { this.id = id; }
            @Override public int hashCode() { return 42; }
            @Override public boolean equals(Object o) {
                return o instanceof Custom && ((Custom) o).id == id;
            }
        }
        Custom c1 = new Custom(5);
        Custom c2 = new Custom(10);
        assertEquals(42, DeepEquals.deepHashCode(c1));
        assertEquals(42, DeepEquals.deepHashCode(c2));

        // cyclic structure – should not stack‑overflow and must be deterministic
        List<Object> cyclic = new ArrayList<>();
        cyclic.add("start");
        cyclic.add(cyclic); // self‑reference creates a cycle
        int hashA = DeepEquals.deepHashCode(cyclic);
        int hashB = DeepEquals.deepHashCode(cyclic);
        assertEquals(hashA, hashB);
    }
}
