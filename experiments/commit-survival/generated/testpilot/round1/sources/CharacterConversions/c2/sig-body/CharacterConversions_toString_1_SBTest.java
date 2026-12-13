package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – various input types
        assertEquals("hello", CharacterConversions.toString("hello", mockConverter));
        assertEquals("123", CharacterConversions.toString(123, mockConverter));

        Object custom = new Object() {
            @Override public String toString() {
                return "custom";
            }
        };
        assertEquals("custom", CharacterConversions.toString(custom, mockConverter));

        // Null should be converted to the literal "null"
        assertEquals("null", CharacterConversions.toString(null, mockConverter));

        // Verify that the Converter was never touched
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
