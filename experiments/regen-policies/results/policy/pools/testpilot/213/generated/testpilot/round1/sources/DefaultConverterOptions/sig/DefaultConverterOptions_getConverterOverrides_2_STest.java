package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link DefaultConverterOptions#getConverterOverrides()}.
 */
public class DefaultConverterOptions_getConverterOverrides_2_STest {

    @Test
    public void testGetConverterOverrides() {
        // Create a fresh options instance – it should start with no overrides.
        DefaultConverterOptions options = new DefaultConverterOptions();
        assertTrue("Overrides map should be empty initially", options.getConverterOverrides().isEmpty());

        // Define a conversion pair and a mock Convert implementation.
        Converter.ConversionPair pair = new Converter.ConversionPair(String.class, Integer.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = Mockito.mock(Convert.class);

        // Register the mock conversion with the options.
        options.setConverterOverride(pair, mockConvert);

        // Retrieve the overrides map and verify its contents.
        Map<Converter.ConversionPair, Convert<?>> overrides = options.getConverterOverrides();
        assertEquals("Overrides map should contain exactly one entry", 1, overrides.size());
        assertThat("Overrides map should contain the registered pair and converter",
                overrides, Matchers.hasEntry(pair, mockConvert));
    }
}
