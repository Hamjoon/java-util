package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_asString_1_SBTest {

    // Simple POJO to test overridden toString()
    private static class MyObj {
        @Override
        public String toString() {
            return "MyObjString";
        }
    }

    @Test
    public void testAsString() {
        // null handling
        assertNull(StringConversions.asString(null));

        // String input should be returned unchanged
        assertEquals("hello", StringConversions.asString("hello"));

        // Primitive wrapper types
        assertEquals("123", StringConversions.asString(Integer.valueOf(123)));
        assertEquals("true", StringConversions.asString(Boolean.TRUE));
        assertEquals("45.67", StringConversions.asString(Double.valueOf(45.67)));

        // Custom object with overridden toString()
        MyObj obj = new MyObj();
        assertEquals("MyObjString", StringConversions.asString(obj));

        // Array – toString() on an array yields the default Object.toString() format
        int[] intArray = {1, 2, 3};
        String arrayString = StringConversions.asString(intArray);
        // The exact hash code part is nondeterministic, but the prefix is predictable
        assertThat(arrayString, startsWith("[I@"));
    }
}
