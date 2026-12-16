/* CareBridge Official Application JS Framework */

const API_BASE = '';

// Auth Token & User Helpers
function getToken() {
  return localStorage.getItem('carebridge_token');
}

function getUser() {
  const u = localStorage.getItem('carebridge_user');
  return u ? JSON.parse(u) : null;
}

function setAuth(data) {
  localStorage.setItem('carebridge_token', data.token);
  localStorage.setItem('carebridge_user', JSON.stringify({
    id: data.id,
    email: data.email,
    fullName: data.fullName,
    role: data.role
  }));
}

function logout() {
  localStorage.removeItem('carebridge_token');
  localStorage.removeItem('carebridge_user');
  window.location.href = 'login.html';
}

function getAuthHeaders() {
  const token = getToken();
  return {
    'Content-Type': 'application/json',
    'Authorization': token ? `Bearer ${token}` : ''
  };
}

// Global UI Initialization
document.addEventListener('DOMContentLoaded', () => {
  updateUserNav();
});

function updateUserNav() {
  const user = getUser();
  const userNav = document.getElementById('userNavSection');
  if (!userNav) return;

  if (user) {
    let dashboardLink = 'patient-dashboard.html';
    if (user.role === 'ROLE_DOCTOR') dashboardLink = 'doctor-dashboard.html';
    else if (user.role === 'ROLE_VERIFICATION_OFFICER') dashboardLink = 'verification-dashboard.html';
    else if (user.role === 'ROLE_ADMIN' || user.role === 'ROLE_SUPER_ADMIN') dashboardLink = 'admin-dashboard.html';
    else if (user.role === 'ROLE_DONOR') dashboardLink = 'donor-dashboard.html';

    userNav.innerHTML = `
      <div class="dropdown">
        <button class="btn btn-gov-primary dropdown-toggle btn-sm" type="button" data-bs-toggle="dropdown">
          <i class="fas fa-user-shield me-1"></i> ${user.fullName} (${user.role.replace('ROLE_', '')})
        </button>
        <ul class="dropdown-menu dropdown-menu-end shadow">
          <li><a class="dropdown-menu-item dropdown-item fw-bold" href="${dashboardLink}"><i class="fas fa-tachometer-alt me-2 text-primary"></i>My Dashboard</a></li>
          <li><hr class="dropdown-divider"></li>
          <li><button class="dropdown-item text-danger fw-bold" onclick="logout()"><i class="fas fa-sign-out-alt me-2"></i>Logout</button></li>
        </ul>
      </div>
    `;
  } else {
    userNav.innerHTML = `
      <a href="login.html" class="btn btn-gov-outline btn-sm me-2"><i class="fas fa-lock me-1"></i> Login</a>
      <a href="register.html" class="btn btn-gov-gold btn-sm"><i class="fas fa-user-plus me-1"></i> Patient/Donor Register</a>
    `;
  }
}

// Currency Formatter
function formatINR(amount) {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(amount || 0);
}

// Download PDF Receipt Helper
function downloadDonationReceipt(transactionId, donationNo, campaignCase, amount, date, donorName) {
  const receiptWindow = window.open('', '_blank');
  receiptWindow.document.write(`
    <!DOCTYPE html>
    <html>
    <head>
      <title>CareBridge Official Receipt - ${donationNo}</title>
      <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
      <style>
        body { font-family: 'Public Sans', sans-serif; background: #fff; padding: 40px; }
        .receipt-box { border: 2px solid #0f2942; border-radius: 12px; padding: 30px; max-width: 700px; margin: auto; }
        .receipt-header { border-bottom: 2px solid #d4af37; padding-bottom: 20px; margin-bottom: 20px; }
        .watermark { position: absolute; opacity: 0.05; font-size: 80px; font-weight: 900; color: #0f2942; top: 30%; left: 15%; pointer-events: none; }
      </style>
    </head>
    <body onload="window.print()">
      <div class="receipt-box position-relative">
        <div class="watermark">CAREBRIDGE VERIFIED</div>
        <div class="receipt-header text-center">
          <h2 style="color: #0f2942; font-weight: 800; margin:0;">CAREBRIDGE</h2>
          <p class="text-uppercase fw-bold text-muted mb-1" style="letter-spacing:1px; font-size:0.85rem;">Official Medical Assistance & Verified Donation Portal</p>
          <span class="badge bg-success px-3 py-2 fs-6">VERIFIED DONATION RECEIPT</span>
        </div>
        <div class="row mb-4 fs-6">
          <div class="col-6">
            <p class="mb-1"><strong>Receipt No:</strong> ${donationNo}</p>
            <p class="mb-1"><strong>Transaction ID:</strong> ${transactionId}</p>
            <p class="mb-1"><strong>Date:</strong> ${new Date(date || Date.now()).toLocaleDateString()}</p>
          </div>
          <div class="col-6 text-end">
            <p class="mb-1"><strong>Status:</strong> <span class="text-success fw-bold">SUCCESS (PAID)</span></p>
            <p class="mb-1"><strong>Payment Mode:</strong> DIGITAL VERIFIED BANKING</p>
          </div>
        </div>
        <table class="table table-bordered mb-4">
          <thead class="table-dark" style="background:#0f2942;">
            <tr>
              <th>Description</th>
              <th>Case Application ID</th>
              <th class="text-end">Amount Paid</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>Medical Treatment Assistance Donation</td>
              <td>${campaignCase}</td>
              <td class="text-end fw-bold fs-5">${formatINR(amount)}</td>
            </tr>
          </tbody>
        </table>
        <div class="p-3 bg-light rounded mb-4">
          <p class="mb-1"><strong>Donor Name:</strong> ${donorName || 'Anonymous Donor'}</p>
          <p class="mb-0 text-muted fs-7">This is an electronically generated official receipt. 100% of verified contributions reach the empaneled hospital directly.</p>
        </div>
        <div class="text-center pt-3 border-top">
          <p class="fw-bold mb-0" style="color: #0f2942;">CareBridge — Verified Help. Genuine Need. Real Impact.</p>
          <small class="text-muted">Anti-Fraud Verification Seal #CB-GOV-2026-SECURE</small>
        </div>
      </div>
    </body>
    </html>
  `);
  receiptWindow.document.close();
}
