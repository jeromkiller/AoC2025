package day7;

import Day6.day6;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class day7 {
    public static class Vec {
        int x;
        int y;

        public Vec(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public Vec move(int x, int y) {
            return new Vec(this.x + x, this.y + y);
        }

        public Vec moveDown() {
            return move(0, 1);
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

    public static class TachyonManifold {
        public int width;
        public int height;
        public HashSet<Vec> splitters;
        public Vec beamStart;

        public TachyonManifold(int width, int height, HashSet<Vec> splitters, Vec beamStart) {
            this.width = width;
            this.height = height;
            this.splitters = splitters;
            this.beamStart = beamStart;
        }

        public HashMap<Vec, Integer> getActivatedSplitters() {
            HashMap<Vec, Integer> activatedSplitters = new HashMap<>();
            HashSet<Vec> toCheckDirections = new HashSet<>();
            toCheckDirections.add(beamStart);

            while(!toCheckDirections.isEmpty()) {
                Vec beam = toCheckDirections.stream().findFirst().orElse(new Vec(-1, -1));
                toCheckDirections.remove(beam);

                // move the beam down until we hit a splitter, or reach the end of the map
                while(beam.y < height) {
                    if(splitters.contains(beam)) {
                        if(!activatedSplitters.containsKey(beam)) {
                            activatedSplitters.put(beam, 1);
                            toCheckDirections.add(beam.move(-1,0));
                            toCheckDirections.add(beam.move(1, 0));
                        } else {
                            activatedSplitters.put(beam, activatedSplitters.get(beam) + 1);
                        }
                        break;
                    }
                    beam = beam.moveDown();
                }
            }
            return activatedSplitters;
        }

        public long getNumberOfPaths() {
            HashMap<Vec, Long> cache = new HashMap<>();
            return moveParticle(beamStart, cache);
        }

        private long moveParticle(Vec particle, HashMap<Vec, Long> cache) {
            while(particle.y < height) {
                if(splitters.contains(particle)) {
                    if(cache.containsKey(particle)) {
                        return cache.get(particle);
                    }

                    long paths = 0;
                    paths += moveParticle(particle.move(-1, 0), cache);
                    paths += moveParticle(particle.move(1, 0), cache);
                    cache.put(particle, paths);
                    return paths;
                }
                particle = particle.moveDown();
            }
            return 1;
        }
    }

    public static TachyonManifold readInput(String filePath) {
        HashSet<Vec> splitters = new HashSet<>();
        Vec startPoint = new Vec(-1, -1);
        int width = 0;
        int height = 0;
        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                String newLine = reader.nextLine();

                //pattern for values
                Pattern valuePattern = Pattern.compile("[S^]");
                Matcher valueMatcher = valuePattern.matcher(newLine);

                while(valueMatcher.find()) {
                    switch (valueMatcher.group().charAt(0)) {
                        case 'S':
                            startPoint = new Vec(valueMatcher.start(), height);
                            break;
                        case '^':
                            splitters.add(new Vec(valueMatcher.start(), height));
                            break;
                    }
                }

                width = newLine.length();
                height += 1;
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }

        return new TachyonManifold(width, height, splitters, startPoint);
    }

    static int Star1(TachyonManifold manifold) {
        return manifold.getActivatedSplitters().size();
    }

    static long Star2(TachyonManifold manifold) {
        return manifold.getNumberOfPaths();
    }

    static void main() {
        TachyonManifold manifold = readInput("src/day7/Input.txt");

        int star1 = Star1(manifold);
        System.out.println("Star1: " + star1);

        long star2 = Star2(manifold);
        System.out.println("Star2: " + star2);
    }
}
