	package com.library.entity;

	import java.time.LocalDate;

	public class Borrow {
	    private Integer borrowId;
	    private Integer readerId;
	    private Integer bookId;
	    private LocalDate borrowDate;
	    private LocalDate dueDate;
	    private LocalDate returnDate;

	    public Borrow(){}

	    public Borrow(Integer borrowId, Integer readerId, Integer bookId, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate) {
	        this.borrowId = borrowId;
	        this.readerId = readerId;
	        this.bookId = bookId;
	        this.borrowDate = borrowDate;
	        this.dueDate = dueDate;
	        this.returnDate = returnDate;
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

		public Integer getBookId() {
			return bookId;
		}

		public void setBookId(Integer bookId) {
			this.bookId = bookId;
		}

		public LocalDate getBorrowDate() {
			return borrowDate;
		}

		public void setBorrowDate(LocalDate borrowDate) {
			this.borrowDate = borrowDate;
		}

		public LocalDate getDueDate() {
			return dueDate;
		}

		public void setDueDate(LocalDate dueDate) {
			this.dueDate = dueDate;
		}

		public LocalDate getReturnDate() {
			return returnDate;
		}

		public void setReturnDate(LocalDate returnDate) {
			this.returnDate = returnDate;
		}
	    
	    
	}
