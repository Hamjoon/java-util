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

        // 2. Conversion from a numeric String (no Converter needed)
        AtomicInteger fromString = NumberConversions.toAtomicInteger("12", null);
        assertEquals("AtomicInteger should parse numeric String correctly", 12, fromString.get());

        // 3. Conversion using a mocked Converter – the mock decides the int value
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the String "xyz" to Integer, return 99
        Mockito.when(mockConverter.convert("xyz", Integer.class)).thenReturn(99);

        AtomicInteger fromMock = NumberConversions.toAtomicInteger("xyz", mockConverter);
        assertEquals("AtomicInteger should reflect the value supplied by the mock Converter", 99, fromMock.get());

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("xyz", Integer.class);
    }
}
