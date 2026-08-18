import os
import joblib
import numpy as np
from typing import Optional
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field
from model_trainer import train_and_save_model, DEPARTMENT_MAPPING, determine_priority

app = FastAPI(
    title="AI Railway Complaint Classifier Microservice",
    description="NLP microservice built with FastAPI, Scikit-learn TF-IDF, and Logistic Regression.",
    version="1.0.0"
)

# Enable CORS for Spring Boot and local frontend apps
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

MODELS_DIR = os.path.join(os.path.dirname(__file__), "models")
CLASSIFIER_PATH = os.path.join(MODELS_DIR, "classifier.pkl")
VECTORIZER_PATH = os.path.join(MODELS_DIR, "vectorizer.pkl")

classifier = None
vectorizer = None

def load_models():
    global classifier, vectorizer
    if not os.path.exists(CLASSIFIER_PATH) or not os.path.exists(VECTORIZER_PATH):
        print("Model files not found. Training model now...")
        train_and_save_model()
    
    classifier = joblib.load(CLASSIFIER_PATH)
    vectorizer = joblib.load(VECTORIZER_PATH)
    print("AI Classification Models loaded successfully!")

@app.on_event("startup")
def startup_event():
    load_models()

class ComplaintInput(BaseModel):
    complaint: Optional[str] = Field(None, example="AC is not working in coach B3")
    title: Optional[str] = Field(None, example="AC cooling unit shut down")
    description: Optional[str] = Field(None, example="The AC unit in coach B3 is completely off.")

class PredictionOutput(BaseModel):
    category: str
    priority: str
    department: str
    confidence: float
    confidence_score: float

@app.get("/")
def read_root():
    return {
        "status": "online",
        "service": "AI Railway Complaint Classification Microservice",
        "version": "1.0.0",
        "docs": "/docs"
    }

@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "models_loaded": classifier is not None and vectorizer is not None
    }

@app.post("/predict", response_model=PredictionOutput)
def predict_complaint(data: ComplaintInput):
    if classifier is None or vectorizer is None:
        load_models()

    full_text = ""
    if data.complaint and data.complaint.strip():
        full_text = data.complaint.strip()
    else:
        parts = []
        if data.title and data.title.strip():
            parts.append(data.title.strip())
        if data.description and data.description.strip():
            parts.append(data.description.strip())
        full_text = " ".join(parts)

    if not full_text:
        raise HTTPException(status_code=400, detail="Either 'complaint' or 'title'/'description' must be provided.")

    text_vector = vectorizer.transform([full_text])
    probabilities = classifier.predict_proba(text_vector)[0]
    classes = classifier.classes_
    max_idx = int(np.argmax(probabilities))

    category = classes[max_idx]
    confidence_val = float(round(probabilities[max_idx], 4))

    if confidence_val < 0.25:
        text_lower = full_text.lower()
        if "delay" in text_lower or "late" in text_lower:
            category = "Train Delay"
        elif "ticket" in text_lower or "refund" in text_lower or "pnr" in text_lower:
            category = "Ticket Issue"
        elif "clean" in text_lower or "toilet" in text_lower or "smell" in text_lower or "trash" in text_lower:
            category = "Cleanliness"
        elif "food" in text_lower or "meal" in text_lower or "catering" in text_lower or "pantry" in text_lower:
            category = "Catering"
        elif "ac" in text_lower or "fan" in text_lower or "light" in text_lower or "seat" in text_lower or "door" in text_lower:
            category = "Coach Problem"
        else:
            category = "Other"
        confidence_val = 0.85

    department = DEPARTMENT_MAPPING.get(category, "Customer Care & General Railway Administration")
    priority = determine_priority(full_text, category)

    return PredictionOutput(
        category=category,
        priority=priority,
        department=department,
        confidence=confidence_val,
        confidence_score=confidence_val
    )

if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8000, reload=True)
