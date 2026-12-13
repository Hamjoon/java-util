package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SBTest {

    @Test
    public void testConvert2BigInteger() throws Exception {
        // 1. Null input should return BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // 2. Non‑null input should be delegated to the internal Converter instance
        //    Create a mock Converter that will return a known BigInteger
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expected = new BigInteger("42");
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(BigInteger.class)))
               .thenReturn(expected);

        // Replace the private static 'instance' field in Converter with our mock
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);   // keep original to restore later
        instanceField.set(null, mockConverter);

        try {
            Object input = "some value";
            BigInteger actual = Converter.convert2BigInteger(input);

            // Verify that the mock was used and the expected value is returned
            assertSame("The returned BigInteger should be the one supplied by the mock",
                       expected, actual);
            Mockito.verify(mockConverter).convert(input, BigInteger.class);
        } finally {
            // Restore the original Converter instance to avoid side‑effects for other tests
            instanceField.set(null, originalInstance);
        }
    }
}
