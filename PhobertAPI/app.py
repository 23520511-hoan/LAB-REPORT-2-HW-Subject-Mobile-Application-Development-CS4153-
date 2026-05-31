from flask import Flask, request, jsonify
from transformers import AutoTokenizer, AutoModelForSequenceClassification
import torch

app = Flask(__name__)

# Tải model và tokenizer từ HuggingFace
MODEL_NAME = "wonrax/phobert-base-vietnamese-sentiment"
print("Loading PhoBERT model... Please wait.")
tokenizer = AutoTokenizer.from_pretrained(MODEL_NAME, use_fast=False)
model = AutoModelForSequenceClassification.from_pretrained(MODEL_NAME)

# Định nghĩa các nhãn cảm xúc
LABELS = ["NEG", "POS", "NEU"]

@app.route('/api/sentiment', methods=['POST'])
def analyze_sentiment():
    try:
        data = request.get_json()
        text = data.get('text', '')

        if not text:
            return jsonify({"error": "No text provided"}), 400

        # Tiền xử lý text và đưa vào model
        inputs = tokenizer(text, return_tensors="pt", truncation=True, max_length=256)
        
        with torch.no_grad():
            outputs = model(**inputs)
            logits = outputs.logits
            predicted_class_id = torch.argmax(logits, dim=-1).item()
            
        sentiment = LABELS[predicted_class_id]

        return jsonify({
            "text": text,
            "sentiment": sentiment,
            "status": "success"
        })

    except Exception as e:
        return jsonify({"error": str(e)}), 500

@app.route('/', methods=['GET'])
def home():
    return "PhoBERT Sentiment Analysis API is running!"

if __name__ == '__main__':
    # Chạy Flask server trên port 5000
    app.run(host='0.0.0.0', port=5000, debug=True)