package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsValue_5_STest {

    // Simple value class to test equals semantics
    private static class Foo {
        private final int id;
        Foo(int id) { this.id = id; }
        @Override public boolean equals(Object o) {
            return (o instanceof Foo) && ((Foo) o).id == this.id;
        }
        @Override public int hashCode() { return Integer.hashCode(id); }
    }

    @Test
    public void testContainsValue() {
        // Empty map – should not contain any value
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse("Empty map must not contain any value", emptyMap.containsValue(1));

        // Populate map with distinct values
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive checks
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Negative check
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null value handling
        map.put("nullKey", null);
        assertTrue("Map should report containing null value", map.containsValue(null));

        // Removal should affect containsValue
        map.remove("one");
        assertFalse("After removal, map should no longer contain value 1", map.containsValue(1));

        // Test with custom objects that rely on equals()
        CompactMap<String, Foo> objMap = new CompactMap<>();
        Foo fooA = new Foo(10);
        Foo fooB = new Foo(20);
        objMap.put("a", fooA);
        objMap.put("b", fooB);

        // Direct reference
        assertTrue("Map should contain fooA instance", objMap.containsValue(fooA));

        // Different instance but equal according to Foo.equals
        Foo fooAClone = new Foo(10);
        assertTrue("Map should contain a value equal to fooAClone", objMap.containsValue(fooAClone));

        // Value not present
        Foo fooC = new Foo(30);
        assertFalse("Map should not contain fooC", objMap.containsValue(fooC));
    }
}
