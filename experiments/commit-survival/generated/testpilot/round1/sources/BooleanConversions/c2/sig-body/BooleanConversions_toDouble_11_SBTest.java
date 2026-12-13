package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class BooleanConversions_toDouble_11_SBTest {

    @Test
    public void testToDouble() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to 1.0
        Double trueResult = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        assertEquals(Double.valueOf(1.0), trueResult);
        assertThat(trueResult, Matchers.comparesEqualTo(1.0));

        // Act & Assert – false should map to 0.0
        Double falseResult = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);
        assertEquals(Double.valueOf(0.0), falseResult);
        assertThat(falseResult, Matchers.comparesEqualTo(0.0));

        // Act & Assert – null should throw NullPointerException (unboxing null)
        try {
            BooleanConversions.toDouble(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException e) {
            // expected
        }

        // Act & Assert – non‑Boolean should throw ClassCastException
        try {
            BooleanConversions.toDouble("true", mockConverter);
            fail("Expected ClassCastException when converting non‑Boolean");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
