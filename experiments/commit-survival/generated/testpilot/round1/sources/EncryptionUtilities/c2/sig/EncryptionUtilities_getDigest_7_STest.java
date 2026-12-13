package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

public class EncryptionUtilities_getDigest_7_STest {

    @Test
    public void testGetDigest() {
        // Arrange
        String algorithm = "SHA-256";

        // Act
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);

        // Assert
        assertNotNull("The returned MessageDigest should not be null", digest);
        assertEquals("The MessageDigest should be for the requested algorithm",
                     algorithm, digest.getAlgorithm());
    }
}
