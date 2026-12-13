package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Convention_throwIfClassNotFound_3_STest {

    @Test
    public void testThrowIfClassNotFound() {
        // Existing class – should NOT throw any exception
        Convention.throwIfClassNotFound(
                "java.lang.String",
                Thread.currentThread().getContextClassLoader());

        // Non‑existent class – should throw IllegalArgumentException with a message that contains the class name
        String missingClass = "com.cedarsoftware.util.NonExistentClassXYZ";
        try {
            Convention.throwIfClassNotFound(
                    missingClass,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for missing class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString(missingClass));
        }
    }
}
