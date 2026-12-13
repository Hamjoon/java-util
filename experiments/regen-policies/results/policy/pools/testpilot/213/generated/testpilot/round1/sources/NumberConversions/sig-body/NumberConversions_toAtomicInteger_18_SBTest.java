package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toAtomicInteger_18_SBTest {

    @Test
    public void testToAtomicInteger() {
        // 1. Direct conversion of an Integer (no Converter needed)
        AtomicInteger fromInt = NumberConversions.toAtomicInteger(7, null);
        assertEquals("AtomicInteger should contain the same int value", 7, fromInt.get());

        // 2. Conversion of a String using a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the String "123" to Integer, return 456
        Mockito.when(mockConverter.convert(Mockito.eq("123"), Mockito.eq(Integer.class)))
               .thenReturn(456);
        AtomicInteger fromString = NumberConversions.toAtomicInteger("123", mockConverter);
        assertEquals("AtomicInteger should contain the value supplied by the mock Converter", 456, fromString.get());

        // 3. Null input should result in an AtomicInteger with value 0 (default int conversion)
        AtomicInteger fromNull = NumberConversions.toAtomicInteger(null, null);
        assertEquals("AtomicInteger from null should be 0", 0, fromNull.get());
    }
}
