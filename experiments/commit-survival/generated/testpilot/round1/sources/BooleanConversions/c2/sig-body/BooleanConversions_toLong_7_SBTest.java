package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to 1L
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, mockConverter);
        assertEquals(Long.valueOf(1L), trueResult);

        // Act & Assert: false should map to 0L
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, mockConverter);
        assertEquals(Long.valueOf(0L), falseResult);

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a non‑Boolean argument causes a ClassCastException
        try {
            BooleanConversions.toLong("not a boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑Boolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
