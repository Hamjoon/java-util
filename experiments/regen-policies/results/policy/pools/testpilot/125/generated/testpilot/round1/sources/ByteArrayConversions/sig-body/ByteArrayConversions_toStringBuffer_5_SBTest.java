package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteArrayConversions_toStringBuffer_5_SBTest {

    @Test
    public void testToStringBuffer() {
        // ----- non‑null object conversion -----
        Object sample = new Object();
        Converter mockConverter = mock(Converter.class);
        // ByteArrayConversions.toString is expected to call converter.convert(sample, String.class)
        when(mockConverter.convert(sample, String.class)).thenReturn("sampleString");

        StringBuffer result = ByteArrayConversions.toStringBuffer(sample, mockConverter);
        assertEquals("sampleString", result.toString());
        verify(mockConverter, times(1)).convert(sample, String.class);

        // ----- null object conversion -----
        // When the source object is null, ByteArrayConversions.toString should return the literal "null"
        StringBuffer nullResult = ByteArrayConversions.toStringBuffer(null, mockConverter);
        assertEquals("null", nullResult.toString());
        // No additional conversion should be attempted for a null source
        verifyNoMoreInteractions(mockConverter);
    }
}
