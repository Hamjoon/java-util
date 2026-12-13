package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

public class ByteArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        byte[] data = "Test".getBytes(StandardCharsets.UTF_8);

        // Act
        String result = ByteArrayConversions.toString(data, mockConverter);
        String nullResult = ByteArrayConversions.toString(null, mockConverter);

        // Assert
        assertEquals("Test", result);
        assertNull(nullResult);

        // Verify that the Converter was not used during the conversion
        verifyNoInteractions(mockConverter);
    }
}
