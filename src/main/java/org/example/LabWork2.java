package org.example;
import java.io.*;
import java.util.*;
public class LabWork2 {
    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        Scanner scanner = new Scanner(System.in);
        String dns1, dns2, dns3;
        double awgDns1,awgDns2,awgDns3;

        System.out.print("Автоматический ввод адресов? Если да напишите Y, если нет N\n");
        String choice = scanner.nextLine().trim().toUpperCase();
        if (choice.equals("Y")) {
            dns1 = "mail.ru";
            dns2 = "youtube.com";
            dns3 = "twitch.tv";
        } else {
            System.out.print("Введите адрес DNS1: ");
            dns1 = scanner.nextLine();

            System.out.print("Введите адрес DNS2: ");
            dns2 = scanner.nextLine();

            System.out.print("Введите адрес DNS3: ");
            dns3 = scanner.nextLine();
        }
        System.out.println("\nПроверка " + dns1 + ":");
        awgDns1 = Ping(dns1);

        System.out.println("\nПроверка " + dns2 + ":");
        awgDns2 = Ping(dns2);

        System.out.println("\nПроверка " + dns3 + ":");
        awgDns3 = Ping(dns3);

        double minAwgdns = (awgDns1 <= awgDns2 && awgDns1 <= awgDns3) ? awgDns1 :
                (awgDns2 <= awgDns1 && awgDns2 <= awgDns3) ? awgDns2 : awgDns3;

        String awgAddress = (awgDns1 <= awgDns2 && awgDns1 <= awgDns3) ? dns1 :
                (awgDns2 <= awgDns1 && awgDns2 <= awgDns3) ? dns2 : dns3;

        System.out.println("\nНаименьшее время у "+awgAddress +" с временем "+ minAwgdns + "мс" );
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