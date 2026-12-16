from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
import random
import os

app = Flask(__name__)
CORS(app)

def calculate_ai_risk_score(data):
    """
    CareBridge ML Fraud Risk Scoring Model
    Combines anomaly features:
    - Duplicate identity flags
    - Rejection history
    - Account age vs claim size ratio
    - Document count & IP risk score
    """
    claimed_cost = float(data.get('claimedCost', 0))
    amount_paid = float(data.get('amountAlreadyPaid', 0))
    rejection_count = int(data.get('rejectionHistoryCount', 0))
    duplicate_id = int(data.get('duplicateIdFlag', 0))
    duplicate_email = int(data.get('duplicateEmailFlag', 0))
    suspicious_ip = int(data.get('suspiciousIpFlag', 0))
    account_age_days = int(data.get('accountAgeDays', 1))
    document_count = int(data.get('documentCount', 0))
    
    score = 10  # Base line score

    risk_factors = []

    if duplicate_id == 1:
        score += 35
        risk_factors.append("Duplicate Government ID detected across multiple accounts")

    if duplicate_email == 1:
        score += 20
        risk_factors.append("Associated email/mobile matched with existing profile")

    if rejection_count > 0:
        score += min(rejection_count * 15, 30)
        risk_factors.append(f"Patient has {rejection_count} previously rejected application(s)")

    if suspicious_ip == 1:
        score += 15
        risk_factors.append("Suspicious IP address or rapid multi-account submission pattern")

    if account_age_days < 2 and claimed_cost > 500000:
        score += 15
        risk_factors.append("High financial claim created immediately after account registration")

    if document_count < 2:
        score += 15
        risk_factors.append("Insufficient medical proof uploaded (under minimum threshold)")

    # Cap score between 0 and 100
    risk_score = min(max(int(score), 5), 99)

    # Determine Risk Level & Recommendation
    if risk_score >= 75:
        risk_level = "CRITICAL" if risk_score >= 90 else "HIGH"
        recommendation = "MANUAL_REVIEW_REQUIRED"
    elif risk_score >= 45:
        risk_level = "MEDIUM"
        recommendation = "ADDITIONAL_DOCUMENTS_REQUIRED"
    else:
        risk_level = "LOW"
        recommendation = "PROCEED_TO_HOSPITAL_VERIFICATION"

    return {
        "status": "SUCCESS",
        "riskScore": risk_score,
        "riskLevel": risk_level,
        "recommendation": recommendation,
        "detectedRiskFactors": risk_factors if risk_factors else ["No anomaly flags detected"]
    }

@app.route('/health', methods=['GET'])
def health():
    return jsonify({"status": "UP", "service": "CareBridge AI Fraud Risk Engine"})

@app.route('/api/predict-risk', methods=['POST'])
def predict_risk():
    try:
        data = request.get_json(force=True)
        result = calculate_ai_risk_score(data)
        return jsonify(result), 200
    except Exception as e:
        return jsonify({
            "status": "ERROR",
            "message": str(e),
            "riskScore": 50,
            "riskLevel": "MEDIUM",
            "recommendation": "MANUAL_REVIEW_REQUIRED",
            "detectedRiskFactors": ["AI evaluation fallback due to input error"]
        }), 400

if __name__ == '__main__':
    print("Starting CareBridge AI Fraud Risk Microservice on port 5001...")
    app.run(host='0.0.0.0', port=5001, debug=False)
