package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that will be asked to convert a Timestamp to a String
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp ts = new Timestamp(123456789L);
        String expectedString = "2023-03-15T12:34:56.789Z";

        // Define the mock behaviour: when the converter is asked to convert the exact Timestamp
        // instance to a String, it should return the expected string.
        Mockito.when(mockConverter.convert(ts, String.class)).thenReturn(expectedString);

        // Act – invoke the method under test with a non‑null Timestamp
        String actual = TimestampConversions.toString(ts, mockConverter);

        // Assert – the result should be the string supplied by the mock Converter
        assertEquals(expectedString, actual);
        // Verify that the Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(ts, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // Act – invoke the method under test with a null source object
        String nullResult = TimestampConversions.toString(null, mockConverter);

        // Assert – a null source should result in a null return value and no Converter call
        assertNull(nullResult);
        // No additional interactions should have occurred beyond the earlier call
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
