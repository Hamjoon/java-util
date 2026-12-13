package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_SBTest {

    @Test
    public void testContains() {
        // Basic contains checks with Strings
        ConcurrentList<String> stringList = new ConcurrentList<>();
        assertFalse("Empty list should not contain any element", stringList.contains("a"));
        stringList.add("a");
        stringList.add("b");
        assertTrue("List should contain 'a' after it is added", stringList.contains("a"));
        assertTrue("List should contain 'b' after it is added", stringList.contains("b"));
        assertFalse("List should not contain 'c' which was never added", stringList.contains("c"));

        // Null handling
        assertFalse("List should not contain null before it is added", stringList.contains(null));
        stringList.add(null);
        assertTrue("List should contain null after it is added", stringList.contains(null));

        // Contains with custom objects that rely on equals()
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        Foo foo1 = new Foo(1);
        Foo foo2 = new Foo(1); // equal to foo1
        Foo foo3 = new Foo(2); // not equal to foo1

        ConcurrentList<Foo> fooList = new ConcurrentList<>();
        fooList.add(foo1);
        assertTrue("List should contain an equal Foo instance (foo2)", fooList.contains(foo2));
        assertFalse("List should not contain a non‑equal Foo instance (foo3)", fooList.contains(foo3));

        // Verify that contains reflects the current state after removals
        fooList.remove(foo1);
        assertFalse("After removal, list should no longer contain foo1 (or foo2)", fooList.contains(foo2));
    }
}
