package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toDoubleZero_13_STest {

    @Test
    public void testToDoubleZero() {
        // 1. Null input should return 0.0 (no converter needed)
        Double resultNull = NumberConversions.toDoubleZero(null, null);
        assertEquals(Double.valueOf(0.0), resultNull);

        // 2. Direct Double input should be returned unchanged.
        //    The method requires a non‑null Converter for non‑null values,
        //    so we provide a mock that simply returns the supplied Double.
        Double inputDouble = 5.5;
        Converter mockConverterForDouble = mock(Converter.class);
        when(mockConverterForDouble.convert(inputDouble, Double.class)).thenReturn(inputDouble);
        Double resultDouble = NumberConversions.toDoubleZero(inputDouble, mockConverterForDouble);
        assertEquals(inputDouble, resultDouble);

        // 3. Numeric String should be parsed to Double (no converter needed)
        Double resultString = NumberConversions.toDoubleZero("3.14", null);
        assertEquals(Double.valueOf(3.14), resultString);

        // 4. When a Converter is supplied it should be used for conversion.
        class MyObj {}
        MyObj myObj = new MyObj();

        Converter mockConverter = mock(Converter.class);
        // Simulate the converter returning 9.9 for MyObj → Double conversion
        when(mockConverter.convert(myObj, Double.class)).thenReturn(9.9);

        Double resultCustom = NumberConversions.toDoubleZero(myObj, mockConverter);
        assertEquals(Double.valueOf(9.9), resultCustom);
    }
}
