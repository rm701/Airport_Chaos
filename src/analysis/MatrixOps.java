package analysis;

import java.util.ArrayList;
import java.util.Random;



public class MatrixOps {

    static int CUTOFF = 64;

    public static String[] countUnique(Flight[] flights) {
        ArrayList<String> uniqueAirports = new ArrayList<>();   

        for (Flight f : flights) {
            if (!uniqueAirports.contains(f.getOrigin())) {
                uniqueAirports.add(f.getOrigin());
            }
            if (!uniqueAirports.contains(f.getDestination())) {
                uniqueAirports.add(f.getDestination());
            }
        }

        String [] uniqueAirportsArray = uniqueAirports.toArray(new String[0]);

        for(int i = 1; i < uniqueAirportsArray.length; i++){
            String key = uniqueAirportsArray[i];
            int j = i - 1;
            while(j >= 0 && uniqueAirportsArray[j].compareTo(key) > 0){
                uniqueAirportsArray[j + 1] = uniqueAirportsArray[j];
                j--;
            }
           
            uniqueAirportsArray[j + 1] = key;
            
        }
        return uniqueAirportsArray;



    }

    public static long[][] createFlightCountMatrix(Flight[] flights, String[] uniqueAirports) {
        /*'ArrayList<String> uniqueAirportsList = new ArrayList<>();
        uniqueAirportsList.addAll(java.util.Arrays.asList(uniqueAirports));
        int n = uniqueAirports.length;
        long[][] matrix = new long[n][n];
        for (Flight f : flights) {
            int originIndex = uniqueAirportsList.indexOf(f.getOrigin());
            int destinationIndex = uniqueAirportsList.indexOf(f.getDestination());
            matrix[originIndex][destinationIndex]++;
        }
        uniqueAirportsList.clear();
        return matrix;*/

        int n = uniqueAirports.length;
        long[][] matrix = new long[n][n];

        for (Flight f : flights) {
            int originIndex = indexOf(uniqueAirports, f.getOrigin());
            int destinationIndex = indexOf(uniqueAirports, f.getDestination());
            if (originIndex == -1 || destinationIndex == -1) {
                throw new IllegalArgumentException("Airport not in list for flight " + f.getFlightID() + ": " + f.getOrigin() + " -> " + f.getDestination());
         }
            matrix[originIndex][destinationIndex]++;
        }

        return matrix;
    }

    private static int indexOf(String[] array, String i) {
        for (int j = 0; j < array.length; j++) {
            if (array[j].equals(i)) {
                return j;
            }
        }
        return -1;
    }



