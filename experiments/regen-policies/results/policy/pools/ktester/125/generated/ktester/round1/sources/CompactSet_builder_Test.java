package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactSet_builder_Test {

    /**
     * Builder used by the individual test methods.
     */
    private CompactSet.Builder<String> builder;

    @BeforeEach
    void setupBeforeEach() {
        // Obtain a fresh builder before each test.
        builder = CompactSet.builder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        builder = null;
    }

    @Test
    void defaultBuilderCreatesEmptySet() {
        CompactSet<String> set = builder.build();
        assertNotNull(set, "Builder should produce a non‑null CompactSet");
        assertTrue(set.isEmpty(), "Newly built set must be empty");
        assertEquals(0, set.size(), "Size of a new set must be zero");
    }

    @Test
    void caseInsensitiveBuilderBehavesCorrectly() {
        CompactSet<String> set = builder.caseSensitive(// make it case‑insensitive
        false).build();
        assertTrue(set.add("Foo"), "First insertion should succeed");
        assertFalse(set.add("Foo"), "Duplicate (case‑insensitive) insertion must fail");
        assertTrue(set.contains("foo"), "Contains should be case‑insensitive");
        assertTrue(set.contains("FOO"), "Contains should be case‑insensitive");
        assertEquals(1, set.size(), "Only one element should be stored");
    }

    @Test
    void caseSensitiveBuilderIsDefault() {
        // default is case‑sensitive
        CompactSet<String> set = builder.build();
        assertTrue(set.add("Foo"));
        assertFalse(set.add("Foo"));
        assertTrue(set.contains("Foo"));
        assertFalse(set.contains("foo"), "Default builder must be case‑sensitive");
    }

    @Test
    void sortedOrderBuilderProducesSortedIteration() {
        CompactSet<String> set = builder.sortedOrder().build();
        // Insert in non‑sorted order
        set.add("zebra");
        set.add("apple");
        set.add("monkey");
        // Collect iterator order
        List<String> iteration = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iteration.add(it.next());
        }
        List<String> expected = List.of("apple", "monkey", "zebra");
        assertEquals(expected, iteration, "Iterator must follow natural sorted order");
    }

    @Test
    void insertionOrderBuilderPreservesInsertionSequence() {
        CompactSet<String> set = builder.insertionOrder().build();
        set.add("first");
        set.add("second");
        set.add("third");
        List<String> iteration = new ArrayList<>();
        for (Iterator<String> it = set.iterator(); it.hasNext(); ) {
            iteration.add(it.next());
        }
        List<String> expected = List.of("first", "second", "third");
        assertEquals(expected, iteration, "Iterator must follow insertion order");
    }

    @Test
    void builderRejectsCompactSizeBelowTwo() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            builder.compactSize(// illegal – CompactSet requires size >= 2
            1).build();
        });
        assertTrue(ex.getMessage().contains("compactSize() must be >= 2"));
    }

    @Test
    void builderAcceptsValidCompactSize() {
        CompactSet<String> set = builder.compactSize(// valid compact size
        5).build();
        // Simple behavioural checks – the set should work normally.
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertEquals(2, set.size());
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
    }

    /**
     * Builder method should never return {@code null}.
     */
    @Test
    void builderMethodReturnsNonNullBuilder() {
        CompactSet.Builder<String> b = CompactSet.builder();
        assertNotNull(b, "CompactSet.builder() must return a non‑null Builder instance");
    }

    /**
     * The returned object must be an instance of the inner Builder class.
     */
    @Test
    void builderMethodReturnsBuilderInstance() {
        CompactSet.Builder<String> b = CompactSet.builder();
        assertTrue(b instanceof CompactSet.Builder, "Returned object should be an instance of CompactSet.Builder");
    }

    /**
     * Two successive calls must yield distinct Builder objects (reference inequality).
     */
    @Test
    void builderMethodCreatesDistinctBuilders() {
        CompactSet.Builder<String> b1 = CompactSet.builder();
        CompactSet.Builder<String> b2 = CompactSet.builder();
        assertNotSame(b1, b2, "Each call to builder() should produce a new Builder instance");
    }

    /**
     * Calling builder() must not throw any exception.
     */
    @Test
    void builderMethodDoesNotThrowException() {
        assertDoesNotThrow(() -> CompactSet.builder(), "CompactSet.builder() should complete without throwing an exception");
    }

    /**
     * The Builder class must be declared static (i.e., a static inner class).
     */
    @Test
    void builderClassIsStaticInnerClass() {
        Class<?> builderClass = CompactSet.builder().getClass();
        assertTrue(Modifier.isStatic(builderClass.getModifiers()), "CompactSet$Builder must be a static inner class");
    }

    /**
     * Distinct Builder instances should have different hashCode values.
     */
    @Test
    void distinctBuildersHaveDifferentHashCodes() {
        CompactSet.Builder<String> b1 = CompactSet.builder();
        CompactSet.Builder<String> b2 = CompactSet.builder();
        assertNotEquals(b1.hashCode(), b2.hashCode(), "Different Builder instances should produce different hashCode values");
    }

    /**
     * Distinct Builder instances must not be equal (unless Builder overrides equals).
     */
    @Test
    void distinctBuildersNotEqual() {
        CompactSet.Builder<String> b1 = CompactSet.builder();
        CompactSet.Builder<String> b2 = CompactSet.builder();
        assertFalse(b1.equals(b2), "Two Builder objects from separate calls should not be equal");
    }

    /**
     * toString() on a Builder should return a non‑null, non‑empty string.
     */
    @Test
    void builderToStringNonNullNonEmpty() {
        CompactSet.Builder<String> b = CompactSet.builder();
        String s = b.toString();
        assertNotNull(s, "Builder.toString() must not return null");
        assertFalse(s.isEmpty(), "Builder.toString() must not return an empty string");
    }

    /**
     * Fully qualified class name must match the expected value.
     */
    @Test
    void builderClassNameMatchesExpected() {
        CompactSet.Builder<String> b = CompactSet.builder();
        String fqcn = b.getClass().getName();
        assertEquals("com.cedarsoftware.util.CompactSet$Builder", fqcn, "Builder class name should be exactly 'com.cedarsoftware.util.CompactSet$Builder'");
    }
}