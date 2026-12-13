package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class VoidConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert for null input
        Boolean resultNull = VoidConversions.toBoolean(null, mockConverter);
        assertThat("Result should be Boolean.FALSE for null input", resultNull, is(Boolean.FALSE));

        // Act & Assert for a non‑null input (String)
        Boolean resultString = VoidConversions.toBoolean("true", mockConverter);
        assertThat("Result should be Boolean.FALSE for non‑null input", resultString, is(Boolean.FALSE));

        // Act & Assert for a non‑null input (Integer)
        Boolean resultInt = VoidConversions.toBoolean(1, mockConverter);
        assertThat("Result should be Boolean.FALSE for non‑null input", resultInt, is(Boolean.FALSE));

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
