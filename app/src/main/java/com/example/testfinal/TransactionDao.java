package com.example.testfinal;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    public void insertTransaction(Transaction transaction);
    @Update
    public void updateTransaction(Transaction transaction);
    @Delete
    public void deleteTransaction(Transaction transaction);

    @Query("SELECT*FROM `Transaction` ORDER BY date DESC")
    List<Transaction>getAllTransaction();


    @Query("SELECT SUM(amount) FROM `Transaction` WHERE type = :transactionType")
    double getTotalAmountByType(String transactionType);

    @Query("SELECT category, SUM(amount) as totalAmount FROM `Transaction` WHERE type = 'Expense' GROUP BY category")
    List<CategorySummary>getExpenseSummaryByCategory();


}
