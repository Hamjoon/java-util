package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_checkContainsIgnoreCase_2_SDTest {

    @Test
    public void testCheckContainsIgnoreCase() {
        // Positive case – all tokens appear in the source string, in the correct order,
        // and case is ignored.
        String source = "Error: File not found in directory /tmp";
        String[] containsPositive = {"error", "FILE", "tmp"};
        assertTrue("All tokens should be found ignoring case and in order",
                TestUtil.checkContainsIgnoreCase(source, containsPositive));

        // Negative case – tokens appear but out of order.
        String[] containsWrongOrder = {"tmp", "error"};
        assertFalse("Tokens out of order should cause a failure",
                TestUtil.checkContainsIgnoreCase(source, containsWrongOrder));

        // Negative case – a token is missing entirely.
        String[] containsMissing = {"error", "missingToken"};
        assertFalse("Missing token should cause a failure",
                TestUtil.checkContainsIgnoreCase(source, containsMissing));

        // Edge case – empty 'contains' array should trivially succeed.
        String[] containsEmpty = {};
        assertTrue("Empty contains array should return true",
                TestUtil.checkContainsIgnoreCase(source, containsEmpty));

        // Edge case – source is null should safely return false.
        // The method under test is expected to handle a null source defensively.
        // If it throws NPE we fail the test with a clear message.
        try {
            boolean result = TestUtil.checkContainsIgnoreCase(null, new String[]{"anything"});
            assertFalse("Null source should return false", result);
        } catch (NullPointerException e) {
            fail("Method should handle null source and return false, but threw NPE");
        }
    }
}
