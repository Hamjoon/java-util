package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

public class AtomicIntegerConversions_toAtomicInteger_1_STest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from a Number (Integer) without a Converter
        AtomicInteger fromNumber = AtomicIntegerConversions.toAtomicInteger(Integer.valueOf(5), null);
        assertNotNull("Conversion from Integer should not be null", fromNumber);
        assertEquals("AtomicInteger value should match the Integer value", 5, fromNumber.get());

        // 2. Conversion from a String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Expect the converter to be asked to convert the String "42" to an Integer and return 42
        Mockito.when(mockConverter.convert(Mockito.eq(Integer.class), Mockito.eq("42"))).thenReturn(42);
        AtomicInteger fromString = AtomicIntegerConversions.toAtomicInteger("42", mockConverter);
        assertNotNull("Conversion from String via Converter should not be null", fromString);
        assertEquals("AtomicInteger value should match the converted Integer value", 42, fromString.get());

        // 3. Null input should result in null output regardless of Converter
        AtomicInteger fromNull = AtomicIntegerConversions.toAtomicInteger(null, null);
        assertNull("Conversion of null should return null", fromNull);
    }
}
