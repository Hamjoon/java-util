package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.Converter;

public class AtomicBooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        AtomicBoolean trueBool = new AtomicBoolean(true);
        AtomicBoolean falseBool = new AtomicBoolean(false);

        // Act
        Short trueResult = AtomicBooleanConversions.toShort(trueBool, converter);
        Short falseResult = AtomicBooleanConversions.toShort(falseBool, converter);

        // Assert – correct conversion for true / false
        assertEquals(Short.valueOf((short) 1), trueResult);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Assert – passing a non‑AtomicBoolean should throw ClassCastException
        try {
            AtomicBooleanConversions.toShort("not an atomic boolean", converter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
