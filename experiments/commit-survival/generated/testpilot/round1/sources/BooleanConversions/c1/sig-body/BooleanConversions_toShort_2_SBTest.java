package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange: create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true Boolean should map to Short value 1
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, mockConverter);
        assertEquals(Short.valueOf((short) 1), trueResult);

        // Act & Assert: false Boolean should map to Short value 0
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, mockConverter);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Verify that a null source throws NullPointerException (as the method casts to Boolean)
        try {
            BooleanConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
