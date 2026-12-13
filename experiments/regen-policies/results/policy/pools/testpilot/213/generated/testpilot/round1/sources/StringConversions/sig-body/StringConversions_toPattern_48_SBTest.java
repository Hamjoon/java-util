package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;
import org.mockito.Mockito;

public class StringConversions_toPattern_48_SBTest {

    @Test
    public void testToPattern() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "   abc.*   ";

        // Act
        Pattern pattern = StringConversions.toPattern(input, mockConverter);

        // Assert – pattern should be compiled from the trimmed string
        assertNotNull("Pattern should not be null", pattern);
        assertEquals("Pattern source should be trimmed", "abc.*", pattern.pattern());

        // Verify that the pattern works as expected
        assertTrue("Pattern should match 'abc123'", pattern.matcher("abc123").matches());
        assertFalse("Pattern should not match 'ab123c'", pattern.matcher("ab123c").matches());

        // Verify that a non‑String argument results in a ClassCastException
        try {
            StringConversions.toPattern(12345, mockConverter);
            fail("Expected ClassCastException when passing a non‑String argument");
        } catch (ClassCastException expected) {
            // Expected exception – test passes
        }
    }
}
