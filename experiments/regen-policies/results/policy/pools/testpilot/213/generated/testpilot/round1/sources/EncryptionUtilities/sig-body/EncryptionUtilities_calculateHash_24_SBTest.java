package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SBTest {

    @Test
    public void testCalculateHash() {
        // ----- Test null input returns null -----
        MessageDigest dummyDigest = Mockito.mock(MessageDigest.class);
        assertNull("calculateHash should return null when the byte array is null",
                EncryptionUtilities.calculateHash(dummyDigest, null));

        // ----- Test normal operation -----
        // Prepare test data
        byte[] input = "sample text".getBytes(StandardCharsets.UTF_8);
        byte[] fakeDigest = new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF };

        // Mock MessageDigest to return the fake digest
        MessageDigest mockDigest = Mockito.mock(MessageDigest.class);
        // update should do nothing (default for void methods)
        Mockito.doNothing().when(mockDigest).update(Mockito.eq(input));
        // digest should return the predetermined byte array
        Mockito.when(mockDigest.digest()).thenReturn(fakeDigest);

        // Expected result using the real ByteUtilities.encode implementation
        String expected = ByteUtilities.encode(fakeDigest);

        // Call the method under test
        String actual = EncryptionUtilities.calculateHash(mockDigest, input);

        // Verify that the digest was computed correctly
        assertEquals("The hash string returned by calculateHash is not as expected", expected, actual);

        // Verify that MessageDigest.update was called exactly once with the correct bytes
        Mockito.verify(mockDigest, Mockito.times(1)).update(Mockito.eq(input));
        // Verify that MessageDigest.digest was called exactly once
        Mockito.verify(mockDigest, Mockito.times(1)).digest();
    }
}
