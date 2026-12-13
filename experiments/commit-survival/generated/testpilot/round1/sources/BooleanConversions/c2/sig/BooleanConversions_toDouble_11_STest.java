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
        // Create a mock Converter – it will only be used for non‑boolean inputs.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(Double.class)))
               .thenReturn(5.5);

        // Boolean true should be converted to 1.0 without delegating to the Converter.
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        assertEquals(Double.valueOf(1.0), trueResult);
        // Boolean false should be converted to 0.0 without delegating to the Converter.
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);
        assertEquals(Double.valueOf(0.0), falseResult);

        // A non‑boolean value should be delegated to the supplied Converter.
        Double intResult = BooleanConversions.toDouble(5, mockConverter);
        assertEquals(Double.valueOf(5.5), intResult);

        // Verify that the mock Converter was never called for the Boolean cases
        // and was called exactly once for the Integer case.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(Boolean.TRUE), Mockito.any());
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(Boolean.FALSE), Mockito.any());
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(5, Double.class);
    }
}
