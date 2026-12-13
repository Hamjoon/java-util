package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toByte(Object, Converter)}.
 */
public class AtomicBooleanConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (not used for AtomicBoolean conversion)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – true AtomicBoolean
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        Byte trueResult = AtomicBooleanConversions.toByte(trueAtomic, mockConverter);

        // Act – false AtomicBoolean
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Byte falseResult = AtomicBooleanConversions.toByte(falseAtomic, mockConverter);

        // Act – null input
        Byte nullResult = AtomicBooleanConversions.toByte(null, mockConverter);

        // Assert – true should map to (byte)1
        assertNotNull("Result for true AtomicBoolean must not be null", trueResult);
        assertEquals("True AtomicBoolean should convert to byte value 1", Byte.valueOf((byte) 1), trueResult);

        // Assert – false should map to (byte)0
        assertNotNull("Result for false AtomicBoolean must not be null", falseResult);
        assertEquals("False AtomicBoolean should convert to byte value 0", Byte.valueOf((byte) 0), falseResult);

        // Assert – null input should return null
        assertNull("Null input should result in null output", nullResult);

        // Verify that the mock Converter was never interacted with (conversion is handled directly)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
