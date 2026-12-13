package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NumberConversions_toCharacter_26_SBTest {

    @Test
    public void testToCharacter() {
        // Valid conversion: 65 -> 'A'
        char result = NumberConversions.toCharacter(Integer.valueOf(65), null);
        assertEquals('A', result);

        // Out‑of‑range conversion should throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(Integer.valueOf(70000), null);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("out of range"));
        }
    }
}
