package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import org.hamcrest.Matchers;                     // <-- added import
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tests for {@link ReflectionUtils#getAllConstructors(Class)}.
 */
public class ReflectionUtils_getAllConstructors_21_STest {

    // A class with a variety of constructors (public, protected, package‑private, private)
    static class SampleClass {
        public SampleClass() {}
        protected SampleClass(int a) {}
        SampleClass(String s) {}               // package‑private
        private SampleClass(double d, String s) {}
    }

    // A class that declares no constructors (should get the implicit public no‑arg constructor)
    static class NoCtorClass { }

    @Test
    public void testGetAllConstructors() {
        // ---- Test SampleClass -------------------------------------------------
        Constructor<?>[] sampleCtors = ReflectionUtils.getAllConstructors(SampleClass.class);
        assertNotNull("Result should not be null", sampleCtors);
        assertEquals("SampleClass should have exactly 4 constructors", 4, sampleCtors.length);

        // Build a readable description for each constructor to make assertions easier
        Set<String> sampleSignatures = Arrays.stream(sampleCtors)
                .map(c -> {
                    String mods = Modifier.toString(c.getModifiers());
                    String params = Arrays.stream(c.getParameterTypes())
                            .map(Class::getSimpleName)
                            .collect(Collectors.joining(","));
                    // If there are no modifiers (package‑private) avoid the leading space
                    String signature = mods.isEmpty()
                            ? String.format("%s(%s)", c.getName(), params)
                            : String.format("%s %s(%s)", mods, c.getName(), params);
                    return signature.trim();               // normalise any stray spaces
                })
                .collect(Collectors.toSet());

        // Expected signatures (order is irrelevant)
        Set<String> expectedSampleSignatures = new HashSet<>(Arrays.asList(
                "public " + SampleClass.class.getName() + "()",
                "protected " + SampleClass.class.getName() + "(int)",
                SampleClass.class.getName() + "(String)",               // package‑private has no modifier string
                "private " + SampleClass.class.getName() + "(double,String)"
        ));

        // Normalise the empty‑modifier case (package‑private) to match the generated string
        expectedSampleSignatures = expectedSampleSignatures.stream()
                .map(s -> s.replaceAll("^\\s+", "")) // remove leading space if any
                .collect(Collectors.toSet());

        assertThat("All expected constructors must be present for SampleClass",
                sampleSignatures, Matchers.containsInAnyOrder(expectedSampleSignatures.toArray()));

        // ---- Test NoCtorClass -------------------------------------------------
        Constructor<?>[] noCtorCtors = ReflectionUtils.getAllConstructors(NoCtorClass.class);
        assertNotNull("Result should not be null for NoCtorClass", noCtorCtors);
        assertEquals("NoCtorClass should have exactly 1 constructor (the implicit public no‑arg)", 1, noCtorCtors.length);

        Constructor<?> ctor = noCtorCtors[0];
        assertTrue("Constructor should be public", Modifier.isPublic(ctor.getModifiers()));
        assertEquals("Constructor should have no parameters", 0, ctor.getParameterCount());
    }
}
