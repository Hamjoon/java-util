package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StringBufferConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // 1. CharSequence (StringBuilder) – should bypass the converter
        StringBuilder sb = new StringBuilder("hello");
        String resultFromBuilder = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("hello", resultFromBuilder);
        // verify converter was never invoked for CharSequence
        verify(mockConverter, never()).convert(any(), any());

        // 2. Non‑CharSequence object – should delegate to the converter
        Object customObj = new Object();
        String resultFromObject = StringBufferConversions.toString(customObj, mockConverter);
        assertEquals("converted", resultFromObject);
        verify(mockConverter, times(1)).convert(customObj, String.class);

        // 3. Null input – should return null and not call the converter
        String resultFromNull = StringBufferConversions.toString(null, mockConverter);
        assertNull(resultFromNull);
        // No additional interactions beyond the ones already verified
        verifyNoMoreInteractions(mockConverter);
    }
}
