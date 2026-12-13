package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Instant;
import java.sql.Timestamp;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class InstantConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        Instant now = Instant.now();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Timestamp result = InstantConversions.toTimestamp(now, mockConverter);

        // Assert – correct conversion
        assertEquals(Timestamp.from(now), result);

        // Assert – the converter is not used (no interactions)
        // Using verifyNoInteractions which is available in all supported Mockito versions
        Mockito.verifyNoInteractions(mockConverter);

        // Act & Assert – passing a non‑Instant should throw ClassCastException
        boolean exceptionThrown = false;
        try {
            InstantConversions.toTimestamp("not an instant", mockConverter);
        } catch (ClassCastException e) {
            exceptionThrown = true;
        }
        assertTrue("Expected ClassCastException when input is not an Instant", exceptionThrown);
    }
}
