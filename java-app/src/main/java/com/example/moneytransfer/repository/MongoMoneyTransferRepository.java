package com.example.moneytransfer.repository;

import com.example.moneytransfer.model.MoneyTransfer;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static com.mongodb.client.model.Filters.eq;

public class MongoMoneyTransferRepository implements MoneyTransferRepository {
    private final MongoCollection<Document> transfers;
    private final MongoCollection<Document> counters;

    public MongoMoneyTransferRepository(MongoDatabase db) {
        this.transfers = db.getCollection("money_transfer");
        this.counters = db.getCollection("counters");
    }

    private int nextId() {
        Document updated = counters.findOneAndUpdate(
                eq("_id", "money_transfer"),
                Updates.inc("seq", 1),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER)
        );
        return updated.getInteger("seq");
    }

    private static Date toDate(LocalDateTime dt) {
        return Date.from(dt.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDateTime fromDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private MoneyTransfer fromDoc(Document d) {
        return new MoneyTransfer(
                d.getInteger("id"),
                d.getString("sender_account"),
                d.getString("receiver_account"),
                d.getDouble("amount"),
                d.getString("status"),
                fromDate(d.getDate("transfer_date"))
        );
    }

    @Override
    public MoneyTransfer create(MoneyTransfer t) {
        if (t.getTransferDate() == null) t.setTransferDate(LocalDateTime.now());
        int id = nextId();
        t.setId(id);

        Document doc = new Document("id", id)
                .append("sender_account", t.getSenderAccount())
                .append("receiver_account", t.getReceiverAccount())
                .append("amount", t.getAmount())
                .append("status", t.getStatus())
                .append("transfer_date", toDate(t.getTransferDate()));

        transfers.insertOne(doc);
        return t;
    }

    @Override
    public Optional<MoneyTransfer> findById(int id) {
        Document d = transfers.find(eq("id", id)).first();
        if (d == null) return Optional.empty();
        return Optional.of(fromDoc(d));
    }

    @Override
    public List<MoneyTransfer> findAll() {
        List<MoneyTransfer> list = new ArrayList<>();
        for (Document d : transfers.find().sort(new Document("id", 1))) {
            list.add(fromDoc(d));
        }
        return list;
    }

    @Override
    public MoneyTransfer update(MoneyTransfer t) {
        if (t.getId() == null) throw new IllegalArgumentException("update: transfer.id is null");

        Document updated = transfers.findOneAndUpdate(
                eq("id", t.getId()),
                Updates.combine(
                        Updates.set("sender_account", t.getSenderAccount()),
                        Updates.set("receiver_account", t.getReceiverAccount()),
                        Updates.set("amount", t.getAmount()),
                        Updates.set("status", t.getStatus())
                ),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
        );

        if (updated == null) throw new RuntimeException("Mongo update: not found id=" + t.getId());
        return fromDoc(updated);
    }

    @Override
    public void delete(int id) {
        transfers.deleteOne(eq("id", id));
    }
}
