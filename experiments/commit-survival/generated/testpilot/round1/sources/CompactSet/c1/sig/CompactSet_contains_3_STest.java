package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_3_STest {

    @Test
    public void testContains() {
        // Empty set should not contain any element
        CompactSet<String> set = new CompactSet<>();
        assertFalse(set.contains("a"));

        // Add a few elements and verify they are reported as present
        set.add("a");
        set.add("b");
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertFalse(set.contains("c")); // not added

        // Verify that null handling works (CompactSet allows null values)
        set.add(null);
        assertTrue(set.contains(null));

        // Verify that contains works with objects that rely on equals()/hashCode()
        class Foo {
            final int id;
            Foo(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Foo && ((Foo) o).id == this.id;
            }
            @Override public int hashCode() {
                return Integer.hashCode(id);
            }
        }
        Foo foo1 = new Foo(1);
        Foo foo2 = new Foo(1); // equal to foo1 but a different instance
        set.add(foo1);
        assertTrue(set.contains(foo2)); // should be true because equals() matches
    }
}
