package com.library.entity;

import java.time.LocalDate;

public class Reservation {
    private Integer reservationId;
    private Integer readerId;
    private Integer bookId;
    private LocalDate reserveDate;
    private String status;

    public Integer getReservationId() {
        return reservationId;
    }

    public void setReservationId(Integer reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getReaderId() {
        return readerId;
    }

    public void setReaderId(Integer readerId2) {
        this.readerId = readerId2;
    }

    public Integer getBookId() {
        return bookId;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public LocalDate getReserveDate() {
        return reserveDate;
    }

    public void setReserveDate(LocalDate reserveDate) {
        this.reserveDate = reserveDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String string) {
        this.status = string;
    }

}

