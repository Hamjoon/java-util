package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange: a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: values that should evaluate to true
        Object[] trueValues = new Object[]{ (char)1, 't', 'T', '1', 'y', 'Y' };
        for (Object val : trueValues) {
            assertTrue("Expected true for character: " + val,
                    CharacterConversions.toBoolean(val, mockConverter));
        }

        // Act & Assert: values that should evaluate to false
        Object[] falseValues = new Object[]{ 'f', 'F', '0', 'n', 'N', 'a', (char)2 };
        for (Object val : falseValues) {
            assertFalse("Expected false for character: " + val,
                    CharacterConversions.toBoolean(val, mockConverter));
        }

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑character argument results in a ClassCastException
        try {
            CharacterConversions.toBoolean("not a char", mockConverter);
            fail("Expected ClassCastException when passing a non‑character object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
