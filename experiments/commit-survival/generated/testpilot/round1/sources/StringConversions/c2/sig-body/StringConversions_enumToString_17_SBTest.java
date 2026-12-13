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
    private enum TestEnum {
        FIRST,
        SECOND
    }

    @Test
    public void testEnumToString() {
        // Arrange: a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: verify that the enum name is returned correctly
        assertEquals("FIRST", StringConversions.enumToString(TestEnum.FIRST, mockConverter));
        assertEquals("SECOND", StringConversions.enumToString(TestEnum.SECOND, mockConverter));

        // Act & Assert: passing null should result in a NullPointerException
        try {
            StringConversions.enumToString(null, mockConverter);
            fail("Expected NullPointerException when passing null as the enum instance");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
