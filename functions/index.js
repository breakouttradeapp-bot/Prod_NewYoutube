const { onRequest } = require("firebase-functions/v2/https");
const logger = require("firebase-functions/logger");

const express = require("express");
const cors = require("cors");
const Groq = require("groq-sdk");

const app = express();

app.use(cors({ origin: true }));
app.use(express.json());

/* ---------------- GROQ CLIENT (SECURE) ---------------- */

// ✅ Create once (not inside every API)
const groq = new Groq({
  apiKey: process.env.GROQ_API_KEY
});

/* ---------------- TAG GENERATOR ---------------- */

app.post("/tags", async (req, res) => {
  try {
    const { title } = req.body;

    if (!title) {
      return res.status(400).json({ error: "Title is required" });
    }

    const completion = await groq.chat.completions.create({
      model: "llama-3.1-8b-instant",
      messages: [
        {
          role: "user",
          content: `Generate 20 SEO optimized YouTube tags for this video title: ${title}`
        }
      ]
    });

    res.json({
      success: true,
      result: completion.choices?.[0]?.message?.content || ""
    });

  } catch (error) {
    logger.error("Tags API Error:", error);
    res.status(500).json({ error: "Tag generation failed" });
  }
});


/* ---------------- HASHTAG GENERATOR ---------------- */

app.post("/hashtags", async (req, res) => {
  try {
    const { title } = req.body;

    if (!title) {
      return res.status(400).json({ error: "Title is required" });
    }

    const completion = await groq.chat.completions.create({
      model: "llama-3.1-8b-instant",
      messages: [
        {
          role: "user",
          content: `Generate viral YouTube hashtags for this video title: ${title}`
        }
      ]
    });

    res.json({
      success: true,
      result: completion.choices?.[0]?.message?.content || ""
    });

  } catch (error) {
    logger.error("Hashtag API Error:", error);
    res.status(500).json({ error: "Hashtag generation failed" });
  }
});


/* ---------------- DESCRIPTION GENERATOR ---------------- */

app.post("/description", async (req, res) => {
  try {
    const { title } = req.body;

    if (!title) {
      return res.status(400).json({ error: "Title is required" });
    }

    const completion = await groq.chat.completions.create({
      model: "llama-3.1-8b-instant",
      messages: [
        {
          role: "user",
          content: `Write an SEO optimized YouTube video description for: ${title}`
        }
      ]
    });

    res.json({
      success: true,
      result: completion.choices?.[0]?.message?.content || ""
    });

  } catch (error) {
    logger.error("Description API Error:", error);
    res.status(500).json({ error: "Description generation failed" });
  }
});


/* ---------------- VIRAL VIDEO IDEAS ---------------- */

app.post("/viral", async (req, res) => {
  try {
    const { topic } = req.body;

    if (!topic) {
      return res.status(400).json({ error: "Topic is required" });
    }

    const completion = await groq.chat.completions.create({
      model: "llama-3.1-8b-instant",
      messages: [
        {
          role: "user",
          content: `Give 10 viral YouTube video ideas for this topic: ${topic}`
        }
      ]
    });

    res.json({
      success: true,
      result: completion.choices?.[0]?.message?.content || ""
    });

  } catch (error) {
    logger.error("Viral API Error:", error);
    res.status(500).json({ error: "Viral idea generation failed" });
  }
});


/* ---------------- EXPORT FUNCTION ---------------- */

// ✅ Secure secret injection (Firebase v2)
exports.api = onRequest(
  {
    secrets: ["GROQ_API_KEY"]
  },
  app
);
