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

        // Primitive wrapper types should be converted via String concatenation
        assertEquals("123", CharacterConversions.toString(Integer.valueOf(123), mockConverter));
        assertEquals("a", CharacterConversions.toString(Character.valueOf('a'), mockConverter));

        // An object with a custom toString implementation
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        assertEquals("customString", CharacterConversions.toString(custom, mockConverter));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
