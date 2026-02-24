package org.example;
import java.io.*;
import java.util.*;
public class LabWork2 {
    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        Scanner scanner = new Scanner(System.in);

        System.out.print("Введите количество DNS-серверов: ");
        int n = scanner.nextInt();
        scanner.nextLine();

        String[][] dnsArray = new String[3][n];

        String[] dnsList = new String[n];
        double[] avgTimes = new double[n];

        System.out.print("Автоматический ввод адресов? Y/N: ");
        String choice = scanner.nextLine().trim().toUpperCase();

        if (choice.equals("Y")) {
            String[] defaultDNS = {"mail.ru", "youtube.com", "twitch.tv", "google.com", "yandex.ru"};
            for (int i = 0; i < n; i++) {
                dnsList[i] = defaultDNS[i % defaultDNS.length];
            }
        } else {
            for (int i = 0; i < n; i++) {
                System.out.print("Введите адрес DNS-" + (i+1) + ": ");
                dnsList[i] = scanner.nextLine();
            }
        }

        for (int i = 0; i < n; i++) {
            System.out.println("\nПроверка " + dnsList[i] + ":");
            avgTimes[i] = Ping(dnsList[i]);

            dnsArray[0][i] = dnsList[i];
            dnsArray[1][i] = String.valueOf(avgTimes[i]);
        }

        System.out.println("\n=== МАССИВ 3×" + n + " ===");
        System.out.println("IP-адрес\t\tСреднее время\t\t Доп. инфа");
        for (int i = 0; i < n; i++) {
            System.out.println(dnsArray[0][i] + "\t\t" + dnsArray[1][i] + " мс");
        }

        double minTime = avgTimes[0];
        String minAddress = dnsList[0];
        for (int i = 1; i < n; i++) {
            if (avgTimes[i] < minTime) {
                minTime = avgTimes[i];
                minAddress = dnsList[i];
            }
        }

        System.out.println("\nНаименьшее время у " + minAddress + " с временем " + minTime + " мс");
    }

    private static double Ping(String dns) throws IOException {
        Process p1 = Runtime.getRuntime().exec("ping -n 4 " + dns);
// Вместо transferTo читаем построчно
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(p1.getInputStream(), "CP866"));  // для русской Windows
        String line;
        List<Integer> times = new ArrayList<>();  // список для хранения времени
        while ((line = reader.readLine()) != null) {
            System.out.println(line);  // выводим строку
            // Ищем где есть время
            if (line.contains("время=")) {
                // Находим число после "время="
                int start = line.indexOf("время=") + 6;  // +6 чтобы пропустить само "время="
                int end = line.indexOf("мс", start);     // ищем где "мс"

                String timeStr = line.substring(start, end).trim();  // вырезаем число
                int time = Integer.parseInt(timeStr);     // превращаем в число

                times.add(time);                           // добавляем в список
            }
        }

// После цикла считаем среднее
        if (!times.isEmpty()) {
            int sum = 0;
            for (int t : times) {
                sum += t;
            }
            double average = (double) sum / times.size();
            System.out.println("\n===============Timeeeee "+ average+" ms" +"=========================" );
            return average;
        }
        return -1;
    }
}