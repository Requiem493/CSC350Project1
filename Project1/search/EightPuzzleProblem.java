package search;

import java.util.ArrayList;

public class EightPuzzleProblem extends Problem{

    private static final String GOAL_STRING = "012345678";

    // Goal position for each tile value (index = tile, value = position 0-8)
    // Position is row*3 + col
    // Tile 0 (blank): position 2
    // Tile 1: position 0, Tile 2: position 1
    // Tile 3: position 3, Tile 4: position 4, Tile 5: position 5
    // Tile 6: position 6, Tile 7: position 7, Tile 8: position 8
    private static final int[] GOAL_POSITIONS = new int[9]; // index by tile value

    static {
        for (int i = 0; i < 9; i++) {
            int tile = GOAL_STRING.charAt(i) - '0';
            GOAL_POSITIONS[tile] = i;
        }
    }

    public EightPuzzleProblem(String initialStr) {
        super(new State(initialStr), new State(GOAL_STRING));
    }

    // successor: generate states resulting from moving the blank UP, LEFT,
    //            DOWN, RIGHT (in that order, as specified)
    @Override
    public ArrayList<Tuple> successor(State state) {
        ArrayList<Tuple> result = new ArrayList<>();
        String board = state.getName();

        int blankPos = board.indexOf('0');
        int row = blankPos / 3;
        int col = blankPos % 3;

        // Each entry: { direction name, row delta, col delta }
        int[][] moves = {
            { -1,  0 },  // UP
            {  0, -1 },  // LEFT
            {  1,  0 },  // DOWN
            {  0,  1 }   // RIGHT
        };
        String[] moveNames = { "UP", "LEFT", "DOWN", "RIGHT" };

        for (int m = 0; m < moves.length; m++) {
            int newRow = row + moves[m][0];
            int newCol = col + moves[m][1];

            if (newRow >= 0 && newRow < 3 && newCol >= 0 && newCol < 3) {
                int newPos = newRow * 3 + newCol;
                String newBoard = swap(board, blankPos, newPos);
                result.add(new Tuple(new Action(moveNames[m]), new State(newBoard)));
            }
        }

        return result;
    }

    /** Swap characters at positions i and j in string s */
    private String swap(String s, int i, int j) {
        char[] arr = s.toCharArray();
        char tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
        return new String(arr);
    }

    // pathCost: each move costs 1
    @Override
    public double pathCost(double c, State state1, Action action, State state2) {
        return c + 1;
    }

    // goalTest: exact match against GOAL_STRING
    @Override
    public boolean goalTest(State state) {
        return state.getName().equals(GOAL_STRING);
    }

    // h: Manhattan distance heuristic
    //    Sum of |currentRow - goalRow| + |currentCol - goalCol| for each tile
    //    (blank is excluded as it is not a numbered tile)
    @Override
    public double h(Node node) {
        String board = node.getState().getName();
        int totalDist = 0;

        for (int pos = 0; pos < 9; pos++) {
            int tile = board.charAt(pos) - '0';
            if (tile == 0) continue; // skip blank

            int goalPos = GOAL_POSITIONS[tile];

            int curRow  = pos / 3;
            int curCol  = pos % 3;
            int goalRow = goalPos / 3;
            int goalCol = goalPos % 3;

            totalDist += Math.abs(curRow - goalRow) + Math.abs(curCol - goalCol);
        }

        return totalDist;
    }
}
