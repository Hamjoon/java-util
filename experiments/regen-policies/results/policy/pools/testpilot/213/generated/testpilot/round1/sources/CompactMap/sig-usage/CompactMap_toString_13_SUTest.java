package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactMap#toString()} implementation.
 */
public class CompactMap_toString_13_SUTest {

    @Test
    public void testToString() {
        // Arrange: create a CompactMap and populate it with a variety of entries
        CompactMap<Object, Object> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", null);
        map.put(42, "answer");
        map.put("gamma", new CompactMap<>()); // nested empty CompactMap

        // Act: obtain the string representation
        String result = map.toString();

        // Assert: basic structural checks
        assertNotNull("toString() must not return null", result);
        assertTrue("String must start with '{'", result.startsWith("{"));
        assertTrue("String must end with '}'", result.endsWith("}"));

        // Assert: each entry appears in the string (order is insertion order for CompactMap)
        assertThat(result, Matchers.containsString("alpha=1"));
        assertThat(result, Matchers.containsString("beta=null"));
        assertThat(result, Matchers.containsString("42=answer"));
        // The nested empty CompactMap should appear as {}
        assertThat(result, Matchers.containsString("gamma={}"));

        // Assert: there are exactly three commas separating the four entries
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals("There should be exactly three commas separating four entries", 3, commaCount);
    }
}
