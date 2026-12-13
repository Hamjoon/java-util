package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Converter.Convert;
import com.cedarsoftware.util.convert.Converter.ConversionPair;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import static org.mockito.Mockito.*;

public class DefaultConverterOptions_getConverterOverrides_2_SBTest {

    @Test
    public void testGetConverterOverrides() {
        // Arrange: create a fresh DefaultConverterOptions instance
        DefaultConverterOptions options = new DefaultConverterOptions();

        // Act: obtain the overrides map
        Map<ConversionPair, Convert<?>> overrides = options.getConverterOverrides();

        // Assert: the map should be non‑null and initially empty
        assertNotNull("Overrides map should not be null", overrides);
        assertTrue("Overrides map should be empty initially", overrides.isEmpty());

        // Create a dummy conversion pair and a mock Convert implementation
        ConversionPair pair = new Converter.ConversionPair(String.class, Integer.class);
        @SuppressWarnings("unchecked")
        Convert<Integer> mockConvert = (Convert<Integer>) mock(Convert.class);

        // Put the mock into the map
        overrides.put(pair, mockConvert);

        // Retrieve the map again and verify it reflects the change
        Map<ConversionPair, Convert<?>> overridesAgain = options.getConverterOverrides();

        // The same map instance should be returned
        assertSame("getConverterOverrides should return the same map instance", overrides, overridesAgain);

        // The map should now contain the entry we added
        assertTrue("Overrides map should contain the added pair", overridesAgain.containsKey(pair));
        assertEquals("The stored Convert should be the mock we added", mockConvert, overridesAgain.get(pair));
    }
}
