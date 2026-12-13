package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.CommonValues;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 * The method is expected to ignore its arguments and always return {@link CommonValues#FLOAT_ZERO}.
 */
public class NumberConversions_toFloatZero_10_SBTest {

    @Test
    public void testToFloatZero() {
        // Arrange – create a mock Converter (it should never be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method with a variety of input values
        Float resultFromNull      = NumberConversions.toFloatZero(null, mockConverter);
        Float resultFromInt       = NumberConversions.toFloatZero(123, mockConverter);
        Float resultFromString    = NumberConversions.toFloatZero("456.78", mockConverter);
        Float resultFromObject    = NumberConversions.toFloatZero(new Object(), mockConverter);
        Float resultFromFloatZero = NumberConversions.toFloatZero(Float.valueOf(0f), mockConverter);

        // Assert – all results must be the same constant instance
        Float expected = CommonValues.FLOAT_ZERO;
        assertSame("Result should be the shared constant instance", expected, resultFromNull);
        assertSame("Result should be the shared constant instance", expected, resultFromInt);
        assertSame("Result should be the shared constant instance", expected, resultFromString);
        assertSame("Result should be the shared constant instance", expected, resultFromObject);
        assertSame("Result should be the shared constant instance", expected, resultFromFloatZero);

        // Additionally verify the value is exactly 0.0f
        assertThat(resultFromNull, is(0.0f));
        assertThat(resultFromInt, is(0.0f));
        assertThat(resultFromString, is(0.0f));
        assertThat(resultFromObject, is(0.0f));
        assertThat(resultFromFloatZero, is(0.0f));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
