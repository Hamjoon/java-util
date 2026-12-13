package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_STest {

    @Test
    public void testToBoolean() {
        // -----------------------------------------------------------------
        // 1. Known source types – the method should convert them directly
        //    without delegating to the supplied Converter.
        // -----------------------------------------------------------------
        Converter mockKnown = Mockito.mock(Converter.class);

        // Boolean values
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(Boolean.TRUE,  mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(Boolean.FALSE, mockKnown));

        // String values (case‑insensitive, trimmed)
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("true",  mockKnown));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("  YES  ", mockKnown));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean("1",    mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("false", mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("No",    mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean("0",     mockKnown));

        // Numeric values
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(1,   mockKnown));
        assertEquals(Boolean.TRUE,  MapConversions.toBoolean(42L, mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(0,   mockKnown));
        assertEquals(Boolean.FALSE, MapConversions.toBoolean(0.0, mockKnown));

        // No interaction with the mock for the above known conversions
        Mockito.verifyZeroInteractions(mockKnown);

        // -----------------------------------------------------------------
        // 2. Unknown source type – the method should fall back to the
        //    Converter. We verify that the Converter is invoked and that
        //    its result is returned.
        // -----------------------------------------------------------------
        Converter mockUnknown = Mockito.mock(Converter.class);
        Object unknown = new Object();

        // Configure the mock to return Boolean.TRUE for this specific call
        Mockito.when(mockUnknown.convert(unknown, Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean result = MapConversions.toBoolean(unknown, mockUnknown);
        assertEquals(Boolean.TRUE, result);

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockUnknown).convert(unknown, Boolean.class);
        Mockito.verifyNoMoreInteractions(mockUnknown);
    }
}
