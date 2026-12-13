package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toStringBuilder_6_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange: create a sample byte array and a mock Converter
        byte[] source = new byte[] { 10, 20, 30 };
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // The mock is expected to be asked to convert the byte array to a StringBuilder
        StringBuilder expectedBuilder = new StringBuilder("mocked");
        when(mockConverter.convert(eq(source), eq(StringBuilder.class))).thenReturn(expectedBuilder);

        // Act: invoke the method under test
        StringBuilder actual = ByteArrayConversions.toStringBuilder(source, mockConverter);

        // Assert: the returned StringBuilder should be the one supplied by the mock
        assertSame("The returned StringBuilder should be the mock's result", expectedBuilder, actual);

        // Verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(source), eq(StringBuilder.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
