package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NumberConversions_toCharacter_26_SBTest {

    @Test
    public void testToCharacter() {
        // Normal conversion from an Integer within the char range
        char result = NumberConversions.toCharacter(Integer.valueOf(65), null);
        assertEquals('A', result);

        // Normal conversion from a numeric String within the char range
        result = NumberConversions.toCharacter("66", null);
        assertEquals('B', result);

        // Conversion from a Long within the char range
        result = NumberConversions.toCharacter(Long.valueOf(67L), null);
        assertEquals('C', result);

        // Verify that values outside the valid char range throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), null);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("out of range"));
        }

        // Verify that negative values also throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(-1), null);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("out of range"));
        }
    }
}
