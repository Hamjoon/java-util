package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringBufferConversions#toString(Object, Converter)}.
 */
public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter that knows how to convert an Integer to a String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(String.class)))
               .thenReturn("five");

        // 1. Null input should return null and never touch the converter
        assertNull("Null source should produce null",
                StringBufferConversions.toString(null, mockConverter));
        Mockito.verifyNoInteractions(mockConverter);

        // 2. CharSequence (StringBuilder) should be converted via toString() without using the converter
        StringBuilder sb = new StringBuilder("hello");
        String resultFromBuilder = StringBufferConversions.toString(sb, mockConverter);
        assertThat("StringBuilder should be converted to its string representation",
                resultFromBuilder, is("hello"));
        // No interaction with the converter for CharSequence
        Mockito.verifyNoMoreInteractions(mockConverter);

        // 3. Non‑CharSequence object should be delegated to the Converter
        Object intObj = Integer.valueOf(5);
        String resultFromInt = StringBufferConversions.toString(intObj, mockConverter);
        assertThat("Converter should be used for non‑CharSequence objects",
                resultFromInt, is("five"));
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(intObj, String.class);
        // No further interactions
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
