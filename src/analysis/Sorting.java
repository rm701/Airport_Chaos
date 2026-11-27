package analysis;

import java.util.ArrayList;
import java.util.List;

public class Sorting{

    public Flight[] SORT_PRIORITY(Flight[] flights){
        int max = 0;
        for (Flight flight : flights) {
            if (flight.getPriority() > max) {
                max = flight.getPriority();
            }
        }

        int [] C = new int[max];
        for(int i = 0; i < max; i++){
            C[i] = 0;
        }

        for(int j = 0; j < flights.length; j++){
            C[flights[j].getPriority() - 1]++;
        }

        for(int i = 1; i < max; i++){
            C[i] += C[i - 1];
        }

        Flight[] B = new Flight[flights.length];
        for(int j = flights.length - 1; j >= 0; j--){
            B[C[flights[j].getPriority() - 1] - 1] = flights[j];
            C[flights[j].getPriority() - 1]--;
        }




        return B;
    }


    public Flight[] SORT_ID(Flight[] flights){
        int m = 0;
        for (Flight flight : flights) {
            if (flight.getFlightID().length() > m) {
                m = flight.getFlightID().length();
            }
        }

        for (int i = m - 1; i >= 0; i--) {
            flights = countingSort(flights, i);
        }

        return flights;
        
    }


    private Flight[] countingSort(Flight[] flights, int i) {
        int n = flights.length;
       
        int[] C = new int[257];
         for (int j = 0; j <= 256; j++) {
            C[j] = 0;
        }


        for (int j = 0; j < n; j++) {
            String id = flights[j].getFlightID();
            if(id.length() > i){
                C[id.charAt(i) + 1]++;
            }else{
                C[0]++;
            }



        }

        for (int j = 1; j <= 256; j++) {
            C[j] += C[j - 1];
        }

        Flight[] B = new Flight[n];

        for (int k = n - 1; k >= 0; k--) {
            String id = flights[k].getFlightID();
            if(id.length() > i){
                B[C[id.charAt(i) + 1] - 1] = flights[k];
                C[id.charAt(i) + 1]--;
            }else{
                B[C[0] - 1] = flights[k];
                C[0]--;
            }
        }

        return B;
    }












}