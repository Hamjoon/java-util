package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toLong(Object, Converter)}.
 */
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

        // Verify that the supplied Converter is never consulted for AtomicBoolean values
        Mockito.verifyNoInteractions(mockConverter);
    }
}
