/* ============================================================
   Passenger Portal JavaScript Logic
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
  Passenger.init();
});

const Passenger = {
  init: () => {
    // Auth Check
    const user = App.getUser();
    if (!user) {
      window.location.href = 'index.html';
      return;
    }

    Passenger.bindEvents();
    Passenger.loadComplaints();
    Passenger.loadNotifications();
  },

  bindEvents: () => {
    // Complaint Form Submission
    const form = document.getElementById('complaint-form');
    if (form) {
      form.addEventListener('submit', Passenger.handleFormSubmit);
    }

    // Live AI Test Prediction Button
    const liveAiBtn = document.getElementById('btn-live-ai-preview');
    if (liveAiBtn) {
      liveAiBtn.addEventListener('click', Passenger.handleLiveAiPreview);
    }
  },

  handleLiveAiPreview: async () => {
    const title = document.getElementById('complaint-title').value.trim();
    const description = document.getElementById('complaint-desc').value.trim();

    if (!title || !description) {
      App.showToast('Please enter both title and description to preview AI classification.', 'error');
      return;
    }

    const previewContainer = document.getElementById('ai-preview-box');
    const previewContent = document.getElementById('ai-preview-content');
    previewContainer.classList.remove('d-none');
    previewContent.innerHTML = `<span class="spinner-border spinner-border-sm me-2"></span> Analyzing text with Scikit-learn NLP model...`;

    try {
      const res = await App.fetchApi('/ai/test-predict', {
        method: 'POST',
        body: JSON.stringify({ title, description })
      });

      const confidencePct = Math.round(res.confidence_score * 100);

      previewContent.innerHTML = `
        <div class="row align-items-center g-2">
          <div class="col-md-3">
            <small class="text-muted d-block">Predicted Category</small>
            <strong class="text-primary"><i class="bi bi-tag-fill me-1"></i>${res.category}</strong>
          </div>
          <div class="col-md-3">
            <small class="text-muted d-block">Priority Level</small>
            <span class="badge badge-priority-${res.priority.toLowerCase()}">${res.priority}</span>
          </div>
          <div class="col-md-3">
            <small class="text-muted d-block">Suggested Department</small>
            <strong class="text-dark"><i class="bi bi-building me-1"></i>${res.department}</strong>
          </div>
          <div class="col-md-3">
            <small class="text-muted d-block">AI Confidence Score</small>
            <div class="fw-bold text-success">${confidencePct}%</div>
            <div class="confidence-meter mt-1"><div class="confidence-bar" style="width: ${confidencePct}%"></div></div>
          </div>
        </div>
      `;
    } catch (err) {
      previewContent.innerHTML = `<span class="text-danger"><i class="bi bi-exclamation-triangle me-1"></i> AI microservice unavailable. System will use fallback logic on submission.</span>`;
    }
  },

  handleFormSubmit: async (e) => {
    e.preventDefault();

    const title = document.getElementById('complaint-title').value.trim();
    const description = document.getElementById('complaint-desc').value.trim();
    const trainNumber = document.getElementById('train-number').value.trim();
    const pnrNumber = document.getElementById('pnr-number').value.trim();
    const seatNumber = document.getElementById('seat-number').value.trim();

    const submitBtn = document.getElementById('btn-submit-complaint');
    submitBtn.disabled = true;
    submitBtn.innerHTML = `<span class="spinner-border spinner-border-sm me-2"></span> Classifying & Registering...`;

    try {
      const res = await App.fetchApi('/complaints', {
        method: 'POST',
        body: JSON.stringify({ title, description, trainNumber, pnrNumber, seatNumber })
      });

      App.showToast(`Complaint registered successfully! Tracking ID: ${res.trackingNumber}`, 'success');

      // Reset form & AI preview box
      document.getElementById('complaint-form').reset();
      document.getElementById('ai-preview-box').classList.add('d-none');

      // Reload list and notifications
      Passenger.loadComplaints();
      Passenger.loadNotifications();

      // Close modal if opened inside a modal
      const modalElem = document.getElementById('newComplaintModal');
      if (modalElem) {
        const modal = bootstrap.Modal.getInstance(modalElem);
        if (modal) modal.hide();
      }
    } catch (err) {
      App.showToast(err.message || 'Failed to submit complaint.', 'error');
    } finally {
      submitBtn.disabled = false;
      submitBtn.innerHTML = `<i class="bi bi-send-fill me-2"></i> Submit Railway Complaint`;
    }
  },

  loadComplaints: async () => {
    const listContainer = document.getElementById('passenger-complaints-list');
    if (!listContainer) return;

    try {
      const complaints = await App.fetchApi('/complaints/my');

      if (!complaints || complaints.length === 0) {
        listContainer.innerHTML = `
          <div class="text-center py-5 text-muted">
            <i class="bi bi-inbox fs-1 d-block mb-3 opacity-50"></i>
            <h5>No Railway Complaints Registered</h5>
            <p>Click "Lodge New Complaint" to register a complaint with AI classification.</p>
          </div>
        `;
        return;
      }

      let html = '';
      complaints.forEach(c => {
        const statusClass = c.status.toLowerCase();
        const confidencePct = Math.round((c.confidenceScore || 0.85) * 100);

        html += `
          <div class="card glass-card mb-3">
            <div class="card-body">
              <div class="d-flex flex-wrap justify-content-between align-items-center mb-2">
                <div>
                  <span class="badge bg-dark me-2"><i class="bi bi-hash"></i>${c.trackingNumber}</span>
                  <span class="badge badge-status badge-${statusClass}">${c.status}</span>
                  <span class="badge badge-priority-${c.priority.toLowerCase()} ms-2">${c.priority} Priority</span>
                </div>
                <small class="text-muted"><i class="bi bi-clock me-1"></i>${App.formatDate(c.createdAt)}</small>
              </div>

              <h5 class="card-title fw-bold text-dark mt-2 mb-2">${c.title}</h5>
              <p class="card-text text-secondary mb-3">${c.description}</p>

              <div class="bg-light p-3 rounded-3 mb-3">
                <div class="row g-2 text-sm">
                  <div class="col-md-3">
                    <small class="text-muted d-block">AI Category</small>
                    <strong class="text-primary"><i class="bi bi-tag-fill me-1"></i>${c.category}</strong>
                  </div>
                  <div class="col-md-4">
                    <small class="text-muted d-block">Assigned Department</small>
                    <strong class="text-dark"><i class="bi bi-building me-1"></i>${c.assignedDepartment || c.department}</strong>
                  </div>
                  <div class="col-md-3">
                    <small class="text-muted d-block">Journey Details</small>
                    <span>Train: ${c.trainNumber || 'N/A'} | PNR: ${c.pnrNumber || 'N/A'}</span>
                  </div>
                  <div class="col-md-2">
                    <small class="text-muted d-block">AI Confidence</small>
                    <span class="text-success fw-bold">${confidencePct}%</span>
                  </div>
                </div>
              </div>

              ${c.adminRemark ? `
                <div class="alert alert-info py-2 px-3 mb-3 fs-6">
                  <i class="bi bi-info-circle-fill me-2"></i><strong>Official Remark:</strong> ${c.adminRemark}
                </div>
              ` : ''}

              <div class="d-flex justify-content-end">
                <button class="btn btn-outline-primary btn-sm rounded-pill" onclick="Passenger.trackStatus('${c.trackingNumber}')">
                  <i class="bi bi-signpost-split-fill me-1"></i> Track Live Status Stepper
                </button>
              </div>
            </div>
          </div>
        `;
      });

      listContainer.innerHTML = html;
    } catch (err) {
      listContainer.innerHTML = `<div class="alert alert-danger">Error loading complaints: ${err.message}</div>`;
    }
  },

  trackStatus: async (trackingNumber) => {
    try {
      const c = await App.fetchApi(`/complaints/track/${trackingNumber}`);

      document.getElementById('track-modal-tracking-id').textContent = c.trackingNumber;
      document.getElementById('track-modal-title').textContent = c.title;

      // Update stepper stages based on status
      const steps = ['submitted', 'classified', 'assigned', 'progress', 'resolved'];
      let currentStageIndex = 1;

      if (c.status === 'PENDING') currentStageIndex = 2; // Classified & Pending
      else if (c.status === 'IN_PROGRESS') currentStageIndex = 4;
      else if (c.status === 'RESOLVED') currentStageIndex = 5;
      else if (c.status === 'REJECTED') currentStageIndex = 1;

      for (let i = 1; i <= 5; i++) {
        const stepElem = document.getElementById(`step-${i}`);
        if (stepElem) {
          stepElem.classList.remove('active', 'completed');
          if (i < currentStageIndex) stepElem.classList.add('completed');
          else if (i === currentStageIndex) stepElem.classList.add('active');
        }
      }

      document.getElementById('track-modal-category').textContent = c.category;
      document.getElementById('track-modal-priority').textContent = c.priority;
      document.getElementById('track-modal-department').textContent = c.assignedDepartment || c.department;
      document.getElementById('track-modal-status').textContent = c.status;
      document.getElementById('track-modal-remark').textContent = c.adminRemark || 'No remarks added yet.';

      const modal = new bootstrap.Modal(document.getElementById('trackStatusModal'));
      modal.show();
    } catch (err) {
      App.showToast(err.message || 'Failed to fetch status.', 'error');
    }
  },

  loadNotifications: async () => {
    const listElem = document.getElementById('notification-list');
    const badgeElem = document.getElementById('notification-badge-count');
    if (!listElem) return;

    try {
      const notifications = await App.fetchApi('/notifications');
      const unreadCount = notifications.filter(n => !n.isRead).length;

      if (badgeElem) {
        if (unreadCount > 0) {
          badgeElem.textContent = unreadCount;
          badgeElem.classList.remove('d-none');
        } else {
          badgeElem.classList.add('d-none');
        }
      }

      if (notifications.length === 0) {
        listElem.innerHTML = `<li class="dropdown-item text-muted text-center py-3">No notifications</li>`;
        return;
      }

      let html = '';
      notifications.forEach(n => {
        html += `
          <li class="dropdown-item py-2 border-bottom ${n.isRead ? 'opacity-75' : 'bg-light'}" onclick="Passenger.markNotificationRead(${n.id})">
            <div class="d-flex justify-content-between align-items-center">
              <strong class="fs-6 ${n.isRead ? 'text-secondary' : 'text-primary'}">${n.title}</strong>
              <small class="text-muted">${App.formatDate(n.createdAt)}</small>
            </div>
            <div class="small text-dark mt-1">${n.message}</div>
          </li>
        `;
      });

      listElem.innerHTML = html;
    } catch (err) {
      console.error('Notifications load error:', err);
    }
  },

  markNotificationRead: async (id) => {
    try {
      await App.fetchApi(`/notifications/${id}/read`, { method: 'PUT' });
      Passenger.loadNotifications();
    } catch (err) {
      console.error(err);
    }
  }
};
