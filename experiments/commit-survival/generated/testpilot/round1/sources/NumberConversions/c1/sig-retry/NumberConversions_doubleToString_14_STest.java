package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NumberConversions_doubleToString_14_STest {

    @Test
    public void testDoubleToString() {
        // Arrange: a known double value
        double value = 123.456;

        // Act: invoke the method under test
        String result = NumberConversions.doubleToString(value);

        // Assert: the returned string should be the standard Double string representation
        assertThat(result, is(Double.toString(value)));
    }
}
