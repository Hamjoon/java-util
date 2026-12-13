package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BooleanConversions_toLong_7_STest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (the Boolean conversion should not delegate to it)
        Converter mockConverter = mock(Converter.class);

        // Act & Assert – true should become 1L
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, mockConverter);
        assertEquals(Long.valueOf(1L), trueResult);

        // Act & Assert – false should become 0L
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, mockConverter);
        assertEquals(Long.valueOf(0L), falseResult);

        // Act & Assert – null input should return null (no conversion performed)
        Long nullResult = BooleanConversions.toLong(null, mockConverter);
        assertNull(nullResult);

        // Verify that the mock Converter was never used during the conversion
        verifyNoInteractions(mockConverter);
    }
}
