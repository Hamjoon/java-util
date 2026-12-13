package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange: create a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true Boolean should map to Integer 1
        Integer trueResult = BooleanConversions.toInt(Boolean.TRUE, mockConverter);
        assertEquals(Integer.valueOf(1), trueResult);
        assertThat(trueResult, Matchers.is(1));

        // Act & Assert: false Boolean should map to Integer 0
        Integer falseResult = BooleanConversions.toInt(Boolean.FALSE, mockConverter);
        assertEquals(Integer.valueOf(0), falseResult);
        assertThat(falseResult, Matchers.is(0));

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert: passing null should throw NullPointerException (due to unboxing)
        try {
            BooleanConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
