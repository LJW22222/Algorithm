import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

/**
 * 입력
 * 5 5
 * #####
 * #..B#
 * #.#.#
 * #RO.#
 * #####
 * <p>
 * 출력
 * 1
 * <p>
 * 규칙
 * 1. '.'은 이동할 수 있는 칸
 * 2. '#'은 이동할 수 없는 칸 [ 벽 ]
 * 3. 'O'은 구슬을 넣을 수 있는 칸 [ 목적 ]
 * 4. 'B'는 파란 구슬, 'R'은 빨간 구슬
 * 5. 빨간 구슬만 구멍에 넣어 빼내야 한다.
 * 5-1. 파랑이 먼저 들어가거나,  동시에 빠지면 실패.
 */
public class Main {

    static int X;
    static int Y;
    static int COUNT = 10;
    static char[][] datalist;

    static boolean[][][][] visited;

    static int[][] moveLocationDataSet = {
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1}
    };

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());

        Y = Integer.parseInt(st.nextToken());
        X = Integer.parseInt(st.nextToken());
        datalist = new char[Y][X];
        visited = new boolean[Y][X][Y][X];

        for (int i = 0; i < Y; i++) {
            datalist[i] = br.readLine().toCharArray();
        }

        BFS();
    }

    /**
     * beadLocation[0] -> B
     * beadLocation[1] -> R
     */
    static void BFS() {
        int[] R_location = findBeadLocation('R');
        int[] B_location = findBeadLocation('B');
        Queue<node> queue = new ArrayDeque<>();
        queue.add(new node(R_location[0], R_location[1], B_location[0], B_location[1], COUNT));
        visited[B_location[0]][B_location[1]]
                [R_location[0]][R_location[1]] = true;
        while (!queue.isEmpty()) {
            node getLocation = queue.poll();
            if (getLocation.count < 0) {
                continue;
            }


            if (datalist[getLocation.rY][getLocation.rX] == 'O') {
                System.out.println(COUNT - getLocation.count);
                return;
            }
            moveLocation(getLocation, queue);
        }
        System.out.println(-1);
    }

    static void moveLocation(node inputLocation, Queue<node> queue) {
        for (int i = 0; i < 4; i++) {
            int getAddX = moveLocationDataSet[i][0];
            int getAddY = moveLocationDataSet[i][1];
            int count = inputLocation.count;


            int addBX = inputLocation.bX;
            int addBY = inputLocation.bY;
            int addRX = inputLocation.rX;
            int addRY = inputLocation.rY;


            int[] endB = goingLocation(addBX, addBY, getAddX, getAddY);
            int[] endR = goingLocation(addRX, addRY, getAddX, getAddY);

            addBY = endB[0];
            addBX = endB[1];
            addRY = endR[0];
            addRX = endR[1];
            count -= 1;


            if (datalist[addBY][addBX] == 'O') {
                continue;
            }

            if (addBY == addRY && addBX == addRX) {
                int[] ints = updateLocation(inputLocation, i, addBX, addBY);
                addBX = ints[0];
                addBY = ints[1];
                addRX = ints[2];
                addRY = ints[3];
            }

            if (checkLocation(addBX, addBY)) {
                continue;
            }
            if (checkLocation(addRX, addRY)) {
                continue;
            }

            if (visited[addBY][addBX][addRY][addRX]) {
                continue;
            }
            visited[addBY][addBX][addRY][addRX] = true;


            queue.add(new node(addRY, addRX, addBY, addBX, count));
        }
    }

    static boolean checkLocation(int x, int y) {
        return x >= X || x < 0 || y >= Y || y < 0;
    }

    static int[] goingLocation(int x, int y, int addX, int addY) {
        int plusX = x + addX;
        int plusY = y + addY;

        if (datalist[plusY][plusX] == '#') {
            return new int[]{y, x};
        }

        if (datalist[plusY][plusX] == 'O') {
            return new int[]{plusY, plusX};
        }


        return goingLocation(plusX, plusY, addX, addY);
    }

    static int[] updateLocation(node inputLocation, int moveL, int x, int y) {

        int addBX = x;
        int addBY = y;
        int addRX = x;
        int addRY = y;

        if (moveL == 0) {
            if (inputLocation.bX < inputLocation.rX) {
                addBX--;
            } else {
                addRX--;
            }

        } else if (moveL == 1) {
            if (inputLocation.bY < inputLocation.rY) {
                addBY--;
            } else {
                addRY--;
            }

        } else if (moveL == 2) {
            if (inputLocation.bX > inputLocation.rX) {
                addBX++;
            } else {
                addRX++;
            }

        } else {
            if (inputLocation.bY > inputLocation.rY) {
                addBY++;
            } else {
                addRY++;
            }
        }

        return new int[]{addBX, addBY, addRX, addRY};
    }

    static int[] findBeadLocation(char bead) {
        int[] location = new int[2];
        for (int i = 0; i < Y; i++) {
            for (int j = 0; j < X; j++) {
                if (datalist[i][j] == bead && bead == 'B') {
                    location[0] = i;
                    location[1] = j;
                    return location;
                } else if (datalist[i][j] == bead && bead == 'R') {
                    location[0] = i;
                    location[1] = j;
                    return location;
                }
            }
        }
        return location;
    }

    static class node {
        int rY;
        int rX;
        int bY;
        int bX;
        int count;

        public node(int rY, int rX, int bY, int bX, int count) {
            this.rY = rY;
            this.rX = rX;
            this.bY = bY;
            this.bX = bX;
            this.count = count;
        }
    }
}