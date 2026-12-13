package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toString(Object, Converter)}.
 */
public class DateConversions_toString_17_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter and a sample input object
        Converter mockConverter = Mockito.mock(Converter.class);
        Object sampleInput = new Object();

        // Define the behaviour of the mock: when asked to convert the sample input to String,
        // it should return a known value.
        Mockito.when(mockConverter.convert(sampleInput, String.class)).thenReturn("converted-value");

        // Act – call the method under test with a non‑null object
        String result = DateConversions.toString(sampleInput, mockConverter);

        // Assert – the returned string should be the one supplied by the mock
        assertEquals("converted-value", result);
        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sampleInput, String.class);

        // Act – call the method under test with a null source object
        String nullResult = DateConversions.toString(null, mockConverter);

        // Assert – a null source should result in a null return value and no conversion call
        assertNull(nullResult);
        // Ensure that the converter was never asked to convert a null value
        Mockito.verify(mockConverter, Mockito.never()).convert(null, String.class);
    }
}
