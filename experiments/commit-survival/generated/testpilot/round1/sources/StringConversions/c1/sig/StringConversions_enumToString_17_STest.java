package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#enumToString(Object, Converter)}.
 */
public class StringConversions_enumToString_17_STest {

    // Simple enum used for testing
    private enum Color { RED, GREEN, BLUE }

    @Test
    public void testEnumToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal enum conversion
        String red = StringConversions.enumToString(Color.RED, mockConverter);
        assertThat(red, is("RED"));

        String green = StringConversions.enumToString(Color.GREEN, mockConverter);
        assertThat(green, is("GREEN"));

        // Act & Assert – null input should return null (no NPE)
        String nullResult = StringConversions.enumToString(null, mockConverter);
        assertNull(nullResult);

        // Act & Assert – non‑enum input should return null (method is enum‑specific)
        String notEnum = StringConversions.enumToString("just a string", mockConverter);
        assertNull(notEnum);

        // Verify that the converter is never invoked for enum‑to‑string conversion
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
