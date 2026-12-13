package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_9_SBDTest {

    @Test
    public void testAddConversion() {
        // Arrange – the Converter now requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();   // default options are sufficient for the test
        Converter converter = new Converter(options);

        // Create three distinct mock Convert instances.
        @SuppressWarnings("unchecked")
        Convert<Integer> conv1 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> conv2 = Mockito.mock(Convert.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> conv3 = Mockito.mock(Convert.class);

        // Act & Assert

        // 1. Adding a conversion for primitive types should store it and return null (no prior conversion).
        Convert<?> prior1 = converter.addConversion(int.class, long.class, conv1);
        assertNull("First addition should return null because no prior conversion exists", prior1);

        // 2. Adding another conversion for the same primitive pair should return the previously stored conversion.
        Convert<?> prior2 = converter.addConversion(int.class, long.class, conv2);
        assertSame("Second addition should return the first conversion as the prior value", conv1, prior2);

        // 3. Adding a conversion using the wrapper classes should be treated as the same key
        //    (because Converter normalises primitives to their wrapper equivalents) and therefore
        //    return the most recent conversion for that pair.
        Convert<?> prior3 = converter.addConversion(Integer.class, Long.class, conv3);
        assertSame("Using wrapper classes must return the last conversion stored for the same pair", conv2, prior3);
    }
}
