package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // ----- non‑null byte[] conversion -----
        byte[] sample = new byte[]{0x01, 0x02, 0x03};
        Converter mockConverter = mock(Converter.class);
        // ByteArrayConversions.toStringBuffer is expected to call converter.convert(sample, String.class)
        when(mockConverter.convert(sample, String.class)).thenReturn("sampleString");

        StringBuffer result = ByteArrayConversions.toStringBuffer(sample, mockConverter);
        assertEquals("sampleString", result.toString());
        verify(mockConverter, times(1)).convert(sample, String.class);
        verifyNoMoreInteractions(mockConverter);

        // ----- null byte[] conversion -----
        // When the source byte[] is null, ByteArrayConversions.toStringBuffer should return the literal "null"
        Converter mockConverterForNull = mock(Converter.class);
        StringBuffer nullResult = ByteArrayConversions.toStringBuffer(null, mockConverterForNull);
        assertEquals("null", nullResult.toString());
        // No conversion should be attempted for a null source
        verifyNoInteractions(mockConverterForNull);
    }
}
