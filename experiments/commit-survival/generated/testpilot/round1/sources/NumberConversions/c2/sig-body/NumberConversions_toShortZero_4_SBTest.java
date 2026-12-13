package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class NumberConversions_toShortZero_4_SBTest {

    @Test
    public void testToShortZero() {
        // Arrange: create a mock Converter (its behavior is irrelevant)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke toShortZero with various inputs
        Short resultNull = NumberConversions.toShortZero(null, mockConverter);
        Short resultString = NumberConversions.toShortZero("123", mockConverter);
        Short resultNumber = NumberConversions.toShortZero(456, mockConverter);
        Short resultObject = NumberConversions.toShortZero(new Object(), mockConverter);
        Short resultMockConverter = NumberConversions.toShortZero("ignored", mockConverter);

        // Assert: all results should be the constant SHORT_ZERO (i.e., Short value 0)
        Short expected = Short.valueOf((short) 0);
        assertEquals("Result for null input should be zero", expected, resultNull);
        assertEquals("Result for String input should be zero", expected, resultString);
        assertEquals("Result for Number input should be zero", expected, resultNumber);
        assertEquals("Result for generic Object input should be zero", expected, resultObject);
        assertEquals("Result with mock converter should be zero", expected, resultMockConverter);

        // Additionally verify that the same instance is returned (since it's a constant)
        assertSame("All calls should return the same Short instance", expected, resultNull);
        assertSame("All calls should return the same Short instance", expected, resultString);
        assertSame("All calls should return the same Short instance", expected, resultNumber);
        assertSame("All calls should return the same Short instance", expected, resultObject);
        assertSame("All calls should return the same Short instance", expected, resultMockConverter);
    }
}
