package Day9;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class day9 {
    public static class Vec {
        public long x;
        public long y;

        public Vec(long x, long y) {
            this.x = x;
            this.y = y;
        }

        public Vec move(long x, long y) {
            return new Vec(this.x + x, this.y + y);
        }

        public long squareArea(Vec other) {
            final long width = Math.abs(x - other.x) + 1;
            final long height = Math.abs(y - other.y) + 1;
            return width * height;
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            Vec vec = (Vec) o;
            return x == vec.x && y == vec.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    public static List<Vec> readInput(String filePath) {
        List<Vec> tiles = new ArrayList<>();
        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                final String newLine = reader.nextLine();
                final String[] numbers = newLine.split(",");
                final int x = Integer.parseInt(numbers[0]);
                final int y = Integer.parseInt(numbers[1]);
                tiles.add(new Vec(x, y));
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }
        return tiles;
    }

    public static HashSet<Vec> getFloorBoundry(List<Vec> tiles) {
        HashSet<Vec> floor = new HashSet<>();
        Vec from = tiles.get(tiles.size() - 1);
        //draw the floor outline
        for(Vec to : tiles) {
            long xStart = Long.min(from.x, to.x);
            long yStart = Long.min(from.y, to.y);
            long xEnd = Long.max(from.x, to.x);
            long yEnd = Long.max(from.y, to.y);

            for(long x = xStart; x <= xEnd; x++) {
                floor.add(new Vec(x, yStart));
            }
            for(long y = yStart; y <= yEnd; y++) {
                floor.add(new Vec(xStart, y));
            }
            from = to;
        }

        return floor;
    }

    public static long Star1(List<Vec> tiles) {
        long largest = 0;
        for(int i = 0; i < tiles.size(); i++) {
            for(int j = i + 1; j < tiles.size(); j++) {
                final long size = tiles.get(i).squareArea(tiles.get(j));
                largest = Long.max(largest, size);
            }
        }
        return largest;
    }

    public static long Star2(List<Vec> tiles) {
        HashSet<Vec> floor = getFloorBoundry(tiles);
        long largest = 0;
        for(int i = 0; i < tiles.size(); i++) {
            for(int j = i + 1; j < tiles.size(); j++) {
                Vec from = tiles.get(i);
                Vec to = tiles.get(j);

                final long size = from.squareArea(to);

                // check if this square is on the floor
                long xCenter = Long.max(from.x, to.x) - Math.abs(from.x - to.x);
                long yMax = Long.max(from.y, to.y) - 1;
                long yMin = Long.min(from.y, to.y) + 1;
                long xMax = Long.max(from.x, to.x) - 1;
                long xMin = Long.min(from.x, to.x) + 1;
                long yEnd = Long.min(from.y, to.y);
                Long xEnd = Long.min(from.x, to.x);

                if(from.x == to.x || to.y == from.y) {
                    continue;   // assuming straight lines will never be largest
                }

                Vec point = new Vec(xMax, yMax);
                boolean intersected = false;
                while(point.y > yEnd) {
                    if(intersected) {
                        break;
                    }
                    intersected = floor.contains(point);
                    point = point.move(0, -1);
                }
                point = new Vec(xMin, yMax);
                while(point.y > yEnd) {
                    if(intersected) {
                        break;
                    }
                    intersected = floor.contains(point);
                    point = point.move(0, -1);
                }

                point = new Vec(xMax, yMin);
                while(point.x > xEnd) {
                    if(intersected) {
                        break;
                    }
                    intersected = floor.contains(point);
                    point = point.move(-1, 0);
                }
                point = new Vec(xMax, yMax);
                while(point.x > xEnd) {
                    if(intersected) {
                        break;
                    }
                    intersected = floor.contains(point);
                    point = point.move(-1, 0);
                }

                if(!intersected) {
                    largest = Long.max(largest, size);
                }
            }
        }
        return largest;
    }

    static void main() {
        List<Vec> tiles = readInput("src/Day9/Input.txt");

        long star1 = Star1(tiles);
        System.out.println("Star1: " + star1);

        long star2 = Star2(tiles);
        System.out.println("Star2: " + star2);
    }
}
