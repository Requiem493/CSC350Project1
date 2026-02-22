package search;

import java.util.ArrayList;
import subway.Link;
import subway.Station;
import subway.SubwayMap;

public class SearchProblem extends Problem {
    private final SubwayMap map;
    private final Station goalStation; // store actual Station object for distance calculations
    private final double radius;       // walking distance in km (0 = exact match only)

    // Q1 constructor - takes Station objects, no walking distance
    public SearchProblem(SubwayMap map, Station initial, Station goal) {
        super(new State(initial.name), new State(goal.name));
        this.map = map;
        this.goalStation = goal;
        this.radius = 0.0;
    }

    // Q6 constructor - same as Q1 but with a walking radius
    public SearchProblem(SubwayMap map, Station initial, Station goal, double radius) {
        super(new State(initial.name), new State(goal.name));
        this.map = map;
        this.goalStation = goal;
        this.radius = radius;
    }

    @Override
    public ArrayList<Tuple> successor(State state) {
        ArrayList<Tuple> result = new ArrayList<>();

        Station current = map.getStationByName(state.getName());
        if (current == null) return result;

        for (Link link : map.incidentLinks(current)) {
            Station neighbor = link.opposite(current);
            Action action = new Action(link.line);
            State nextState = new State(neighbor.name);
            result.add(new Tuple(action, nextState));
        }

        return result;
    }

    @Override
    public double pathCost(double c, State state1, Action action, State state2) {
        Station s1 = map.getStationByName(state1.getName());
        Station s2 = map.getStationByName(state2.getName());

        ArrayList<Link> linksBetween = map.getLinksBetween(s1, s2);
        double minDist = Double.MAX_VALUE;
        for (Link l : linksBetween) {
            if (l.getDistance() < minDist)
                minDist = l.getDistance();
        }
        return c + minDist;
    }

    // Q6 - overrides default goalTest to support radius-based goals
    // radius == 0 -> exact match only (Q1 behaviour preserved)
    // radius  > 0 -> accept any station within radius km of the named goal
    @Override
    public boolean goalTest(State state) {
        Station current = map.getStationByName(state.getName());
        if (current == null) return false;

        if (radius <= 0.0) {
            return state.equals(this.goal);
        }

        double dist = SubwayMap.straightLineDistance(current, goalStation);
        return dist <= radius;
    }

    @Override
    public double h(Node node) {
        Station current = map.getStationByName(node.getState().getName());
        if (current == null) return 0.0;
        return SubwayMap.straightLineDistance(current, goalStation);
    }
}
