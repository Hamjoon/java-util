package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toInt(Object, Converter)}.
 */
public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. Direct Boolean values
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(Boolean.TRUE, null));
        assertEquals(Integer.valueOf(0), BooleanConversions.toInt(Boolean.FALSE, null));

        // 2. Null source should yield null (no conversion performed)
        assertNull(BooleanConversions.toInt(null, null));

        // 3. Use a mocked Converter to handle a non‑Boolean source.
        //    The mock will be asked to convert the source object to Boolean.
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "yes";

        // When the converter is asked to convert the string "yes" to Boolean,
        // it will return Boolean.TRUE.
        Mockito.when(mockConverter.convert(source, Boolean.class)).thenReturn(Boolean.TRUE);

        // The toInt method should therefore return 1.
        assertEquals(Integer.valueOf(1), BooleanConversions.toInt(source, mockConverter));

        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Boolean.class);
    }
}
