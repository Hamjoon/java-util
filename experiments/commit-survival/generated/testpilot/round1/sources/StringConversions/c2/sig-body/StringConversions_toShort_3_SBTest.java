package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Empty string should be interpreted as zero
        assertEquals(Short.valueOf((short) 0), StringConversions.toShort("", null));

        // Normal short value parsing
        assertEquals(Short.valueOf((short) 123), StringConversions.toShort("123", null));

        // Value outside the short range should cause IllegalArgumentException
        try {
            StringConversions.toShort("40000", null);
            fail("Expected IllegalArgumentException for out‑of‑range numeric string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("not parseable as a short value"));
        }

        // Non‑numeric string should also cause IllegalArgumentException
        try {
            StringConversions.toShort("abc", null);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("not parseable as a short value"));
        }
    }
}
