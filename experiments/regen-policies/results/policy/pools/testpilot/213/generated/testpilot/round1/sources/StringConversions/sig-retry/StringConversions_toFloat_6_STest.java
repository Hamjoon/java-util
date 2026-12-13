package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link StringConversions#toFloat(String, Converter)}.
 *
 * The original test attempted to pass a non‑String object to {@code toFloat},
 * but the method signature expects a {@code String}.  Passing an {@code Object}
 * caused a {@code ClassCastException}.  The test has been rewritten to
 * exercise the valid code paths:
 *
 * 1. Converting a numeric {@code String} – the conversion should be performed
 *    directly without delegating to the {@code Converter}.
 * 2. Converting {@code null} – the method should return {@code null}.
 *
 * The mock {@code Converter} is used only to verify that it is *not* invoked
 * for these cases.
 */
public class StringConversions_toFloat_6_STest {

    @Test
    public void testToFloat_WithNumericString() {
        // Arrange – a mock Converter that should never be called
        Converter mockConverter = Mockito.mock(Converter.class);
        String numericString = "12.34";

        // Act – conversion of a numeric String should be handled directly
        Float result = StringConversions.toFloat(numericString, mockConverter);

        // Assert – value is correctly parsed
        assertEquals(12.34f, result, 0.0001f);

        // Verify that the converter was not used
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToFloat_WithNull() {
        // Arrange – a mock Converter (should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – conversion of null should yield null
        Float result = StringConversions.toFloat(null, mockConverter);

        // Assert – null result
        assertNull(result);

        // Verify that the converter was not used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
