package analysis;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class MaxSubarray {


    public static class  Result {
        public int low;
        public int high;
        public int sum;

        public Result(int low, int high, int sum) {
            this.low = low;
            this.high = high;
            this.sum = sum;
        }

        @Override
        public String toString() {
            return "Result{" +
                    "low = " + low +
                    ", high = " + high +
                    ", sum = " + sum +
                    '}';
        }
    }

    public static int[] load(Flight[] flights) {
        int[] array = new int[288]; // 24 hours * 60 minutes / 5 minutes = 288 buckets
        if (flights == null || flights.length == 0) {
            return array;
        }
        LocalDate day = simulationDay(flights);

        for (Flight f : flights) {
            String status = f.getStatus();
            if (!(status.equals("CANCELLED") || status.equals("DELAYED"))) {
                continue;
            }
            int index = bucket(f, day);
            if (index >= 0 && index < array.length) {
                array[index]++;
            }
        }
        return array;
        
        
    }
    
    public static LocalDate simulationDay(Flight[] flights) {
        LocalDate day = null;
        for (Flight f : flights) {
            LocalDate d = f.getOriginalTime().toLocalDate();
            if (day == null || d.isBefore(day)) {
                day = d;
            }
        }
        return day;
    }

    private static int bucket(Flight f, LocalDate day) {
        LocalDateTime t = f.getOriginalTime();
        if (!t.toLocalDate().equals(day)) {
            return -1;
        }
        return (t.getHour() * 60 + t.getMinute()) / 5;
    }

    public static Result findMaxSubarrayBruteForce(int[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Cannot analyze an empty load array");
        }

        int maxSum = Integer.MIN_VALUE;;
        int low = 0;
        int high = 0;

        for (int i = 0; i < array.length; i++) {
            int currentSum = 0;
            for (int j = i; j < array.length; j++) {
                currentSum += array[j];
                if (currentSum > maxSum) {
                    maxSum = currentSum;
                    low = i;
                    high = j;
                }
            }
        }

        return new Result(low, high, maxSum);
    }

    public static Result findMaxSubarray(int[] array) {
        if (array == null || array.length == 0) {
            throw new IllegalArgumentException("Cannot analyze an empty load array");
        }
        return findMaxSubarray(array, 0, array.length - 1);
    }

    private static Result findMaxSubarray(int[] array, int low, int high){
        if(low >= high){
            return new Result(low, high, array[low]);
        }

        int mid = (low + high) / 2;
        Result leftResult = findMaxSubarray(array, low, mid);
        Result rightResult = findMaxSubarray(array, mid + 1, high);
        Result crossResult = findMaxCrossingSubarray(array, low, mid, high);

        Result bestResult = leftResult;
        if(better(rightResult, bestResult)){
            bestResult = rightResult;
        }
        if(better(crossResult, bestResult)){
            bestResult = crossResult;
        }
        return bestResult;

    }

    private static boolean better(Result a, Result b) {
        if(a.sum != b.sum){
            return a.sum > b.sum;
        }else if(a.low != b.low){
            return a.low < b.low;
        }else{
            return a.high < b.high;
    }
    }


    private static Result findMaxCrossingSubarray(int[] array, int low, int mid, int high){
        if(low == high){
            return new Result(low, high, array[low]);
        }
        
        int leftSum = Integer.MIN_VALUE;
        int sum = 0;
        int maxLeft = mid;

        for(int i = mid; i >= low; i--){
            sum += array[i];
            if(sum >= leftSum){
                leftSum = sum;
                maxLeft = i;
            }
        }

        int rightSum = Integer.MIN_VALUE;
        sum = 0;
        int maxRight = mid + 1;

        for(int j = mid + 1; j <= high; j++){
            sum += array[j];
            if(sum > rightSum){
                rightSum = sum;
                maxRight = j;
            }


        }

    
        return new Result(maxLeft, maxRight, leftSum + rightSum);
    }



    public static void analyze(Flight[] flights) {
        int[] demo = load(flights);
        Result bf = findMaxSubarrayBruteForce(demo);
        Result dc = findMaxSubarray(demo);

        System.out.println("disruption range and sum (Divide and conquer): " + dc.low + " to " + dc.high + " with a total of " + dc.sum + " disruptions.");
        System.out.println("Time: [" + time(dc.low * 5) + ", " + time((dc.high + 1) * 5) + ")");
        System.out.println("The two methods give the same sum: " + (bf.low == dc.low && bf.high == dc.high && bf.sum == dc.sum));
       
    }

    private static String time(int minutes) {
        int hour = minutes / 60;
        int minute = minutes % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    public static void test() {
    	int[] demo = load(new Flight[]{
                new Flight("AA123", LocalDateTime.of(2023, 10, 1, 8, 0), "CANCELLED", 1),
                new Flight("BA456", LocalDateTime.of(2023, 10, 1, 8, 5), "DELAYED", 2),
                new Flight("CA789", LocalDateTime.of(2023, 10, 1, 8, 10), "CANCELLED", 3),
                new Flight("DA012", LocalDateTime.of(2023, 10, 1, 8, 15), "SCHEDULED", 1),
                new Flight("EA345", LocalDateTime.of(2023, 10, 1, 8, 20), "DELAYED", 2),
                new Flight("FA678", LocalDateTime.of(2023, 10, 1, 8, 25), "CANCELLED", 3),
            });

        System.out.println("D&C   : " + findMaxSubarray(demo));
        System.out.println("Brute : " + findMaxSubarrayBruteForce(demo));

        //initial state
        int[] zeros = new int[10];
        System.out.println("Zeros : " + findMaxSubarray(zeros));
        System.out.println("Zeros : " + findMaxSubarrayBruteForce(zeros));

        //to test the logic of the algorithm, we generate random arrays even inlucing negative numbers and compare the results of the two algorithms. If they are different, we have a problem.
        Random rnd = new Random(42);
        int mismatches = 0;
        
        for (int t = 0; t < 1000; t++) {
            int[] a = new int[1 + rnd.nextInt(60)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(11) - 5;

            Result x = findMaxSubarray(a);
            Result y = findMaxSubarrayBruteForce(a);

            if (x.low != y.low || x.high != y.high || x.sum != y.sum) mismatches++;
        }
        
        System.out.println("Random tests mismatches: " + mismatches);
    }









}
