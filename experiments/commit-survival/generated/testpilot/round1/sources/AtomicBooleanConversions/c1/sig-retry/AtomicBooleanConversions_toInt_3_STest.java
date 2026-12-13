package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toInt(Object, Converter)}.
 */
public class AtomicBooleanConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter (the implementation does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should throw NullPointerException (current implementation does not guard against null)
        try {
            AtomicBooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException for null source");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Act & Assert – true AtomicBoolean should be converted to 1
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        assertEquals("AtomicBoolean true should convert to 1",
                Integer.valueOf(1), AtomicBooleanConversions.toInt(trueAtomic, mockConverter));

        // Act & Assert – false AtomicBoolean should be converted to 0
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        assertEquals("AtomicBoolean false should convert to 0",
                Integer.valueOf(0), AtomicBooleanConversions.toInt(falseAtomic, mockConverter));

        // Act & Assert – plain Boolean true/false are also accepted (if the implementation supports it)
        assertEquals("Boolean TRUE should convert to 1",
                Integer.valueOf(1), AtomicBooleanConversions.toInt(Boolean.TRUE, mockConverter));
        assertEquals("Boolean FALSE should convert to 0",
                Integer.valueOf(0), AtomicBooleanConversions.toInt(Boolean.FALSE, mockConverter));

        // Act & Assert – an unsupported type should result in null
        assertNull("Unsupported type should return null",
                AtomicBooleanConversions.toInt("not a boolean", mockConverter));
    }
}
