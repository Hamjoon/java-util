package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class BooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = mock(Converter.class);

        // Act & Assert: true should map to 1
        Integer resultTrue = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(1), resultTrue);

        // Act & Assert: false should map to 0
        Integer resultFalse = BooleanConversions.toInt(Boolean.FALSE, mockConverter);
        assertEquals(Integer.valueOf(0), resultFalse);

        // Verify that the converter was never used
        verifyZeroInteractions(mockConverter);

        // Act & Assert: passing null should throw NullPointerException
        try {
            BooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
