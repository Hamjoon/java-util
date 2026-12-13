package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;
import static org.mockito.Mockito.*;

public class MapConversions_toInstant_32_STest {

    @Test
    public void testToInstant() {
        // ----- 1. Direct conversion from java.util.Date -----
        Date date = new Date(1_234L);                     // epoch milli 1234
        Instant expectedFromDate = Instant.ofEpochMilli(1_234L);
        // The converter is not needed for a Date, but we pass a mock to verify it is NOT used.
        Converter mockConverter = mock(Converter.class);
        Instant resultFromDate = MapConversions.toInstant(date, mockConverter);
        assertEquals("Date should be converted to the same epoch milli Instant", expectedFromDate, resultFromDate);
        // Verify that the converter was never invoked for a Date instance.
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
