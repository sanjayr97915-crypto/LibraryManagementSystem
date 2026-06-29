package com.wipro.lms.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.UUID;

import com.wipro.lms.entity.Book;
import com.wipro.lms.entity.Member;
import com.wipro.lms.entity.Transaction;
import com.wipro.lms.util.BookNotAvailableException;
import com.wipro.lms.util.InvalidMemberException;
import com.wipro.lms.util.TransactionException;

public class LibraryService {

    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<Transaction> transactions;

    // Constructor
    public LibraryService(ArrayList<Book> books, ArrayList<Member> members) {
        this.books = books;
        this.members = members;
        this.transactions = new ArrayList<Transaction>();
    }

    // Validate Member
    public boolean validateMember(String memberId)
            throws InvalidMemberException {

        if (memberId == null || memberId.trim().isEmpty()) {
            throw new InvalidMemberException();
        }

        for (Member member : members) {
            if (member.getMemberId().equals(memberId)) {
                return true;
            }
        }

        throw new InvalidMemberException();
    }

    // Check Book Availability
    public boolean checkBookAvailability(String bookId)
            throws BookNotAvailableException {

        if (bookId == null || bookId.trim().isEmpty()) {
            throw new BookNotAvailableException();
        }

        for (Book book : books) {

            if (book.getBookId().equals(bookId)) {

                if (book.getAvailableCopies() > 0) {
                    return true;
                } else {
                    throw new BookNotAvailableException();
                }

            }
        }

        throw new BookNotAvailableException();
    }

    // Issue Book
    public Transaction issueBook(String memberId,
                                 String bookId,
                                 int days) throws Exception {

        validateMember(memberId);

        checkBookAvailability(bookId);

        Member selectedMember = null;
        Book selectedBook = null;

        // Find Member
        for (Member member : members) {

            if (member.getMemberId().equals(memberId)) {
                selectedMember = member;
                break;
            }

        }

        // Find Book
        for (Book book : books) {

            if (book.getBookId().equals(bookId)) {
                selectedBook = book;
                break;
            }

        }

        // Reduce Available Copies
        selectedBook.setAvailableCopies(
                selectedBook.getAvailableCopies() - 1);

        // Increase Borrow Count
        selectedMember.setBorrowedCount(
                selectedMember.getBorrowedCount() + 1);

        // Create Transaction
        Transaction transaction = new Transaction();

        transaction.setTransactionId(
                UUID.randomUUID().toString());

        transaction.setMemberId(memberId);

        transaction.setBookId(bookId);

        transaction.setIssueDate(LocalDate.now());

        transaction.setDueDate(
                LocalDate.now().plusDays(days));

        transaction.setReturnDate(null);

        transaction.setFine(0);

        transactions.add(transaction);

        return transaction;
    }

    // Return Book
    public double returnBook(String transactionId,
                             LocalDate returnDate)
            throws TransactionException {

        Transaction transaction = null;

        // Find Transaction
        for (Transaction tx : transactions) {

            if (tx.getTransactionId().equals(transactionId)) {
                transaction = tx;
                break;
            }

        }

        if (transaction == null) {
            throw new TransactionException();
        }

        if (transaction.getReturnDate() != null) {
            throw new TransactionException();
        }

        transaction.setReturnDate(returnDate);

        // Increase Available Copies
        for (Book book : books) {

            if (book.getBookId().equals(transaction.getBookId())) {

                book.setAvailableCopies(
                        book.getAvailableCopies() + 1);

                break;
            }

        }

        String membershipType = "";

        // Reduce Borrow Count
        for (Member member : members) {

            if (member.getMemberId().equals(transaction.getMemberId())) {

                member.setBorrowedCount(
                        member.getBorrowedCount() - 1);

                membershipType = member.getMembershipType();

                break;
            }

        }

        long daysLate = 0;

        if (returnDate.isAfter(transaction.getDueDate())) {

            daysLate = ChronoUnit.DAYS.between(
                    transaction.getDueDate(),
                    returnDate);

        }

        double fine = calculateFine(daysLate,
                                    membershipType);

        transaction.setFine(fine);

        return fine;
    }

    // Calculate Fine
    public double calculateFine(long daysLate,
                                String membershipType) {

        if (daysLate <= 0) {
            return 0;
        }

        if (membershipType.equalsIgnoreCase("REGULAR")) {
            return daysLate * 10;
        }

        if (membershipType.equalsIgnoreCase("PREMIUM")) {
            return daysLate * 5;
        }

        return 0;
    }

}