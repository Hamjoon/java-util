package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class MapConversions_toLocale_23_SBTest {

    @Test
    public void testToLocale() {
        // Arrange – create a map that contains all locale components
        Map<String, String> map = new HashMap<>();
        map.put(MapConversions.LANGUAGE, "en");
        map.put(MapConversions.COUNTRY, "US");
        map.put(MapConversions.SCRIPT, "Latn");
        map.put(MapConversions.VARIANT, "POSIX");

        // Mock a Converter that simply returns the supplied value when asked for a String
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Locale actual = MapConversions.toLocale(map, converter);

        // Build the expected Locale using the same builder logic
        Locale expected = new Locale.Builder()
                .setLanguage("en")
                .setRegion("US")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        // Assert – the Locale produced by toLocale matches the expected one
        assertEquals(expected, actual);
    }
}
