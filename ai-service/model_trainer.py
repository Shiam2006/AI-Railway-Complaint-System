import os
import joblib
import numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import Pipeline

# Target Categories: Train Delay, Ticket Issue, Cleanliness, Catering, Coach Problem, Other
TRAINING_DATA = [
    # Train Delay
    ("Train is running 4 hours late with no announcement at platform", "Train Delay"),
    ("Extreme delay in Rajdhani Express due to signal failure", "Train Delay"),
    ("Train halted outside junction for over 3 hours", "Train Delay"),
    ("Arrival time missed by 5 hours passenger stranded", "Train Delay"),
    ("Schedule broken express train delayed significantly", "Train Delay"),
    ("Why is train 12951 delayed today at Surat?", "Train Delay"),
    ("Loco engine failure caused 2 hour delay", "Train Delay"),
    ("Train running late by 6 hours no water or updates provided", "Train Delay"),

    # Ticket Issue
    ("Amount deducted from bank but ticket not generated PNR failed", "Ticket Issue"),
    ("TTE forced extra payment despite valid confirmed ticket", "Ticket Issue"),
    ("Cancellation refund not credited after 10 working days", "Ticket Issue"),
    ("Double deduction on IRCTC booking portal", "Ticket Issue"),
    ("PNR status showing waitlisted despite booking 3 months back", "Ticket Issue"),
    ("Overcharged for senior citizen quota ticket", "Ticket Issue"),
    ("Counter clerk gave incorrect change and duplicate ticket", "Ticket Issue"),
    ("Seat assigned twice to different passengers in coach B1", "Ticket Issue"),

    # Cleanliness
    ("Toilet in coach S3 is overflowing and extremely stinking", "Cleanliness"),
    ("Garbage and empty plastic bottles dumped under berth 42", "Cleanliness"),
    ("No water in washroom and floor is dirty", "Cleanliness"),
    ("Pest and cockroach infestation inside AC 3 tier coach", "Cleanliness"),
    ("Unclean bedsheets and dirty blanket provided in 2AC", "Cleanliness"),
    ("Dustbin overflowing near washbasin", "Cleanliness"),
    ("Smell of sewage coming from coach toilet", "Cleanliness"),
    ("Soiled curtains and unclean window glasses in coach A2", "Cleanliness"),

    # Catering
    ("Food served in dinner was cold spoiled and smelled bad", "Catering"),
    ("Pantry car charger extra 50 rupees above MRP for water bottle", "Catering"),
    ("Hair found in lunch meal tray provided by IRCTC catering", "Catering"),
    ("Substandard quality of tea and breakfast served on board", "Catering"),
    ("Unclean drinking water provided in pantry car", "Catering"),
    ("Stale pantry food caused food poisoning to passenger", "Catering"),
    ("No meal served despite paying catering charges in ticket", "Catering"),
    ("Rude behavior of catering staff when complaining about food quality", "Catering"),

    # Coach Problem
    ("AC cooling unit completely shutdown in B2 coach, suffocating heat", "Coach Problem"),
    ("Charging socket near berth 12 not working", "Coach Problem"),
    ("Ceiling fan making loud screeching noise and flickering light", "Coach Problem"),
    ("Emergency door latch jammed and window glass cracked", "Coach Problem"),
    ("Upper berth chain broken unsafe for passenger", "Coach Problem"),
    ("AC vent leaking water onto middle berth", "Coach Problem"),
    ("Coach door lock broken causing security concern at night", "Coach Problem"),
    ("Cushion on seat 45 torn and springs coming out", "Coach Problem"),

    # Other
    ("Luggage stolen from under berth while passenger was sleeping", "Other"),
    ("RPF constable misbehaved with passenger at station", "Other"),
    ("Medical assistance needed for elderly passenger with chest pain", "Other"),
    ("Lost wallet near platform 4 inquiry request", "Other"),
    ("Unauthorized vendors selling unapproved items in reserved coach", "Other"),
    ("Noise nuisance by co-passengers playing loud music late night", "Other"),
    ("Inquiry regarding wheelchair facility for disabled person", "Other")
]

DEPARTMENT_MAPPING = {
    "Train Delay": "Train Operations & Traffic Department",
    "Ticket Issue": "Commercial & Passenger Ticketing",
    "Cleanliness": "Sanitation & On-Board Housekeeping (OBHS)",
    "Catering": "IRCTC Food & Catering Services",
    "Coach Problem": "Mechanical & Electrical Carriage Department",
    "Other": "Customer Care & General Railway Administration"
}

HIGH_PRIORITY_KEYWORDS = ["urgent", "emergency", "stolen", "poisoning", "fire", "leak", "overflowing", "suffocating", "chest pain", "hours late", "no water", "ac cooling failed"]
LOW_PRIORITY_KEYWORDS = ["inquiry", "wheelchair", "change", "noise", "delayed today"]

def determine_priority(text: str, category: str) -> str:
    text_lower = text.lower()
    if any(keyword in text_lower for keyword in HIGH_PRIORITY_KEYWORDS):
        return "HIGH"
    if category in ["Coach Problem", "Cleanliness"] and ("ac" in text_lower or "toilet" in text_lower):
        return "HIGH"
    if any(keyword in text_lower for keyword in LOW_PRIORITY_KEYWORDS):
        return "LOW"
    return "MEDIUM"

def train_and_save_model():
    texts, labels = zip(*TRAINING_DATA)
    
    vectorizer = TfidfVectorizer(ngram_range=(1, 2), stop_words="english", min_df=1)
    X = vectorizer.fit_transform(texts)
    
    classifier = LogisticRegression(C=1.0, solver="lbfgs", max_iter=500, random_state=42)
    classifier.fit(X, labels)
    
    models_dir = os.path.join(os.path.dirname(__file__), "models")
    os.makedirs(models_dir, exist_ok=True)
    
    joblib.dump(classifier, os.path.join(models_dir, "classifier.pkl"))
    joblib.dump(vectorizer, os.path.join(models_dir, "vectorizer.pkl"))
    
    print("Model and vectorizer trained and saved successfully in 'models/' folder!")

if __name__ == "__main__":
    train_and_save_model()
