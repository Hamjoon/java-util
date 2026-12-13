package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.Assert.*;

public class MapConversions_toUUID_1_STest {

    @Test
    public void testToUUID() {
        // Mock Converter – not used by the current implementation but required by the signature.
        // Stub the conversion map to avoid a NullPointerException inside MapConversions.toUUID.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getConversionMap()).thenReturn(new HashMap<>());

        // 1. Null input should return null
        assertNull("Null input must return null", MapConversions.toUUID(null, mockConverter));

        // 2. Input already a UUID should be returned unchanged (same instance)
        UUID original = UUID.randomUUID();
        Object uuidResult = MapConversions.toUUID(original, mockConverter);
        assertSame("UUID instance should be returned unchanged", original, uuidResult);

        // 3. Valid UUID string should be converted to the corresponding UUID
        String uuidString = original.toString();
        Object fromString = MapConversions.toUUID(uuidString, mockConverter);
        assertTrue("Result from String must be a UUID", fromString instanceof UUID);
        assertEquals("UUID parsed from String must equal original", original, fromString);

        // 4. 16‑byte array representing the UUID should be converted correctly
        byte[] bytes = new byte[16];
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        buffer.putLong(original.getMostSignificantBits());
        buffer.putLong(original.getLeastSignificantBits());

        Object fromBytes = MapConversions.toUUID(bytes, mockConverter);
        assertTrue("Result from byte[] must be a UUID", fromBytes instanceof UUID);
        assertEquals("UUID built from byte[] must equal original", original, fromBytes);

        // 5. Unsupported type should cause IllegalArgumentException
        try {
            MapConversions.toUUID(Integer.valueOf(42), mockConverter);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
