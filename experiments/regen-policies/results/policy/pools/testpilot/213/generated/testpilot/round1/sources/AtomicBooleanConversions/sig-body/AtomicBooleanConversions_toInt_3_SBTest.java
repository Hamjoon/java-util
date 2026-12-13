package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toInt(Object, Converter)}.
 */
public class AtomicBooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        Integer intTrue = AtomicBooleanConversions.toInt(trueBool, mockConverter);
        Integer intFalse = AtomicBooleanConversions.toInt(falseBool, mockConverter);

        // Assert
        assertEquals(Integer.valueOf(1), intTrue);
        assertEquals(Integer.valueOf(0), intFalse);

        // Verify that a non‑AtomicBoolean argument results in a ClassCastException
        try {
            AtomicBooleanConversions.toInt("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean argument");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
