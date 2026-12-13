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
        // Arrange: create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method with both true and false Boolean values
        Double resultTrue = BooleanConversions.toDouble(Boolean.TRUE, mockConverter);
        Double resultFalse = BooleanConversions.toDouble(Boolean.FALSE, mockConverter);

        // Assert: verify the returned Double values are correct
        assertEquals(Double.valueOf(1.0), resultTrue);
        assertEquals(Double.valueOf(0.0), resultFalse);

        // Additional Hamcrest assertions for readability
        assertThat(resultTrue, Matchers.is(1.0));
        assertThat(resultFalse, Matchers.is(0.0));
    }
}
