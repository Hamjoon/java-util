package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.Convert;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultConverterOptions#getConverterOverrides()}.
 */
public class DefaultConverterOptions_getConverterOverrides_2_SBTest {

    @Test
    public void testGetConverterOverrides() {
        // Create the options object
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The map should be non‑null and initially empty
        Map<ConversionPair, Convert<?>> firstMap = options.getConverterOverrides();
        assertNotNull("The converterOverrides map must not be null", firstMap);
        assertTrue("The converterOverrides map should be empty initially", firstMap.isEmpty());

        // Prepare a mock Convert implementation
        @SuppressWarnings("unchecked")
        Convert<Object, Object> mockConvert = (Convert<Object, Object>) Mockito.mock(Convert.class);

        // Create a conversion pair (String -> Integer)
        ConversionPair pair = new ConversionPair(String.class, Integer.class);

        // Put the mock into the map via the returned reference
        firstMap.put(pair, mockConvert);

        // Retrieve the map again and verify it reflects the change
        Map<ConversionPair, Convert<?>> secondMap = options.getConverterOverrides();
        assertSame("Both calls should return the same map instance", firstMap, secondMap);
        assertEquals("Map should contain exactly one entry after insertion", 1, secondMap.size());
        assertTrue("Map must contain the inserted conversion pair", secondMap.containsKey(pair));
        assertSame("The stored Convert instance must be the mock we added", mockConvert, secondMap.get(pair));
    }
}
