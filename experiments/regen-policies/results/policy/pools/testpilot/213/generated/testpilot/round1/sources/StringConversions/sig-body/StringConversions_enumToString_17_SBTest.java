package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#enumToString(Object, Converter)}.
 */
public class StringConversions_enumToString_17_SBTest {

    // Simple enum used for testing
    private enum SampleEnum {
        FIRST,
        SECOND
    }

    @Test
    public void testEnumToString() {
        // Arrange: a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: enum constant should be converted to its name
        String result = StringConversions.enumToString(SampleEnum.FIRST, mockConverter);
        assertEquals("FIRST", result);

        // Act & Assert: another enum constant
        result = StringConversions.enumToString(SampleEnum.SECOND, mockConverter);
        assertEquals("SECOND", result);

        // Verify that passing a non‑enum object throws a ClassCastException
        try {
            StringConversions.enumToString("not an enum", mockConverter);
            fail("Expected ClassCastException when passing a non‑enum object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
