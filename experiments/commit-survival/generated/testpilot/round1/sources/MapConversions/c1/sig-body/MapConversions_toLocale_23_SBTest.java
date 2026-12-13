package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toLocale_23_SBTest {

    @Test
    public void testToLocale() {
        // Arrange – create a map that contains all locale components
        Map<String, String> map = new CompactLinkedMap<>();
        map.put("language", "en");
        map.put("country",  "US");
        map.put("script",   "Latn");
        map.put("variant",  "POSIX");

        // Mock a Converter that simply returns the supplied value when converting to String
        Converter converter = mock(Converter.class);
        when(converter.convert(any(), eq(String.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Locale result = MapConversions.toLocale(map, converter);

        // Assert – the Locale should contain the exact values supplied in the map
        Locale expected = new Locale.Builder()
                .setLanguage("en")
                .setRegion("US")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        assertEquals("Locale language mismatch", expected.getLanguage(), result.getLanguage());
        assertEquals("Locale country mismatch", expected.getCountry(), result.getCountry());
        assertEquals("Locale script mismatch",  expected.getScript(),  result.getScript());
        assertEquals("Locale variant mismatch", expected.getVariant(), result.getVariant());

        // Verify that the converter was called for each map entry
        verify(converter).convert(eq("en"), eq(String.class));
        verify(converter).convert(eq("US"), eq(String.class));
        verify(converter).convert(eq("Latn"), eq(String.class));
        verify(converter).convert(eq("POSIX"), eq(String.class));
        verifyNoMoreInteractions(converter);
    }
}
