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
        // Mock Converter – the implementation does not use it, but we provide a dummy.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Test with a real UUID instance.
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        BigInteger expectedFromUuid = new BigInteger("123e4567e89b12d3a456426655440000", 16);
        assertEquals("UUID conversion failed", expectedFromUuid,
                UUIDConversions.toBigInteger(uuid, mockConverter));

        // 2. Test with a plain String containing hyphens.
        String stringWithHyphens = "dead-beef-0011";
        BigInteger expectedFromString = new BigInteger("deadbeef0011", 16);
        assertEquals("String conversion failed", expectedFromString,
                UUIDConversions.toBigInteger(stringWithHyphens, mockConverter));

        // 3. Test with a custom object whose toString() returns a hyphenated hex string.
        Object customObject = new Object() {
            @Override
            public String toString() {
                return "abcd-ef01";
            }
        };
        BigInteger expectedFromCustom = new BigInteger("abcdef01", 16);
        assertEquals("Custom object conversion failed", expectedFromCustom,
                UUIDConversions.toBigInteger(customObject, mockConverter));
    }
}
