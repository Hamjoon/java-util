package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converter_convert2boolean_34_SBTest {

    @Test
    public void testConvert2boolean() throws Exception {
        // ---- arrange ---------------------------------------------------------
        // Save the original Converter.instance so we can restore it later.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // Create a mock Convert that will be used by the static method.
        Convert mockConvert = mock(Convert.class);
        // For any non‑null input we want the mock to return true.
        when(mockConvert.convert(any(), eq(boolean.class))).thenReturn(true);
        // Replace the private static field with our mock.
        instanceField.set(null, mockConvert);

        try {
            // ---- act & assert (non‑null value) ---------------------------------
            boolean resultTrue = Converter.convert2boolean("any string");
            assertTrue("convert2boolean should return the value supplied by the mock", resultTrue);
            // Verify that the mock was called exactly once with the expected arguments.
            verify(mockConvert, times(1)).convert(eq("any string"), eq(boolean.class));

            // Reset interactions to verify the null case separately.
            reset(mockConvert);
            when(mockConvert.convert(any(), eq(boolean.class))).thenReturn(true); // keep stub for safety

            // ---- act & assert (null value) ------------------------------------
            boolean resultNull = Converter.convert2boolean(null);
            assertFalse("convert2boolean should return false for null input", resultNull);
            // The mock should never be invoked when the argument is null.
            verifyNoInteractions(mockConvert);
        } finally {
            // ---- clean up -------------------------------------------------------
            // Restore the original instance to avoid side‑effects for other tests.
            instanceField.set(null, originalInstance);
        }
    }
}
