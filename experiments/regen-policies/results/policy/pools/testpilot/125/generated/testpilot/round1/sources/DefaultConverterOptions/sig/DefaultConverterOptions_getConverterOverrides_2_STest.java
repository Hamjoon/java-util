package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import com.cedarsoftware.util.convert.Converter.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests for {@link DefaultConverterOptions#getConverterOverrides()}.
 */
public class DefaultConverterOptions_getConverterOverrides_2_STest {

    @Test
    public void testGetConverterOverrides() {
        // Arrange: create a fresh DefaultConverterOptions instance
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The map should be empty initially
        Map<ConversionPair, Convert<?>> initialMap = options.getConverterOverrides();
        assertNotNull("Initial overrides map must not be null", initialMap);
        assertTrue("Initial overrides map should be empty", initialMap.isEmpty());

        // Create a conversion pair and a mock Convert implementation
        ConversionPair pair = new ConversionPair(String.class, Integer.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = (Convert<Integer>) Mockito.mock(Convert.class);

        // Act: register the mock converter override
        options.setConverterOverride(pair, mockConvert);

        // Retrieve the map again
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();

        // Assert: the map now contains exactly one entry with the expected key/value
        assertEquals("Overrides map should contain exactly one entry after registration", 1, overrides.size());
        assertTrue("Overrides map should contain the registered ConversionPair", overrides.containsKey(pair));
        assertSame("Overrides map should return the same Convert instance that was registered",
                mockConvert, overrides.get(pair));
    }
}
