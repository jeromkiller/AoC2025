package Day4;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class day4 {
    public static class Vec{
        int x;
        int y;

        public Vec(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public Vec move(int x, int y) {
            return new Vec(this.x + x, this.y + y);
        }

        public Vec move(Vec vec) {
            return move(vec.x, vec.y);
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

    public static class WorkFloor {
        public HashSet<Vec> paperPositions;
        public int width;
        public int height;

        public WorkFloor(HashSet<Vec> paperPositions, int width, int height) {
            this.paperPositions = paperPositions;
            this.width = width;
            this.height = height;
        }

        public WorkFloor copy() {
            return new WorkFloor(paperPositions, width, height);
        }

        public HashSet<Vec> findMovablePaper() {
            HashSet<Vec> movable = new HashSet<>();
            for(Vec paper : paperPositions) {
                int ajecent = 0;
                for(int y = -1; y <= 1; y++) {
                    for(int x = -1; x <=1; x++) {
                        if(x == 0 && y == 0) {
                            continue;
                        }
                        if(paperPositions.contains(paper.move(x, y))) {
                            ajecent += 1;
                        }
                    }
                }
                if(ajecent < 4) {
                    movable.add(paper);
                }
            }
            return movable;
        }

        public WorkFloor removePaper(HashSet<Vec> toRemove) {
            WorkFloor copy = copy();
            copy.paperPositions.removeAll(toRemove);
            return copy;
        }
    }

    public static WorkFloor readInput(String filePath) {
        int width = 0;
        int height = 0;
        HashSet<Vec> paperRolls = new HashSet<>();

        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);
            while (reader.hasNext()) {
                String newLine = reader.nextLine();
                width = newLine.length();

                // pattern match for obstacles and the guard
                Pattern pattern = Pattern.compile("@");
                Matcher matcher = pattern.matcher(newLine);

                while(matcher.find()) {
                    final char foundChar = matcher.group().charAt(0);
                    final int x_pos = matcher.start();
                    final int y_pos = height;
                    Vec rollPos = new Vec(x_pos, y_pos);
                    paperRolls.add(rollPos);
                }
                height++;
            }

            reader.close();
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }

        return new WorkFloor(paperRolls, width, height);
    }

    public static int Star1(WorkFloor workFloor) {
        return workFloor.findMovablePaper().size();
    }

    public static int Star2(WorkFloor workFloor) {
        int numMoved = 0;
        int movable = Integer.MAX_VALUE;
        WorkFloor copy = workFloor.copy();
        while(movable > 0) {
            HashSet<Vec> movablePaper = copy.findMovablePaper();
            movable = movablePaper.size();
            numMoved += movable;
            copy = copy.removePaper(movablePaper);
        }
        return numMoved;
    }

    static void main() {
        WorkFloor workFloor = readInput("src/Day4/Input.txt");

        int star1 = Star1(workFloor);
        System.out.println("Star1: " + star1);

        int star2 = Star2(workFloor);
        System.out.println("Star2: " + star2);
    }
}
