package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Short trueResult = AtomicBooleanConversions.toShort(trueAtomic, mockConverter);
        Short falseResult = AtomicBooleanConversions.toShort(falseAtomic, mockConverter);

        // Assert
        assertEquals(Short.valueOf((short) 1), trueResult);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Verify that a non‑AtomicBoolean argument throws ClassCastException
        try {
            AtomicBooleanConversions.toShort("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
