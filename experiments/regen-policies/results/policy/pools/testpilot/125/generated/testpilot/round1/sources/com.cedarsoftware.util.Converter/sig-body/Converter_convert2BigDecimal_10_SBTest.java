package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.Assert.*;

public class Converter_convert2BigDecimal_10_SBTest {

    @Test
    public void testConvert2BigDecimal() throws Exception {
        // ----- 1. Verify null handling returns BigDecimal.ZERO -----
        BigDecimal nullResult = Converter.convert2BigDecimal(null);
        assertEquals("Null input should return BigDecimal.ZERO", BigDecimal.ZERO, nullResult);

        // ----- 2. Verify non‑null handling delegates to the internal Converter instance -----
        // Save the original static 'instance' field so we can restore it later
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Converter and program its convert(...) method
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal expected = new BigDecimal("12345.67");
        Mockito.when(mockConverter.convert("12345.67", BigDecimal.class)).thenReturn(expected);

        // Replace the static 'instance' with our mock
        instanceField.set(null, mockConverter);

        try {
            // Call the method under test with a non‑null value
            BigDecimal actual = Converter.convert2BigDecimal("12345.67");
            // Verify that the result is exactly what the mock returned
            assertEquals("Non‑null input should be delegated to instance.convert()", expected, actual);
            // Verify that the mock was invoked correctly
            Mockito.verify(mockConverter).convert("12345.67", BigDecimal.class);
        } finally {
            // Restore the original static instance to avoid side effects on other tests
            instanceField.set(null, originalInstance);
        }
    }
}
