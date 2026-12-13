package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class StringConversions_toTimestamp_26_SBTest {

    @Test
    public void testToTimestamp() {
        // ----- 1. Null source should produce null result -----
        Converter nullConverter = mock(Converter.class);
        // Stub getOptions() to avoid NPE inside the implementation (even though the source is null)
        ConverterOptions nullOpts = mock(ConverterOptions.class);
        when(nullOpts.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(nullConverter.getOptions()).thenReturn(nullOpts);

        assertNull("toTimestamp(null, converter) must return null",
                StringConversions.toTimestamp(null, nullConverter));

        // ----- 2. When the converter can turn the source into an Instant,
        // the returned Timestamp must contain the same epoch‑millis value -----
        Converter mockConverter = mock(Converter.class);
        // Provide a non‑null options object required by the implementation
        ConverterOptions mockOpts = mock(ConverterOptions.class);
        when(mockOpts.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(mockConverter.getOptions()).thenReturn(mockOpts);

        Instant fixedInstant = Instant.parse("2023-03-15T12:34:56.789Z");
        // The StringConversions implementation asks the converter for an Instant.class conversion.
        when(mockConverter.convert(any(), eq(Instant.class))).thenReturn(fixedInstant);

        // The actual value passed to the converter is irrelevant for this test; we use a dummy string.
        Timestamp ts = StringConversions.toTimestamp("dummy input", mockConverter);
        assertNotNull("Timestamp should not be null when conversion succeeds", ts);
        assertEquals("Timestamp epoch millis must match the Instant's epoch millis",
                fixedInstant.toEpochMilli(), ts.getTime());

        // Verify that the converter was indeed asked to convert to Instant.
        verify(mockConverter, times(1)).convert(any(), eq(Instant.class));
    }
}
