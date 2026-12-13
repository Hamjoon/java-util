package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.util.Locale;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocale(Object, Converter)}.
 */
public class MapConversions_toLocale_23_STest {

    @Test
    public void testToLocale() {
        // -----------------------------------------------------------------
        // 1) Simple String conversion – no Converter needed.
        // -----------------------------------------------------------------
        Locale fromString = MapConversions.toLocale("de_DE", null);
        assertEquals(new Locale("de", "DE"), fromString);

        // -----------------------------------------------------------------
        // 2) Map conversion – the Converter is used to turn map values into
        //    Strings before constructing the Locale.
        // -----------------------------------------------------------------
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("language", "fr");
        map.put("country", "CA");
        map.put("variant", "POSIX");

        // Mock a Converter that simply returns the supplied value when asked
        // to convert to String.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("fr"), Mockito.eq(String.class)))
               .thenReturn("fr");
        Mockito.when(mockConverter.convert(Mockito.eq("CA"), Mockito.eq(String.class)))
               .thenReturn("CA");
        Mockito.when(mockConverter.convert(Mockito.eq("POSIX"), Mockito.eq(String.class)))
               .thenReturn("POSIX");

        Locale fromMap = MapConversions.toLocale(map, mockConverter);
        assertEquals(new Locale("fr", "CA", "POSIX"), fromMap);
    }
}
