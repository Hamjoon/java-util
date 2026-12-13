package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_SDTest {

    @Test
    public void testEqualsIgnoreCase() {
        // both null → true
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // one null → false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // empty strings → true
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));

        // identical strings, same case → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "Hello"));

        // identical strings, different case → true
        assertTrue(StringUtilities.equalsIgnoreCase("Hello", "hELLo"));

        // different strings → false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "World"));

        // different length → false
        assertFalse(StringUtilities.equalsIgnoreCase("Hello", "Helloo"));

        // Unicode characters – case differences only → true
        assertTrue(StringUtilities.equalsIgnoreCase("café", "CAFÉ"));

        // Unicode characters – different letters → false
        assertFalse(StringUtilities.equalsIgnoreCase("café", "CAFE"));
    }
}
