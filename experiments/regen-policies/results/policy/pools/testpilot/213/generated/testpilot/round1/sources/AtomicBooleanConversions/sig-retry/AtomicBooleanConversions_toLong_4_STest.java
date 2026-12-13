package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        Long trueResult = AtomicBooleanConversions.toLong(trueAtomic, mockConverter);
        Long falseResult = AtomicBooleanConversions.toLong(falseAtomic, mockConverter);

        // Assert
        assertEquals(Long.valueOf(1L), trueResult);
        assertEquals(Long.valueOf(0L), falseResult);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongWithNullAtomicBoolean() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        AtomicBooleanConversions.toLong(null, mockConverter);

        // Exception is expected
    }
}
