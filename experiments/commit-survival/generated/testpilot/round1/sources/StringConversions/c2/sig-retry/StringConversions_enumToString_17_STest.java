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
    private enum TestEnum {
        ONE,
        TWO
    }

    @Test
    public void testEnumToString() {
        // Arrange: a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: normal enum conversion
        String resultOne = StringConversions.enumToString(TestEnum.ONE, mockConverter);
        assertEquals("Enum name should be converted to its String representation", "ONE", resultOne);

        // Act & Assert: another enum constant
        String resultTwo = StringConversions.enumToString(TestEnum.TWO, mockConverter);
        assertEquals("Enum name should be converted to its String representation", "TWO", resultTwo);

        // Act & Assert: null handling – the current implementation throws NPE, so we assert that
        assertThrows("Passing null should throw NullPointerException", NullPointerException.class,
                () -> StringConversions.enumToString(null, mockConverter));
    }
}
