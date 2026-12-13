package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed unit test for {@link NumberConversions#toFloatZero(Object, Converter)}.
 *
 * The original test failed because the generic method {@code convertIfPossible}
 * could not be resolved on the raw {@code Converter} mock.  By explicitly
 * specifying the generic type argument when stubbing the mock, the compiler can
 * locate the correct method signature.
 */
public class NumberConversions_toFloatZero_10_STest {

    @Test
    public void testToFloatZero() {
        // Arrange – create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // Successful conversion: the mock returns a Float value
        Mockito.when(converter.<Float>convertIfPossible("123.45", Float.class))
               .thenReturn(123.45f);
        Float success = NumberConversions.toFloatZero("123.45", converter);
        assertEquals(Float.valueOf(123.45f), success);

        // Failed conversion: the mock returns null, method should fall back to zero
        Mockito.when(converter.<Float>convertIfPossible("abc", Float.class))
               .thenReturn(null);
        Float failure = NumberConversions.toFloatZero("abc", converter);
        assertEquals(Float.valueOf(0.0f), failure);

        // Null input: should also return zero without invoking the converter
        Float nullInput = NumberConversions.toFloatZero(null, converter);
        assertEquals(Float.valueOf(0.0f), nullInput);
    }
}
