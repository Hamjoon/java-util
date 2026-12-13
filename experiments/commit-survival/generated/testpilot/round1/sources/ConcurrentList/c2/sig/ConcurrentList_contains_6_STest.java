package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_STest {

    @Test
    public void testContains() {
        // 1. Empty list should not contain anything
        ConcurrentList<String> list = new ConcurrentList<>();
        assertFalse(list.contains("a"));

        // 2. After adding elements, contains should return true for present items
        list.add("a");
        list.add("b");
        assertTrue(list.contains("a"));
        assertTrue(list.contains("b"));
        assertFalse(list.contains("c"));

        // 3. Verify that null values are handled correctly
        list.add(null);
        assertTrue(list.contains(null));

        // 4. Verify that contains uses equals() correctly with custom objects
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        ConcurrentList<Foo> fooList = new ConcurrentList<>();
        fooList.add(new Foo(1));
        assertTrue(fooList.contains(new Foo(1)));   // equal by id
        assertFalse(fooList.contains(new Foo(2)));  // different id
    }
}
