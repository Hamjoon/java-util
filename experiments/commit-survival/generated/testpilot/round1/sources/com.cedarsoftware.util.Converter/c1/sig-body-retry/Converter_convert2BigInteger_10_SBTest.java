package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Converter;               // internal converter type
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SBTest {

    @Test
    public void testConvert2BigInteger() throws Exception {
        // Save the original static instance so we can restore it later
        Field instanceField = com.cedarsoftware.util.Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // -----------------------------------------------------------------
        // 1) Verify that a null argument returns BigInteger.ZERO
        // -----------------------------------------------------------------
        // No need to replace the instance for this part – the method returns
        // immediately when the argument is null.
        BigInteger nullResult = com.cedarsoftware.util.Converter.convert2BigInteger(null);
        assertEquals("convert2BigInteger(null) should return BigInteger.ZERO",
                BigInteger.ZERO, nullResult);

        // -----------------------------------------------------------------
        // 2) Verify delegation to the internal Converter instance
        // -----------------------------------------------------------------
        // Create a mock of the internal Converter that will be used as the static 'instance'
        com.cedarsoftware.util.convert.Converter mockConverter = Mockito.mock(com.cedarsoftware.util.convert.Converter.class);
        BigInteger expected = new BigInteger("12345678901234567890");
        // Stub the mock to return the expected value for any input object
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(expected);

        // Replace the static field with our mock
        instanceField.set(null, mockConverter);

        // Call the static method with a non‑null argument
        String dummyInput = "does not matter";
        BigInteger actual = com.cedarsoftware.util.Converter.convert2BigInteger(dummyInput);

        // Verify that the result is exactly what the mock returned
        assertEquals("convert2BigInteger should delegate to instance.convert and return its result",
                expected, actual);

        // Verify that the mock's convert method was invoked with the correct parameters
        Mockito.verify(mockConverter).convert(dummyInput, BigInteger.class);

        // -----------------------------------------------------------------
        // Clean up – restore the original static instance
        // -----------------------------------------------------------------
        instanceField.set(null, originalInstance);
    }
}
