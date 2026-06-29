package com.wipro.lms.main;

import java.time.LocalDate;
import java.util.ArrayList;

import com.wipro.lms.entity.Book;
import com.wipro.lms.entity.Member;
import com.wipro.lms.entity.Transaction;
import com.wipro.lms.service.LibraryService;

public class Main {

    public static void main(String[] args) {

        ArrayList<Book> books = new ArrayList<>();

        books.add(new Book("B001", "The Alchemist",
                "Paulo Coelho", 3, 3));

        books.add(new Book("B002", "Clean Code",
                "Robert Martin", 2, 0));

        ArrayList<Member> members = new ArrayList<>();

        members.add(new Member("M001",
                "John Carter",
                "REGULAR",
                0));

        members.add(new Member("M002",
                "Alice Johnson",
                "PREMIUM",
                0));

        LibraryService service =
                new LibraryService(books, members);

        try {

            // Validate Member
            service.validateMember("M001");

            // Check Book Availability
            service.checkBookAvailability("B001");

            // Issue Book
            Transaction tx =
                    service.issueBook("M001",
                                      "B001",
                                      14);

            System.out.println(
                    "Issued Successfully!");

            System.out.println(
                    "Transaction ID : "
                    + tx.getTransactionId());

            // Return Book after 19 days
            double fine =
                    service.returnBook(
                            tx.getTransactionId(),
                            LocalDate.now().plusDays(19));

            System.out.println(
                    "Fine Amount : Rs. "
                    + fine);

        }

        catch (Exception ex) {

            System.out.println(ex);

        }

    }

}