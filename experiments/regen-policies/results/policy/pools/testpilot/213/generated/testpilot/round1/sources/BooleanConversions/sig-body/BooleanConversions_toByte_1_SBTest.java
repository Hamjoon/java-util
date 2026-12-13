package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value
        Byte trueResult = BooleanConversions.toByte(Boolean.TRUE, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), trueResult);

        // Act & Assert – false value
        Byte falseResult = BooleanConversions.toByte(Boolean.FALSE, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), falseResult);

        // Act & Assert – null should throw NullPointerException
        try {
            BooleanConversions.toByte(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
