package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int FRONT = 27; // x: 0..26
    private static final int VERT = 21;  // y: 0..20

    private static final int[] DX = {-1, -1, -1, 0, 0, 1, 1, 1};
    private static final int[] DY = {-1, 0, 1, -1, 1, -1, 0, 1};

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (startX == targetX && startY == targetY) {
            return List.of(new Edge(startX, startY));
        }

        Set<Long> blocked = new HashSet<>();
        for (Unit u : existingUnitList) {
            if (!u.isAlive()) continue;
            int ux = u.getxCoordinate();
            int uy = u.getyCoordinate();
            if (ux == startX && uy == startY) continue;
            if (ux == targetX && uy == targetY) continue;
            blocked.add(key(ux, uy));
        }

        boolean[][] visited = new boolean[FRONT][VERT];
        int[][] parentX = new int[FRONT][VERT];
        int[][] parentY = new int[FRONT][VERT];
        for (int i = 0; i < FRONT; i++) {
            Arrays.fill(parentX[i], -1);
            Arrays.fill(parentY[i], -1);
        }

        Deque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startY});
        visited[startX][startY] = true;

        boolean found = false;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int cx = cur[0], cy = cur[1];

            if (cx == targetX && cy == targetY) {
                found = true;
                break;
            }

            for (int d = 0; d < 8; d++) {
                int nx = cx + DX[d];
                int ny = cy + DY[d];

                if (nx < 0 || nx >= FRONT || ny < 0 || ny >= VERT) continue;
                if (visited[nx][ny]) continue;
                if (blocked.contains(key(nx, ny))) continue;

                visited[nx][ny] = true;
                parentX[nx][ny] = cx;
                parentY[nx][ny] = cy;
                queue.add(new int[]{nx, ny});
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        LinkedList<Edge> path = new LinkedList<>();
        int cx = targetX, cy = targetY;
        while (true) {
            path.addFirst(new Edge(cx, cy));
            if (cx == startX && cy == startY) break;
            int px = parentX[cx][cy];
            int py = parentY[cx][cy];
            if (px == -1 || py == -1) {
                return Collections.emptyList();
            }
            cx = px;
            cy = py;
        }

        return path;
    }

    private long key(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }
}