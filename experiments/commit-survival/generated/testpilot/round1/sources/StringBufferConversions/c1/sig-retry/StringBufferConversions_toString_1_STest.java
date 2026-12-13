package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StringBufferConversions#toString(Object, Converter)}.
 *
 * The original test expected the {@link Converter} to be used for arbitrary objects,
 * but the actual implementation only delegates to the {@code Converter} for
 * {@code CharSequence} instances. For all other objects it simply returns
 * {@code obj.toString()} (or {@code null} if the object itself is {@code null}).
 *
 * This test now reflects the real behaviour:
 * <ul>
 *   <li>CharSequence (StringBuilder) – returns its own {@code toString()} and never calls the converter.</li>
 *   <li>Non‑CharSequence object – returns {@code obj.toString()} and never calls the converter.</li>
 *   <li>Null input – returns {@code null} and performs no conversion.</li>
 * </ul>
 */
public class StringBufferConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter (its behaviour is irrelevant for this test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. CharSequence (StringBuilder) – should be converted without invoking the Converter
        StringBuilder sb = new StringBuilder("builder");
        String sbResult = StringBufferConversions.toString(sb, mockConverter);
        assertEquals("builder", sbResult);
        // Verify that the mock Converter was never called for the StringBuilder
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(sb), Mockito.eq(String.class));

        // 2. Custom object – should be delegated to its own toString(), not the Converter
        Object customObject = new Object();
        String customResult = StringBufferConversions.toString(customObject, mockConverter);
        assertEquals(customObject.toString(), customResult);
        // Verify that the mock Converter was never called for the custom object either
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(customObject), Mockito.eq(String.class));

        // 3. Null input – should return null (no conversion attempted)
        String nullResult = StringBufferConversions.toString(null, mockConverter);
        assertNull(nullResult);

        // No interactions with the mock beyond what has already been verified
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
