package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_11_SUTest {

    @Test
    public void testToString() {
        // ----- non‑null input -------------------------------------------------
        Object input = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(input, String.class)).thenReturn("mockedString");

        String result = TimestampConversions.toString(input, mockConverter);
        assertEquals("mockedString", result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, String.class);
        Mockito.verifyNoMoreInteractions(mockConverter);

        // ----- null input -----------------------------------------------------
        Converter nullConverter = Mockito.mock(Converter.class);
        String nullResult = TimestampConversions.toString(null, nullConverter);
        assertNull(nullResult);
        Mockito.verifyZeroInteractions(nullConverter);
    }
}
