package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.util.Locale;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocale(Object, Converter)}.
 *
 * The original test passed a plain {@code String} as the source object.
 * The current implementation of {@code MapConversions.toLocale} expects the
 * source to be either a {@code Map} (containing the keys {@code language},
 * {@code country} and optionally {@code variant}) or a {@code Locale}
 * instance.  Passing a {@code String} caused a {@code ClassCastException}
 * because the method tried to cast the argument to {@code Map} without
 * checking its type.  The test has been updated to supply a {@code Map}
 * representation for the simple string case.
 */
public class MapConversions_toLocale_23_STest {

    @Test
    public void testToLocaleFromMap() {
        // -----------------------------------------------------------------
        // 1) Simple Map conversion – no Converter needed.
        // -----------------------------------------------------------------
        Map<String, Object> simpleMap = new CompactLinkedMap();
        simpleMap.put("language", "de");
        simpleMap.put("country", "DE");

        Locale fromMap = MapConversions.toLocale(simpleMap, null);
        assertEquals(new Locale("de", "DE"), fromMap);
    }

    @Test
    public void testToLocaleFromComplexMapWithConverter() {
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

        Locale fromComplexMap = MapConversions.toLocale(map, mockConverter);
        assertEquals(new Locale("fr", "CA", "POSIX"), fromComplexMap);
    }
}
