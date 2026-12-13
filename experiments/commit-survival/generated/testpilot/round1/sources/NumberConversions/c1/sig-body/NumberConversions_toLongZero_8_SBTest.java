package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class NumberConversions_toLongZero_8_SBTest {

    @Test
    public void testToLongZero() {
        // Arrange: a mock Converter that should never be invoked
        Converter mockConverter = Mockito.mock(Converter.class);

        // A set of diverse input values – the implementation should ignore them all
        Object[] inputs = {null, 42, "123", new Object()};

        for (Object input : inputs) {
            // Act
            Long result = NumberConversions.toLongZero(input, mockConverter);

            // Assert
            assertNotNull("Result must not be null", result);
            assertEquals("Result must be zero", Long.valueOf(0L), result);
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
