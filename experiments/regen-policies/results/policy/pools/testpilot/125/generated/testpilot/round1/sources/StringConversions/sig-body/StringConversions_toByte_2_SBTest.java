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

public class StringConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // Empty or null‑like strings should return 0
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte("", null));
        assertEquals(Byte.valueOf((byte) 0), StringConversions.toByte(null, null));

        // Normal in‑range values
        assertEquals(Byte.valueOf((byte) 12), StringConversions.toByte("12", null));
        assertEquals(Byte.valueOf(Byte.MIN_VALUE), StringConversions.toByte(String.valueOf(Byte.MIN_VALUE), null));
        assertEquals(Byte.valueOf(Byte.MAX_VALUE), StringConversions.toByte(String.valueOf(Byte.MAX_VALUE), null));

        // Value that is numeric but outside the byte range – should throw IllegalArgumentException
        try {
            StringConversions.toByte("200", null);
            fail("Expected IllegalArgumentException for value outside byte range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Value '200'"),
                            Matchers.containsString("not parseable as a byte value"),
                            Matchers.containsString(Byte.MIN_VALUE + " to " + Byte.MAX_VALUE)
                    ));
        }

        // Completely non‑numeric string – should also throw IllegalArgumentException
        try {
            StringConversions.toByte("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Value 'abc'"),
                            Matchers.containsString("not parseable as a byte value")
                    ));
        }
    }
}
