package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_4_STest {

    // Simple value class to test equals semantics
    private static class Foo {
        private final int id;
        Foo(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Foo)) return false;
            return ((Foo) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }
    }

    @Test
    public void testContainsValue() {
        CompactMap<String, Object> map = new CompactMap<>();

        // Populate map with various values, including null
        map.put("one", 1);
        map.put("two", null);
        map.put("three", "three");
        map.put("foo", new Foo(42));

        // Positive checks
        assertTrue("Map should contain integer value 1", map.containsValue(1));
        assertTrue("Map should contain null value", map.containsValue(null));
        assertTrue("Map should contain string value \"three\"", map.containsValue("three"));
        assertTrue("Map should contain Foo instance with id 42 (equal object)", map.containsValue(new Foo(42)));

        // Negative checks
        assertFalse("Map should not contain integer value 99", map.containsValue(99));
        assertFalse("Map should not contain Foo instance with id 99", map.containsValue(new Foo(99)));
        assertFalse("Map should not contain a value that was never added", map.containsValue("missing"));
    }
}
