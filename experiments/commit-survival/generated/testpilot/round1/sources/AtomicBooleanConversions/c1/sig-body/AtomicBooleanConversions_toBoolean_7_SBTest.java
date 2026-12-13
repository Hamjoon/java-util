package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBoolean_7_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange
        AtomicBoolean trueAb = new AtomicBoolean(true);
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal conversion
        assertTrue("AtomicBoolean true should convert to true", AtomicBooleanConversions.toBoolean(trueAb, mockConverter));
        assertFalse("AtomicBoolean false should convert to false", AtomicBooleanConversions.toBoolean(falseAb, mockConverter));

        // Act & Assert – non‑AtomicBoolean argument should throw ClassCastException
        try {
            AtomicBooleanConversions.toBoolean("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Act & Assert – null argument should throw NullPointerException
        try {
            AtomicBooleanConversions.toBoolean(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
