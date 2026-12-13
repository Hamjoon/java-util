package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class DeepEquals_deepHashCode_5_SDTest {

    /** Simple POJO with an overridden {@code hashCode()} to verify that DeepEquals respects it. */
    private static class MyObj {
        private final int id;
        private final String name;

        MyObj(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public int hashCode() {
            // deliberately simple – the deep hash code should incorporate this value.
            return id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MyObj)) return false;
            MyObj other = (MyObj) o;
            return id == other.id && Objects.equals(name, other.name);
        }
    }

    @Test
    public void testDeepHashCode() {
        // 1. Null handling – should return 0 (the implementation of DeepEquals does this).
        assertEquals(0, DeepEquals.deepHashCode(null));

        // 2. Primitive wrapper equality – same logical value yields same deep hash.
        assertEquals(DeepEquals.deepHashCode(5), DeepEquals.deepHashCode(Integer.valueOf(5)));

        // 3. Complex nested structures (List → Map → List) that are deep‑equal.
        List<Object> list1 = new ArrayList<>();
        Map<String, Object> map1 = new HashMap<>();
        List<Object> innerList1 = new ArrayList<>();
        innerList1.add("inner");
        map1.put("key", innerList1);
        list1.add(map1);
        list1.add("end");

        List<Object> list2 = new ArrayList<>();
        Map<String, Object> map2 = new HashMap<>();
        List<Object> innerList2 = new ArrayList<>();
        innerList2.add("inner");
        map2.put("key", innerList2);
        list2.add(map2);
        list2.add("end");

        assertEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // 4. Slightly different structure should (almost certainly) produce a different hash.
        list2.add("extra");
        assertNotEquals(DeepEquals.deepHashCode(list1), DeepEquals.deepHashCode(list2));

        // 5. Cyclic reference detection – the method must not blow the stack and must be deterministic.
        List<Object> cyclic = new ArrayList<>();
        cyclic.add("start");
        cyclic.add(cyclic); // self‑reference creates a cycle
        int cyclicHash1 = DeepEquals.deepHashCode(cyclic);
        int cyclicHash2 = DeepEquals.deepHashCode(cyclic);
        assertEquals(cyclicHash1, cyclicHash2);

        // 6. Objects with an overridden hashCode() – DeepEquals should incorporate that value.
        MyObj objA = new MyObj(10, "test");
        MyObj objB = new MyObj(10, "test");
        MyObj objC = new MyObj(20, "test");

        assertEquals(DeepEquals.deepHashCode(objA), DeepEquals.deepHashCode(objB));
        assertNotEquals(DeepEquals.deepHashCode(objA), DeepEquals.deepHashCode(objC));
    }
}
