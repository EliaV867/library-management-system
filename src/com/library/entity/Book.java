package com.library.entity;

/**
 * 图书实体类，对应数据库 book 表
 */
public class Book {
    private int bookId;          // 主键
    private String isbn;         // ISBN，唯一
    private String title;        // 书名
    private String author;       // 作者
    private String publisher;    // 出版社
    private int categoryId;      // 分类 id（关联 category 表）
    private int stock;           // 当前可借数量
    private int total;           // 馆藏总数

    // 非数据库字段：联表查询时把分类名一起查出来，方便表格直接显示
    private String categoryName;

    public Book() {}

    public Book(String isbn, String title, String author, String publisher,
                int categoryId, int stock, int total) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.categoryId = categoryId;
        this.stock = stock;
        this.total = total;
    }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    @Override
    public String toString() {
        return "Book{id=" + bookId + ", isbn=" + isbn + ", title=" + title
                + ", author=" + author + ", categoryId=" + categoryId
                + ", stock=" + stock + "/" + total + "}";
    }
}
