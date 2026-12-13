package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_STest {

    @Test
    public void testContains() {
        // Basic functionality: empty set returns false
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertFalse("Empty set should not contain any element", set.contains("a"));

        // After adding an element, contains should return true for that element
        set.add("a");
        assertTrue("Set should contain element that was added", set.contains("a"));

        // contains should return false for a different element
        assertFalse("Set should not contain element that was never added", set.contains("b"));

        // Null handling – ConcurrentHashMap (used internally) does not allow null keys,
        // so ConcurrentSet should throw NullPointerException when null is queried.
        try {
            set.contains(null);
            fail("Expected NullPointerException when calling contains(null)");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        // Equality semantics: a different instance that is equal should be reported as present
        class Key {
            final int id;
            Key(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                return o instanceof Key && ((Key) o).id == this.id;
            }
            @Override public int hashCode() {
                return Integer.hashCode(id);
            }
        }

        ConcurrentSet<Key> keySet = new ConcurrentSet<>();
        Key k1 = new Key(1);
        Key k2 = new Key(1); // equal to k1 but a distinct instance
        keySet.add(k1);
        assertTrue("Set should contain an equal key even if it's a different instance", keySet.contains(k2));
    }
}
