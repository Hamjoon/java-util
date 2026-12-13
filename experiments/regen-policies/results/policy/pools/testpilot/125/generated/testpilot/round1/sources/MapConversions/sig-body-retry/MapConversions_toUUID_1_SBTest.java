package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link MapConversions#toUUID(Object, Converter)}.
 */
public class MapConversions_toUUID_1_SBTest {

    @Test
    public void testToUUID() {
        // --------------------------------------------------------------------
        // Scenario 1 – map contains a direct UUID entry.
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expectedUuid = UUID.fromString(uuidString);

        // Mock the conversion of the string to a UUID.
        when(converter.convert(eq(uuidString), eq(UUID.class))).thenReturn(expectedUuid);

        Map<String, Object> mapWithUuid = new CompactMap<>();
        // The constant name used inside MapConversions is "UUID".
        mapWithUuid.put("UUID", uuidString);

        Object result1 = MapConversions.toUUID(mapWithUuid, converter);
        assertEquals("When the map contains a UUID entry the converted UUID should be returned",
                expectedUuid, result1);

        // --------------------------------------------------------------------
        // Scenario 2 – map contains most‑significant and least‑significant bits.
        // --------------------------------------------------------------------
        Converter converter2 = Mockito.mock(Converter.class);
        long most = 0x1122334455667788L;
        long least = 0x99AABBCCDDEEFF00L;
        UUID expectedFromBits = new UUID(most, least);

        // Mock the conversion of the bit values to long (the Converter may be asked for Long.class or long.class).
        when(converter2.convert(eq(most), eq(Long.class))).thenReturn(most);
        when(converter2.convert(eq(most), eq(long.class))).thenReturn(most);
        when(converter2.convert(eq(least), eq(Long.class))).thenReturn(least);
        when(converter2.convert(eq(least), eq(long.class))).thenReturn(least);

        Map<String, Object> mapWithBits = new CompactMap<>();
        // The constant names used inside MapConversions are "mostSigBits" and "leastSigBits".
        mapWithBits.put("mostSigBits", most);
        mapWithBits.put("leastSigBits", least);

        Object result2 = MapConversions.toUUID(mapWithBits, converter2);
        assertEquals("When the map contains most/least bits the constructed UUID should be returned",
                expectedFromBits, result2);
    }
}
