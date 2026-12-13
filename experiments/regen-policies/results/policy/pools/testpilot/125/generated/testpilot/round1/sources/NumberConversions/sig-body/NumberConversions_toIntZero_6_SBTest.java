package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toIntZero_6_SBTest {

    @Test
    public void testToIntZero() {
        // Arrange: create a mock Converter to verify that it is never used
        Converter mockConverter = mock(Converter.class);

        // Act & Assert: various inputs should all return Integer zero
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(null, null));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero("123", null));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(456, mockConverter));
        assertEquals(Integer.valueOf(0), NumberConversions.toIntZero(new Object(), mockConverter));

        // Verify that the mock converter was never interacted with
        verifyZeroInteractions(mockConverter);
    }
}
