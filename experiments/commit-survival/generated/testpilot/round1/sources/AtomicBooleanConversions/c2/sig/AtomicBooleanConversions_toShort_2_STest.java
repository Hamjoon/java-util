package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

/**
 * Tests for {@link AtomicBooleanConversions#toShort(Object, Converter)}.
 */
public class AtomicBooleanConversions_toShort_2_STest {

    @Test
    public void testToShort() {
        // Arrange – a mock Converter (not used by the method but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true AtomicBoolean should become Short 1
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        Short resultTrue = AtomicBooleanConversions.toShort(trueAtomic, mockConverter);
        assertEquals(Short.valueOf((short) 1), resultTrue);

        // Act & Assert – false AtomicBoolean should become Short 0
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Short resultFalse = AtomicBooleanConversions.toShort(falseAtomic, mockConverter);
        assertEquals(Short.valueOf((short) 0), resultFalse);

        // Act & Assert – non‑AtomicBoolean input should return null (graceful handling)
        Boolean plainBoolean = Boolean.TRUE;
        Short resultOther = AtomicBooleanConversions.toShort(plainBoolean, mockConverter);
        assertNull(resultOther);
    }
}
