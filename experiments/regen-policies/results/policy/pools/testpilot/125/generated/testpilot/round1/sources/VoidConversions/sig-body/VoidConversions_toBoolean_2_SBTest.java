package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toBoolean(Object, Converter)}.
 */
public class VoidConversions_toBoolean_2_SBTest {

    @Test
    public void testToBoolean() {
        // --------------------------------------------------------------------
        // 1. When the source object is already a Boolean the method should return it
        //    unchanged and must not invoke the supplied Converter.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Boolean fromBoolean = Boolean.TRUE;

        Boolean resultFromBoolean = VoidConversions.toBoolean(fromBoolean, mockConverter);
        assertEquals("Boolean source should be returned unchanged", Boolean.TRUE, resultFromBoolean);
        // No interaction with the converter is expected.
        Mockito.verifyZeroInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. When the source object is not a Boolean the method should delegate to
        //    the Converter.  We stub the converter to return Boolean.TRUE for the
        //    specific input and verify that the delegation occurs.
        // --------------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        String stringInput = "true";

        // Stub: converting the string "true" to Boolean yields Boolean.TRUE
        Mockito.when(delegatingConverter.convert(stringInput, Boolean.class))
               .thenReturn(Boolean.TRUE);

        Boolean resultFromString = VoidConversions.toBoolean(stringInput, delegatingConverter);
        assertEquals("String \"true\" should be converted to Boolean.TRUE via the Converter",
                     Boolean.TRUE, resultFromString);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(delegatingConverter).convert(stringInput, Boolean.class);

        // --------------------------------------------------------------------
        // 3. A null source should be treated as Boolean.FALSE.  The converter must
        //    not be consulted for a null value.
        // --------------------------------------------------------------------
        Boolean resultFromNull = VoidConversions.toBoolean(null, delegatingConverter);
        assertEquals("Null source should be converted to Boolean.FALSE", Boolean.FALSE, resultFromNull);
        // No additional interaction with the converter for the null case.
        Mockito.verifyNoMoreInteractions(delegatingConverter);
    }
}
