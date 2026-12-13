package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for the protected {@code getLogicalValueType()} method of {@link CompactMap}.
 * The method is accessed via a small test‑only subclass that exposes it publicly.
 */
public class CompactMap_getLogicalValueType_16_STest {

    /**
     * Simple subclass that makes the protected {@code getLogicalValueType()} method visible.
     */
    private static class TestableCompactMap extends CompactMap<Object, Object> {
        CompactMap.LogicalValueType exposeGetLogicalValueType() {
            return super.getLogicalValueType();
        }
    }

    @Test
    public void testGetLogicalValueType() {
        // Create an empty map – the logical value type should be EMPTY (no values stored yet)
        TestableCompactMap emptyMap = new TestableCompactMap();
        assertEquals("LogicalValueType should be EMPTY for an empty CompactMap",
                CompactMap.LogicalValueType.EMPTY, emptyMap.exposeGetLogicalValueType());

        // Add a simple Object value (String) – the map should now report OBJECT as its logical type
        emptyMap.put("key1", "value1");
        CompactMap.LogicalValueType afterObject = emptyMap.exposeGetLogicalValueType();
        assertNotNull("LogicalValueType should not be null after inserting an Object", afterObject);
        assertEquals("LogicalValueType should be OBJECT after inserting a String",
                CompactMap.LogicalValueType.OBJECT, afterObject);

        // Add a primitive wrapper (Integer) – the logical type should remain OBJECT
        emptyMap.put("key2", Integer.valueOf(42));
        CompactMap.LogicalValueType afterInteger = emptyMap.exposeGetLogicalValueType();
        assertEquals("LogicalValueType should stay OBJECT after inserting an Integer",
                CompactMap.LogicalValueType.OBJECT, afterInteger);

        // Clear the map – logical type should revert to EMPTY
        emptyMap.clear();
        assertEquals("LogicalValueType should be EMPTY after clearing the CompactMap",
                CompactMap.LogicalValueType.EMPTY, emptyMap.exposeGetLogicalValueType());
    }
}
