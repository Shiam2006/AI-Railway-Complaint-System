/* ============================================================
   Authentication logic (Login / Register / Admin Login / Logout)
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {
  Auth.init();
});

const Auth = {
  init: () => {
    Auth.bindForms();
    Auth.updateNavState();
  },

  bindForms: () => {
    // Passenger Login Form
    const loginForm = document.getElementById('login-form');
    if (loginForm) {
      loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('login-email').value.trim();
        const password = document.getElementById('login-password').value.trim();

        try {
          const res = await App.fetchApi('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
          });

          App.setToken(res.token);
          App.setUser(res.user);

          App.showToast('Login successful! Redirecting...', 'success');

          setTimeout(() => {
            if (res.user.role === 'ROLE_ADMIN' || res.user.role === 'ADMIN') {
              window.location.href = 'admin-dashboard.html';
            } else {
              window.location.href = 'passenger-dashboard.html';
            }
          }, 800);
        } catch (err) {
          App.showToast(err.message || 'Invalid email or password.', 'error');
        }
      });
    }

    // Admin Login Form
    const adminLoginForm = document.getElementById('admin-login-form');
    if (adminLoginForm) {
      adminLoginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('admin-email').value.trim();
        const password = document.getElementById('admin-password').value.trim();

        try {
          const res = await App.fetchApi('/auth/admin/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
          });

          App.setToken(res.token);
          App.setUser(res.user);

          App.showToast('Admin authentication successful! Redirecting...', 'success');

          setTimeout(() => {
            window.location.href = 'admin-dashboard.html';
          }, 800);
        } catch (err) {
          App.showToast(err.message || 'Invalid admin credentials.', 'error');
        }
      });
    }

    // Registration Form
    const registerForm = document.getElementById('register-form');
    if (registerForm) {
      registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fullName = document.getElementById('reg-name').value.trim();
        const email = document.getElementById('reg-email').value.trim();
        const password = document.getElementById('reg-password').value.trim();
        const phoneNumber = document.getElementById('reg-phone') ? document.getElementById('reg-phone').value.trim() : '';

        try {
          const res = await App.fetchApi('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ fullName, email, password, phoneNumber, role: 'PASSENGER' })
          });

          App.setToken(res.token);
          App.setUser(res.user);

          App.showToast('Registration successful! Redirecting...', 'success');

          setTimeout(() => {
            window.location.href = 'passenger-dashboard.html';
          }, 800);
        } catch (err) {
          App.showToast(err.message || 'Registration failed.', 'error');
        }
      });
    }
  },

  updateNavState: () => {
    const user = App.getUser();
    const navUserContainer = document.getElementById('nav-user-container');
    const navAuthButtons = document.getElementById('nav-auth-buttons');

    if (user && navUserContainer) {
      if (navAuthButtons) navAuthButtons.classList.add('d-none');
      navUserContainer.classList.remove('d-none');
      
      const userNameElem = document.getElementById('nav-user-name');
      const userRoleElem = document.getElementById('nav-user-role');
      if (userNameElem) userNameElem.textContent = user.fullName;
      if (userRoleElem) userRoleElem.textContent = (user.role === 'ROLE_ADMIN' || user.role === 'ADMIN') ? 'System Admin' : 'Passenger';
    } else if (navAuthButtons) {
      navAuthButtons.classList.remove('d-none');
      if (navUserContainer) navUserContainer.classList.add('d-none');
    }
  },

  logout: () => {
    App.removeToken();
    App.showToast('Logged out successfully.', 'info');
    setTimeout(() => {
      window.location.href = 'index.html';
    }, 500);
  }
};
