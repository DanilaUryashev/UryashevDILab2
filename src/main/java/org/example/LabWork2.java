package org.example;
import java.io.*;
import java.text.SimpleDateFormat;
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
                System.out.println("DNS-" + (i+1) + ": " + dnsList[i]); // показываем какие адреса выбраны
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
            dnsArray[2][i] = "✓"; // заполняем третью строку
        }

        System.out.println("\n=== МАССИВ 3×" + n + " ===");
        System.out.println("IP-адрес\t\tСреднее время\t\tСтатус");
        for (int i = 0; i < n; i++) {
            System.out.println(dnsArray[0][i] + "\t\t" + dnsArray[1][i] + " мс\t\t" + dnsArray[2][i]);
        }

        double minTime = avgTimes[0];
        String minAddress = dnsList[0];
        for (int i = 1; i < n; i++) {
            if (avgTimes[i] < minTime && avgTimes[i] > 0) {
                minTime = avgTimes[i];
                minAddress = dnsList[i];
            }
        }

        System.out.println("\nНаименьшее время у " + minAddress + " с временем " + minTime + " мс");

        // Сохраняем результаты в файл
       // saveResultsToFile(dnsArray, n);

        // Спрашиваем про рекурсивное чтение
        System.out.print("\nХотите просмотреть все сохранённые файлы? (Y/N): ");
        String viewChoice = scanner.nextLine().trim().toUpperCase();

        if (viewChoice.equals("Y")) {
            System.out.print("Введите путь для поиска файлов (или '.' для текущей папки): ");
            String searchPath = scanner.nextLine().trim();  // читаем один раз
            if (searchPath.equals(".")) {
                searchPath = "Result Ping";
            }
            System.out.println("\n=== РЕКУРСИВНОЕ ЧТЕНИЕ ФАЙЛОВ ===");
            readAllFiles(searchPath);
        }
    }

    private static double Ping(String dns) throws IOException {
        Process p1 = Runtime.getRuntime().exec("ping -n 4 " + dns);
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(p1.getInputStream(), "CP866"));
        String line;
        List<Integer> times = new ArrayList<>();

        while ((line = reader.readLine()) != null) {
            System.out.println(line);
            if (line.contains("время=")) {
                int start = line.indexOf("время=") + 6;
                int end = line.indexOf("мс", start);
                String timeStr = line.substring(start, end).trim();
                int time = Integer.parseInt(timeStr);
                times.add(time);
            }
        }

        if (!times.isEmpty()) {
            int sum = 0;
            for (int t : times) {
                sum += t;
            }
            double average = (double) sum / times.size();
            System.out.println("Среднее время: " + average + " мс");
            return average;
        }
        return -1;
    }

    private static void saveResultsToFile(String[][] dnsArray, int n) {
        String folderName = "Result Ping";
        File folder = new File(folderName);
        if (!folder.exists()) {
            folder.mkdir();
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String fileName = "testPing_" + dateFormat.format(new Date()) + ".txt";
        String filePath = folderName + "/" + fileName;

        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("=== РЕЗУЛЬТАТЫ ПРОВЕРКИ DNS ===");
            writer.println("Дата: " + new Date());
            writer.println("Количество DNS: " + n);
            writer.println();

            for (int i = 0; i < n; i++) {
                writer.println(dnsArray[0][i] + " - " + dnsArray[1][i] + " мс");
            }

            System.out.println("\nРезультаты сохранены в файл: " + filePath);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private static void readAllFiles(String path) {
        File dir = new File(path);
        File[] files = dir.listFiles();

        if (files == null || files.length == 0) {
            System.out.println("Папка пуста или не существует: " + path);
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                System.out.println("\nПапка: " + file.getPath());
                readAllFiles(file.getPath());
            } else {
                System.out.println("\n--------------------------------------");
                System.out.println("\nФайл: " + file.getName());
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println("   " + line);
                    }
                } catch (IOException e) {
                    System.out.println("Ошибка чтения: " + e.getMessage());
                }
            }
        }
    }
}