package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.Mockito;

public class NumberConversions_toAtomicInteger_18_STest {

    @Test
    public void testToAtomicInteger() {
        // Direct conversion from Integer
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(Integer.valueOf(7), null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("AtomicInteger value should match the Integer input", 7, fromInt.get());

        // Conversion from numeric String
        AtomicInteger fromString = NumberConversions.toAtomicInteger("12", null);
        assertNotNull("Conversion from numeric String should not be null", fromString);
        assertEquals("AtomicInteger value should match the numeric String input", 12, fromString.get());

        // Conversion from Double (truncates toward zero)
        AtomicInteger fromDouble = NumberConversions.toAtomicInteger(Double.valueOf(4.9), null);
        assertNotNull("Conversion from Double should not be null", fromDouble);
        assertEquals("AtomicInteger value should be the int part of the Double input", 4, fromDouble.get());

        // Null input should return null
        assertNull("Conversion of null should return null", NumberConversions.toAtomicInteger(null, null));

        // When the object cannot be directly converted, the provided Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("abc"), Mockito.eq(AtomicInteger.class)))
               .thenReturn(new AtomicInteger(55));

        AtomicInteger fromCustom = NumberConversions.toAtomicInteger("abc", mockConverter);
        assertNotNull("Conversion via Converter should not be null", fromCustom);
        assertEquals("AtomicInteger value should be supplied by the mock Converter", 55, fromCustom.get());

        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert("abc", AtomicInteger.class);
    }
}
