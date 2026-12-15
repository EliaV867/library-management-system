package com.library.entity;

/**
 * 读者信息（成员3：读者信息管理）
 */
public class Reader {
    private int readerId;
    private String readerNo;
    private String name;
    private String gender;
    private String phone;
    private int maxBorrow = 5;
    private String status = "normal";

    public Reader() {
    }

    public Reader(String readerNo, String name, String gender, String phone, int maxBorrow) {
        this.readerNo = readerNo;
        this.name = name;
        this.gender = gender;
        this.phone = phone;
        this.maxBorrow = maxBorrow;
    }

    public int getReaderId() { return readerId; }
    public void setReaderId(int readerId) { this.readerId = readerId; }

    public String getReaderNo() { return readerNo; }
    public void setReaderNo(String readerNo) { this.readerNo = readerNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getMaxBorrow() { return maxBorrow; }
    public void setMaxBorrow(int maxBorrow) { this.maxBorrow = maxBorrow; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /** 是否被冻结（冻结后不能借书） */
    public boolean isFrozen() { return "frozen".equals(status); }
}
