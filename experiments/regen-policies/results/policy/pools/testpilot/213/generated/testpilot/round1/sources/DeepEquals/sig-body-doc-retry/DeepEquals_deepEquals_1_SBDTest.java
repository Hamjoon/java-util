package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DeepEquals_deepEquals_1_SBDTest {

    // Simple POJO with a custom equals that deliberately returns false
    static class BadEquals {
        final int value;
        BadEquals(int value) { this.value = value; }

        @Override
        public boolean equals(Object o) {
            // Intentionally incorrect – always returns false
            return false;
        }
    }

    @Test
    public void testDeepEquals() {
        // 1. Null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, new Object()));
        assertFalse(DeepEquals.deepEquals("foo", null));

        // 2. Primitive wrappers and strings – exact match only
        assertTrue(DeepEquals.deepEquals(Integer.valueOf(10), Integer.valueOf(10)));
        assertFalse(DeepEquals.deepEquals(Integer.valueOf(10), Long.valueOf(10L)));
        assertFalse(DeepEquals.deepEquals("10", Integer.valueOf(10)));

        // 3. Arrays – same content and order
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {3, 2, 1};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // 4. Collections – List equality
        List<Integer> list1 = Arrays.asList(4, 5, 6);
        List<Integer> list2 = Arrays.asList(4, 5, 6);
        List<Integer> list3 = Arrays.asList(6, 5, 4);
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertFalse(DeepEquals.deepEquals(list1, list3));

        // 5. Maps – nested structures
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", Arrays.asList(1, 2, 3));
        map1.put("flag", true);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", Arrays.asList(1, 2, 3));
        map2.put("flag", true);

        Map<String, Object> map3 = new HashMap<>();
        map3.put("numbers", Arrays.asList(3, 2, 1));
        map3.put("flag", true);

        assertTrue(DeepEquals.deepEquals(map1, map2));
        assertFalse(DeepEquals.deepEquals(map1, map3));

        // 6. Custom objects with a broken equals – DeepEquals ignores the broken equals
        //    and compares field values instead, so the objects are considered equal.
        BadEquals be1 = new BadEquals(42);
        BadEquals be2 = new BadEquals(42);
        assertTrue(DeepEquals.deepEquals(be1, be2));

        // 7. Objects that are equal by field values and have a proper equals – should be true
        class GoodEquals {
            final int x;
            GoodEquals(int x) { this.x = x; }
            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof GoodEquals)) return false;
                return x == ((GoodEquals) o).x;
            }
            @Override
            public int hashCode() { return Objects.hash(x); }
        }
        GoodEquals g1 = new GoodEquals(7);
        GoodEquals g2 = new GoodEquals(7);
        assertTrue(DeepEquals.deepEquals(g1, g2));
    }
}
