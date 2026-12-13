package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean() {
        // -----------------------------------------------------------------
        // 1. Direct Boolean value – should be returned unchanged and the
        //    converter must not be invoked.
        // -----------------------------------------------------------------
        Boolean direct = MapConversions.toBoolean(Boolean.TRUE, null);
        assertEquals(Boolean.TRUE, direct);

        // -----------------------------------------------------------------
        // 2. Simple non‑Map value (String) – the method should delegate to the
        //    supplied Converter.  We mock the Converter to return a known
        //    Boolean for a given String.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        Boolean fromString = MapConversions.toBoolean("yes", mockConverter);
        assertTrue(fromString);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("yes", Boolean.class);

        // -----------------------------------------------------------------
        // 3. Map input – MapConversions extracts the first entry value (the
        //    implementation of fromMap does that) and then asks the
        //    Converter to turn it into a Boolean.
        // -----------------------------------------------------------------
        Map<String, Object> map = new CompactMap<>();
        map.put("anyKey", "no");               // value that needs conversion
        Mockito.when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);
        Boolean fromMap = MapConversions.toBoolean(map, mockConverter);
        assertFalse(fromMap);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("no", Boolean.class);
    }
}
