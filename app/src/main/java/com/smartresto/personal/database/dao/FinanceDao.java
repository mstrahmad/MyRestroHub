package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.CashbookEntryEntity;
import com.smartresto.personal.database.entity.CustomerEntity;
import com.smartresto.personal.database.entity.ExpenseEntity;
import com.smartresto.personal.database.entity.LedgerTransactionEntity;

import java.util.List;

@Dao
public interface FinanceDao {
    @Query("SELECT * FROM ledger_parties ORDER BY name ASC")
    List<CustomerEntity> getAllParties();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertParty(CustomerEntity party);

    @Query("SELECT * FROM ledger_transactions WHERE partyId = :partyId ORDER BY dateStr DESC")
    List<LedgerTransactionEntity> getTransactionsForParty(String partyId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertLedgerTransaction(LedgerTransactionEntity transaction);

    @Query("SELECT * FROM cashbook_entries ORDER BY dateStr DESC")
    List<CashbookEntryEntity> getAllCashbookEntries();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCashbookEntry(CashbookEntryEntity entry);

    @Query("SELECT * FROM expenses ORDER BY dateStr DESC")
    List<ExpenseEntity> getAllExpenses();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertExpense(ExpenseEntity expense);

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    void deleteExpenseById(String expenseId);
}