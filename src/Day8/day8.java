package Day8;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

// Star 2 is implemented kinda ugly, and will throw an exception after giving you the answer
// Today has not been a good day, so I'm in no mood to fix this

public class day8 {
    public static class fuseBox{
        int x;
        int y;
        int z;

        public fuseBox(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public double distanceFrom(fuseBox cmp) {
            return Math.abs(Math.sqrt((Math.pow(x - cmp.x, 2)) + (Math.pow(y - cmp.y, 2)) + (Math.pow(z - cmp.z, 2))));
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            fuseBox fuseBox = (fuseBox) o;
            return x == fuseBox.x && y == fuseBox.y && z == fuseBox.z;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y, z);
        }
    }

    public static class pair{
        fuseBox a;
        fuseBox b;
        double distance;

        public pair(fuseBox b, fuseBox a) {
            this.b = b;
            this.a = a;
            this.distance = a.distanceFrom(b);
        }
    }

    public static List<fuseBox> readInput(String filePath) {
        List<fuseBox> fuseBoxes = new ArrayList<>();
        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                final String newLine = reader.nextLine();
                final String[] numbers = newLine.split(",");
                final int x = Integer.parseInt(numbers[0]);
                final int y = Integer.parseInt(numbers[1]);
                final int z = Integer.parseInt(numbers[2]);
                fuseBoxes.add(new fuseBox(x, y, z));
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }
        return fuseBoxes;
    }

    public static PriorityQueue<pair> getCombinations(List<fuseBox> fuseBoxes, int n) {
        PriorityQueue<pair> closestPairs = new PriorityQueue<>((a, b) -> (int) (a.distance - b.distance));
        for(int i = 0; i < fuseBoxes.size(); i++) {
            for(int j = i + 1; j < fuseBoxes.size(); j++) {
                closestPairs.add(new pair(fuseBoxes.get(i), fuseBoxes.get(j)));
            }
        }
        return closestPairs;
    }

    static List<HashSet<fuseBox>> connectFuseboxes(List<fuseBox> fuseBoxes, int limit) {
        // put every fusebox into its own cirquit
        List<HashSet<fuseBox>> circuits = new ArrayList<>();
        for (fuseBox f : fuseBoxes) {
            HashSet<fuseBox> circuit = new HashSet<>();
            circuit.add(f);
            circuits.add(circuit);
        }

        PriorityQueue<pair> pairs = getCombinations(fuseBoxes, limit);
        pair p = new pair(new fuseBox(-1, -1, -1), new fuseBox(-1, -1, -1));
        for (int num = 0; num < limit; num++) {
            p = pairs.poll();
            // find the circuits with these two fuse boxes
            HashSet<fuseBox> circuit1 = new HashSet<>();
            HashSet<fuseBox> circuit2 = new HashSet<>();
            for (HashSet<fuseBox> circuit : circuits) {
                if (circuit.contains(p.a)) {
                    circuit1 = circuit;
                }
                if (circuit.contains(p.b)) {
                    circuit2 = circuit;
                }
            }
            if (circuit1.equals(circuit2)) {
                continue;
            }

            circuits.remove(circuit2);
            circuit1.addAll(circuit2);

            if (circuits.size() == 1) {
                break;
            }
        }

        System.out.println("Star2: " + (p.a.x * p.b.x));
        return circuits;
    }

    public static int Star1(List<fuseBox> fuseBoxes, int limit) {
        List<HashSet<fuseBox>> circuits = connectFuseboxes(fuseBoxes, limit);

        PriorityQueue<Integer> circuitSizes = new PriorityQueue<>(Comparator.reverseOrder());
        for(HashSet<fuseBox> circuit: circuits) {
            circuitSizes.add(circuit.size());
        }
        int score = 1;
        for(int i = 0; i < 3; i++) {
            score *= circuitSizes.poll();
        }
        return score;
    }

    static void main() {
        List<fuseBox> fuseBoxes = readInput("src/Day8/Input.txt");
        System.out.println(getCombinations(fuseBoxes, 1000).size());

        int star1 = Star1(fuseBoxes, 1000);
        System.out.println(star1);

        Star1(fuseBoxes, Integer.MAX_VALUE);
    }
}

// 215730 too high