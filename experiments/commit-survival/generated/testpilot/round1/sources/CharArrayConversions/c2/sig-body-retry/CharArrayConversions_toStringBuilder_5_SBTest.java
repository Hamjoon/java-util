package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversions_toStringBuilder_5_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange: a simple char array that should be turned into a StringBuilder
        // Note: the second character must be uppercase 'U' to match the expected string "JUnit Test".
        char[] source = new char[] { 'J', 'U', 'n', 'i', 't', ' ', 'T', 'e', 's', 't' };

        // Act: invoke the method under test. No Converter is needed for a plain char[].
        StringBuilder result = CharArrayConversions.toStringBuilder(source, null);

        // Assert: the result must not be null and must contain the expected characters.
        assertNotNull("StringBuilder should not be null", result);
        assertEquals("StringBuilder content mismatch", "JUnit Test", result.toString());

        // Additionally, verify that a new instance is created (not the same as any existing one)
        StringBuilder another = CharArrayConversions.toStringBuilder(source, null);
        assertNotSame("Each call should return a new StringBuilder instance", result, another);
        assertEquals("Second StringBuilder content mismatch", "JUnit Test", another.toString());
    }
}
