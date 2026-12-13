package com.cedarsoftware.util;

import com.cedarsoftware.util.TrackingMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link TrackingMap#toString()} implementation.
 */
public class TrackingMap_toString_10_SUTest {

    @Test
    public void testToString() {
        // Create a TrackingMap and verify its string representation
        TrackingMap<String, Integer> map = new TrackingMap<String, Integer>();

        // Empty map should produce "{}"
        assertEquals("Empty map string representation is incorrect", "{}", map.toString());

        // Add entries
        map.put("one", 1);
        map.put("two", 2);

        // The string should contain both entries in any order
        String afterPut = map.toString();
        assertThat("String after puts should contain entry one=1", afterPut, Matchers.containsString("one=1"));
        assertThat("String after puts should contain entry two=2", afterPut, Matchers.containsString("two=2"));
        // It should start with '{' and end with '}'
        assertTrue("String should start with '{'", afterPut.startsWith("{"));
        assertTrue("String should end with '}'", afterPut.endsWith("}"));

        // Remove an entry and verify it disappears from the string
        map.remove("one");
        String afterRemove = map.toString();
        assertThat("String after removal should not contain entry one=1", afterRemove, Matchers.not(Matchers.containsString("one=1")));
        assertThat("String after removal should still contain entry two=2", afterRemove, Matchers.containsString("two=2"));

        // Clear the map and verify the representation returns to empty
        map.clear();
        assertEquals("Map should be empty after clear()", "{}", map.toString());
    }
}
