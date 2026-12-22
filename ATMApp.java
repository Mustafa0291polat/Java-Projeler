import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ATMApp {

    static class Transaction {
        private final String timestamp;
        private final String type;
        private final double amount;
        private final double balanceAfter;

        public Transaction(String type, double amount, double balanceAfter) {
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
            this.type = type;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
        }

        @Override
        public String toString() {
            return String.format("[%s] %-14s | Tutar: %10.2f TL | Bakiye: %10.2f TL",
                    timestamp, type, amount, balanceAfter);
        }
    }

    static class BankAccount {
        private final String ownerName;
        private final String pin;
        private double balance;
        private final List<Transaction> history = new ArrayList<>();

        public BankAccount(String ownerName, String pin, double initialBalance) {
            this.ownerName = ownerName;
            this.pin = pin;
            this.balance = initialBalance;
            this.history.add(new Transaction("Açılış", initialBalance, initialBalance));
        }

        public String getOwnerName() {
            return ownerName;
        }

        public double getBalance() {
            return balance;
        }

        public boolean verifyPin(String inputPin) {
            return pin.equals(inputPin);
        }

        public boolean deposit(double amount) {
            if (amount <= 0) {
                return false;
            }
            balance += amount;
            history.add(new Transaction("Para Yatırma", amount, balance));
            return true;
        }

        public String withdraw(double amount) {
            if (amount <= 0) {
                return "Tutar sıfırdan büyük olmalıdır.";
            }
            if (amount > balance) {
                return "Yetersiz bakiye.";
            }
            balance -= amount;
            history.add(new Transaction("Para Çekme", amount, balance));
            return null;
        }

        public List<Transaction> getHistory() {
            return history;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankAccount account = new BankAccount("Mustafa Polat", "1234", 3000.0);

        System.out.println("=== JAVA ATM SİMÜLASYONU ===");
        System.out.println("(Varsayılan PIN: 1234)");

        int attempts = 3;
        boolean authenticated = false;
        while (attempts > 0) {
            System.out.print("PIN kodunuzu girin: ");
            String input = scanner.nextLine().trim();
            if (account.verifyPin(input)) {
                authenticated = true;
                break;
            }
            attempts--;
            System.out.println("Hatalı PIN! Kalan hak: " + attempts);
        }

        if (!authenticated) {
            System.out.println("Kartınız güvenlik nedeniyle bloke edildi.");
            scanner.close();
            return;
        }

        System.out.println("\nHoş geldiniz, " + account.getOwnerName() + "!");

        boolean running = true;
        while (running) {
            System.out.println("\n1) Bakiye Sorgula");
            System.out.println("2) Para Yatır");
            System.out.println("3) Para Çek");
            System.out.println("4) İşlem Geçmişi");
            System.out.println("0) Çıkış");
            System.out.print("Seçiminiz: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    System.out.printf("Güncel Bakiye: %.2f TL%n", account.getBalance());
                    break;
                case "2":
                    System.out.print("Yatırılacak tutar (TL): ");
                    try {
                        double amount = Double.parseDouble(scanner.nextLine().trim());
                        if (account.deposit(amount)) {
                            System.out.printf("İşlem başarılı. Yeni bakiye: %.2f TL%n", account.getBalance());
                        } else {
                            System.out.println("Pozitif bir tutar giriniz.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Geçerli bir sayı giriniz.");
                    }
                    break;
                case "3":
                    System.out.print("Çekilecek tutar (TL): ");
                    try {
                        double amount = Double.parseDouble(scanner.nextLine().trim());
                        String error = account.withdraw(amount);
                        if (error == null) {
                            System.out.printf("İşlem başarılı. Kalan bakiye: %.2f TL%n", account.getBalance());
                        } else {
                            System.out.println("Hata: " + error);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Geçerli bir sayı giriniz.");
                    }
                    break;
                case "4":
                    System.out.println("\n--- İŞLEM GEÇMİŞİ ---");
                    for (Transaction tx : account.getHistory()) {
                        System.out.println(tx);
                    }
                    break;
                case "0":
                    running = false;
                    System.out.println("İyi günler dileriz!");
                    break;
                default:
                    System.out.println("Geçersiz seçim.");
                    break;
            }
        }
        scanner.close();
    }
}
