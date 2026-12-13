package com.cedarsoftware.util;

import com.cedarsoftware.util.TestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TestUtil_assertContainsIgnoreCase_1_SBDTest {

    @Test
    public void testAssertContainsIgnoreCase() {
        // ----- Positive scenario: all tokens present in order, case‑insensitive -----
        String source1 = "Error: File Not Found in Directory";
        String[] contains1 = {"error", "file", "directory"};
        // Should complete without throwing an AssertionError
        TestUtil.assertContainsIgnoreCase(source1, contains1);

        // ----- Negative scenario 1: a token is missing -----
        String source2 = "Something went wrong";
        String[] contains2 = {"wrong", "missing"};
        try {
            TestUtil.assertContainsIgnoreCase(source2, contains2);
            fail("Expected an error because 'missing' is not in the source string");
        } catch (Throwable e) {
            // The implementation may throw AssertionError or a runtime exception (e.g., StringIndexOutOfBoundsException)
            // In either case we verify that the message mentions the missing token.
            assertThat(e.getMessage(), containsString("'missing' not found"));
        }

        // ----- Negative scenario 2: tokens are present but out of order -----
        String source3 = "abc def ghi";
        String[] contains3 = {"def", "abc"};
        try {
            TestUtil.assertContainsIgnoreCase(source3, contains3);
            fail("Expected an error because tokens are out of order");
        } catch (Throwable e) {
            // The method reports the first token that cannot be found in the remaining substring,
            // which in this case will be 'abc' after 'def' has been consumed.
            assertThat(e.getMessage(), containsString("'abc' not found"));
        }
    }
}
