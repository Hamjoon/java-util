package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // -------------------------------------------------
        // 1. Boolean true should be converted to Integer 1
        // -------------------------------------------------
        Converter boolConverter = Mockito.mock(Converter.class);
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, boolConverter);
        assertEquals(Integer.valueOf(1), trueResult);
        // No conversion should have been delegated to the Converter
        verifyNoInteractions(boolConverter);

        // -------------------------------------------------
        // 2. Boolean false should be converted to Integer 0
        // -------------------------------------------------
        Converter falseConverter = Mockito.mock(Converter.class);
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, falseConverter);
        assertEquals(Integer.valueOf(0), falseResult);
        verifyNoInteractions(falseConverter);

        // -------------------------------------------------
        // 3. Non‑boolean values should be delegated to the supplied Converter
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObject = new Object();

        // Define the behaviour of the mock: when asked to convert the custom object to Integer,
        // it returns the sentinel value 42.
        when(mockConverter.convert(customObject, Integer.class)).thenReturn(42);

        Integer customResult = BooleanConversions.toInt(customObject, mockConverter);
        assertEquals(Integer.valueOf(42), customResult);

        // Verify that the Converter was invoked exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(customObject, Integer.class);
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockConverter);
    }
}
