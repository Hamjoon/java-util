package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CharacterConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Create a mock Converter – the method under test should not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Null input should produce the string "null"
        assertEquals("null", CharacterConversions.toString(null, mockConverter));

        // Simple String input should be returned unchanged
        assertEquals("hello", CharacterConversions.toString("hello", mockConverter));

        // Numeric input should be converted via String concatenation
        assertEquals("123", CharacterConversions.toString(123, mockConverter));

        // Character input should be converted to a one‑character string
        assertEquals("A", CharacterConversions.toString('A', mockConverter));

        // An object with a custom toString implementation should yield that value
        Object customObj = new Object() {
            @Override public String toString() { return "custom"; }
        };
        assertEquals("custom", CharacterConversions.toString(customObj, mockConverter));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
