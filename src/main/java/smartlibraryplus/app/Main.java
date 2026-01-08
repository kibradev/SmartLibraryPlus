package smartlibraryplus.app;

import smartlibraryplus.dao.BookDao;
import smartlibraryplus.dao.LoanDao;
import smartlibraryplus.dao.StudentDao;
import smartlibraryplus.entity.*;

import java.time.LocalDate;
import java.util.Scanner;

public class Main {

    static BookDao bookDao = new BookDao();
    static StudentDao studentDao = new StudentDao();
    static LoanDao loanDao = new LoanDao();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> addBook(sc);
                case "2" -> listBooks();
                case "3" -> addStudent(sc);
                case "4" -> listStudents();
                case "5" -> borrowBook(sc);
                case "6" -> listLoans();
                case "7" -> returnBook(sc);
                case "0" -> {
                    System.out.println("cikis yapildi");
                    return;
                }
                default -> System.out.println("yanlis secim");
            }
        }
    }

    static void printMenu() {
        System.out.println("\n1 - Kitap Ekle");
        System.out.println("2 - Kitaplari Listele");
        System.out.println("3 - Ogrenci Ekle");
        System.out.println("4 - Ogrencileri Listele");
        System.out.println("5 - Kitap Odunc Ver");
        System.out.println("6 - Odunc Listesini Goruntule");
        System.out.println("7 - Kitap Geri Teslim Al");
        System.out.println("0 - Cikis");
        System.out.print("secim: ");
    }

    static void addBook(Scanner sc) {
        System.out.print("kitap adi: ");
        String title = sc.nextLine().trim();
        System.out.print("yazar: ");
        String author = sc.nextLine().trim();
        System.out.print("yil: ");
        String yearStr = sc.nextLine().trim();

        int year;
        try {
            year = Integer.parseInt(yearStr);
        } catch (Exception e) {
            System.out.println("yil sayi olmali");
            return;
        }

        if (title.isEmpty() || author.isEmpty()) {
            System.out.println("bos birakma");
            return;
        }

        Book book = new Book(title, author, year, BookStatus.AVAILABLE);
        bookDao.save(book);
        System.out.println("kitap eklendi id=" + book.getId());
    }

    static void listBooks() {
        var books = bookDao.getAll();
        if (books.isEmpty()) {
            System.out.println("kitap yok");
            return;
        }
        books.forEach(b ->
                System.out.println(b.getId() + " | " + b.getTitle() + " | " + b.getAuthor() + " | " + b.getYear() + " | " + b.getStatus()));
    }

    static void addStudent(Scanner sc) {
        System.out.print("isim: ");
        String name = sc.nextLine().trim();
        System.out.print("bolum: ");
        String department = sc.nextLine().trim();

        if (name.isEmpty() || department.isEmpty()) {
            System.out.println("bos birakma");
            return;
        }

        Student student = new Student(name, department);
        studentDao.save(student);
        System.out.println("ogrenci eklendi id=" + student.getId());
    }

    static void listStudents() {
        var students = studentDao.getAll();
        if (students.isEmpty()) {
            System.out.println("ogrenci yok");
            return;
        }
        students.forEach(s ->
                System.out.println(s.getId() + " | " + s.getName() + " | " + s.getDepartment()));
    }

    static void borrowBook(Scanner sc) {
        System.out.print("ogrenci id: ");
        Long studentId = parseLong(sc.nextLine().trim());
        System.out.print("kitap id: ");
        Long bookId = parseLong(sc.nextLine().trim());
        System.out.print("borrowDate (YYYY-MM-DD): ");
        LocalDate borrowDate = parseDate(sc.nextLine().trim());

        if (studentId == null || bookId == null || borrowDate == null) {
            System.out.println("format yanlis");
            return;
        }

        Student student = studentDao.getById(studentId);
        if (student == null) {
            System.out.println("ogrenci bulunamadi");
            return;
        }

        Book book = bookDao.getById(bookId);
        if (book == null) {
            System.out.println("kitap bulunamadi");
            return;
        }

        if (book.getStatus() == BookStatus.BORROWED) {
            System.out.println("kitap zaten odunc verilmis");
            return;
        }

        Loan loan = new Loan(student, book, borrowDate);
        loanDao.save(loan);

        book.setStatus(BookStatus.BORROWED);
        bookDao.update(book);

        System.out.println("kitap odunc verildi loanId=" + loan.getId());
    }

    static void listLoans() {
        var loans = loanDao.getAll();
        if (loans.isEmpty()) {
            System.out.println("odunc kaydi yok");
            return;
        }

        loans.forEach(l ->
                System.out.println(
                        l.getStudent().getName() + " | " +
                                l.getBook().getTitle() + " | " +
                                l.getBorrowDate() + " | " +
                                l.getReturnDate()
                ));
    }

    static void returnBook(Scanner sc) {
        System.out.print("odunc id: ");
        Long loanId = parseLong(sc.nextLine().trim());
        System.out.print("returnDate (YYYY-MM-DD): ");
        LocalDate returnDate = parseDate(sc.nextLine().trim());

        if (loanId == null || returnDate == null) {
            System.out.println("format yanlis");
            return;
        }

        Loan loan = loanDao.getById(loanId);
        if (loan == null) {
            System.out.println("odunc kaydi bulunamadi");
            return;
        }

        if (loan.getReturnDate() != null) {
            System.out.println("zaten teslim alinmis");
            return;
        }

        loan.setReturnDate(returnDate);
        loanDao.update(loan);

        Book book = loan.getBook();
        book.setStatus(BookStatus.AVAILABLE);
        bookDao.update(book);

        System.out.println("kitap teslim alindi");
    }

    static Long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return null; }
    }

    static LocalDate parseDate(String s) {
        try { return LocalDate.parse(s); } catch (Exception e) { return null; }
    }
}
