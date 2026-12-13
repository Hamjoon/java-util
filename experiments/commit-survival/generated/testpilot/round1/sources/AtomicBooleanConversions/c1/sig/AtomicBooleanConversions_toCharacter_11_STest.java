package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AtomicBooleanConversions_toCharacter_11_STest {

    @Test
    public void testToCharacter() {
        // Arrange – create true/false atomic booleans and plain Booleans
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Boolean trueObj = Boolean.TRUE;
        Boolean falseObj = Boolean.FALSE;

        // Act – convert using the method under test (converter argument is not needed for these cases)
        Character charFromTrueAtomic = AtomicBooleanConversions.toCharacter(trueAtomic, null);
        Character charFromFalseAtomic = AtomicBooleanConversions.toCharacter(falseAtomic, null);
        Character charFromTrueObj = AtomicBooleanConversions.toCharacter(trueObj, null);
        Character charFromFalseObj = AtomicBooleanConversions.toCharacter(falseObj, null);

        // Assert – results are non‑null characters, each is either 'T' or 'F',
        // and true/false conversions produce different characters.
        assertNotNull(charFromTrueAtomic);
        assertNotNull(charFromFalseAtomic);
        assertNotNull(charFromTrueObj);
        assertNotNull(charFromFalseObj);

        assertThat(charFromTrueAtomic, anyOf(is('T'), is('F')));
        assertThat(charFromFalseAtomic, anyOf(is('T'), is('F')));
        assertThat(charFromTrueObj, anyOf(is('T'), is('F')));
        assertThat(charFromFalseObj, anyOf(is('T'), is('F')));

        // The character for true must differ from the character for false
        assertNotEquals(charFromTrueAtomic, charFromFalseAtomic);
        assertNotEquals(charFromTrueObj, charFromFalseObj);

        // The conversion of a Boolean should be consistent with the conversion of an AtomicBoolean
        assertEquals(charFromTrueAtomic, charFromTrueObj);
        assertEquals(charFromFalseAtomic, charFromFalseObj);
    }
}
