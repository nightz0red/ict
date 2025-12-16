const express = require("express");
const cors = require("cors");
const path = require("path");

const { Pool } = require("pg");
const { MongoClient } = require("mongodb");

const app = express();
app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, "public")));

const DB = (process.env.DB || "postgres").toLowerCase();

const PG = {
  user: "postgres",
  host: "localhost",
  database: "ict_money_transfer",
  password: "anafin2005",
  port: 5432
};

const MONGO_URL = "mongodb://localhost:27017";
const MONGO_DB = "ict_money_transfer";

let pgPool = null;
let mongoClient = null;
let mongoDb = null;

async function initDb() {
  if (DB === "postgres") {
    pgPool = new Pool(PG);
    await pgPool.query("SELECT 1");
    console.log("✅ Using PostgreSQL");
  } else if (DB === "mongo") {
    mongoClient = new MongoClient(MONGO_URL);
    await mongoClient.connect();
    mongoDb = mongoClient.db(MONGO_DB);
    console.log("✅ Using MongoDB");
  } else {
    throw new Error("DB must be 'postgres' or 'mongo'");
  }
}

async function mongoNextId() {
  const counters = mongoDb.collection("counters");
  const res = await counters.findOneAndUpdate(
    { _id: "money_transfer" },
    { $inc: { seq: 1 } },
    { upsert: true, returnDocument: "after" }
  );
  return res.value.seq;
}

app.get("/api/transfers", async (req, res) => {
  try {
    if (DB === "postgres") {
      const r = await pgPool.query("SELECT * FROM money_transfer ORDER BY id");
      return res.json(r.rows);
    }
    const docs = await mongoDb.collection("money_transfer").find({}).sort({ id: 1 }).toArray();
    return res.json(docs);
  } catch (e) {
    console.error(e);
    res.status(500).json({ error: "Server error" });
  }
});

app.post("/api/transfers", async (req, res) => {
  try {
    const { sender_account, receiver_account, amount, status } = req.body;

    if (DB === "postgres") {
      const r = await pgPool.query(
        `INSERT INTO money_transfer (sender_account, receiver_account, amount, status)
         VALUES ($1,$2,$3,$4) RETURNING *`,
        [sender_account, receiver_account, Number(amount), status || "Completed"]
      );
      return res.status(201).json(r.rows[0]);
    }

    const id = await mongoNextId();
    const doc = {
      id,
      sender_account,
      receiver_account,
      amount: Number(amount),
      status: status || "Completed",
      transfer_date: new Date()
    };
    await mongoDb.collection("money_transfer").insertOne(doc);
    return res.status(201).json(doc);
  } catch (e) {
    console.error(e);
    res.status(500).json({ error: "Server error" });
  }
});

app.put("/api/transfers/:id", async (req, res) => {
  try {
    const id = Number(req.params.id);
    const { sender_account, receiver_account, amount, status } = req.body;

    if (DB === "postgres") {
      const r = await pgPool.query(
        `UPDATE money_transfer
         SET sender_account=$1, receiver_account=$2, amount=$3, status=$4
         WHERE id=$5 RETURNING *`,
        [sender_account, receiver_account, Number(amount), status, id]
      );
      return res.json(r.rows[0] || null);
    }

    const r = await mongoDb.collection("money_transfer").findOneAndUpdate(
      { id },
      { $set: { sender_account, receiver_account, amount: Number(amount), status } },
      { returnDocument: "after" }
    );
    return res.json(r.value || null);
  } catch (e) {
    console.error(e);
    res.status(500).json({ error: "Server error" });
  }
});

app.delete("/api/transfers/:id", async (req, res) => {
  try {
    const id = Number(req.params.id);

    if (DB === "postgres") {
      await pgPool.query("DELETE FROM money_transfer WHERE id=$1", [id]);
      return res.sendStatus(204);
    }

    await mongoDb.collection("money_transfer").deleteOne({ id });
    return res.sendStatus(204);
  } catch (e) {
    console.error(e);
    res.status(500).json({ error: "Server error" });
  }
});

initDb().then(() => {
  app.listen(3000, () => {
    console.log("✅ Web server: http://localhost:3000");
  });
});
