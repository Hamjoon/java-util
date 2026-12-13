package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuilder(Object, Converter)}.
 */
public class StringConversions_toStringBuilder_46_STest {

    @Test
    public void testToStringBuilder() {
        // ------------------------------------------------------------
        // Arrange – a simple collection containing a single Integer.
        // ------------------------------------------------------------
        java.util.List<Integer> list = java.util.Collections.singletonList(42);

        // ------------------------------------------------------------
        // Arrange – a mock Converter that pretends to convert the Integer
        //           to a custom String representation.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation of StringConversions may request the conversion
        // to any target type (String, CharSequence, Object, etc.).  We therefore
        // accept any Class argument and return the same stubbed value.
        Mockito.when(mockConverter.convert(Mockito.eq(42), Mockito.any(Class.class)))
               .thenReturn("forty-two");

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        StringBuilder sb = StringConversions.toStringBuilder(list, mockConverter);

        // ------------------------------------------------------------
        // Assert – the mock Converter must have been called for the element.
        // ------------------------------------------------------------
        // We only care that it was called with the correct source value; the
        // exact target class is implementation‑dependent, so we verify with
        // any(Class) matcher.
        Mockito.verify(mockConverter).convert(Mockito.eq(42), Mockito.any(Class.class));

        // ------------------------------------------------------------
        // Assert – the resulting StringBuilder must contain the mocked
        //           conversion result.  The exact surrounding format is
        //           implementation‑dependent, so we only check that the
        //           custom string appears somewhere in the output.
        // ------------------------------------------------------------
        assertNotNull("StringBuilder should not be null", sb);
        String result = sb.toString();
        assertThat("Result should contain the mocked conversion", result,
                   Matchers.containsString("forty-two"));

        // ------------------------------------------------------------
        // Additional sanity check – a null source should be rendered as
        // the literal string "null".
        // ------------------------------------------------------------
        StringBuilder nullSb = StringConversions.toStringBuilder(null, mockConverter);
        assertEquals("null", nullSb.toString());
    }
}
