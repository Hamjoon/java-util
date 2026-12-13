package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link StringConversions#toClass(String, Converter)}.
 * <p>
 * The original test failed because the {@code Options} class could not be found.
 * A minimal stub {@code Options} class is provided below, and the test now uses a
 * simple anonymous {@code Converter} implementation that returns this stub.
 */
public class StringConversions_toClass_20_SBTest {

    @Test
    public void testToClass() {
        // Arrange – create a Converter that returns an Options with the current ClassLoader
        Converter converter = new Converter() {
            @Override
            public Options getOptions() {
                return new Options(Thread.currentThread().getContextClassLoader());
            }
        };

        // Act – successful conversion of a known class name
        Class<?> clazz = StringConversions.toClass("java.lang.String", converter);

        // Assert – the returned Class should be java.lang.String
        assertEquals(String.class, clazz);

        // Act – attempt conversion of a non‑existent class name
        try {
            StringConversions.toClass("com.this.does.not.Exist", converter);
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            // Assert – exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Cannot convert String"));
        }
    }
}

/**
 * Minimal stub of the missing {@code Options} class used only for this test.
 * It provides the {@code getClassLoader()} method required by {@link StringConversions}.
 */
class Options {
    private final ClassLoader classLoader;

    Options(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    public ClassLoader getClassLoader() {
        return classLoader;
    }
}
