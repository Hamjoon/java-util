package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toFloat_5_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Float trueResult = AtomicBooleanConversions.toFloat(trueAtomic, mockConverter);
        Float falseResult = AtomicBooleanConversions.toFloat(falseAtomic, mockConverter);

        // Assert
        assertEquals(Float.valueOf(1.0f), trueResult);
        assertEquals(Float.valueOf(0.0f), falseResult);
    }
}
