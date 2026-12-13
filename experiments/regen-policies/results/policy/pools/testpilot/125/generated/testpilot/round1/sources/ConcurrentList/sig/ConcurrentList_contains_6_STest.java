package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_STest {

    @Test
    public void testContains() {
        // Simple type test
        ConcurrentList<String> strings = new ConcurrentList<>();
        assertFalse(strings.contains("alpha"));
        strings.add("alpha");
        strings.add(null);
        assertTrue(strings.contains("alpha"));
        assertTrue(strings.contains(null));
        assertFalse(strings.contains("beta"));

        // Equality semantics test with a custom class
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        Foo foo1 = new Foo(1);
        Foo foo2 = new Foo(1); // equal to foo1 by id
        Foo foo3 = new Foo(2); // not equal

        ConcurrentList<Foo> foos = new ConcurrentList<>();
        foos.add(foo1);

        assertTrue("List should contain an equal object (foo2)", foos.contains(foo2));
        assertFalse("List should not contain a non‑equal object (foo3)", foos.contains(foo3));
    }
}
