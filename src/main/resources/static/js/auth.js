// Login and register. These calls must not send a stored JWT: an invalid Bearer header is rejected before the password is checked.

const notice = document.getElementById('notice');

const params = new URLSearchParams(window.location.search);
if (params.get('registered') === '1' && notice) {
    CampusConnect.showAlert(notice, 'Account created. You can log in now.', 'success');
}

const loginForm = document.getElementById('loginForm');
if (loginForm) {
    loginForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        CampusConnect.hideAlert(notice);
        const button = loginForm.querySelector('button');
        button.disabled = true;
        try {
            const session = await CampusConnect.api('/api/auth/login', {
                method: 'POST',
                auth: false,
                redirectOn401: false,
                body: {
                    email: document.getElementById('email').value.trim(),
                    password: document.getElementById('password').value
                }
            });
            CampusConnect.saveSession(session);
            window.location.href = 'dashboard.html';
        } catch (error) {
            CampusConnect.showAlert(notice, error.message, 'danger');
        } finally {
            button.disabled = false;
        }
    });
}

const registerForm = document.getElementById('registerForm');
if (registerForm) {
    registerForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        CampusConnect.hideAlert(notice);
        const button = registerForm.querySelector('button');
        button.disabled = true;
        try {
            await CampusConnect.api('/api/auth/register', {
                method: 'POST',
                auth: false,
                redirectOn401: false,
                body: {
                    fullName: document.getElementById('fullName').value.trim(),
                    email: document.getElementById('email').value.trim(),
                    password: document.getElementById('password').value
                }
            });
            window.location.href = 'login.html?registered=1';
        } catch (error) {
            CampusConnect.showAlert(notice, error.message, 'danger');
        } finally {
            button.disabled = false;
        }
    });
}
