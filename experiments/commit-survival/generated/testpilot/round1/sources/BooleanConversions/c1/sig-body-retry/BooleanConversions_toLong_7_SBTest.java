package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // true -> LONG_ONE
        Long trueResult = BooleanConversions.toLong(Boolean.TRUE, null);
        assertEquals(CommonValues.LONG_ONE, trueResult);

        // false -> LONG_ZERO
        Long falseResult = BooleanConversions.toLong(Boolean.FALSE, null);
        assertEquals(CommonValues.LONG_ZERO, falseResult);

        // Converter argument is ignored – verify no interaction
        Converter mockConverter = Mockito.mock(Converter.class);
        Long trueResultWithMock = BooleanConversions.toLong(Boolean.TRUE, mockConverter);
        assertEquals(CommonValues.LONG_ONE, trueResultWithMock);
        // Updated to the correct Mockito method for verifying no interactions
        Mockito.verifyNoInteractions(mockConverter);

        // Null input should throw NullPointerException (cast to Boolean fails)
        try {
            BooleanConversions.toLong(null, null);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
