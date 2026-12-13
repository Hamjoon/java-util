// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// com.cedarsoftware.util.CompactMap
// public boolean containsValue(Object value)
public class CompactMap_containsValue_4_STest {

    @Test
    public void testContainsValue() {
        // 1. Empty map should not contain any value
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertFalse(emptyMap.containsValue(1));
        assertFalse(emptyMap.containsValue(null));

        // 2. Populate map with normal entries and a null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullKey", null);

        // 2a. Values that are present
        assertTrue(map.containsValue(1));
        assertTrue(map.containsValue(2));

        // 2b. Value that is not present
        assertFalse(map.containsValue(3));

        // 2c. Null value handling
        assertTrue(map.containsValue(null));

        // 3. Verify that containsValue uses equals() correctly with custom objects
        class Value {
            private final int id;
            Value(int id) { this.id = id; }
            @Override public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof Value)) return false;
                return ((Value) o).id == this.id;
            }
            @Override public int hashCode() { return id; }
        }

        CompactMap<String, Value> customMap = new CompactMap<>();
        customMap.put("a", new Value(10));

        // Same logical value but different instance – should be found
        assertTrue(customMap.containsValue(new Value(10)));

        // Different logical value – should not be found
        assertFalse(customMap.containsValue(new Value(99)));
    }
}
