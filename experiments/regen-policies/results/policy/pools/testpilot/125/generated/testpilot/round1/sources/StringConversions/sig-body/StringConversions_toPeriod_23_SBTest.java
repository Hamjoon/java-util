package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Period;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 */
public class StringConversions_toPeriod_23_SBTest {

    @Test
    public void testToPeriod() {
        // Successful conversion
        Object validInput = "P2Y3M5D";
        Period expected = Period.of(2, 3, 5);
        Period actual = StringConversions.toPeriod(validInput, null);
        assertEquals("Period should be parsed correctly", expected, actual);

        // Failure conversion – expect IllegalArgumentException
        Object invalidInput = "not-a-period";
        try {
            StringConversions.toPeriod(invalidInput, null);
            fail("Expected IllegalArgumentException for invalid period string");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the original input",
                    e.getMessage().contains("not-a-period"));
        }
    }
}
