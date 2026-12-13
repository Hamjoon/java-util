package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toLong(Object, Converter)}.
 */
public class BooleanConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true Boolean should map to LONG_ONE (1L)
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, mockConverter);
        assertEquals(Long.valueOf(1L), trueResult);

        // Act & Assert – false Boolean should map to LONG_ZERO (0L)
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, mockConverter);
        assertEquals(Long.valueOf(0L), falseResult);

        // Act & Assert – passing null should throw NullPointerException (cast to Boolean then .booleanValue())
        try {
            BooleanConversions.toLong(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
