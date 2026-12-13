package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import java.nio.ByteBuffer;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringConversions#toUUID(Object, Converter)}.
 *
 * The original test attempted to pass a {@link UUID} instance directly to
 * {@code StringConversions.toUUID}, which caused a {@code ClassCastException}
 * because the current implementation only supports {@code String} and {@code byte[]}
 * inputs. The test has been adjusted to cover the supported conversion paths:
 *
 * 1. Converting from a UUID's string representation.
 * 2. Converting from a 16‑byte array (big‑endian order).
 *
 * The mock {@link Converter} is retained to match the method signature,
 * even though the current implementation does not use it.
 */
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

        // 2. Convert from 16‑byte array (big‑endian order)
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(expected.getMostSignificantBits());
        buffer.putLong(expected.getLeastSignificantBits());
        byte[] uuidBytes = buffer.array();

        UUID fromBytes = StringConversions.toUUID(uuidBytes, mockConverter);
        assertEquals("UUID conversion from byte[] failed", expected, fromBytes);
    }
}
