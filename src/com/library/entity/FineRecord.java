package com.library.entity;

import java.time.LocalDate;

public class FineRecord {
    private Integer fineId;
    private Integer borrowId;
    private Integer readerId;
    private int overdueDays;
    private double fineAmount;
    private LocalDate fineDate;
    private int isPaid;

    // 一定要有无参构造！new FineRecord() 才不报错
    public FineRecord(){}

    public Integer getFineId() {
        return fineId;
    }
    public void setFineId(Integer fineId) {
        this.fineId = fineId;
    }
    public Integer getBorrowId() {
        return borrowId;
    }
    public void setBorrowId(Integer borrowId) {
        this.borrowId = borrowId;
    }
    public Integer getReaderId() {
        return readerId;
    }
    public void setReaderId(Integer readerId) {
        this.readerId = readerId;
    }
    public int getOverdueDays() {
        return overdueDays;
    }
    public void setOverdueDays(int overdueDays) {
        this.overdueDays = overdueDays;
    }
    public double getFineAmount() {
        return fineAmount;
    }
    public void setFineAmount(double fineAmount) {
        this.fineAmount = fineAmount;
    }
    public LocalDate getFineDate() {
        return fineDate;
    }
    public void setFineDate(LocalDate fineDate) {
        this.fineDate = fineDate;
    }
    public int getIsPaid() {
        return isPaid;
    }
    public void setIsPaid(int isPaid) {
        this.isPaid = isPaid;
    }

}

