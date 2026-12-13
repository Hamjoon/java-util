package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#convert2AtomicInteger(Object)}.
 */
public class Converter_convert2AtomicInteger_35_SBTest {

    @Test
    public void testConvert2AtomicInteger() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify the null‑input branch returns an AtomicInteger with value 0
        // --------------------------------------------------------------------
        AtomicInteger nullResult = Converter.convert2AtomicInteger(null);
        assertNotNull("Result must never be null", nullResult);
        assertEquals("Null input should produce AtomicInteger(0)", 0, nullResult.get());

        // --------------------------------------------------------------------
        // 2. Verify the non‑null branch delegates to the internal Converter
        //    instance and returns whatever that instance supplies.
        // --------------------------------------------------------------------
        // Save the original static 'instance' field so we can restore it later.
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object originalInstance = instanceField.get(null);

        // The static field is of type com.cedarsoftware.util.convert.Converter,
        // not the public com.cedarsoftware.util.Converter.  Create a mock of the
        // correct type and inject it.
        Class<?> internalConverterClass = instanceField.getType(); // should be com.cedarsoftware.util.convert.Converter
        Object mockInternalConverter = Mockito.mock(internalConverterClass);
        instanceField.set(null, mockInternalConverter);

        // Prepare the mock to return a known AtomicInteger when asked to convert.
        AtomicInteger expected = new AtomicInteger(42);
        // Cast to the internal type so we can stub the convert method.
        Mockito.when(((com.cedarsoftware.util.convert.Converter) mockInternalConverter)
                .convert(Mockito.any(), Mockito.eq(AtomicInteger.class)))
                .thenReturn(expected);

        // Call the method under test with a non‑null argument.
        AtomicInteger actual = Converter.convert2AtomicInteger("any non‑null value");

        // Verify that the mock was invoked exactly once with the correct arguments.
        Mockito.verify((com.cedarsoftware.util.convert.Converter) mockInternalConverter, Mockito.times(1))
                .convert(Mockito.eq("any non‑null value"), Mockito.eq(AtomicInteger.class));

        // Assert that the returned value is the one supplied by the mock.
        assertSame("Method should return the AtomicInteger supplied by the internal converter",
                expected, actual);

        // --------------------------------------------------------------------
        // 3. Clean‑up: restore the original static instance to avoid side effects.
        // --------------------------------------------------------------------
        instanceField.set(null, originalInstance);
    }
}
