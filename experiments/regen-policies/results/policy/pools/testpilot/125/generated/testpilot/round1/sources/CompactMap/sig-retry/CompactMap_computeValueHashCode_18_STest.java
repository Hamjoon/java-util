package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for the protected {@code computeValueHashCode(Object)} method of {@link CompactMap}.
 * The method is exercised via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_computeValueHashCode_18_STest {

    /** Simple subclass that makes the protected method public for testing. */
    private static class TestCompactMap extends CompactMap<Object, Object> {
        @Override
        public int computeValueHashCode(Object value) {
            return super.computeValueHashCode(value);
        }
    }

    @Test
    public void testComputeValueHashCode() {
        TestCompactMap map = new TestCompactMap();

        // null should yield 0
        assertEquals(0, map.computeValueHashCode(null));

        // Simple non‑array objects should delegate to their own hashCode()
        Integer intObj = 42;
        assertEquals(intObj.hashCode(), map.computeValueHashCode(intObj));

        String str = "JUnit";
        assertEquals(str.hashCode(), map.computeValueHashCode(str));

        // Primitive arrays should use the appropriate Arrays.hashCode implementation
        int[] intArray = {1, 2, 3};
        assertEquals(Arrays.hashCode(intArray), map.computeValueHashCode(intArray));

        long[] longArray = {10L, 20L};
        assertEquals(Arrays.hashCode(longArray), map.computeValueHashCode(longArray));

        boolean[] boolArray = {true, false, true};
        assertEquals(Arrays.hashCode(boolArray), map.computeValueHashCode(boolArray));

        // Object arrays should use Arrays.deepHashCode (shallow case works the same)
        Object[] objArray = {"a", null, 5};
        assertEquals(Arrays.deepHashCode(objArray), map.computeValueHashCode(objArray));

        // Nested object arrays are handled with a shallow hash (the implementation uses
        // Arrays.hashCode for Object[]), so we compare against Arrays.hashCode here.
        Object[] nested = {new Object[] {"x", "y"}, new int[] {4, 5}};
        assertEquals(Arrays.hashCode(nested), map.computeValueHashCode(nested));
    }
}
