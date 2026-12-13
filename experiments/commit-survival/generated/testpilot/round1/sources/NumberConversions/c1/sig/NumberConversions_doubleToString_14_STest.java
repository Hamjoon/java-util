package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NumberConversions_doubleToString_14_STest {

    @Test
    public void testDoubleToString() {
        // Arrange: create a mock Converter that pretends to convert any input to a Double value
        Converter mockConverter = mock(Converter.class);
        Double expectedDouble = 123.456;
        when(mockConverter.convert(any(), eq(Double.class))).thenReturn(expectedDouble);

        // Act: invoke the method under test
        String result = NumberConversions.doubleToString("any input", mockConverter);

        // Assert: the returned string should be the standard Double string representation
        assertThat(result, is(expectedDouble.toString()));

        // Verify that the converter was actually used for conversion
        verify(mockConverter, times(1)).convert(any(), eq(Double.class));
    }
}
