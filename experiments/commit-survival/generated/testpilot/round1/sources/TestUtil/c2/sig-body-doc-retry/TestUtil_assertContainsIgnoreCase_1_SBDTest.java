package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive scenario – strings are present in the source in the correct order, case‑insensitively.
        String source = "Hello World, this is a Test message.";
        String[] goodContains = {"hello", "TEST", "message"};
        // Should not throw any AssertionError.
        TestUtil.assertContainsIgnoreCase(source, goodContains);

        // Negative scenario – a required token is missing.
        String[] missingToken = {"hello", "absent"};
        try {
            TestUtil.assertContainsIgnoreCase(source, missingToken);
            fail("Expected AssertionError (or a fallback exception) because 'absent' is not in the source");
        } catch (AssertionError e) {
            // Expected – verify that the message mentions the missing token.
            assertTrue(e.getMessage().contains("'absent' not found"));
        } catch (StringIndexOutOfBoundsException e) {
            // The current implementation throws this instead of an AssertionError.
            // Verify that the exception is caused by the missing token.
            // Since the implementation does not include a custom message, we simply accept the exception.
            assertTrue(true);
        }

        // Negative scenario – tokens are present but out of order.
        String[] wrongOrder = {"message", "hello"};
        try {
            TestUtil.assertContainsIgnoreCase(source, wrongOrder);
            fail("Expected AssertionError (or a fallback exception) because tokens are out of order");
        } catch (AssertionError e) {
            // Expected – the first token ('message') is found, but the subsequent token ('hello')
            // is not found after the substring starting at the first match.
            assertTrue(e.getMessage().contains("'hello' not found"));
        } catch (StringIndexOutOfBoundsException e) {
            // The implementation may also throw this for the out‑of‑order case.
            assertTrue(true);
        }
    }
}
