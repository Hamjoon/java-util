package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaError;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import com.cedarsoftware.util.GraphComparator.ID;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.List;

/**
 * Simple POJO used for the test.
 */
class MyClass {
    private final int id;
    private String value;

    MyClass(int id, String value) {
        this.id = id;
        this.value = value;
    }

    public int getId() {
        return id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    // Equality based on id and value – useful for assertions
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MyClass)) return false;
        MyClass other = (MyClass) o;
        return this.id == other.id && ((this.value == null && other.value == null) ||
                (this.value != null && this.value.equals(other.value)));
    }

    @Override
    public int hashCode() {
        return id * 31 + (value == null ? 0 : value.hashCode());
    }

    @Override
    public String toString() {
        return "MyClass{id=" + id + ", value='" + value + "'}";
    }
}

/**
 * Tests that {@link GraphComparator#getJavaDeltaProcessor()} returns a functional
 * DeltaProcessor capable of applying the deltas produced by {@link GraphComparator#compare}.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SDUTest {

    @Test
    public void testGetJavaDeltaProcessor() {
        // Arrange – create source and target graphs containing a single MyClass instance
        MyClass source = new MyClass(1, "old");
        MyClass target = new MyClass(1, "new");

        List<MyClass> sourceGraph = Collections.singletonList(source);
        List<MyClass> targetGraph = Collections.singletonList(target);

        // ID fetcher – extracts the unique identifier from a MyClass instance
        ID idFetcher = obj -> {
            if (obj instanceof MyClass) {
                return ((MyClass) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj);
        };

        // Act – compute the delta between the two graphs
        List<Delta> deltas = GraphComparator.compare(sourceGraph, targetGraph, idFetcher);

        // Verify that a delta was indeed generated (the value field changed)
        assertThat(deltas, Matchers.not(Matchers.empty()));
        // The delta list should contain exactly one command (a SET on the "value" property)
        // We don't assert the internal structure of Delta here because it is library‑specific,
        // but we ensure that the processor can handle it without error.

        // Obtain the Java DeltaProcessor
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("DeltaProcessor should not be null", processor);

        // Apply the delta to the source graph using the processor
        List<DeltaError> errors = GraphComparator.applyDelta(sourceGraph, deltas, idFetcher, processor);

        // Assert that no errors occurred during processing
        assertThat(errors, Matchers.empty());

        // Finally, verify that the source object was updated to match the target
        assertEquals("The source object's value should be updated by the processor",
                target.getValue(), source.getValue());

        // Also verify that the whole objects are now equal (id unchanged, value updated)
        assertEquals("Source and target objects should be equal after delta application",
                target, source);
    }
}
