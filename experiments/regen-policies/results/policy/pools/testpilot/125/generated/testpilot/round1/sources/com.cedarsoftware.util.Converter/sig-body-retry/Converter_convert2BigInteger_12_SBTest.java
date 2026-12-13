package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigInteger;

import static org.junit.Assert.assertEquals;

public class Converter_convert2BigInteger_12_SBTest {

    @Test
    public void testConvert2BigInteger() throws Exception {
        // 1. Null input should return BigInteger.ZERO without touching the internal Convert instance.
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // 2. Non‑null input should be delegated to the internal Convert instance.
        // Save the original static instance so we can restore it after the test.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Convert and inject it.
        Convert mockConvert = Mockito.mock(Convert.class);
        instanceField.set(null, mockConvert);

        try {
            String source = "456";
            BigInteger expected = new BigInteger("456");

            // Define mock behaviour.
            // Cast the second argument to raw Class to avoid overload ambiguity with a possible
            // convert(Object, Converter) method.
            Mockito.when(mockConvert.convert(source, (Class) BigInteger.class)).thenReturn(expected);

            // Call the method under test.
            BigInteger actual = Converter.convert2BigInteger(source);

            // Verify the result and that the mock was invoked exactly once.
            assertEquals(expected, actual);
            Mockito.verify(mockConvert, Mockito.times(1)).convert(source, (Class) BigInteger.class);
        } finally {
            // Restore the original static instance to avoid side‑effects for other tests.
            instanceField.set(null, originalInstance);
        }
    }
}
