package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShortZero(Object, Converter)}.
 */
public class NumberConversions_toShortZero_4_SBTest {

    @Test
    public void testToShortZero() {
        // Arrange: create a mock Converter (its behavior is irrelevant for this method)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method with various inputs
        Short resultWithNull = NumberConversions.toShortZero(null, mockConverter);
        Short resultWithObject = NumberConversions.toShortZero("any string", mockConverter);
        Short resultWithNumber = NumberConversions.toShortZero(123, mockConverter);

        // Assert: all results should be the shared constant SHORT_ZERO
        Short expected = CommonValues.SHORT_ZERO;
        assertSame("Result should be the shared SHORT_ZERO instance", expected, resultWithNull);
        assertSame("Result should be the shared SHORT_ZERO instance", expected, resultWithObject);
        assertSame("Result should be the shared SHORT_ZERO instance", expected, resultWithNumber);

        // Additionally verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
