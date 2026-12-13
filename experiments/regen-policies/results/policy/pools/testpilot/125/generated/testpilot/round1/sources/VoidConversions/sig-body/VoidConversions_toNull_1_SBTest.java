package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toNull(Object, Converter)}.
 */
public class VoidConversions_toNull_1_SBTest {

    @Test
    public void testToNull() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonNullInput = new Object();

        // Act & Assert for a non‑null input
        Object result1 = VoidConversions.toNull(nonNullInput, mockConverter);
        assertThat("Result should be null for non‑null input", result1, is(nullValue()));
        // The converter must not be invoked
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert for a null input
        Object result2 = VoidConversions.toNull(null, mockConverter);
        assertThat("Result should be null for null input", result2, is(nullValue()));
        // Still no interaction with the converter
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
