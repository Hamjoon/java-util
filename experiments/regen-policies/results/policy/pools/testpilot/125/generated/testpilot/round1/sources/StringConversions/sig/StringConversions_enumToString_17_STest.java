package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#enumToString(Object, Converter)}.
 */
public class StringConversions_enumToString_17_STest {

    // Simple enum used for testing
    private enum SampleEnum {
        FIRST,
        SECOND
    }

    @Test
    public void testEnumToString() {
        // Arrange: create a mock Converter – the method should not invoke it for enums
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert an enum constant to a String
        String result = StringConversions.enumToString(SampleEnum.FIRST, mockConverter);

        // Assert: the result should be the enum constant's name
        assertEquals("FIRST", result);

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
