package com.library.entity;

import java.time.LocalDate;

/**
 * 借阅记录（成员3：借阅管理）
 * 查询时额外携带图书与读者的展示字段（isbn/title/readerNo/readerName），仅供界面显示。
 */
public class BorrowRecord {
    private int borrowId;
    private int readerId;
    private int bookId;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int renewCount;
    private String status = "borrowed";

    // 展示用字段（来自 book / reader 联表）
    private String isbn;
    private String title;
    private String readerNo;
    private String readerName;

    public int getBorrowId() { return borrowId; }
    public void setBorrowId(int borrowId) { this.borrowId = borrowId; }

    public int getReaderId() { return readerId; }
    public void setReaderId(int readerId) { this.readerId = readerId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public int getRenewCount() { return renewCount; }
    public void setRenewCount(int renewCount) { this.renewCount = renewCount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getReaderNo() { return readerNo; }
    public void setReaderNo(String readerNo) { this.readerNo = readerNo; }

    public String getReaderName() { return readerName; }
    public void setReaderName(String readerName) { this.readerName = readerName; }

    /** 是否已经归还 */
    public boolean isReturned() { return "returned".equals(status); }

    /** 是否仍在借（含逾期未还） */
    public boolean isOutstanding() { return !isReturned(); }
}
