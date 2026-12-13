package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toBoolean_7_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Object notAtomic = "not an atomic boolean";

        // Act & Assert – true value
        boolean resultTrue = AtomicBooleanConversions.toBoolean(trueAtomic, mockConverter);
        assertTrue("AtomicBoolean true should convert to true", resultTrue);

        // Act & Assert – false value
        boolean resultFalse = AtomicBooleanConversions.toBoolean(falseAtomic, mockConverter);
        assertFalse("AtomicBoolean false should convert to false", resultFalse);

        // Act & Assert – non‑AtomicBoolean should throw ClassCastException
        try {
            AtomicBooleanConversions.toBoolean(notAtomic, mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
