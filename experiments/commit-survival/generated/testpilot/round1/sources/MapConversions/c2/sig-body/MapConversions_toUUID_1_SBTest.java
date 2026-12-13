package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toUUID_1_SBTest {

    @Test
    public void testToUUID() {
        // ------------------------------------------------------------
        // 1) Map contains a direct UUID entry (key = MapConversions.UUID)
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expectedUuid = UUID.fromString(uuidString);

        // the converter should be asked to convert the string to UUID.class
        when(mockConverter.convert(eq(uuidString), eq(UUID.class))).thenReturn(expectedUuid);

        CompactLinkedMap<String, Object> mapWithUuid = new CompactLinkedMap<>();
        mapWithUuid.put(MapConversions.UUID, uuidString);

        Object result1 = MapConversions.toUUID(mapWithUuid, mockConverter);
        assertTrue("Result should be a UUID", result1 instanceof UUID);
        assertEquals("UUID should be converted from the string value", expectedUuid, result1);

        // ------------------------------------------------------------
        // 2) Map contains mostSigBits and leastSigBits entries (no direct UUID)
        // ------------------------------------------------------------
        reset(mockConverter); // clear previous interactions

        long most = 0x1122334455667788L;
        long least = 0x99AABBCCDDEEFF00L;
        UUID expectedFromBits = new UUID(most, least);

        // the converter should be asked to convert the raw values to long.class
        when(mockConverter.convert(eq(most), eq(long.class))).thenReturn(most);
        when(mockConverter.convert(eq(least), eq(long.class))).thenReturn(least);

        CompactLinkedMap<String, Object> mapWithBits = new CompactLinkedMap<>();
        mapWithBits.put(MapConversions.MOST_SIG_BITS, most);
        mapWithBits.put(MapConversions.LEAST_SIG_BITS, least);

        Object result2 = MapConversions.toUUID(mapWithBits, mockConverter);
        assertTrue("Result should be a UUID", result2 instanceof UUID);
        assertEquals("UUID should be built from most/least bits", expectedFromBits, result2);

        // Verify that the converter was called exactly twice (once for each bit)
        verify(mockConverter, times(1)).convert(eq(most), eq(long.class));
        verify(mockConverter, times(1)).convert(eq(least), eq(long.class));
    }
}
