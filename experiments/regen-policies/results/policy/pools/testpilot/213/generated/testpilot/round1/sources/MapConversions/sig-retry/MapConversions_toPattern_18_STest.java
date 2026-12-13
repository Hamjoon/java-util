package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class MapConversions_toPattern_18_STest {

    @Test
    public void testToPattern() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a java.util.regex.Pattern
        //    the same instance must be returned and the Converter must not be used.
        // -----------------------------------------------------------------
        Pattern original = Pattern.compile("xyz");
        Converter mockConverter1 = Mockito.mock(Converter.class);
        Pattern resultFromPattern = MapConversions.toPattern(original, mockConverter1);
        assertSame("Should return the original Pattern instance", original, resultFromPattern);
        // No interaction with the mock is expected.
        Mockito.verifyNoInteractions(mockConverter1);

        // -----------------------------------------------------------------
        // 2. When the source object is a CharSequence (String) it should be
        //    compiled with no flags.
        // -----------------------------------------------------------------
        String regex = "a*b+";
        Converter mockConverter2 = Mockito.mock(Converter.class);
        Pattern resultFromString = MapConversions.toPattern(regex, mockConverter2);
        assertNotNull("Resulting Pattern must not be null", resultFromString);
        assertEquals("Pattern source must match the input string", regex, resultFromString.pattern());
        assertEquals("Default flags should be 0", 0, resultFromString.flags());

        // -----------------------------------------------------------------
        // 3. When the source object is a Map containing "pattern" and "flags"
        //    entries the method must compile the pattern using the supplied flags.
        //    The flags value is obtained via the Converter.
        // -----------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();
        map.put("pattern", "def");
        map.put("flags", Pattern.CASE_INSENSITIVE); // the raw flag value (int)

        Converter mockConverter3 = Mockito.mock(Converter.class);
        // Stub the conversion of the "flags" entry to an Integer.
        Mockito.when(mockConverter3.convertIfNecessary(
                Integer.valueOf(Pattern.CASE_INSENSITIVE), Integer.class))
                .thenReturn(Integer.valueOf(Pattern.CASE_INSENSITIVE));

        Pattern resultFromMap = MapConversions.toPattern(map, mockConverter3);
        assertNotNull("Resulting Pattern from map must not be null", resultFromMap);
        assertEquals("Pattern source must be taken from the map", "def", resultFromMap.pattern());
        assertTrue("Compiled pattern must contain the CASE_INSENSITIVE flag",
                (resultFromMap.flags() & Pattern.CASE_INSENSITIVE) != 0);

        // Verify that the converter was actually consulted for the flags entry.
        Mockito.verify(mockConverter3).convertIfNecessary(
                Integer.valueOf(Pattern.CASE_INSENSITIVE), Integer.class);
    }
}
