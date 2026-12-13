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

        // String conversion
        AtomicInteger fromString = NumberConversions.toAtomicInteger("10", null);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 10, fromString.get());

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

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(custom, AtomicInteger.class);
    }
}
