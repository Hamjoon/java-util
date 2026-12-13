package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class NumberConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter to return 123 when asked to convert the String "123" to Integer
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        // Act & Assert – numeric input should be converted directly, without invoking the converter
        int fromNumber = NumberConversions.toInt(45, mockConverter);
        assertThat(fromNumber, is(45));

        // Act & Assert – non‑numeric input should be delegated to the converter
        int fromString = NumberConversions.toInt("123", mockConverter);
        assertThat(fromString, is(123));

        // Verify that the converter was used exactly once for the String case and never for the numeric case
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Integer.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
