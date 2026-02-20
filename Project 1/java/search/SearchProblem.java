package search;

import java.util.ArrayList;
import subway.Link;
import subway.Station;
import subway.SubwayMap;

public class SearchProblem extends Problem{
    private SubwayMap map;

    public SearchProblem(SubwayMap map, Station initial, Station goal) {
        super(new State(initial.name), new State(goal.name));
        this.map = map;
    }

    @Override
    public ArrayList<Tuple> successor(State state) {
        ArrayList<Tuple> result = new ArrayList<>();
        
        Station current = map.getStationByName(state.getName());
        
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
        
        // gets the actual link distance between the two stations
        ArrayList<Link> linksBetween = map.getLinksBetween(s1, s2);
        double minDist = Double.MAX_VALUE;
        for (Link l : linksBetween) {
            if (l.getDistance() < minDist)
                minDist = l.getDistance();
        }
        return c + minDist;
    }

    @Override
    public double h(Node node) {
        Station current = map.getStationByName(node.getState().getName());
        Station goal = map.getStationByName(this.goal.getName());
        return SubwayMap.straightLineDistance(current, goal);
    }
}
