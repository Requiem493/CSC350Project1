package search;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Stack;
import subway.Station;
import subway.SubwayMap;

public class Search {
    /* DO NOT MODIFY THE HEADERS OF ANY OF THESE FUNCTIONS */

    // Uninformed Search algorithms

    public static Node breadthFirstSearch(Problem problem) {
        Node startNode = new Node(problem.getInitial());

        if (problem.goalTest(startNode.getState())) {
            return startNode;
        }

        Queue<Node> frontier = new LinkedList<>();
        frontier.add(startNode);

        HashSet<State> explored = new HashSet<>();
        explored.add(startNode.getState());

        int nodesVisited = 0;

        while (!frontier.isEmpty()) {
            Node current = frontier.poll();
            nodesVisited++;

            for (Node child : current.expand(problem)) {
                if (problem.goalTest(child.getState())) {
                    System.out.println("Total cost: " + child.getPathCost());
                    System.out.println("Nodes visited: " + nodesVisited);
                    return child;
                }

                if (!explored.contains(child.getState())) {
                    explored.add(child.getState());
                    frontier.add(child);
                }
            }
        }

        System.out.println("No solution found.");
        return null;
    }

    public static Node depthFirstSearch(Problem problem) {
        Stack<Node> frontier = new Stack<>();
        HashSet<State> explored = new HashSet<>();
        int nodesVisited = 0;

        frontier.push(new Node(problem.getInitial()));

        while (!frontier.isEmpty()) {
            Node node = frontier.pop();
            nodesVisited++;

            if (problem.goalTest(node.getState())) {
                System.out.println("Nodes visited: " + nodesVisited);
                return node;
            }

            if (!explored.contains(node.getState())) {
                explored.add(node.getState());

                for (Node child : node.expand(problem)) {
                    if (!explored.contains(child.getState())) {
                        frontier.push(child);
                    }
                }
            }
        }

        System.out.println("No solution found.");
        return null;
    }

    public static Node uniformCostSearch(Problem problem) {
        Node root = new Node(problem.getInitial());
        HashSet<State> explored = new HashSet<>();
        PriorityQueue<Node> priorityQueue = new PriorityQueue<>(
            (a, b) -> Double.compare(a.getPathCost(), b.getPathCost())
        );

        priorityQueue.add(root);
        int nodesVisited = 0;

        while (!priorityQueue.isEmpty()) {
            Node current = priorityQueue.poll();
            nodesVisited++;

            if (problem.goalTest(current.getState())) {
                System.out.println("Nodes visited: " + nodesVisited);
                return current;
            }

            if (!explored.contains(current.getState())) {
                explored.add(current.getState());

                for (Node child : current.expand(problem)) {
                    if (!explored.contains(child.getState())) {
                        priorityQueue.add(child);
                    }
                }
            }
        }

        System.out.println("No solution found.");
        return null;
    }

    // Informed (Heuristic) Search

    public static Node aStarSearch(Problem problem) {
        Node root = new Node(problem.getInitial());
        HashSet<State> explored = new HashSet<>();

        PriorityQueue<Node> frontier = new PriorityQueue<>(
            (a, b) -> Double.compare(
                a.getPathCost() + problem.h(a),
                b.getPathCost() + problem.h(b)
            )
        );

        frontier.add(root);
        int nodesVisited = 0;

        while (!frontier.isEmpty()) {
            Node current = frontier.poll();
            nodesVisited++;

            if (problem.goalTest(current.getState())) {
                System.out.println("Nodes visited: " + nodesVisited);
                return current;
            }

            if (!explored.contains(current.getState())) {
                explored.add(current.getState());

                for (Node child : current.expand(problem)) {
                    if (!explored.contains(child.getState())) {
                        frontier.add(child);
                    }
                }
            }
        }

        System.out.println("No solution found.");
        return null;
    }

    // Main
    public static void main(String[] args) {

        String city      = args[0].toLowerCase();
        String algorithm = args[1].toLowerCase();
        String startName = args[2];

        // goalName only needed for subway, not eight puzzle
        String goalName = args.length >= 4 ? args[3] : "";

        // optional 5th argument: walking radius in km (Q6)
        double distance = 0;
        if (args.length == 5) {
            distance = Double.parseDouble(args[4]);
        }

        Problem problem = null;

        try {
            if (city.equals("eight")) {
                problem = new EightPuzzleProblem(startName);

            } else if (city.equals("boston") || city.equals("london")) {
                SubwayMap map;
                if (city.equals("boston")) {
                    map = SubwayMap.buildBostonMap();
                } else {
                    map = SubwayMap.buildLondonMap();
                }

                // FIX: was declared as State - must be Station since
                // getStationByName() returns a Station object, not a State object
                Station startStation = map.getStationByName(startName);
                Station goalStation  = map.getStationByName(goalName);

                if (startStation == null) {
                    System.out.println("Start station not found: " + startName);
                    return;
                }
                if (goalStation == null) {
                    System.out.println("Goal station not found: " + goalName);
                    return;
                }

                if (distance > 0) {
                    problem = new SearchProblem(map, startStation, goalStation, distance);
                } else {
                    problem = new SearchProblem(map, startStation, goalStation);
                }

            } else {
                System.out.println("Unknown city: " + city);
                return;
            }

        } catch (Exception e) {
            System.out.println("Error building problem: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // run the chosen algorithm
        Node solution = null;
        if (algorithm.equals("bfs")) {
            solution = breadthFirstSearch(problem);
        } else if (algorithm.equals("dfs")) {
            solution = depthFirstSearch(problem);
        } else if (algorithm.equals("ucs")) {
            solution = uniformCostSearch(problem);
        } else if (algorithm.equals("astar")) {
            solution = aStarSearch(problem);
        } else {
            System.out.println("Unknown algorithm: " + algorithm);
            return;
        }

        // print the path and total cost
        if (solution != null) {
            ArrayList<Node> path = solution.path();
            System.out.println("Path:");
            for (Node n : path) {
                System.out.println("  " + n.getState().getName());
            }
            System.out.println("Total cost: " + solution.getPathCost());
        } else {
            System.out.println("No solution found.");
        }
    }
}