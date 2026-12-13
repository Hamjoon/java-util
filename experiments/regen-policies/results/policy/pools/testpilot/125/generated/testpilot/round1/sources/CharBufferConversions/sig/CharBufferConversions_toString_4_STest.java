package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that simply returns a fixed string for any conversion request
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // Act & Assert – when the source object is a CharSequence (StringBuilder), the method should
        // return the CharSequence's content directly and must NOT delegate to the Converter.
        StringBuilder sb = new StringBuilder("builder");
        String resultFromCharSeq = CharBufferConversions.toString(sb, mockConverter);
        assertThat(resultFromCharSeq, is("builder"));
        // Verify that the converter was never invoked for the CharSequence case
        verify(mockConverter, never()).convert(any(), any());

        // Act – when the source object is NOT a CharSequence (e.g., an Integer), the method should
        // delegate to the Converter.
        Integer source = 42;
        String resultFromOther = CharBufferConversions.toString(source, mockConverter);
        assertThat(resultFromOther, is("converted"));

        // Verify that the converter was called exactly once with the Integer and target type String
        verify(mockConverter, times(1)).convert(eq(source), eq(String.class));
    }
}
