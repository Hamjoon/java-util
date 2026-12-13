package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toByte(Object, Converter)}.
 */
public class AtomicBooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true value should map to Byte 1
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        Byte trueResult = AtomicBooleanConversions.toByte(trueFlag, mockConverter);
        assertEquals(Byte.valueOf((byte) 1), trueResult);

        // Act & Assert – false value should map to Byte 0
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        Byte falseResult = AtomicBooleanConversions.toByte(falseFlag, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), falseResult);
    }
}
