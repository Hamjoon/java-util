package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 */
public class NumberConversions_toFloatZero_10_SBTest {

    @Test
    public void testToFloatZero() {
        // Arrange – create a mock Converter that should never be used
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – invoke the method with a variety of inputs and verify the result
        Object[] testInputs = {null, "123", 45, 6.7, new Object()};
        for (Object input : testInputs) {
            Float result = NumberConversions.toFloatZero(input, mockConverter);
            // The method is specified to always return CommonValues.FLOAT_ZERO (0.0f)
            assertEquals(Float.valueOf(0f), result);
            // Also verify via Hamcrest for completeness
            assertThat(result, Matchers.equalTo(0f));
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
