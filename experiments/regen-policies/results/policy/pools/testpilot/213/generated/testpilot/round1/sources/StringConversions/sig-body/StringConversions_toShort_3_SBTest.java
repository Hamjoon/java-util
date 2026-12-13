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

public class StringConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Empty string should be interpreted as zero
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", null));

        // Null input should also be interpreted as zero (String cast yields null, isEmpty treats null as empty)
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort(null, null));

        // Valid short value within range
        assertEquals(Short.valueOf((short) 123), StringConversions.toShort("123", null));

        // Minimum short value
        assertEquals(Short.valueOf(Short.MIN_VALUE), StringConversions.toShort(String.valueOf(Short.MIN_VALUE), null));

        // Value just above Short.MAX_VALUE should cause IllegalArgumentException
        try {
            StringConversions.toShort(String.valueOf((int) Short.MAX_VALUE + 1), null);
            fail("Expected IllegalArgumentException for value out of short range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable as a short value"));
        }

        // Non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toShort("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable as a short value"));
        }
    }
}
