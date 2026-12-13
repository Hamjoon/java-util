package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toFloat(Object, Converter)}.
 */
public class MapConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a Float the method should
        //    simply return it (no conversion, no use of the Converter).
        // -----------------------------------------------------------------
        Float original = 5.5f;
        Float fromFloat = MapConversions.toFloat(original, null);
        assertEquals("Direct Float should be returned unchanged", original, fromFloat);

        // -----------------------------------------------------------------
        // 2. When the source object is a String the supplied Converter must be
        //    invoked to perform the conversion.  We mock the Converter to
        //    return a known Float value and verify that it is called with the
        //    correct arguments.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringValue = "3.14";

        // Define the behaviour of the mock: converting the string to Float.
        Mockito.when(mockConverter.convert(stringValue, Float.class)).thenReturn(3.14f);

        Float fromString = MapConversions.toFloat(stringValue, mockConverter);
        assertEquals("Converted String should yield the expected Float", 3.14f, fromString, 0.00001f);

        // Verify that the mock was used exactly once with the expected parameters.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringValue, Float.class);
    }
}
