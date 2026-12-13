package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NumberConversions_toByteZero_2_SBTest {

    @Test
    public void testToByteZero() {
        // Arrange: create a mock Converter – it should never be used
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: call the method with various kinds of input
        Byte resultFromString = NumberConversions.toByteZero("123", mockConverter);
        Byte resultFromNumber = NumberConversions.toByteZero(42, mockConverter);
        Byte resultFromNull   = NumberConversions.toByteZero(null, mockConverter);

        // Assert: all results must be the constant BYTE_ZERO (i.e., 0)
        Byte expected = Byte.valueOf((byte) 0);
        assertEquals(expected, resultFromString);
        assertEquals(expected, resultFromNumber);
        assertEquals(expected, resultFromNull);

        // Also verify using Hamcrest matcher
        assertThat(resultFromString, Matchers.is((byte) 0));

        // Verify that the mock Converter was never interacted with
        // In newer Mockito versions the method is verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
