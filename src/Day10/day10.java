package Day10;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class day10 {
    public static class button {
        List<Integer> action;
        int lightMask;

        public button(List<Integer> actions) {
            action = actions;
            lightMask = 0;
            for(int i : action) {
                lightMask |= 1 << i;
            }
        }

        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            button button = (button) o;
            return lightMask == button.lightMask;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(lightMask);
        }
    }

    public static class machine {
        int lightGoal;
        List<button> buttons;
        List<Integer> joltageGoal;

        HashMap<Integer, HashSet<button>> maskCache = new HashMap<>();

        public machine(String lights, List<List<Integer>> buttonActions, List<Integer> jolages) {
            lightGoal = 0;
            for(int i = 0; i < lights.length(); i++) {
                if(lights.charAt(i) == '#') {
                    lightGoal |= 1 << i;
                }
            }

            buttons = new ArrayList<>(buttonActions.size());
            for(List<Integer> actions : buttonActions) {
                buttons.add(new button(actions));
            }

            this.joltageGoal = jolages;
        }

        public HashMap<Integer, HashSet<button>> getButtonCombinations() {
            if(!maskCache.isEmpty()) {
                return maskCache;
            }

            // build the cache
            HashMap<Integer, HashSet<button>> maskCache = new HashMap<>();
            maskCache.put(0, new HashSet<>());
            Queue<Integer> queue = new ArrayDeque<>();
            queue.add(0);
            while(!queue.isEmpty()) {
                int lightVal = queue.remove();
                HashSet<button> lightButtons = maskCache.get(lightVal);
                for(button b : buttons) {
                    if(lightButtons.contains(b)) {
                        continue;   // toggling the same button twice would just undo that move
                    }

                    int resultVal = lightVal ^ b.lightMask;
                    if(!maskCache.containsKey(resultVal)) {
                        HashSet<button> newCombo = new HashSet<>(lightButtons);
                        newCombo.add(b);
                        maskCache.put(resultVal, newCombo);
                        queue.add(resultVal);
                    }
                }
            }
            return maskCache;
        }

        public HashSet<button> getButtonsForLights() {
            return getButtonCombinations().get(lightGoal);
        }

        public int getJoltageButtons() {
            int buttonPresses = 0;
            Queue<List<Integer>> queue = new ArrayDeque<>();
            queue.add(new ArrayList<>(joltageGoal));
            List<Integer> goal = Collections.nCopies(joltageGoal.size(), 0);

            int numDone = 0;

            while(!queue.isEmpty()) {
                List<Integer> counter = queue.remove();
                for(button b : buttons) {
                    boolean belowZero = false;
                    List<Integer> workCounter = new ArrayList<>(counter);
                    for(int effect: b.action) {
                        int newVal = workCounter.get(effect) - 1;
                        if(newVal < 0) {
                            belowZero = true;
                            break;
                        }
                        workCounter.set(effect, newVal);
                    }
                    if(belowZero) {
                        continue;
                    }

                    if(workCounter.equals(goal)) {
                        System.out.println("Number done: " + ++numDone);
                        return 1;
                    }

                    queue.add(workCounter);
                }
            }

            return 0;
        }
    }

    public static List<machine> readInput(String filePath) {
        List<machine> machines = new ArrayList<>();
        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                final String newLine = reader.nextLine();

                Pattern lightsPattern = Pattern.compile("\\[[#.]+]");
                Matcher lightsMatcher = lightsPattern.matcher(newLine);
                lightsMatcher.find();
                String lights = lightsMatcher.group().replace("[", "").replace("]", "");

                List<List<Integer>> buttons = new ArrayList<>();
                Pattern buttonsPattern = Pattern.compile("\\([\\d,]+\\)");
                Matcher buttonsMatcher = buttonsPattern.matcher(newLine);
                while(buttonsMatcher.find()) {
                    List<Integer> buttonActions = Arrays.stream(buttonsMatcher.group().replace("(", "").replace(")", "").split(",")).mapToInt(Integer::parseInt).boxed().toList();
                    buttons.add(buttonActions);
                }

                Pattern joltagePattern = Pattern.compile("\\{[\\d,]+}");
                Matcher joltageMatcher = joltagePattern.matcher(newLine);
                joltageMatcher.find();
                List<Integer> joltages = Arrays.stream(joltageMatcher.group().replace("{", "").replace("}", "").split(",")).mapToInt(Integer::parseInt).boxed().toList();

                machines.add(new machine(lights, buttons, joltages));
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }
        return machines;
    }

    public static int Star1(List<machine> machines) {
        return machines.stream().mapToInt(m -> m.getButtonsForLights().size()).sum();
    }

    public static int Star2(List<machine> machines) {
        return machines.stream().mapToInt(m -> m.getJoltageButtons()).sum();
    }

    static void main() {
        List<machine> machines = readInput("src/Day10/Input.txt");

        int star1 = Star1(machines);
        System.out.println("Star1: " + star1);

        int star2 = Star2(machines);
        System.out.println("Star2: " + star2);
    }
}
