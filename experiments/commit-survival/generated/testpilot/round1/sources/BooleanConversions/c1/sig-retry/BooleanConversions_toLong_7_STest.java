package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toLong_7_STest {

    @Test
    public void testToLongTrue() {
        // Arrange – a mock Converter (the Boolean conversion should not delegate to it)
        Converter mockConverter = mock(Converter.class);

        // Act – true should become 1L
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, mockConverter);

        // Assert
        assertEquals(Long.valueOf(1L), trueResult);
        verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToLongFalse() {
        // Arrange – a mock Converter (the Boolean conversion should not delegate to it)
        Converter mockConverter = mock(Converter.class);

        // Act – false should become 0L
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, mockConverter);

        // Assert
        assertEquals(Long.valueOf(0L), falseResult);
        verifyNoInteractions(mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullThrows() {
        // Arrange – a mock Converter (the Boolean conversion should not delegate to it)
        Converter mockConverter = mock(Converter.class);

        // Act – passing null should throw NullPointerException (current implementation behavior)
        BooleanConversions.toLong(null, mockConverter);

        // No need for further assertions; the expected exception rule handles verification.
    }
}
