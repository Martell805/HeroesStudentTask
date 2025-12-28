package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit,
                                    Unit targetUnit,
                                    List<Unit> existingUnitList) {

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];

        for (Unit u : existingUnitList) {
            if (!u.isAlive()) continue;

            int x = u.getxCoordinate();
            int y = u.getyCoordinate();

            if (u == targetUnit) continue;

            blocked[x][y] = true;
        }

        int sx = attackUnit.getxCoordinate();
        int sy = attackUnit.getyCoordinate();
        int tx = targetUnit.getxCoordinate();
        int ty = targetUnit.getyCoordinate();

        int[][] dist = new int[WIDTH][HEIGHT];
        for (int[] row : dist) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }

        Edge[][] prev = new Edge[WIDTH][HEIGHT];

        PriorityQueue<Node> pq = new PriorityQueue<>();
        pq.add(new Node(sx, sy, 0));
        dist[sx][sy] = 0;

        while (!pq.isEmpty()) {
            Node cur = pq.poll();

            if (cur.x == tx && cur.y == ty) {
                break;
            }

            if (cur.dist > dist[cur.x][cur.y]) continue;

            for (int[] d : DIRECTIONS) {
                int nx = cur.x + d[0];
                int ny = cur.y + d[1];

                if (!inBounds(nx, ny)) continue;
                if (blocked[nx][ny]) continue;

                int nd = cur.dist + 1;
                if (nd < dist[nx][ny]) {
                    dist[nx][ny] = nd;
                    prev[nx][ny] = new Edge(cur.x, cur.y);
                    pq.add(new Node(nx, ny, nd));
                }
            }
        }

        if (dist[tx][ty] == Integer.MAX_VALUE) {
            return Collections.emptyList();
        }

        List<Edge> path = new ArrayList<>();
        int cx = tx;
        int cy = ty;

        while (!(cx == sx && cy == sy)) {
            path.add(new Edge(cx, cy));
            Edge p = prev[cx][cy];
            cx = p.getX();
            cy = p.getY();
        }

        path.add(new Edge(sx, sy));
        Collections.reverse(path);

        return path;
    }

    private boolean inBounds(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static class Node implements Comparable<Node> {
        int x, y, dist;

        Node(int x, int y, int dist) {
            this.x = x;
            this.y = y;
            this.dist = dist;
        }

        @Override
        public int compareTo(Node o) {
            return Integer.compare(this.dist, o.dist);
        }
    }
}


