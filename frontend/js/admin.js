/* ============================================================
   Admin Portal JavaScript Logic
   ============================================================ */

let categoryChart = null;
let priorityChart = null;
let departmentChart = null;
let allComplaintsCache = [];

document.addEventListener('DOMContentLoaded', () => {
  Admin.init();
});

const Admin = {
  init: () => {
    const user = App.getUser();
    if (!user || (user.role !== 'ROLE_ADMIN' && user.role !== 'ADMIN')) {
      App.showToast('Access denied. Admin privileges required.', 'error');
      setTimeout(() => { window.location.href = 'admin-login.html'; }, 1000);
      return;
    }

    Admin.bindEvents();
    Admin.loadAnalytics();
    Admin.loadComplaintsTable();
  },

  bindEvents: () => {
    // Search input
    const searchInput = document.getElementById('admin-search-input');
    if (searchInput) {
      searchInput.addEventListener('input', Admin.applyFilters);
    }

    // Status filter
    const statusFilter = document.getElementById('admin-status-filter');
    if (statusFilter) {
      statusFilter.addEventListener('change', Admin.applyFilters);
    }

    // Category filter
    const categoryFilter = document.getElementById('admin-category-filter');
    if (categoryFilter) {
      categoryFilter.addEventListener('change', Admin.applyFilters);
    }

    // Update Status Form
    const updateForm = document.getElementById('update-status-form');
    if (updateForm) {
      updateForm.addEventListener('submit', Admin.handleStatusUpdate);
    }
  },

  loadAnalytics: async () => {
    try {
      const data = await App.fetchApi('/admin/dashboard/stats');

      // Update KPI Tiles — safely set number values
      const setKpi = (id, val) => {
        const el = document.getElementById(id);
        if (el) el.textContent = (val !== undefined && val !== null) ? val : 0;
      };
      setKpi('kpi-total',    data.totalComplaints);
      setKpi('kpi-pending',  data.pendingComplaints);
      setKpi('kpi-progress', data.inProgressComplaints);
      setKpi('kpi-resolved', data.resolvedComplaints);

      // Optional: show high priority count as a sub-badge if element exists
      const kpiHighEl = document.getElementById('kpi-high-priority');
      if (kpiHighEl) kpiHighEl.textContent = data.highPriorityComplaints || 0;

      Admin.renderCategoryChart(data.categoryCounts);
      Admin.renderPriorityChart(data.priorityCounts);
      Admin.renderDepartmentChart(data.departmentCounts);
    } catch (err) {
      console.error('Analytics load error:', err);
      App.showToast('Failed to load dashboard stats: ' + err.message, 'error');
      // Set KPI tiles to 0 on failure so they don't stay as spinner placeholders
      ['kpi-total','kpi-pending','kpi-progress','kpi-resolved'].forEach(id => {
        const el = document.getElementById(id);
        if (el) el.textContent = '—';
      });
    }
  },

  renderCategoryChart: (catMap) => {
    const ctx = document.getElementById('categoryPieChart');
    if (!ctx || typeof Chart === 'undefined') return;

    const labels = Object.keys(catMap || {});
    const values = Object.values(catMap || {});

    if (categoryChart) categoryChart.destroy();

    categoryChart = new Chart(ctx, {
      type: 'doughnut',
      data: {
        labels: labels.length ? labels : ['Train Delay', 'Ticket Issue', 'Cleanliness', 'Catering', 'Coach Problem', 'Other'],
        datasets: [{
          data: values.length ? values : [1, 1, 1, 1, 1, 0],
          backgroundColor: [
            '#0284c7', '#7c3aed', '#059669', '#d97706', '#dc2626', '#4b5563'
          ],
          borderWidth: 2,
          borderColor: '#ffffff'
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { position: 'bottom' }
        }
      }
    });
  },

  renderPriorityChart: (priMap) => {
    const ctx = document.getElementById('priorityBarChart');
    if (!ctx || typeof Chart === 'undefined') return;

    const labels = ['HIGH', 'MEDIUM', 'LOW'];
    const values = labels.map(l => (priMap && priMap[l]) ? priMap[l] : 0);

    if (priorityChart) priorityChart.destroy();

    priorityChart = new Chart(ctx, {
      type: 'bar',
      data: {
        labels: labels,
        datasets: [{
          label: 'Complaints by Priority',
          data: values,
          backgroundColor: ['#dc2626', '#d97706', '#059669'],
          borderRadius: 8
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { display: false }
        },
        scales: {
          y: { beginAtZero: true }
        }
      }
    });
  },

  renderDepartmentChart: (deptMap) => {
    const ctx = document.getElementById('departmentWorkloadChart');
    if (!ctx || typeof Chart === 'undefined') return;

    const labels = Object.keys(deptMap || {});
    const values = Object.values(deptMap || {});

    if (departmentChart) departmentChart.destroy();

    departmentChart = new Chart(ctx, {
      type: 'pie',
      data: {
        labels: labels.length ? labels : ['Mechanical', 'Sanitation', 'IRCTC Catering', 'Operations'],
        datasets: [{
          data: values.length ? values : [1, 1, 1, 1],
          backgroundColor: ['#3b82f6', '#10b981', '#f59e0b', '#8b5cf6', '#ec4899']
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { position: 'bottom' }
        }
      }
    });
  },

  loadComplaintsTable: async () => {
    const tableBody = document.getElementById('admin-complaints-tbody');
    if (!tableBody) return;

    try {
      allComplaintsCache = await App.fetchApi('/admin/complaints');
      Admin.renderTable(allComplaintsCache);
    } catch (err) {
      tableBody.innerHTML = `<tr><td colspan="8" class="text-center text-danger">Error: ${err.message}</td></tr>`;
    }
  },

  renderTable: (complaints) => {
    const tableBody = document.getElementById('admin-complaints-tbody');
    if (!tableBody) return;

    if (!complaints || complaints.length === 0) {
      tableBody.innerHTML = `
        <tr>
          <td colspan="8" class="text-center py-4 text-muted">
            <i class="bi bi-search fs-3 d-block mb-2"></i>
            No matching complaints found.
          </td>
        </tr>
      `;
      return;
    }

    let html = '';
    complaints.forEach(c => {
      const confidencePct = Math.round((c.confidenceScore || c.confidence || 0.85) * 100);

      html += `
        <tr>
          <td><strong class="text-dark"><i class="bi bi-hash"></i>${c.trackingNumber || c.complaintNumber}</strong></td>
          <td>
            <div class="fw-bold text-dark">${c.title}</div>
            <small class="text-muted"><i class="bi bi-person me-1"></i>${c.passengerName} (${c.passengerPhone || 'N/A'})</small>
          </td>
          <td><span class="badge bg-primary-subtle text-primary border border-primary-subtle"><i class="bi bi-tag-fill me-1"></i>${c.category}</span></td>
          <td><span class="badge badge-priority-${c.priority ? c.priority.toLowerCase() : 'low'}">${c.priority}</span></td>
          <td>
            <span class="badge badge-status badge-${c.status ? c.status.toLowerCase() : 'submitted'}">${c.status}</span>
          </td>
          <td><small class="text-secondary fw-semibold">${c.assignedDepartment || c.department}</small></td>
          <td>
            <div class="d-flex align-items-center">
              <span class="me-2 fw-bold text-success text-sm">${confidencePct}%</span>
              <div class="confidence-meter flex-grow-1"><div class="confidence-bar" style="width: ${confidencePct}%"></div></div>
            </div>
          </td>
          <td class="text-end">
            <button class="btn btn-sm btn-outline-primary rounded-pill me-1" onclick="Admin.openUpdateModal(${c.id})">
              <i class="bi bi-pencil-square me-1"></i> Process
            </button>
          </td>
        </tr>
      `;
    });

    tableBody.innerHTML = html;
  },

  applyFilters: () => {
    const searchText = (document.getElementById('admin-search-input') ? document.getElementById('admin-search-input').value : '').toLowerCase().trim();
    const statusVal = document.getElementById('admin-status-filter') ? document.getElementById('admin-status-filter').value : '';
    const categoryVal = document.getElementById('admin-category-filter') ? document.getElementById('admin-category-filter').value : '';

    const filtered = allComplaintsCache.filter(c => {
      const tracking = c.trackingNumber || c.complaintNumber || '';
      const matchSearch = !searchText || 
        tracking.toLowerCase().includes(searchText) ||
        c.title.toLowerCase().includes(searchText) ||
        c.passengerName.toLowerCase().includes(searchText) ||
        (c.trainNumber && c.trainNumber.toLowerCase().includes(searchText)) ||
        (c.pnrNumber && c.pnrNumber.toLowerCase().includes(searchText));

      const matchStatus = !statusVal || statusVal === 'ALL' || c.status === statusVal;
      const matchCategory = !categoryVal || categoryVal === 'ALL' || c.category === categoryVal;

      return matchSearch && matchStatus && matchCategory;
    });

    Admin.renderTable(filtered);
  },

  openUpdateModal: async (id) => {
    try {
      const c = await App.fetchApi(`/admin/complaints/${id}`);

      document.getElementById('update-complaint-id').value = c.id;
      document.getElementById('modal-tracking-id').textContent = c.trackingNumber || c.complaintNumber;
      document.getElementById('modal-title').textContent = c.title;
      document.getElementById('modal-desc').textContent = c.description;
      document.getElementById('modal-passenger').textContent = `${c.passengerName} (${c.passengerEmail} | ${c.passengerPhone || 'N/A'})`;

      document.getElementById('update-status-select').value = c.status;
      document.getElementById('update-department-input').value = c.assignedDepartment || c.department;
      document.getElementById('update-remark-input').value = c.adminRemark || c.resolutionNote || '';

      const modal = new bootstrap.Modal(document.getElementById('updateComplaintModal'));
      modal.show();
    } catch (err) {
      App.showToast('Error fetching details: ' + err.message, 'error');
    }
  },

  handleStatusUpdate: async (e) => {
    e.preventDefault();

    const id = document.getElementById('update-complaint-id').value;
    const status = document.getElementById('update-status-select').value;
    const assignedDepartment = document.getElementById('update-department-input').value.trim();
    const adminRemark = document.getElementById('update-remark-input').value.trim();

    try {
      await App.fetchApi(`/admin/complaints/${id}/status`, {
        method: 'PUT',
        body: JSON.stringify({ status, assignedDepartment, adminRemark })
      });

      App.showToast('Complaint status updated and notification sent to passenger!', 'success');

      // Close modal
      const modalElem = document.getElementById('updateComplaintModal');
      const modal = bootstrap.Modal.getInstance(modalElem);
      if (modal) modal.hide();

      // Refresh data
      Admin.loadAnalytics();
      Admin.loadComplaintsTable();
    } catch (err) {
      App.showToast('Failed to update complaint: ' + err.message, 'error');
    }
  }
};
