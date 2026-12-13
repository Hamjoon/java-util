package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // 1. Direct Byte instance should be returned unchanged (even when converter is null)
        Byte originalByte = Byte.valueOf((byte) 7);
        assertEquals("Byte instance should be returned as‑is", originalByte,
                MapConversions.toByte(originalByte, null));

        // 2. Numeric types other than Byte should be converted via standard Java narrowing conversion
        Integer intValue = 42;
        assertEquals("Integer should be narrowed to Byte", Byte.valueOf((byte) 42),
                MapConversions.toByte(intValue, null));

        Long longValue = 123L;
        assertEquals("Long should be narrowed to Byte", Byte.valueOf((byte) 123),
                MapConversions.toByte(longValue, null));

        // 3. Null input must yield null output (converter should not be invoked)
        assertNull("Null input should produce null output", MapConversions.toByte(null, null));

        // 4. Non‑numeric, non‑Byte objects are delegated to the supplied Converter.
        //    Here we mock a Converter that knows how to turn the String "99" into a Byte.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("99", Byte.class)).thenReturn(Byte.valueOf((byte) 99));

        assertEquals("String should be converted via the supplied Converter",
                Byte.valueOf((byte) 99), MapConversions.toByte("99", mockConverter));

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("99", Byte.class);
    }
}
