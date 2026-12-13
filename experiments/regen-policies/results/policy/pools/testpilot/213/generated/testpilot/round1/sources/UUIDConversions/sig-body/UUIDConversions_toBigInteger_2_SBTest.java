package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.UUID;

public class UUIDConversions_toBigInteger_2_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = UUID.fromString(uuidString);
        BigInteger expected = new BigInteger(uuidString.replace("-", ""), 16);

        // Act & Assert – UUID instance
        BigInteger fromUuid = UUIDConversions.toBigInteger(uuid, mockConverter);
        assertEquals("Conversion from UUID instance failed", expected, fromUuid);

        // Act & Assert – String with hyphens
        BigInteger fromStringWithHyphens = UUIDConversions.toBigInteger(uuidString, mockConverter);
        assertEquals("Conversion from hyphenated String failed", expected, fromStringWithHyphens);

        // Act & Assert – String without hyphens
        String uuidNoHyphens = uuidString.replace("-", "");
        BigInteger fromStringNoHyphens = UUIDConversions.toBigInteger(uuidNoHyphens, mockConverter);
        assertEquals("Conversion from non‑hyphenated String failed", expected, fromStringNoHyphens);

        // Act & Assert – Null input should throw NullPointerException
        try {
            UUIDConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
