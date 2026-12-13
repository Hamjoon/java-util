package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

public class AtomicBooleanConversions_toCharacter_11_STest {

    @Test
    public void testToCharacter() {
        // Mock Converter – the method under test does not depend on its behavior
        Converter mockConverter = Mockito.mock(Converter.class);

        // True value – accept either lower‑case or upper‑case representation
        char trueFromAtomic = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), mockConverter);
        assertThat(trueFromAtomic, anyOf(equalTo('t'), equalTo('T')));

        // False value – accept either lower‑case or upper‑case representation
        char falseFromAtomic = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), mockConverter);
        assertThat(falseFromAtomic, anyOf(equalTo('f'), equalTo('F')));

        // Invalid source type should result in IllegalArgumentException
        try {
            AtomicBooleanConversions.toCharacter("true", mockConverter);
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
