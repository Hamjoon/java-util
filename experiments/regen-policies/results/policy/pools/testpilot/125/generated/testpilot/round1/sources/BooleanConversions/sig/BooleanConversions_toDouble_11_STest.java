package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toDouble(Object, Converter)}.
 */
public class BooleanConversions_toDouble_11_STest {

    @Test
    public void testToDouble() {
        // direct Boolean → Double conversion
        assertEquals(Double.valueOf(1.0), BooleanConversions.toDouble(Boolean.TRUE, null));
        assertEquals(Double.valueOf(0.0), BooleanConversions.toDouble(Boolean.FALSE, null));

        // Number → Double conversion (should preserve the numeric value)
        assertEquals(Double.valueOf(42.0), BooleanConversions.toDouble(Integer.valueOf(42), null));
        assertEquals(Double.valueOf(3.14), BooleanConversions.toDouble(Double.valueOf(3.14), null));

        // String representations of booleans → Double conversion
        assertEquals(Double.valueOf(1.0), BooleanConversions.toDouble("true", null));
        assertEquals(Double.valueOf(0.0), BooleanConversions.toDouble("false", null));

        // Non‑boolean String – the method should delegate to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123.45", Double.class)).thenReturn(123.45);
        assertEquals(Double.valueOf(123.45), BooleanConversions.toDouble("123.45", mockConverter));

        // Null input should result in null output
        assertNull(BooleanConversions.toDouble(null, null));
    }
}
