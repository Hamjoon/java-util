package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NumberConversions_toCharacter_26_SBTest {

    @Test
    public void testToCharacter() {
        // Normal conversions – values within the char range
        assertEquals('A', NumberConversions.toCharacter(65, null));
        assertEquals('\u0000', NumberConversions.toCharacter(0L, null));
        // String that can be parsed as a number – convert to a Number first
        assertEquals('B', NumberConversions.toCharacter(Integer.valueOf("66"), null));

        // Value exactly at Character.MAX_VALUE (65535) – should succeed
        assertEquals((char) Character.MAX_VALUE,
                NumberConversions.toCharacter(Character.MAX_VALUE, null));

        // Out‑of‑range positive value – expect IllegalArgumentException
        try {
            NumberConversions.toCharacter(70000, null);
            fail("Expected IllegalArgumentException for value > Character.MAX_VALUE");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("out of range"));
        }

        // Negative value – also out of range
        try {
            NumberConversions.toCharacter(-1, null);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("out of range"));
        }
    }
}
