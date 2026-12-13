package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import java.nio.ByteBuffer;
import org.mockito.Mockito;

public class StringConversions_toUUID_18_STest {

    @Test
    public void testToUUID() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        UUID expected = UUID.randomUUID();

        // 1. Convert from String representation
        String uuidString = expected.toString();
        UUID fromString = StringConversions.toUUID(uuidString, mockConverter);
        assertEquals("UUID conversion from String failed", expected, fromString);

        // 2. Convert from UUID instance (should return the same instance)
        UUID fromUuid = StringConversions.toUUID(expected, mockConverter);
        assertEquals("UUID conversion from UUID instance failed", expected, fromUuid);

        // 3. Convert from 16‑byte array (big‑endian order)
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(expected.getMostSignificantBits());
        buffer.putLong(expected.getLeastSignificantBits());
        byte[] uuidBytes = buffer.array();
        UUID fromBytes = StringConversions.toUUID(uuidBytes, mockConverter);
        assertEquals("UUID conversion from byte[] failed", expected, fromBytes);
    }
}
