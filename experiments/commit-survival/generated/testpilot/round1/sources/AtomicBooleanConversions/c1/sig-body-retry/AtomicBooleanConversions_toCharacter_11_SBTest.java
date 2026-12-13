package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toCharacter_11_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – create mocks for Converter and its options
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.trueChar()).thenReturn('T');
        Mockito.when(mockOptions.falseChar()).thenReturn('F');

        // Act – true value
        Character resultTrue = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), mockConverter);
        // Act – false value
        Character resultFalse = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), mockConverter);

        // Assert – verify the correct characters are returned
        assertThat(resultTrue, is('T'));
        assertThat(resultFalse, is('F'));

        // Verify that the converter's options were queried exactly twice (once per call)
        Mockito.verify(mockConverter, Mockito.times(2)).getOptions();
        // trueChar() is only called for the true case, falseChar() only for the false case
        Mockito.verify(mockOptions, Mockito.times(1)).trueChar();
        Mockito.verify(mockOptions, Mockito.times(1)).falseChar();
    }
}
