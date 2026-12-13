package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter that will be used for non‑boolean values
        Converter converter = Mockito.mock(Converter.class);
        // Stub the converter to return a Short when asked to convert an Integer 5
        Mockito.when(converter.convert(Mockito.eq(5), Mockito.eq(Short.class)))
               .thenReturn((short)5);

        // Act & Assert – Boolean true should map to 1 without invoking the converter
        short trueResult = BooleanConversions.toShort(Boolean.TRUE, converter);
        assertEquals((short)1, trueResult);
        // Boolean false should map to 0 without invoking the converter
        short falseResult = BooleanConversions.toShort(Boolean.FALSE, converter);
        assertEquals((short)0, falseResult);

        // Act – non‑boolean value should be delegated to the Converter
        short intResult = BooleanConversions.toShort(5, converter);
        assertEquals((short)5, intResult);

        // Verify – the converter was called exactly once for the Integer value
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.eq(5), Mockito.eq(Short.class));
        // Verify – the converter was never called for Boolean values
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.eq(Boolean.TRUE), Mockito.any());
        Mockito.verify(converter, Mockito.never())
               .convert(Mockito.eq(Boolean.FALSE), Mockito.any());
    }
}
