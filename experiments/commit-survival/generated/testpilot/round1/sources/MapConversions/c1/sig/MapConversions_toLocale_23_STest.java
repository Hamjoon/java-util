package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toLocale_23_STest {

    @Test
    public void testToLocale() {
        // Arrange – a map that represents a Locale and a mock Converter that simply returns the supplied value
        Map<String, Object> localeMap = new CompactLinkedMap<>();
        localeMap.put("language", "en");
        localeMap.put("country", "US");
        localeMap.put("variant", "POSIX");

        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);
        // The Converter is expected to be called for each map entry and return the same string value
        when(converter.convert("en", String.class)).thenReturn("en");
        when(converter.convert("US", String.class)).thenReturn("US");
        when(converter.convert("POSIX", String.class)).thenReturn("POSIX");

        // Act – invoke the method under test
        Locale result = MapConversions.toLocale(localeMap, converter);

        // Assert – the Locale should be built from the supplied components
        assertNotNull("Resulting Locale must not be null", result);
        assertEquals("Language component mismatch", "en", result.getLanguage());
        assertEquals("Country component mismatch", "US", result.getCountry());
        assertEquals("Variant component mismatch", "POSIX", result.getVariant());

        // Verify that the converter was used exactly once for each map entry
        verify(converter, times(1)).convert("en", String.class);
        verify(converter, times(1)).convert("US", String.class);
        verify(converter, times(1)).convert("POSIX", String.class);
        verifyNoMoreInteractions(converter);
    }
}
