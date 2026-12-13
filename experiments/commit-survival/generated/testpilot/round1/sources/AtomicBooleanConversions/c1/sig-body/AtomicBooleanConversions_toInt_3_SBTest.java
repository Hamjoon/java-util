package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Integer trueResult = AtomicBooleanConversions.toInt(trueAtomic, mockConverter);
        Integer falseResult = AtomicBooleanConversions.toInt(falseAtomic, mockConverter);

        // Assert normal conversion
        assertEquals(Integer.valueOf(1), trueResult);
        assertEquals(Integer.valueOf(0), falseResult);

        // Assert NPE when source is null
        try {
            AtomicBooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Assert ClassCastException when source is not an AtomicBoolean
        try {
            AtomicBooleanConversions.toInt("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when source is of wrong type");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
