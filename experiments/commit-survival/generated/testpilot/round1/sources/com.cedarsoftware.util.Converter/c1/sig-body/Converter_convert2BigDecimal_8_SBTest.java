package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converter_convert2BigDecimal_8_SBTest {

    @Test
    public void testConvert2BigDecimal() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – replace the private static Converter.instance with a mock
        // -----------------------------------------------------------------
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        // keep the original instance so we can restore it after the test
        Object originalInstance = instanceField.get(null);

        Convert mockConvert = mock(Convert.class);
        instanceField.set(null, mockConvert);

        try {
            // -----------------------------------------------------------------
            // 1) When the argument is null the method must return BigDecimal.ZERO
            //    and must NOT delegate to the Convert instance.
            // -----------------------------------------------------------------
            BigDecimal resultNull = Converter.convert2BigDecimal(null);
            assertEquals("Null input should yield BigDecimal.ZERO", BigDecimal.ZERO, resultNull);
            verify(mockConvert, never()).convert(any(), eq(BigDecimal.class));

            // -----------------------------------------------------------------
            // 2) When the argument is non‑null the method must delegate to the
            //    Convert instance and return whatever the mock provides.
            // -----------------------------------------------------------------
            String source = "12345.67";
            BigDecimal expected = new BigDecimal(source);
            when(mockConvert.convert(source, BigDecimal.class)).thenReturn(expected);

            BigDecimal result = Converter.convert2BigDecimal(source);
            assertEquals("Converted value should be returned unchanged", expected, result);
            verify(mockConvert, times(1)).convert(source, BigDecimal.class);
        } finally {
            // -----------------------------------------------------------------
            // Restore the original static field to avoid side‑effects for other tests
            // -----------------------------------------------------------------
            instanceField.set(null, originalInstance);
        }
    }
}
