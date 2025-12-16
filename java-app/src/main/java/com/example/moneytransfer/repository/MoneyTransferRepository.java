package com.example.moneytransfer.repository;

import com.example.moneytransfer.model.MoneyTransfer;
import java.util.List;
import java.util.Optional;

public interface MoneyTransferRepository {
    MoneyTransfer create(MoneyTransfer transfer);
    Optional<MoneyTransfer> findById(int id);
    List<MoneyTransfer> findAll();
    MoneyTransfer update(MoneyTransfer transfer);
    void delete(int id);
}
