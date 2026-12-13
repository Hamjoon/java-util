package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.util.UUID;

import static org.junit.Assert.*;

public class MapConversions_toUUID_1_STest {

    @Test
    public void testToUUID() {
        // ------------------------------------------------------------
        // Arrange – a known UUID and a mock Converter (not used by the
        // implementation for the tested inputs)
        // ------------------------------------------------------------
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        Converter mockConverter = Mockito.mock(Converter.class);

        // ------------------------------------------------------------
        // 1) Convert from a String representation
        // ------------------------------------------------------------
        Object fromString = MapConversions.toUUID(expected.toString(), mockConverter);
        assertNotNull("String conversion returned null", fromString);
        assertTrue("String conversion did not return a UUID", fromString instanceof UUID);
        assertEquals("String conversion produced wrong UUID", expected, fromString);

        // ------------------------------------------------------------
        // 2) Convert from an existing UUID instance (should be returned unchanged)
        // ------------------------------------------------------------
        Object fromUuid = MapConversions.toUUID(expected, mockConverter);
        assertSame("UUID instance should be returned unchanged", expected, fromUuid);

        // ------------------------------------------------------------
        // 3) Convert from a 16‑byte array (most‑significant then least‑significant bits)
        // ------------------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(expected.getMostSignificantBits());
        buffer.putLong(expected.getLeastSignificantBits());
        byte[] uuidBytes = buffer.array();

        Object fromBytes = MapConversions.toUUID(uuidBytes, mockConverter);
        assertNotNull("Byte‑array conversion returned null", fromBytes);
        assertTrue("Byte‑array conversion did not return a UUID", fromBytes instanceof UUID);
        assertEquals("Byte‑array conversion produced wrong UUID", expected, fromBytes);

        // ------------------------------------------------------------
        // 4) Convert from a CompactLinkedMap with the two long fields
        // ------------------------------------------------------------
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("mostSigBits", expected.getMostSignificantBits());
        map.put("leastSigBits", expected.getLeastSignificantBits());

        Object fromMap = MapConversions.toUUID(map, mockConverter);
        assertNotNull("Map conversion returned null", fromMap);
        assertTrue("Map conversion did not return a UUID", fromMap instanceof UUID);
        assertEquals("Map conversion produced wrong UUID", expected, fromMap);

        // ------------------------------------------------------------
        // 5) Null input should yield null (the method is documented to behave this way)
        // ------------------------------------------------------------
        assertNull("Null input should return null", MapConversions.toUUID(null, mockConverter));
    }
}
