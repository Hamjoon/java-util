package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_asString_1_STest {

    // Simple POJO to test that asString falls back to toString()
    private static class Dummy {
        @Override
        public String toString() {
            return "DummyObject";
        }
    }

    @Test
    public void testAsString() {
        // null handling
        assertNull("null should be converted to null", StringConversions.asString(null));

        // String is returned unchanged
        assertEquals("String should be unchanged", "hello world", StringConversions.asString("hello world"));

        // Primitive wrapper conversion
        assertEquals("Integer should be converted via toString()", "123", StringConversions.asString(Integer.valueOf(123)));
        assertEquals("Long should be converted via toString()", "4567890123", StringConversions.asString(Long.valueOf(4567890123L)));

        // Char array conversion – falls back to Object.toString() for char[]
        // The exact value is implementation‑dependent (class name + hashcode), so we verify the pattern.
        String charArrayResult = StringConversions.asString(new char[]{'a', 'b', 'c'});
        assertTrue("char[] should become a String representation of the array",
                charArrayResult.matches("\\[C@\\p{XDigit}+"));

        // Byte array conversion (uses platform default charset)
        assertEquals("byte[] should become a String", "xyz", StringConversions.asString("xyz".getBytes()));

        // Primitive array conversions – expect Java's Arrays.toString format
        assertEquals("boolean[] conversion", "[true, false, true]",
                StringConversions.asString(new boolean[]{true, false, true}));
        assertEquals("int[] conversion", "[1, 2, 3]",
                StringConversions.asString(new int[]{1, 2, 3}));
        assertEquals("double[] conversion", "[1.1, 2.2, 3.3]",
                StringConversions.asString(new double[]{1.1, 2.2, 3.3}));

        // Multi‑dimensional primitive array – deepToString format
        assertEquals("int[][] conversion", "[[1, 2], [3, 4]]",
                StringConversions.asString(new int[][]{{1, 2}, {3, 4}}));

        // Object array conversion – deepToString format
        Object[] objArray = new Object[]{"x", 5, new Dummy()};
        assertEquals("Object[] conversion", "[x, 5, DummyObject]",
                StringConversions.asString(objArray));

        // Custom object – should fall back to its toString()
        Dummy dummy = new Dummy();
        assertEquals("Custom object's toString() should be used", "DummyObject", StringConversions.asString(dummy));
    }
}
