package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicLongConversions#toAtomicLong(Object, Converter)}.
 */
public class AtomicLongConversions_toAtomicLong_1_STest {

    @Test
    public void testToAtomicLong() {
        // 1. Passing an AtomicLong should return an AtomicLong with the same numeric value
        AtomicLong original = new AtomicLong(10L);
        AtomicLong resultFromAtomic = AtomicLongConversions.toAtomicLong(original, null);
        assertNotNull("Result should not be null when an AtomicLong is supplied", resultFromAtomic);
        assertEquals("AtomicLong value should be unchanged", original.get(), resultFromAtomic.get());

        // 2. Passing a Number (Integer) should be converted to an AtomicLong with the same numeric value
        Integer intValue = 20;
        AtomicLong resultFromInt = AtomicLongConversions.toAtomicLong(intValue, null);
        assertNotNull("Result should not be null for Integer input", resultFromInt);
        assertEquals("AtomicLong value should match Integer value", 20L, resultFromInt.get());

        // 3. Passing a numeric String should be parsed and wrapped in an AtomicLong
        String numericString = "30";
        AtomicLong resultFromString = AtomicLongConversions.toAtomicLong(numericString, null);
        assertNotNull("Result should not be null for numeric String input", resultFromString);
        assertEquals("AtomicLong value should match parsed String value", 30L, resultFromString.get());

        // 4. Passing an object that cannot be directly converted should delegate to the Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock converter will be asked to convert the custom object to a Long
        Mockito.when(mockConverter.convert(customObject, Long.class)).thenReturn(40L);
        AtomicLong resultFromCustom = AtomicLongConversions.toAtomicLong(customObject, mockConverter);
        assertNotNull("Result should not be null for custom object input", resultFromCustom);
        assertEquals("AtomicLong value should be the Long returned by the Converter", 40L, resultFromCustom.get());
        // Verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter).convert(customObject, Long.class);
    }
}
