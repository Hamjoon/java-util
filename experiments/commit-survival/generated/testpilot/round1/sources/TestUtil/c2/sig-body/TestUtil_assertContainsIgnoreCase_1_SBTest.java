package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TestUtil_assertContainsIgnoreCase_1_SBTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // Positive scenario – all substrings are present (case‑insensitive) and in order.
        TestUtil.assertContainsIgnoreCase("Hello World", "hello", "WORLD");

        // Negative scenario – a substring is missing, should trigger an AssertionError.
        boolean assertionThrown = false;
        try {
            TestUtil.assertContainsIgnoreCase("Hello World", "bye");
        } catch (AssertionError e) {
            assertionThrown = true;
            // Verify that the error message contains the expected text.
            assertThat(e.getMessage(), Matchers.containsString("'bye' not found"));
        }
        assertTrue("Expected AssertionError when a required substring is absent", assertionThrown);
    }
}
