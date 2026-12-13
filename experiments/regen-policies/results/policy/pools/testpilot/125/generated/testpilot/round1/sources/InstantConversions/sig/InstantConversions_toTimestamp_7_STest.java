package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class InstantConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // ---------- 1. Known type conversion (Instant) ----------
        // A mock Converter that should NOT be used for a supported source type.
        Converter mockForSupported = Mockito.mock(Converter.class);

        Instant now = Instant.now();
        Timestamp expectedFromInstant = Timestamp.from(now);

        Timestamp actualFromInstant = InstantConversions.toTimestamp(now, mockForSupported);
        assertEquals("Instant should be converted to Timestamp with same epoch millis",
                expectedFromInstant, actualFromInstant);

        // Verify that the mock Converter was never consulted for a supported type.
        verifyZeroInteractions(mockForSupported);

        // ---------- 2. Fallback conversion for an unsupported type ----------
        // A different mock that will be used for the fallback path.
        Converter mockForFallback = Mockito.mock(Converter.class);
        Object unknownSource = new Object();
        Timestamp fallbackTimestamp = new Timestamp(123_456_789L);

        // Configure the mock to return the fallback Timestamp when asked to convert the unknown source.
        when(mockForFallback.convert(eq(unknownSource), eq(Timestamp.class))).thenReturn(fallbackTimestamp);

        Timestamp actualFromUnknown = InstantConversions.toTimestamp(unknownSource, mockForFallback);
        assertSame("Fallback conversion should return the Timestamp supplied by the Converter",
                fallbackTimestamp, actualFromUnknown);

        // Verify that the mock Converter was invoked exactly once with the expected arguments.
        verify(mockForFallback, times(1)).convert(eq(unknownSource), eq(Timestamp.class));
        verifyNoMoreInteractions(mockForFallback);
    }
}
