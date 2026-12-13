package com.cedarsoftware.util;

import com.cedarsoftware.util.DeepEquals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class DeepEquals_deepEquals_1_SDTest {

    /** Simple POJO with a custom {@code equals} implementation that only checks {@code id}. */
    static class Person {
        private final int id;
        private final String name;

        Person(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person other = (Person) o;
            // custom equality: only the id matters
            return this.id == other.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    @Test
    public void testDeepEquals() {
        // null handling
        assertTrue(DeepEquals.deepEquals(null, null));
        assertFalse(DeepEquals.deepEquals(null, "foo"));

        // primitive arrays
        int[] a1 = {1, 2, 3};
        int[] a2 = {1, 2, 3};
        int[] a3 = {1, 2, 4};
        assertTrue(DeepEquals.deepEquals(a1, a2));
        assertFalse(DeepEquals.deepEquals(a1, a3));

        // collections
        List<String> list1 = Arrays.asList("a", "b");
        List<String> list2 = Arrays.asList("a", "b");
        List<String> list3 = Arrays.asList("a", "c");
        assertTrue(DeepEquals.deepEquals(list1, list2));
        assertFalse(DeepEquals.deepEquals(list1, list3));

        // maps with nested structures
        Map<String, Object> map1 = new HashMap<>();
        map1.put("numbers", new int[]{1, 2});
        map1.put("list", list1);

        Map<String, Object> map2 = new HashMap<>();
        map2.put("numbers", new int[]{1, 2});
        map2.put("list", list2);

        assertTrue(DeepEquals.deepEquals(map1, map2));

        // custom objects – DeepEquals must honour the custom equals implementation
        Person p1 = new Person(1, "Alice");
        Person p2 = new Person(1, "Bob");   // same id, different name → equals() returns true
        Person p3 = new Person(2, "Alice"); // different id → equals() returns false

        assertTrue(DeepEquals.deepEquals(p1, p2));
        assertFalse(DeepEquals.deepEquals(p1, p3));
    }
}
