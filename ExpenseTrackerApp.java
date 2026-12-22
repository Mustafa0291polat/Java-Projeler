import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ExpenseTrackerApp {

    static class Entry {
        final String title;
        final String category;
        final double amount;
        final boolean income;

        Entry(String title, String category, double amount, boolean income) {
            this.title = title;
            this.category = category;
            this.amount = amount;
            this.income = income;
        }
    }

    private static final List<Entry> entries = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== GELİR & GİDER BÜTÇE TAKİP ===");
            System.out.println("1) Gelir Ekle");
            System.out.println("2) Gider Ekle");
            System.out.println("3) Tüm İşlemleri Listele");
            System.out.println("4) Bakiye ve Kategori Özeti");
            System.out.println("0) Çıkış");
            System.out.print("Seçiminiz: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addEntry(scanner, true);
                    break;
                case "2":
                    addEntry(scanner, false);
                    break;
                case "3":
                    listEntries();
                    break;
                case "4":
                    showSummary();
                    break;
                case "0":
                    System.out.println("Görüşmek üzere!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Geçersiz seçim.");
                    break;
            }
        }
    }

    private static void addEntry(Scanner scanner, boolean isIncome) {
        System.out.print("Açıklama: ");
        String title = scanner.nextLine().trim();
        System.out.print("Kategori (örn. Yemek, Ulaşım, Burs): ");
        String category = scanner.nextLine().trim();
        System.out.print("Tutar (TL): ");

        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (title.isEmpty() || category.isEmpty() || amount <= 0) {
                System.out.println("Tüm alanları geçerli şekilde doldurun.");
                return;
            }
            entries.add(new Entry(title, category, amount, isIncome));
            System.out.println((isIncome ? "Gelir" : "Gider") + " kaydedildi.");
        } catch (NumberFormatException e) {
            System.out.println("Geçerli bir tutar girin.");
        }
    }

    private static void listEntries() {
        if (entries.isEmpty()) {
            System.out.println("Henüz kayıtlı işlem yok.");
            return;
        }
        System.out.printf("%n%-8s %-20s %-15s %10s%n", "Tür", "Açıklama", "Kategori", "Tutar");
        System.out.println("----------------------------------------------------------");
        for (Entry e : entries) {
            String type = e.income ? "GELİR" : "GİDER";
            System.out.printf("%-8s %-20s %-15s %9.2f TL%n", type, e.title, e.category, e.amount);
        }
    }

    private static void showSummary() {
        double totalIncome = 0;
        double totalExpense = 0;
        Map<String, Double> expenseByCategory = new HashMap<>();

        for (Entry e : entries) {
            if (e.income) {
                totalIncome += e.amount;
            } else {
                totalExpense += e.amount;
                expenseByCategory.merge(e.category, e.amount, Double::sum);
            }
        }

        System.out.printf("%nToplam Gelir : %10.2f TL%n", totalIncome);
        System.out.printf("Toplam Gider : %10.2f TL%n", totalExpense);
        System.out.printf("Net Bakiye   : %10.2f TL%n", totalIncome - totalExpense);

        if (!expenseByCategory.isEmpty()) {
            System.out.println("\n--- Kategori Bazlı Giderler ---");
            for (Map.Entry<String, Double> cat : expenseByCategory.entrySet()) {
                double pct = totalExpense > 0 ? (cat.getValue() / totalExpense) * 100.0 : 0.0;
                System.out.printf("%-15s : %9.2f TL (%%%.1f)%n", cat.getKey(), cat.getValue(), pct);
            }
        }
    }
}
