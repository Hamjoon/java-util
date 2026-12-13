package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShortZero(Object, Converter)}.
 */
public class NumberConversions_toShortZero_4_SBTest {

    @Test
    public void testToShortZero() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke the method with a variety of inputs and verify the result.
        Object[] testValues = {null, 123, "456", 78.9, new Object()};

        for (Object value : testValues) {
            Short result = NumberConversions.toShortZero(value, mockConverter);
            // The method must always return the shared constant SHORT_ZERO (i.e., (short)0)
            assertThat("Result for input " + value + " should be zero", result, is((short) 0));
            // Also verify that the returned instance is the exact constant from CommonValues
            // (this is optional but ensures the method does not create a new Short each time)
            assertSame("Returned Short instance should be the shared constant", 
                       NumberConversions.toShortZero(value, mockConverter), result);
        }

        // Verify that the mock converter was never interacted with.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
