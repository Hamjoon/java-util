package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Short trueResult = AtomicBooleanConversions.toShort(trueAtomic, mockConverter);
        Short falseResult = AtomicBooleanConversions.toShort(falseAtomic, mockConverter);

        // Assert normal conversion
        assertEquals(Short.valueOf((short) 1), trueResult);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Assert that a non‑AtomicBoolean argument causes a ClassCastException
        try {
            AtomicBooleanConversions.toShort("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
