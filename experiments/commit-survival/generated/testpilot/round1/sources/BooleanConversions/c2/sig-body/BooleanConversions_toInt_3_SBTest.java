package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange: create a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to 1
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(1), trueResult);

        // Act & Assert: false should map to 0
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, mockConverter);
        assertEquals(Integer.valueOf(0), falseResult);

        // Act & Assert: null should throw NullPointerException (due to unboxing)
        try {
            BooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
