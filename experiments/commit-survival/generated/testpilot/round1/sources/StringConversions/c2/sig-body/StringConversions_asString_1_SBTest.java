package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_asString_1_SBTest {

    @Test
    public void testAsString() {
        // null input should return null
        assertNull(StringConversions.asString(null));

        // String input should be returned unchanged
        assertEquals("hello", StringConversions.asString("hello"));

        // Wrapper types should use their toString implementation
        assertEquals("123", StringConversions.asString(Integer.valueOf(123)));
        assertEquals("true", StringConversions.asString(Boolean.TRUE));

        // An object with an overridden toString should return that value
        Object custom = new Object() {
            @Override
            public String toString() {
                return "custom";
            }
        };
        assertEquals("custom", StringConversions.asString(custom));

        // Arrays use the default Object.toString (class name + '@' + hashcode)
        int[] array = {1, 2, 3};
        String arrayString = StringConversions.asString(array);
        assertThat(arrayString, Matchers.startsWith("[I@"));
    }
}
