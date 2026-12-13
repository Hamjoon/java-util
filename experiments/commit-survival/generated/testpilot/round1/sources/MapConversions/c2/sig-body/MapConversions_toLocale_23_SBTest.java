package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocale_23_SBTest {

    @Test
    public void testToLocale() {
        // Arrange – create a map that contains all locale components
        Map<String, String> map = new CompactLinkedMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY,  "US");
        map.put(MapConversions.SCRIPT,   "Latn");
        map.put(MapConversions.VARIANT,  "POSIX");

        // Mock a Converter that simply returns the supplied value unchanged
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("en",   String.class)).thenReturn("en");
        Mockito.when(converter.convert("US",   String.class)).thenReturn("US");
        Mockito.when(converter.convert("Latn", String.class)).thenReturn("Latn");
        Mockito.when(converter.convert("POSIX",String.class)).thenReturn("POSIX");

        // Act – invoke the method under test
        Locale locale = MapConversions.toLocale(map, converter);

        // Assert – verify that the Locale was built correctly
        assertEquals("en",    locale.getLanguage());
        assertEquals("US",    locale.getCountry());
        assertEquals("Latn",  locale.getScript());
        assertEquals("POSIX", locale.getVariant());
    }
}
