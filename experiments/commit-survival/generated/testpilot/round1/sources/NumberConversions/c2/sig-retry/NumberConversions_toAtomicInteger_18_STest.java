package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toAtomicInteger_18_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from Integer
        AtomicInteger ai1 = NumberConversions.toAtomicInteger(7, null);
        assertNotNull("Conversion of Integer should not be null", ai1);
        assertEquals("AtomicInteger value should match Integer input", 7, ai1.get());

        // 2. Conversion from a numeric String using a custom Converter
        String numericString = "15";
        Converter stringConverter = mock(Converter.class);
        when(stringConverter.convert(numericString, AtomicInteger.class))
                .thenReturn(new AtomicInteger(15));

        AtomicInteger ai2 = NumberConversions.toAtomicInteger(numericString, stringConverter);
        assertNotNull("Conversion of numeric String via Converter should not be null", ai2);
        assertEquals("AtomicInteger value should match numeric String input", 15, ai2.get());

        // Verify that the mock Converter was invoked once with the expected arguments
        verify(stringConverter, times(1)).convert(numericString, AtomicInteger.class);

        // 3. Null input should return null (as per library contract)
        AtomicInteger aiNull = NumberConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", aiNull);

        // 4. Conversion using a custom Converter for an unsupported type
        Object customObj = new Object();
        Converter mockConverter = mock(Converter.class);
        // The mock will be asked to convert the custom object to AtomicInteger
        when(mockConverter.convert(customObj, AtomicInteger.class))
                .thenReturn(new AtomicInteger(99));

        AtomicInteger ai3 = NumberConversions.toAtomicInteger(customObj, mockConverter);
        assertNotNull("Conversion via custom Converter should not be null", ai3);
        assertEquals("AtomicInteger value should be the one supplied by the Converter", 99, ai3.get());

        // Verify that the mock Converter was indeed invoked once with the expected arguments
        verify(mockConverter, times(1)).convert(customObj, AtomicInteger.class);
    }
}
