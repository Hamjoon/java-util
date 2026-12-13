package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 */
public class NumberConversions_toFloatZero_10_SBTest {

    @Test
    public void testToFloatZero() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method with a variety of inputs.
        Float resultFromNull   = NumberConversions.toFloatZero(null, mockConverter);
        Float resultFromString = NumberConversions.toFloatZero("123.45", mockConverter);
        Float resultFromInt    = NumberConversions.toFloatZero(42, mockConverter);
        Float resultFromFloat  = NumberConversions.toFloatZero(3.14f, mockConverter);

        // Assert: all results must be the constant Float zero.
        Float expectedZero = Float.valueOf(0.0f);
        assertThat(resultFromNull,   is(expectedZero));
        assertThat(resultFromString, is(expectedZero));
        assertThat(resultFromInt,    is(expectedZero));
        assertThat(resultFromFloat,  is(expectedZero));

        // Verify that the mock Converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
