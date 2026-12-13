package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act & Assert – true value should become 1
        Byte trueResult = AtomicBooleanConversions.toByte(new AtomicBoolean(true), mockConverter);
        assertEquals(Byte.valueOf((byte) 1), trueResult);

        // Act & Assert – false value should become 0
        Byte falseResult = AtomicBooleanConversions.toByte(new AtomicBoolean(false), mockConverter);
        assertEquals(Byte.valueOf((byte) 0), falseResult);

        // Act & Assert – null should throw NullPointerException (cast succeeds, but get() on null fails)
        try {
            AtomicBooleanConversions.toByte(null, mockConverter);
            fail("Expected NullPointerException when converting a null AtomicBoolean");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
