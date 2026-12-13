package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_convertToAtomicInteger_36_STest {

    @Test
    public void testConvertToAtomicInteger() {
        // 1. null input should yield an AtomicInteger with value 0 (not null)
        AtomicInteger resultNull = Converter.convertToAtomicInteger(null);
        assertNotNull("Result for null input should not be null", resultNull);
        assertEquals("AtomicInteger value for null input should be 0", 0, resultNull.intValue());

        // 2. Integer input
        Integer intInput = 42;
        AtomicInteger resultInt = Converter.convertToAtomicInteger(intInput);
        assertNotNull(resultInt);
        assertEquals("AtomicInteger value should match Integer input", 42, resultInt.intValue());

        // 3. Long input (should be truncated to int)
        Long longInput = 99L;
        AtomicInteger resultLong = Converter.convertToAtomicInteger(longInput);
        assertNotNull(resultLong);
        assertEquals("AtomicInteger value should match Long input", 99, resultLong.intValue());

        // 4. String numeric input
        String strInput = "123";
        AtomicInteger resultString = Converter.convertToAtomicInteger(strInput);
        assertNotNull(resultString);
        assertEquals("AtomicInteger value should match numeric String input", 123, resultString.intValue());

        // 5. Already an AtomicInteger – should return the same instance
        AtomicInteger original = new AtomicInteger(7);
        AtomicInteger resultAtomic = Converter.convertToAtomicInteger(original);
        assertSame("When input is already an AtomicInteger, the same instance should be returned", original, resultAtomic);
        assertEquals("Returned AtomicInteger should retain original value", 7, resultAtomic.intValue());
    }
}
