package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – create a concrete Timestamp and a mock Converter
        Timestamp ts = new Timestamp(System.currentTimeMillis());

        // The Converter interface in the cedar library has a generic convert method.
        // We mock it so that it returns a predictable String for our Timestamp.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(ts), eq(String.class))).thenReturn("mocked-timestamp-string");
        // Also define behaviour for a null source – the method should return null.
        when(mockConverter.convert(isNull(), eq(String.class))).thenReturn(null);

        // Act – invoke the method under test with a non‑null Timestamp
        String resultNonNull = TimestampConversions.toString(ts, mockConverter);

        // Assert – the result should be the string supplied by the mock
        assertThat(resultNonNull, is("mocked-timestamp-string"));
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(ts), eq(String.class));

        // Act – invoke the method under test with a null source
        String resultNull = TimestampConversions.toString(null, mockConverter);

        // Assert – the result should be null (as defined by the mock)
        assertThat(resultNull, nullValue());
        // Verify that the converter was called for the null case as well
        verify(mockConverter, times(1)).convert(isNull(), eq(String.class));
    }
}
