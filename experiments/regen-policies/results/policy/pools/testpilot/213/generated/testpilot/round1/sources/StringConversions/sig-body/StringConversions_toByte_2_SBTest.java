package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Empty string should return 0
        Byte emptyResult = StringConversions.toByte("", null);
        assertEquals(Byte.valueOf((byte) 0), emptyResult);

        // Normal numeric string within byte range
        Byte normalResult = StringConversions.toByte("42", null);
        assertEquals(Byte.valueOf((byte) 42), normalResult);

        // Numeric string outside byte range should cause IllegalArgumentException
        try {
            StringConversions.toByte("200", null);
            fail("Expected IllegalArgumentException for value out of byte range");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the offending value and the byte limits
            assertThat(e.getMessage(), Matchers.containsString("Value '200'"));
            assertThat(e.getMessage(), Matchers.containsString(Byte.MIN_VALUE + " to " + Byte.MAX_VALUE));
        }
    }
}
