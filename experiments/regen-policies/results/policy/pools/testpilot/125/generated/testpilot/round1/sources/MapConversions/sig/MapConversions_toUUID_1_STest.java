package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class MapConversions_toUUID_1_STest {

    @Test
    public void testToUUID() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that we can verify interactions with
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);

        // ------------------------------------------------------------
        // 1) When the source is already a UUID, the same instance should be returned
        //    and the Converter must not be invoked.
        // ------------------------------------------------------------
        UUID originalUuid = UUID.randomUUID();
        Object resultFromUuid = MapConversions.toUUID(originalUuid, mockConverter);
        assertSame("Should return the original UUID instance unchanged", originalUuid, resultFromUuid);
        verify(mockConverter, never()).convert(any(Class.class), any());

        // ------------------------------------------------------------
        // 2) When the source is a valid UUID string, the method should parse it
        //    itself (no delegation to the Converter) and return the correct UUID.
        // ------------------------------------------------------------
        String uuidString = originalUuid.toString();
        Object resultFromString = MapConversions.toUUID(uuidString, mockConverter);
        assertTrue("Result should be a UUID", resultFromString instanceof UUID);
        assertEquals("Parsed UUID must equal the original", originalUuid, resultFromString);
        verify(mockConverter, never()).convert(any(Class.class), any());

        // ------------------------------------------------------------
        // 3) When the source is of an unsupported type (e.g., Integer), the method
        //    must delegate to the Converter. We set up the mock to return a known UUID.
        // ------------------------------------------------------------
        Integer unsupported = 42;
        UUID uuidFromInt = UUID.nameUUIDFromBytes(unsupported.toString().getBytes());
        when(mockConverter.convert(eq(UUID.class), eq(unsupported))).thenReturn(uuidFromInt);

        Object resultFromInt = MapConversions.toUUID(unsupported, mockConverter);
        assertTrue("Result should be a UUID", resultFromInt instanceof UUID);
        assertEquals("Converter‑provided UUID must be returned", uuidFromInt, resultFromInt);
        verify(mockConverter, times(1)).convert(eq(UUID.class), eq(unsupported));

        // ------------------------------------------------------------
        // 4) Null input should yield null without invoking the Converter.
        // ------------------------------------------------------------
        Object resultFromNull = MapConversions.toUUID(null, mockConverter);
        assertNull("Null input must produce null output", resultFromNull);
        verify(mockConverter, never()).convert(eq(UUID.class), isNull());
    }
}
