package Day6;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class day6 {
    public static class Math {
        List<Integer> values;
        char operation;

        public Math() {
            this.values = new ArrayList<>();
            this.operation = 0;
        }

        public void AddValue(int val) {
            this.values.add(val);
        }

        public void setOperation(char operation) {
            this.operation = operation;
        }

        public long doMath() {
            if (operation == '+') {
                return values.stream().mapToLong(Long::valueOf).sum();
            } else if(operation == '*') {
                return values.stream().mapToLong(Long::valueOf).reduce(1, (a, b) -> a * b);
            }
            return -1;
        }

        public void print() {
            String sb = values.stream().map(Object::toString).collect(Collectors.joining(" " + operation + " ")) +
                    " = " + doMath();
            System.out.println(sb);
        }
    }

    public static List<Math> readInput(String filePath) {
        List<Math> mathProblems = new ArrayList<>();

        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);

            while(reader.hasNext()) {
                String newLine = reader.nextLine();

                //pattern for values
                Pattern valuePattern = Pattern.compile("\\d+");
                Matcher valueMatcher = valuePattern.matcher(newLine);

                int i = 0;
                while(valueMatcher.find()) {
                    if(mathProblems.size() <= i) {
                        mathProblems.add(new Math());
                    }
                    int value = Integer.parseInt(valueMatcher.group());
                    mathProblems.get(i).AddValue(value);
                    i++;
                }
                if(i != 0) {
                    continue;
                }

                // no value match, look for the math operators instead
                Pattern operationPattern = Pattern.compile("[+*]");
                Matcher operationMatcher = operationPattern.matcher(newLine);

                while(operationMatcher.find()) {
                    mathProblems.get(i).setOperation(operationMatcher.group().charAt(0));
                    i++;
                }
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }

        return mathProblems;
    }

    public static List<Math> readInput2(String filePath) {
        // first pivot the text document
        List<String> originalInput = new ArrayList<>();
        int widest = 0;
        try {
            File inputFile = new File(filePath);
            Scanner reader = new Scanner(inputFile);


            while (reader.hasNext()) {
                String line = reader.nextLine();
                widest = Integer.max(widest, line.length());
                originalInput.add(line);
            }
        }
        catch (FileNotFoundException e) {
            System.out.println("Error reading file");
            e.printStackTrace();
        }

        for(int i = 0; i < originalInput.size(); i++) {
            String s = originalInput.get(i);
            int dif = widest - s.length();
            s += " ".repeat(dif);
            originalInput.set(i, s);
        }

        List<Math> mathProblems = new ArrayList<>();
        Math mathProblem = new Math();
        for(int x = 0; x < originalInput.getFirst().length() ; x++) {
            StringBuilder pivoted = new StringBuilder();
            for(int y = 0; y < originalInput.size() - 1; y++) {
                pivoted.append(originalInput.get(y).charAt(x));
            }

            String pivotedString = pivoted.toString().replaceAll("\\s+","");
            if(pivotedString.isBlank()) {
                mathProblems.add(mathProblem);
                mathProblem = new Math();
                continue;
            }

            mathProblem.AddValue(Integer.parseInt(pivotedString));

            if(originalInput.getLast().charAt(x) != ' ') {
                mathProblem.setOperation(originalInput.getLast().charAt(x));
            }
        }
        mathProblems.add(mathProblem);

        return mathProblems;
    }

    static long solve(List<Math> mathProblems) {
        return mathProblems.stream().mapToLong(Math::doMath).sum();
    }

    static void main() {
        String filePath = "src/Day6/Input.txt";
        List<Math> mathProblems = readInput(filePath);

        long star1 = solve(mathProblems);
        System.out.println("Star1: " + star1);

        List<Math> pivotedMathProblems = readInput2(filePath);
        long star2 = solve(pivotedMathProblems);
        System.out.println("Star2: " + star2);
    }

}
