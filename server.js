import express from "express";

const app = express();
app.use(express.json({limit:"1mb"}));

app.get("/", (_req,res) => res.json({service:"GOUSUL AI backend",status:"ready"}));

app.post("/chat", async (req,res) => {
  try {
    const message = String(req.body?.message || "").trim();
    if (!message) return res.status(400).json({error:"message is required"});
    if (!process.env.OPENAI_API_KEY) return res.status(503).json({error:"AI service is not configured"});
    const model = process.env.OPENAI_MODEL || "gpt-4.1-mini";
    const response = await fetch("https://api.openai.com/v1/responses", {
      method:"POST",
      headers:{
        "Authorization":`Bearer ${process.env.OPENAI_API_KEY}`,
        "Content-Type":"application/json"
      },
      body:JSON.stringify({
        model,
        instructions:"You are GOUSUL AI, a helpful personal assistant. Reply in Bengali unless the user asks for another language. Never claim to have performed an action you did not perform.",
        input:message
      })
    });
    const data = await response.json();
    if (!response.ok) return res.status(502).json({error:"AI provider request failed"});
    const reply = (data.output || [])
      .flatMap(item => item.content || [])
      .filter(item => item.type === "output_text")
      .map(item => item.text)
      .join("\n") || "উত্তর পাওয়া যায়নি।";
    res.json({reply});
  } catch (_e) {
    res.status(500).json({error:"Internal server error"});
  }
});

const port = process.env.PORT || 3000;
app.listen(port, () => console.log(`GOUSUL AI backend listening on ${port}`));
