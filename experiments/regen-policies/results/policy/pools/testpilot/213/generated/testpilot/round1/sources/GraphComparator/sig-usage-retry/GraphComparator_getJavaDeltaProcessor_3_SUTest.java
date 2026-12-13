package com.cedarsoftware.util;

import com.cedarsoftware.util.GraphComparator;
import com.cedarsoftware.util.GraphComparator.Delta;
import com.cedarsoftware.util.GraphComparator.DeltaProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Tests that {@link GraphComparator#getJavaDeltaProcessor()} returns a functional
 * {@link DeltaProcessor} capable of applying the deltas produced by {@link GraphComparator#compare(Object, Object, GraphComparator.ID)}.
 */
public class GraphComparator_getJavaDeltaProcessor_3_SUTest {

    /**
     * Simple POJO used for the graph comparison.
     * <p>
     * It is declared as a static nested class (instead of a local class) and provides a
     * no‑arg constructor as well as setters for all mutable properties. This matches the
     * expectations of {@link GraphComparator#getJavaDeltaProcessor()}, which uses Java‑Bean
     * conventions (default constructor + getters/setters) when applying ADD and UPDATE deltas.
     */
    public static class Simple {
        private int id;
        private String value;

        /** No‑arg constructor required by the Java delta processor. */
        public Simple() {
        }

        public Simple(int id, String value) {
            this.id = id;
            this.value = value;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Simple)) return false;
            Simple s = (Simple) o;
            return id == s.id && java.util.Objects.equals(value, s.value);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(id, value);
        }

        @Override
        public String toString() {
            return "Simple{id=" + id + ", value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testGetJavaDeltaProcessor() {
        // -----------------------------------------------------------------
        // Build source and target graphs
        // -----------------------------------------------------------------
        List<Simple> source = new ArrayList<>();
        source.add(new Simple(1, "a")); // will be updated
        source.add(new Simple(2, "c")); // will be removed

        List<Simple> target = new ArrayList<>();
        target.add(new Simple(1, "b")); // new value for id 1
        target.add(new Simple(3, "d")); // new element (add)

        // -----------------------------------------------------------------
        // ID fetcher required by GraphComparator
        // -----------------------------------------------------------------
        GraphComparator.ID idFetcher = obj -> {
            if (obj instanceof Simple) {
                return ((Simple) obj).getId();
            }
            throw new IllegalArgumentException("Unsupported type: " + obj);
        };

        // -----------------------------------------------------------------
        // Produce the delta list
        // -----------------------------------------------------------------
        List<Delta> deltas = GraphComparator.compare(source, target, idFetcher);
        // Expect three deltas: UPDATE (id 1), REMOVE (id 2), ADD (id 3)
        assertThat("Delta list size", deltas, Matchers.hasSize(3));

        // -----------------------------------------------------------------
        // Retrieve the Java delta processor and verify it is not null
        // -----------------------------------------------------------------
        DeltaProcessor processor = GraphComparator.getJavaDeltaProcessor();
        assertNotNull("Processor should not be null", processor);

        // -----------------------------------------------------------------
        // Apply the deltas to the source graph
        // -----------------------------------------------------------------
        List<?> errors = GraphComparator.applyDelta(source, deltas, idFetcher, processor);
        assertTrue("Applying deltas should produce no errors", errors == null || errors.isEmpty());

        // -----------------------------------------------------------------
        // Verify that the source graph now matches the target graph (order‑independent)
        // -----------------------------------------------------------------
        source.sort(Comparator.comparingInt(Simple::getId));
        target.sort(Comparator.comparingInt(Simple::getId));
        assertEquals("Source graph should equal target graph after delta application", target, source);
    }
}
