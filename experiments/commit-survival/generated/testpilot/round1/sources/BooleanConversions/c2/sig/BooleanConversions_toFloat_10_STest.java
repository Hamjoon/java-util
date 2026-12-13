package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toFloat(Object, Converter)}.
 */
public class BooleanConversions_toFloat_10_STest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter that will be used for non‑boolean values
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(Float.class), Mockito.eq("123.45")))
               .thenReturn(123.45f);

        // Act & Assert – Boolean true should map to 1.0f without invoking the converter
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(Float.valueOf(1.0f), trueResult);
        // Boolean false should map to 0.0f without invoking the converter
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(0.0f), falseResult);

        // Act – a non‑boolean value should be delegated to the supplied Converter
        Float stringResult = BooleanConversions.toFloat("123.45", mockConverter);
        assertEquals(Float.valueOf(123.45f), stringResult);

        // Verify – the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(Float.class), Mockito.eq("123.45"));
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
