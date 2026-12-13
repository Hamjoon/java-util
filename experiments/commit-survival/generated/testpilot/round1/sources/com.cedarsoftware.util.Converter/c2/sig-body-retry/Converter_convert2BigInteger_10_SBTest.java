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
        // -----------------------------------------------------------------
        // 1. Prepare a mock Converter that mimics the behaviour of the real
        //    static Converter.instance used by the static helper methods.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        //   a) null input should yield BigInteger.ZERO
        Mockito.when(mockConverter.convert(Mockito.isNull(),
                                           Mockito.eq(BigInteger.class)))
               .thenReturn(BigInteger.ZERO);

        //   b) any non‑null input should return a known BigInteger value
        BigInteger expected = new BigInteger("42");
        Mockito.when(mockConverter.convert(Mockito.any(),
                                           Mockito.eq(BigInteger.class)))
               .thenReturn(expected);

        // -----------------------------------------------------------------
        // 2. Swap the private static 'instance' field in Converter with the mock.
        // -----------------------------------------------------------------
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);   // keep original to restore later
        instanceField.set(null, mockConverter);

        try {
            // -------------------------------------------------------------
            // 3. Verify null handling
            // -------------------------------------------------------------
            assertEquals("Null input must be converted to BigInteger.ZERO",
                         BigInteger.ZERO,
                         Converter.convert2BigInteger(null));

            // -------------------------------------------------------------
            // 4. Verify delegation for a non‑null value
            // -------------------------------------------------------------
            Object input = "some value";
            BigInteger actual = Converter.convert2BigInteger(input);

            // The mock should have been used and must return the stubbed value
            assertSame("The returned BigInteger should be the one supplied by the mock",
                       expected,
                       actual);
            Mockito.verify(mockConverter).convert(input, BigInteger.class);
        } finally {
            // -------------------------------------------------------------
            // 5. Restore the original Converter instance to avoid side‑effects
            // -------------------------------------------------------------
            instanceField.set(null, originalInstance);
        }
    }
}
