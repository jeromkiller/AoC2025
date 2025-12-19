List<AbstractMap.SimpleEntry<Long, Long>> readInput(String filePath) {
    File file = new File(filePath);
    List<AbstractMap.SimpleEntry<Long, Long>> productPairs = new ArrayList<>();
    try (Scanner myReader = new Scanner(file)) {
        String data = myReader.nextLine();
        for(String pair : data.split(",")) {
            String[] vals = pair.split("-");
            productPairs.add(new AbstractMap.SimpleEntry<>(Long.valueOf(vals[0]), Long.valueOf(vals[1])));
        }

    } catch (FileNotFoundException e) {
        System.out.println("An error occurred.");
        e.printStackTrace();
    }
    return productPairs;
}

List<Long> findInvalidValues1(long first, long last) {
    List<Long> invalidNumbers = new ArrayList<>();
    for(long number = first; number <= last; number++) {
        final int numberLength = Long.toString(number).length();
        if(numberLength % 2 == 1) {
            continue;   // skip numbers of uneven length
        }
        final int maskSize = numberLength / 2;
        final int mask = Math.powExact(10, maskSize);
        final long val1 = number % mask;
        final long val2 = number / mask;
        if(val1 == val2) {
            invalidNumbers.add(number);
        }
    }
    return  invalidNumbers;
}

List<Long> findInvalidValues2(long first, long last) {
    Set<Long> invalidNumbers = new HashSet<>();
    for(long number = first; number <= last; number++) {
        int numberLength = Long.toString(number).length();
        for(int maskLenth = 1; maskLenth <= numberLength / 2; maskLenth++) {
            if(numberLength % maskLenth > 0) {
                continue;
            }

            boolean invalid = true;
            long workNumber = number;
            int mask = (int) Math.pow(10, maskLenth);
            long val = workNumber % mask;
            workNumber /= mask;
            while(workNumber > 0) {
                long masked = workNumber % mask;
                workNumber /= mask;
                invalid &= val == masked;
            }
            if(invalid) {
                invalidNumbers.add(number);
            }
        }

    }
    return new ArrayList<>(invalidNumbers);
}

long Star1(List<AbstractMap.SimpleEntry<Long, Long>> pairs) {
    long sum = 0;
    for(AbstractMap.SimpleEntry<Long, Long> pair: pairs) {
        sum += findInvalidValues1(pair.getKey(), pair.getValue()).stream().mapToLong(Long::longValue).sum();
    }
    return sum;
}

long Star2(List<AbstractMap.SimpleEntry<Long, Long>> pairs) {
    long sum = 0;
    for(AbstractMap.SimpleEntry<Long, Long> pair: pairs) {
        sum += findInvalidValues2(pair.getKey(), pair.getValue()).stream().mapToLong(Long::longValue).sum();
    }
    return sum;
}

void main() {
    List<AbstractMap.SimpleEntry<Long, Long>> pairs = readInput("src/input.txt");

    final long star1 = Star1(pairs);
    System.out.println("star1: " + star1);

    final long star2 = Star2(pairs);
    System.out.println("star2: " + star2);

    //final long star3_1 = Star1(List.of(new AbstractMap.SimpleEntry<Long, Long>(1L, 4294967296L)));
    //System.out.println("Star3.1:" + star3_1);
    //final long star3_2 = Star2(List.of(new AbstractMap.SimpleEntry<Long, Long>(1L, 4294967296L)));
    //System.out.println("Star3.2:" + star3_2);
}
