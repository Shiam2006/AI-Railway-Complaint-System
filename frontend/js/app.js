/* ============================================================
   Core App & API Utilities
   ============================================================ */

const App = {
  // Token & User Storage Helpers
  getToken: () => localStorage.getItem('jwt_token'),
  setToken: (token) => localStorage.setItem('jwt_token', token),
  removeToken: () => {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_data');
  },
  getUser: () => {
    const data = localStorage.getItem('user_data');
    return data ? JSON.parse(data) : null;
  },
  setUser: (userData) => localStorage.setItem('user_data', JSON.stringify(userData)),

  // Build Authorization Headers
  getHeaders: () => {
    const token = App.getToken();
    return {
      'Content-Type': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {})
    };
  },

  // Centralized Async Fetch API Wrapper
  fetchApi: async (endpoint, options = {}) => {
    const baseUrl = typeof API_BASE_URL !== 'undefined' ? API_BASE_URL : 'http://localhost:8080';
    const url = `${baseUrl}${endpoint.startsWith('/api') ? '' : '/api'}${endpoint}`;
    const headers = App.getHeaders();
    
    const config = {
      ...options,
      headers: {
        ...headers,
        ...(options.headers || {})
      }
    };

    try {
      const response = await fetch(url, config);
      
      if (response.status === 401) {
        if (!endpoint.includes('/auth/')) {
          App.removeToken();
          App.showToast('Your session has expired. Please login again.', 'error');
          setTimeout(() => { window.location.href = 'login.html'; }, 1500);
          throw new Error('Your session has expired. Please login again.');
        }
      }

      if (response.status === 403) {
        App.showToast('You do not have permission to access this page.', 'error');
        throw new Error('You do not have permission to access this page.');
      }
      
      const text = await response.text();
      const data = text ? JSON.parse(text) : {};
      
      if (!response.ok) {
        let msg = data.message || data.detail;
        if (!msg) {
          if (response.status === 409) msg = 'Email already registered.';
          else if (response.status === 500) msg = 'Unable to process request. Please try again.';
          else msg = `Server error: ${response.status}`;
        }
        throw new Error(msg);
      }
      return data;
    } catch (error) {
      console.error(`API Error [${endpoint}]:`, error);
      if (error.name === 'TypeError' || error.message.includes('Failed to fetch')) {
        const networkErrorMsg = 'Backend server is unavailable. Please start the Spring Boot server.';
        App.showToast(networkErrorMsg, 'error');
        throw new Error(networkErrorMsg);
      }
      throw error;
    }
  },

  // Toast Notifications
  showToast: (message, type = 'info') => {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
      container.style.zIndex = '9999';
      document.body.appendChild(container);
    }

    // Prevent duplicate toast messages from stacking up
    const activeToasts = container.querySelectorAll('.toast-body');
    for (const t of activeToasts) {
      if (t.textContent.replace(/\s+/g, ' ').trim().includes(message.trim())) {
        return;
      }
    }

    const bgClass = type === 'success' ? 'bg-success' : type === 'error' ? 'bg-danger' : 'bg-primary';
    const toastId = 'toast-' + Date.now();

    const html = `
      <div id="${toastId}" class="toast align-items-center text-white ${bgClass} border-0 show shadow-lg" role="alert" aria-live="assertive" aria-atomic="true">
        <div class="d-flex">
          <div class="toast-body fs-6">
            <i class="bi ${type === 'success' ? 'bi-check-circle-fill' : type === 'error' ? 'bi-exclamation-triangle-fill' : 'bi-info-circle-fill'} me-2"></i>
            ${message}
          </div>
          <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close" onclick="document.getElementById('${toastId}').remove()"></button>
        </div>
      </div>
    `;

    container.insertAdjacentHTML('beforeend', html);
    setTimeout(() => {
      const elem = document.getElementById(toastId);
      if (elem) elem.remove();
    }, 4500);
  },

  // Date Formatting Helper
  formatDate: (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    return date.toLocaleString('en-IN', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
};
