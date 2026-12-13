package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#convert2AtomicInteger(Object)}.
 */
public class Converter_convert2AtomicInteger_35_SBTest {

    @Test
    public void testConvert2AtomicInteger() throws Exception {
        // -----------------------------------------------------------------
        // Preserve the original Converter.instance so we can restore it later.
        // -----------------------------------------------------------------
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        try {
            // -------------------------------------------------------------
            // Create a mock Convert that will be used by the static method.
            // -------------------------------------------------------------
            Convert mockConvert = Mockito.mock(Convert.class);

            // Define behaviour: when converting any object to AtomicInteger,
            // return an AtomicInteger whose value equals the integer value of the input
            // (or 0 if the input cannot be parsed).
            Mockito.when(
                    mockConvert.convert(
                            Mockito.any(),
                            Mockito.<Class<AtomicInteger>>eq(AtomicInteger.class)
                    )
            ).thenAnswer(invocation -> {
                Object from = invocation.getArgument(0);
                if (from instanceof Number) {
                    return new AtomicInteger(((Number) from).intValue());
                }
                try {
                    return new AtomicInteger(Integer.parseInt(from.toString()));
                } catch (Exception e) {
                    return new AtomicInteger(0);
                }
            });

            // Inject the mock into the static field.
            instanceField.set(null, mockConvert);

            // -------------------------------------------------------------
            // 1. Null input should yield an AtomicInteger with value 0.
            // -------------------------------------------------------------
            AtomicInteger resultNull = Converter.convert2AtomicInteger(null);
            assertNotNull("Result must not be null", resultNull);
            assertEquals("Null input should produce 0", 0, resultNull.get());

            // -------------------------------------------------------------
            // 2. Non‑null input should be delegated to the mock Convert.
            // -------------------------------------------------------------
            AtomicInteger fromInt = Converter.convert2AtomicInteger(Integer.valueOf(42));
            assertEquals("Integer 42 should be converted to AtomicInteger 42", 42, fromInt.get());

            AtomicInteger fromString = Converter.convert2AtomicInteger("123");
            assertEquals("String \"123\" should be converted to AtomicInteger 123", 123, fromString.get());

            // Verify that the mock was called exactly twice with the expected arguments.
            Mockito.verify(mockConvert, Mockito.times(2))
                    .convert(
                            Mockito.any(),
                            Mockito.<Class<AtomicInteger>>eq(AtomicInteger.class)
                    );

        } finally {
            // -------------------------------------------------------------
            // Restore the original Converter.instance to avoid side effects.
            // -------------------------------------------------------------
            instanceField.set(null, originalInstance);
        }
    }
}
