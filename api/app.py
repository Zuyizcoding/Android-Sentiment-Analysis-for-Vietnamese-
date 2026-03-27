from flask import Flask, request, jsonify
from transformers import RobertaForSequenceClassification, AutoTokenizer
import torch
from pyvi import ViTokenizer

app = Flask(__name__)

# ── Load model once at startup ──────────────────────────────────────────────
MODEL_NAME = "wonrax/phobert-base-vietnamese-sentiment"
print(f"[INFO] Loading model: {MODEL_NAME} ...")
tokenizer = AutoTokenizer.from_pretrained(MODEL_NAME, use_fast=False)
model = RobertaForSequenceClassification.from_pretrained(MODEL_NAME)
model.eval()
print("[INFO] Model loaded successfully!")


# ── Routes ──────────────────────────────────────────────────────────────────
@app.route("/", methods=["GET"])
def health():
    """Health check endpoint."""
    return jsonify({"status": "ok", "model": MODEL_NAME})


@app.route("/predict", methods=["POST"])
def predict():
    """
    POST /predict
    Body: { "text": "câu tiếng Việt cần phân tích" }
    Returns: { "label": "POS|NEG|NEU", "negative": 0.00, "positive": 0.99, "neutral": 0.01, "segmented_text": "..." }
    """
    data = request.get_json(silent=True)
    if not data or "text" not in data:
        return jsonify({"error": "Missing 'text' field in request body"}), 400

    text = data["text"].strip()
    if not text:
        return jsonify({"error": "Text cannot be empty"}), 400

    # PhoBERT requires word-segmented input (e.g., "tốt_lắm" not "tốt lắm")
    segmented = ViTokenizer.tokenize(text)
    print(f"[INFO] Original : {text}")
    print(f"[INFO] Segmented: {segmented}")

    # Tokenize and run inference
    input_ids = torch.tensor([tokenizer.encode(segmented)])
    with torch.no_grad():
        out = model(input_ids)
        probs = out.logits.softmax(dim=-1).tolist()[0]

    # Model output order: [NEG, POS, NEU]
    neg, pos, neu = probs[0], probs[1], probs[2]

    label_map = {0: "NEG", 1: "POS", 2: "NEU"}
    label = label_map[probs.index(max(probs))]

    result = {
        "label": label,
        "negative": round(neg, 4),
        "positive": round(pos, 4),
        "neutral": round(neu, 4),
        "segmented_text": segmented,
    }
    print(f"[INFO] Result: {result}")
    return jsonify(result)


if __name__ == "__main__":
    # 0.0.0.0 allows Android Emulator (10.0.2.2) to reach this server
    app.run(host="0.0.0.0", port=5000, debug=True)
