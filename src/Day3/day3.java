package Day3;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class day3 {
    public static List<BatteryBank> readInput(String filePath) {
        File file = new File(filePath);
        List<BatteryBank> productPairs = new ArrayList<>();
        try (Scanner myReader = new Scanner(file)) {
            while(myReader.hasNext()) {
                BatteryBank bank = new BatteryBank(myReader.nextLine());
                productPairs.add(bank);
            }
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return productPairs;
    }

    public static class BatteryBank{
        public List<Integer> batteries;
        public String bankString;

        public BatteryBank(String batteryString) {
            bankString = batteryString;
            batteries = new ArrayList<>();
            for(char c : batteryString.toCharArray()) {
                int battery = c - '0';
                batteries.add(battery);
            }
        }

        public long findHighestBatteryValue(int numBatteries) {
            List<Integer> batteryIndeces = new ArrayList<>(numBatteries);
            int startIndex = 0;
            for(int batsLeft = numBatteries - 1; batsLeft >= 0; batsLeft--) {
                int highestIndex = startIndex;
                for(int i = startIndex; i < batteries.size() - batsLeft; i++) {
                    if(batteries.get(i) > batteries.get(highestIndex)) {
                        highestIndex = i;
                    }
                }
                startIndex = highestIndex + 1;
                batteryIndeces.add(highestIndex);
            }

            long joltage = 0;
            for(int index : batteryIndeces) {
                joltage *= 10;
                joltage += batteries.get(index);
            }
            //fancyPrint(batteryIndeces, joltage);
            return joltage;
        }

        public void fancyPrint(List<Integer> indeces, long joltage) {
            char[] bankChars = bankString.toCharArray();
            for(int i = 0; i < bankString.length(); i++) {
                if(indeces.contains(i)) {
                    System.out.print("\u001B[31m");
                }
                System.out.print(bankChars[i]);
                System.out.print("\u001B[0m");
            }
            System.out.println(" = " + joltage);
        }
    }

    static long Star1(List<BatteryBank> banks) {
        return banks.stream().mapToLong(b -> b.findHighestBatteryValue(2)).sum();
    }

    static long Star2(List<BatteryBank> banks) {
        return banks.stream().mapToLong(b -> b.findHighestBatteryValue(12)).sum();
    }

    static void main(String[] args) {
        List<BatteryBank> banks = readInput("src/Day3/Input.txt");

        long star1 = Star1(banks);
        System.out.println("Star1: " + star1);

        long star2 = Star2(banks);
        System.out.println("Star2: " + star2);
    }
}