package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toInstant_32_STest {

    @Test
    public void testToInstant() {
        // ----- 1. Direct conversion from a Map representation of an Instant -----
        // The MapConversions implementation expects a Map with the keys "epochSecond" and optionally "nano".
        Map<String, Object> instantMap = new HashMap<>();
        instantMap.put("epochSecond", 1_234L);          // seconds since epoch
        instantMap.put("nano", 0);                     // nanosecond adjustment
        Instant expectedFromMap = Instant.ofEpochSecond(1_234L, 0);

        // The converter is not needed for a Map, but we pass a mock to verify it is NOT used.
        Converter mockConverter = mock(Converter.class);
        Instant resultFromMap = MapConversions.toInstant(instantMap, mockConverter);
        assertEquals("Map should be converted to the correct Instant", expectedFromMap, resultFromMap);
        // Verify that the converter was never invoked for a Map instance.
        verifyNoInteractions(mockConverter);

        // ----- 2. Fallback conversion using the supplied Converter -----
        String stringValue = "ignored‑by‑MapConversions";
        Instant expectedFromConverter = Instant.ofEpochSecond(9_876_543L);
        // Stub the mock to return a known Instant when asked to convert the string.
        when(mockConverter.convert(stringValue, Instant.class)).thenReturn(expectedFromConverter);
        Instant resultFromConverter = MapConversions.toInstant(stringValue, mockConverter);
        assertEquals("When MapConversions cannot handle the type, it should delegate to the Converter",
                     expectedFromConverter, resultFromConverter);
        // Verify that the converter was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(stringValue, Instant.class);

        // ----- 3. Null handling -----
        assertNull("Null input should result in null Instant", MapConversions.toInstant(null, mockConverter));
    }
}
