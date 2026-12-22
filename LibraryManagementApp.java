import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class LibraryManagementApp {

    static class Book {
        private final int id;
        private final String title;
        private final String author;
        private boolean borrowed;
        private String borrower;

        public Book(int id, String title, String author) {
            this.id = id;
            this.title = title;
            this.author = author;
        }

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getAuthor() { return author; }
        public boolean isBorrowed() { return borrowed; }
        public String getBorrower() { return borrower; }

        public boolean borrowBook(String memberName) {
            if (borrowed) return false;
            this.borrowed = true;
            this.borrower = memberName;
            return true;
        }

        public boolean returnBook() {
            if (!borrowed) return false;
            this.borrowed = false;
            this.borrower = null;
            return true;
        }
    }

    private static final List<Book> books = new ArrayList<>();
    private static int nextId = 1;

    public static void main(String[] args) {
        books.add(new Book(nextId++, "Effective Java", "Joshua Bloch"));
        books.add(new Book(nextId++, "Clean Code", "Robert C. Martin"));
        books.add(new Book(nextId++, "Kürk Mantolu Madonna", "Sabahattin Ali"));

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== KÜTÜPHANE YÖNETİM SİSTEMİ ===");
            System.out.println("1) Kitapları Listele");
            System.out.println("2) Yeni Kitap Ekle");
            System.out.println("3) Kitap Ara");
            System.out.println("4) Ödünç Al");
            System.out.println("5) İade Et");
            System.out.println("0) Çıkış");
            System.out.print("Seçiminiz: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    printBooks(books);
                    break;
                case "2":
                    addBook(scanner);
                    break;
                case "3":
                    searchBooks(scanner);
                    break;
                case "4":
                    borrowBook(scanner);
                    break;
                case "5":
                    returnBook(scanner);
                    break;
                case "0":
                    System.out.println("Program sonlandırıldı.");
                    scanner.close();
                    return;
                default:
                    System.out.println("Geçersiz seçim.");
                    break;
            }
        }
    }

    private static void printBooks(List<Book> list) {
        if (list.isEmpty()) {
            System.out.println("Kayıtlı kitap bulunamadı.");
            return;
        }
        System.out.printf("%n%-4s %-26s %-22s %s%n", "ID", "Başlık", "Yazar", "Durum");
        System.out.println("--------------------------------------------------------------------");
        for (Book b : list) {
            String status = b.isBorrowed() ? "Ödünçte (" + b.getBorrower() + ")" : "Müsait";
            System.out.printf("%-4d %-26s %-22s %s%n", b.getId(), b.getTitle(), b.getAuthor(), status);
        }
    }

    private static void addBook(Scanner scanner) {
        System.out.print("Kitap Başlığı: ");
        String title = scanner.nextLine().trim();
        System.out.print("Yazar: ");
        String author = scanner.nextLine().trim();
        if (title.isEmpty() || author.isEmpty()) {
            System.out.println("Başlık ve yazar boş olamaz.");
            return;
        }
        books.add(new Book(nextId++, title, author));
        System.out.println("Kitap başarıyla eklendi.");
    }

    private static void searchBooks(Scanner scanner) {
        System.out.print("Aranacak kelime: ");
        String query = scanner.nextLine().trim().toLowerCase();
        List<Book> matches = new ArrayList<>();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(query) || b.getAuthor().toLowerCase().contains(query)) {
                matches.add(b);
            }
        }
        printBooks(matches);
    }

    private static Book findById(int id) {
        for (Book b : books) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    private static void borrowBook(Scanner scanner) {
        System.out.print("Ödünç alınacak Kitap ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Book book = findById(id);
            if (book == null) {
                System.out.println("Kitap bulunamadı.");
                return;
            }
            System.out.print("Üye Adı: ");
            String member = scanner.nextLine().trim();
            if (member.isEmpty()) {
                System.out.println("Üye adı boş olamaz.");
                return;
            }
            if (book.borrowBook(member)) {
                System.out.println("'" + book.getTitle() + "' kitabı " + member + " adına ödünç verildi.");
            } else {
                System.out.println("Bu kitap şu anda ödünçte.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Geçerli bir sayısal ID girin.");
        }
    }

    private static void returnBook(Scanner scanner) {
        System.out.print("İade edilecek Kitap ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            Book book = findById(id);
            if (book == null) {
                System.out.println("Kitap bulunamadı.");
                return;
            }
            if (book.returnBook()) {
                System.out.println("'" + book.getTitle() + "' iade alındı.");
            } else {
                System.out.println("Bu kitap zaten kütüphanede.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Geçerli bir sayısal ID girin.");
        }
    }
}
