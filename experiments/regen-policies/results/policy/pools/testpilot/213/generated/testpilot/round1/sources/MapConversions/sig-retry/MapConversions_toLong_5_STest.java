package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MapConversions_toLong_5_STest {

    @Test
    public void testToLong() {
        // ----- 1. null input should return null without invoking the converter -----
        Converter mockConverter = mock(Converter.class);
        assertNull("Null source should produce null result", MapConversions.toLong(null, mockConverter));
        verifyNoInteractions(mockConverter);

        // ----- 2. Direct numeric conversions (no converter call) -----
        // Long instance
        Long longVal = 123L;
        assertEquals(longVal, MapConversions.toLong(longVal, mockConverter));

        // Integer instance (should be converted via longValue())
        Integer intVal = 42;
        assertEquals(Long.valueOf(intVal.longValue()), MapConversions.toLong(intVal, mockConverter));

        // Boolean true -> 1L, false -> 0L
        assertEquals(Long.valueOf(1L), MapConversions.toLong(Boolean.TRUE, mockConverter));
        assertEquals(Long.valueOf(0L), MapConversions.toLong(Boolean.FALSE, mockConverter));

        // String with whitespace
        String strVal = "  9876  ";
        assertEquals(Long.valueOf(9876L), MapConversions.toLong(strVal, mockConverter));

        // Verify that the mock converter has still not been called for the above cases
        verifyNoInteractions(mockConverter);

        // ----- 3. Fallback to Converter for an unknown type -----
        class Unknown {}
        Unknown unknown = new Unknown();

        // Configure mock to return a specific Long when asked to convert the unknown type
        when(mockConverter.convert(eq(unknown), eq(Long.class))).thenReturn(555L);

        Long result = MapConversions.toLong(unknown, mockConverter);
        assertEquals(Long.valueOf(555L), result);

        // Verify that the converter was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Long.class));
    }
}
