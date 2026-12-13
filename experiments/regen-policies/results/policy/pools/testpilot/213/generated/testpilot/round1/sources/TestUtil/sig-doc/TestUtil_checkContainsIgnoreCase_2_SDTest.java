package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // A source string that contains several tokens in a specific order.
        String source = "Error: Value abc is not valid for field XYZ";

        // Positive case – all tokens appear in the source, in the given order,
        // and case differences are ignored.
        assertTrue("All tokens should be found in order ignoring case",
                TestUtil.checkContainsIgnoreCase(source, "value", "ABC", "field"));

        // Negative case – tokens are present but the order is wrong.
        assertFalse("Tokens are out of order, should return false",
                TestUtil.checkContainsIgnoreCase(source, "field", "value"));

        // Negative case – a token is missing entirely.
        assertFalse("Missing token should cause false",
                TestUtil.checkContainsIgnoreCase(source, "missing"));

        // Edge case – no tokens to check; by definition the method should return true.
        assertTrue("Empty 'contains' array should return true",
                TestUtil.checkContainsIgnoreCase(source));
    }
}
