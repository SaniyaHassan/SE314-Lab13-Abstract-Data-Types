/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 *
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 *
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    /*
     * Testing ConcreteEdgesGraph...
     */

    // Testing strategy for ConcreteEdgesGraph.toString()
    //   empty graph, vertices but no edges, vertices and edges
    //   the output must not depend on the order things were added in
    //   vertices() must not let a client reach into the rep

    @Test
    public void testToStringEmptyGraph() {
        assertEquals("vertices [], edges []", new ConcreteEdgesGraph().toString());
    }

    @Test
    public void testToStringVerticesOnly() {
        Graph<String> graph = new ConcreteEdgesGraph();
        graph.add("b");
        graph.add("a");
        assertEquals("vertices [a, b], edges []", graph.toString());
    }

    @Test
    public void testToStringVerticesAndEdges() {
        Graph<String> graph = new ConcreteEdgesGraph();
        graph.set("b", "c", 2);
        graph.set("a", "b", 3);
        assertEquals("vertices [a, b, c], edges [a -> b (3), b -> c (2)]",
                graph.toString());
    }

    @Test
    public void testToStringDoesNotDependOnInsertionOrder() {
        Graph<String> one = new ConcreteEdgesGraph();
        one.set("a", "b", 3);
        one.set("b", "c", 2);
        Graph<String> other = new ConcreteEdgesGraph();
        other.set("b", "c", 2);
        other.set("a", "b", 3);
        assertEquals("expected the same abstract value to print the same way",
                one.toString(), other.toString());
    }

    @Test
    public void testVerticesIsNotTheRep() {
        Graph<String> graph = new ConcreteEdgesGraph();
        graph.add("a");
        assertThrows(UnsupportedOperationException.class,
                () -> graph.vertices().add("b"));
        assertEquals("expected the graph to be unchanged",
                "vertices [a], edges []", graph.toString());
    }

    /*
     * Testing Edge...
     */

    // Testing strategy for Edge
    //   the constructor: valid arguments, null source, null target, zero
    //     weight, negative weight
    //   getSource(), getTarget(), getWeight(): read back what was built
    //   toString(): one edge, including a self loop

    @Test
    public void testEdgeObservers() {
        Edge edge = new Edge("a", "b", 3);
        assertEquals("a", edge.getSource());
        assertEquals("b", edge.getTarget());
        assertEquals(3, edge.getWeight());
    }

    @Test
    public void testEdgeRejectsNullEndpoints() {
        assertThrows(IllegalArgumentException.class, () -> new Edge(null, "b", 3));
        assertThrows(IllegalArgumentException.class, () -> new Edge("a", null, 3));
    }

    @Test
    public void testEdgeRejectsNonPositiveWeight() {
        assertThrows(IllegalArgumentException.class, () -> new Edge("a", "b", 0));
        assertThrows(IllegalArgumentException.class, () -> new Edge("a", "b", -1));
    }

    @Test
    public void testEdgeToString() {
        assertEquals("a -> b (3)", new Edge("a", "b", 3).toString());
        assertEquals("a -> a (5)", new Edge("a", "a", 5).toString());
    }

}
