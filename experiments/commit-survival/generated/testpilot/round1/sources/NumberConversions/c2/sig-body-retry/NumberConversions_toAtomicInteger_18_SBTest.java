package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toAtomicInteger(Object, Converter)}.
 */
public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion from an Integer (no Converter needed)
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(7, null);
        assertEquals("AtomicInteger should contain the same int value as the source Integer", 7, fromInt.get());

        // 2. Conversion from a numeric String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the String "12" to Integer, return 12
        Mockito.when(mockConverter.convert("12", Integer.class)).thenReturn(12);
        // When the mock is asked to convert the String "xyz" to Integer, return 99
        Mockito.when(mockConverter.convert("xyz", Integer.class)).thenReturn(99);

        AtomicInteger fromNumericString = NumberConversions.toAtomicInteger("12", mockConverter);
        assertEquals("AtomicInteger should reflect the value supplied by the mock Converter for numeric string", 12, fromNumericString.get());

        AtomicInteger fromMock = NumberConversions.toAtomicInteger("xyz", mockConverter);
        assertEquals("AtomicInteger should reflect the value supplied by the mock Converter for non‑numeric string", 99, fromMock.get());

        // Verify that the mock was invoked exactly once with each expected argument
        Mockito.verify(mockConverter, Mockito.times(1)).convert("12", Integer.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert("xyz", Integer.class);
    }
}
