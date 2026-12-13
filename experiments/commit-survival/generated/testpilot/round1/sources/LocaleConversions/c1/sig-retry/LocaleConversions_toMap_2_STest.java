package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Locale;
import java.util.Map;

import static org.junit.Assert.*;

public class LocaleConversions_toMap_2_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testToMap() {
        // Arrange – a Locale with language, country and variant
        Locale locale = new Locale("en", "US", "POSIX");

        // A mock Converter that simply returns the supplied argument unchanged
        Converter mockConverter = Mockito.mock(Converter.class);
        // Converter.convert has the signature <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> {
                   // Return the source object unchanged (the first argument)
                   return (Object) invocation.getArgument(0);
               });

        // Act – convert the Locale to a Map
        Map<?, ?> result = LocaleConversions.toMap(locale, mockConverter);

        // Assert – the map is not null and contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly three entries", 3, result.size());
        assertEquals("Language entry is incorrect", "en", result.get("language"));
        assertEquals("Country entry is incorrect", "US", result.get("country"));
        assertEquals("Variant entry is incorrect", "POSIX", result.get("variant"));
    }
}