    public static long[][] classicalMultiplication(long[][] A, long[][] B) {
        int n = A.length;
        int m = A[0].length;
        int p = B[0].length;

        if (m != B.length) {
            throw new IllegalArgumentException("Matrix dimensions do not match for multiplication. Should be A[n][m] and B[m][p].");
        }

        long[][] C = new long[n][p];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < p; j++) {
                for (int k = 0; k < m; k++) {
                    C[i][j] += A[i][k] * B[k][j];
                }
            }
        }

        return C;
    }

    public static long[][] strassenMultiplication(long[][] A, long[][] B) {
        int n = A.length;
        int size = 1;
        while (size < n) {
            size *= 2;
        }

        return crop(strassen(pad(A, size), pad(B, size)), n);
        
    }

    private static long[][] pad(long[][] A, int size) {
        long[][] p = new long[size][size];
        for (int i = 0; i < A.length; i++) {
           for(int j = 0; j < A[0].length; j++) {
                p[i][j] = A[i][j];
            }
        }
        return p;
    }

    private static long[][] crop(long[][] A, int n) {
        long[][] c = new long[n][n];
        for (int i = 0; i < n; i++) {
           for(int j = 0; j < n; j++) {
                c[i][j] = A[i][j];
            }
        }
        return c;
    }

    private static long[][] strassen(long[][] A, long[][] B) {
        int n = A.length;
        if(n <= CUTOFF){
            return classicalMultiplication(A, B);
        }

        int m = n / 2;
        long[][] A11 = new long[m][m];
        long[][] A12 = new long[m][m];
        long[][] A21 = new long[m][m];
        long[][] A22 = new long[m][m];

        long[][] B11 = new long[m][m];
        long[][] B12 = new long[m][m];
        long[][] B21 = new long[m][m];
        long[][] B22 = new long[m][m];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                A11[i][j] = A[i][j];
                A12[i][j] = A[i][j + m];
                A21[i][j] = A[i + m][j];
                A22[i][j] = A[i + m][j + m];

                B11[i][j] = B[i][j];
                B12[i][j] = B[i][j + m];
                B21[i][j] = B[i + m][j];
                B22[i][j] = B[i + m][j + m];
            }
        }

        long[][] P1 = strassen(A11, subtractMatrices(B12, B22));
        long[][] P2 = strassen(addMatrices(A11, A12), B22);
        long[][] P3 = strassen(addMatrices(A21, A22), B11);
        long[][] P4 = strassen(A22, subtractMatrices(B21, B11));
        long[][] P5 = strassen(addMatrices(A11, A22), addMatrices(B11, B22));
        long[][] P6 = strassen(subtractMatrices(A12, A22), addMatrices(B21, B22));
        long[][] P7 = strassen(subtractMatrices(A11, A21), addMatrices(B11, B12));

        long[][] r = addMatrices(subtractMatrices(addMatrices(P5, P4), P2), P6);
        long[][] s = addMatrices(P1, P2);
        long[][] t = addMatrices(P3, P4);
        long[][] u = addMatrices(subtractMatrices(addMatrices(P5, P1), P3), P7);

        long[][] C = new long[n][n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                C[i][j] = r[i][j];
                C[i][j + m] = s[i][j];
                C[i + m][j] = t[i][j];
                C[i + m][j + m] = u[i][j];
            }
        }

        return C;
        
    }

    private static long[][] addMatrices(long[][] A, long[][] B) {
        int n = A.length;
        long[][] C = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                C[i][j] = A[i][j] + B[i][j];
            }
        }
        return C;
    }

    private static long[][] subtractMatrices(long[][] A, long[][] B) {
        int n = A.length;
        long[][] C = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                C[i][j] = A[i][j] - B[i][j];
            }
        }
        return C;
    }

    public static long[][] randMatrix(int n, Random rand) {
        long[][] matrix = new long[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix[i][j] = rand.nextInt(10);
            }
        }
        return matrix;
    }

    private static void printMatrix(long[][] matrix) {
        for (long[] r: matrix) {
            for (long c : r) {
                System.out.print(c + " ");
            }
            System.out.println();
        }
    }

    public static void runCorrectnessCheck() {
        int [] sizes = {1, 2, 3, 5, 7, 8, 13, 16, 31}; 
        Random rand = new Random(42);
        int savedCutoff = CUTOFF;
        CUTOFF = 2; // Set a small cutoff for testing



        for (int n : sizes) {
            long[][] A = randMatrix(n, rand);
            long[][] B = randMatrix(n, rand);

            long[][] c = classicalMultiplication(A, B);
            long[][] s = strassenMultiplication(A, B);

            boolean areEqual = java.util.Arrays.deepEquals(c, s);
            System.out.println("\nThe results are equal. " + areEqual);
        }

        CUTOFF = savedCutoff; // Restore the original cutoff to its original value


    }

    public static void runBenchmark() {
        int[] sizes = {16, 32, 64, 128, 256, 512}; // Sizes of the matrices to test
        int repeats = 3; // Number of times to repeat each multiplication for averaging
        Random rand = new Random(42);

        System.out.println("Java " + System.getProperty("java.version") + ", " + System.getProperty("os.name") + ", CPUs=" + Runtime.getRuntime().availableProcessors() + ", cutoff=" + CUTOFF + ", repeats=" + repeats);

        for (int n : sizes) {
            long[][] A = randMatrix(n, rand);
            long[][] B = randMatrix(n, rand);

            long classicalTotal = 0;
            long strassenTotal = 0;

            for(int r = 0; r < repeats; r++) {
                long startTime = System.nanoTime();
                classicalMultiplication(A, B);
                classicalTotal += (System.nanoTime() - startTime);
                
                startTime = System.nanoTime();
                strassenMultiplication(A, B);
                strassenTotal += (System.nanoTime() - startTime);

            }
             System.out.printf("%6d %14.2f %14.2f%n", n, classicalTotal / repeats / 1e6, strassenTotal / repeats / 1e6);

        }


       

       

        
    }

    public static void runMatrixDemo(Flight[] flights) {
        String[] uniqueAirports = countUnique(flights);
        long[][] A = createFlightCountMatrix(flights, uniqueAirports);

        System.out.println("Airports: ");
        for(int i = 0; i < uniqueAirports.length; i++){
            System.out.println(i + " = " + uniqueAirports[i]);
        }
        
        System.out.println("\nMatrix A: row = origin, column = destination");
        printMatrix(A);

        long totalFlights = 0;
        for(int i = 0; i < A.length; i++){
            for(int j = 0; j < A[0].length; j++){
                totalFlights += A[i][j];
            }
        }

        System.out.println("\nTotal flights: " + totalFlights + ", unique airports: " + uniqueAirports.length);

        long[][] c = classicalMultiplication(A, A);
        System.out.println("\nClassical Multiplication Result:");
        printMatrix(c);

        long[][] s = strassenMultiplication(A, A);
        System.out.println("\nStrassen's Multiplication Result:");
        printMatrix(s);
        

        System.out.println("\nThe results are equal: " + java.util.Arrays.deepEquals(c, s));
    }


}
