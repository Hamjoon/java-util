package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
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

        // Create a Mockito mock of Converter and inject it into the static field.
        Converter mockConverter = Mockito.mock(Converter.class);
        instanceField.set(null, mockConverter);

        // Prepare the mock to return a known AtomicInteger when asked to convert.
        AtomicInteger expected = new AtomicInteger(42);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(AtomicInteger.class)))
               .thenReturn(expected);

        // Call the method under test with a non‑null argument.
        AtomicInteger actual = Converter.convert2AtomicInteger("any non‑null value");

        // Verify that the mock was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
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
