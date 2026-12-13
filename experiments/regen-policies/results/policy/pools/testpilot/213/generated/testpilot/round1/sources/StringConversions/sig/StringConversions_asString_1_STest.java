package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Date;

public class StringConversions_asString_1_STest {

    @Test
    public void testAsString() {
        // null input should return null
        assertNull("asString(null) should return null", StringConversions.asString(null));

        // plain String should be returned unchanged
        assertEquals("hello", StringConversions.asString("hello"));

        // numeric wrapper should be converted via toString()
        assertEquals("42", StringConversions.asString(Integer.valueOf(42)));

        // primitive array should be rendered in a readable form (contains the elements)
        int[] intArray = new int[]{1, 2, 3};
        String intArrayString = StringConversions.asString(intArray);
        assertNotNull("Array conversion must not be null", intArrayString);
        assertThat(intArrayString,
                Matchers.allOf(
                        Matchers.containsString("1"),
                        Matchers.containsString("2"),
                        Matchers.containsString("3")));

        // Date should be converted to a string that includes the year (default formatting)
        Date epoch = new Date(0L); // 1970‑01‑01 UTC
        String dateString = StringConversions.asString(epoch);
        assertNotNull("Date conversion must not be null", dateString);
        assertThat("Date string should contain the year 1970", dateString, Matchers.containsString("1970"));

        // Object with custom toString should use that representation
        Object custom = new Object() {
            @Override
            public String toString() {
                return "CustomToString";
            }
        };
        assertEquals("CustomToString", StringConversions.asString(custom));
    }
}
