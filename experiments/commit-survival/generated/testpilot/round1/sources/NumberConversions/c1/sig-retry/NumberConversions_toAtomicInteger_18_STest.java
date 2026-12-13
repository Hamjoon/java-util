package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicInteger;

public class NumberConversions_toAtomicInteger_18_STest {

    @Test
    public void testToAtomicInteger() {
        // Simple Integer conversion
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(5, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 5, fromInt.get());

        // String conversion – use a mock Converter because the implementation
        // expects a Number, not a raw String.
        String stringValue = "10";
        Converter mockConverterForString = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForString.convert(stringValue, AtomicInteger.class))
               .thenReturn(new AtomicInteger(Integer.parseInt(stringValue)));

        AtomicInteger fromString = NumberConversions.toAtomicInteger(stringValue, mockConverterForString);
        assertNotNull("Conversion from String via mock Converter should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 10, fromString.get());

        // Verify that the mock Converter was actually invoked for the String case
        Mockito.verify(mockConverterForString).convert(stringValue, AtomicInteger.class);

        // Null input should yield null result
        AtomicInteger fromNull = NumberConversions.toAtomicInteger(null, null);
        assertNull("Conversion from null should return null", fromNull);

        // Custom object conversion using a mocked Converter
        class MyNumber {
            final int value;
            MyNumber(int value) { this.value = value; }
        }
        MyNumber custom = new MyNumber(7);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(custom, AtomicInteger.class))
               .thenReturn(new AtomicInteger(7));

        AtomicInteger fromCustom = NumberConversions.toAtomicInteger(custom, mockConverter);
        assertNotNull("Conversion via Converter should not be null", fromCustom);
        assertEquals("AtomicInteger value should be provided by the mocked Converter", 7, fromCustom.get());

        // Verify that the converter was actually invoked for the custom object case
        Mockito.verify(mockConverter).convert(custom, AtomicInteger.class);
    }
}
