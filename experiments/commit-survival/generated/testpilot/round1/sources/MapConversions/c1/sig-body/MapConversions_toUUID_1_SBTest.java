package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.util.Map;
import java.util.UUID;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toUUID(Object, Converter)}.
 */
public class MapConversions_toUUID_1_SBTest {

    @Test
    public void testToUUID() {
        // -------------------------------------------------
        // Scenario 1: map contains a "UUID" entry.
        // -------------------------------------------------
        Converter converter1 = Mockito.mock(Converter.class);
        String uuidString = "550e8400-e29b-41d4-a716-446655440000";
        UUID expectedUuid = UUID.fromString(uuidString);

        // Mock conversion of the string to a UUID.
        Mockito.when(converter1.convert(uuidString, UUID.class)).thenReturn(expectedUuid);

        Map<String, Object> mapWithUuid = new CompactLinkedMap<>();
        mapWithUuid.put(MapConversions.UUID, uuidString);

        Object result1 = MapConversions.toUUID(mapWithUuid, converter1);
        assertSame("The returned object should be the UUID produced by the converter",
                expectedUuid, result1);
        Mockito.verify(converter1).convert(uuidString, UUID.class);

        // -------------------------------------------------
        // Scenario 2: map contains most/least significant bits.
        // -------------------------------------------------
        Converter converter2 = Mockito.mock(Converter.class);
        Long mostSig = 0x1234567890ABCDEFL;
        Long leastSig = 0x0FEDCBA098765432L;

        // Mock conversion of the bit values to primitive longs.
        Mockito.when(converter2.convert(mostSig, long.class)).thenReturn(mostSig);
        Mockito.when(converter2.convert(leastSig, long.class)).thenReturn(leastSig);

        Map<String, Object> mapWithBits = new CompactLinkedMap<>();
        mapWithBits.put(MapConversions.MOST_SIG_BITS, mostSig);
        mapWithBits.put(MapConversions.LEAST_SIG_BITS, leastSig);

        Object result2 = MapConversions.toUUID(mapWithBits, converter2);
        assertTrue("Result should be a UUID instance", result2 instanceof UUID);
        UUID uuidFromBits = (UUID) result2;
        assertEquals("Most significant bits should match", mostSig.longValue(), uuidFromBits.getMostSignificantBits());
        assertEquals("Least significant bits should match", leastSig.longValue(), uuidFromBits.getLeastSignificantBits());

        Mockito.verify(converter2).convert(mostSig, long.class);
        Mockito.verify(converter2).convert(leastSig, long.class);
    }
}
