package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toFloat_10_SBTest {

    @Test
    public void testToFloat() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to Float 1.0f
        Float trueResult = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(Float.valueOf(1.0f), trueResult);
        assertThat(trueResult, Matchers.is(Float.valueOf(1.0f)));

        // Act & Assert: false should map to Float 0.0f
        Float falseResult = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(0.0f), falseResult);
        assertThat(falseResult, Matchers.is(Float.valueOf(0.0f)));

        // Verify that a non‑Boolean argument causes a ClassCastException
        try {
            BooleanConversions.toFloat("not a boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑Boolean object");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
