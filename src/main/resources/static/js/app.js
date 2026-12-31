// Shared helpers for every page. The API and the pages share one origin, so no CORS setup is required.

const CampusConnect = (() => {
    const TOKEN_KEY = 'token';

    function token() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function saveSession(login) {
        localStorage.setItem(TOKEN_KEY, login.token);
        localStorage.setItem('fullName', login.fullName || '');
        localStorage.setItem('role', login.role || '');
    }

    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem('fullName');
        localStorage.removeItem('role');
    }

    function requireAuth() {
        if (!token()) {
            window.location.replace('login.html');
            return false;
        }
        return true;
    }

    function logout() {
        clearSession();
        window.location.href = 'login.html';
    }

    function showAlert(element, message, kind) {
        element.className = 'alert alert-' + kind;
        element.textContent = message;
        element.classList.remove('d-none');
    }

    function hideAlert(element) {
        element.classList.add('d-none');
        element.textContent = '';
    }

    /**
     * Calls the API with the JWT when one is stored.
     * options.auth = false skips the header (login and register).
     * A 401 on a protected call clears the token and returns to the login page.
     */
    async function api(path, options = {}) {
        const headers = { Accept: 'application/json' };
        const sendToken = options.auth !== false && token();
        if (sendToken) {
            headers.Authorization = 'Bearer ' + token();
        }
        if (options.body !== undefined) {
            headers['Content-Type'] = 'application/json';
        }

        const response = await fetch(path, {
            method: options.method || 'GET',
            headers,
            body: options.body !== undefined ? JSON.stringify(options.body) : undefined
        });

        if (response.status === 401 && options.redirectOn401 !== false) {
            clearSession();
            window.location.href = 'login.html';
            return null;
        }

        let data = null;
        const text = await response.text();
        if (text) {
            try {
                data = JSON.parse(text);
            } catch (error) {
                data = null;
            }
        }

        if (!response.ok) {
            const failure = new Error((data && data.message) || 'Something went wrong');
            failure.status = response.status;
            throw failure;
        }
        return data;
    }

    return { token, saveSession, clearSession, requireAuth, logout, showAlert, hideAlert, api };
})();
