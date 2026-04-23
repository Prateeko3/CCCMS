const API = {
    _getHeaders() {
        const headers = { 'Content-Type': 'application/json' };
        const token = localStorage.getItem('jwt_token');
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        return headers;
    },

    async get(url) {
        const res = await fetch(url, { headers: this._getHeaders() });
        return this._handle(res);
    },

    async post(url, body) {
        const res = await fetch(url, {
            method: 'POST',
            headers: this._getHeaders(),
            body: body ? JSON.stringify(body) : undefined
        });
        return this._handle(res);
    },

    async put(url, body) {
        const res = await fetch(url, {
            method: 'PUT',
            headers: this._getHeaders(),
            body: JSON.stringify(body)
        });
        return this._handle(res);
    },

    async patch(url, body) {
        const res = await fetch(url, {
            method: 'PATCH',
            headers: this._getHeaders(),
            body: body ? JSON.stringify(body) : undefined
        });
        return this._handle(res);
    },

    async del(url) {
        const res = await fetch(url, { method: 'DELETE', headers: this._getHeaders() });
        if (res.status === 204) return null;
        return this._handle(res);
    },

    async _handle(res) {
        const text = await res.text();
        let data;
        try { data = JSON.parse(text); } catch { data = text; }

        if (res.status === 401) {
            localStorage.removeItem('jwt_token');
            window.location.href = '/auth.html?login=required';
            throw new Error('Session expired. Please login again.');
        }

        if (res.status === 403) {
            throw new Error(this._extractErrorMessage(data, 'You do not have permission to perform this action.'));
        }

        if (!res.ok) {
            const msg = this._extractErrorMessage(data, 'Something went wrong');
            throw new Error(msg);
        }
        return data;
    },

    _extractErrorMessage(data, fallback) {
        if (typeof data === 'string' && data.trim()) return data;
        if (data?.message) return data.message;
        if (data?.error) return data.error;
        if (data?.errors && typeof data.errors === 'object') {
            return Object.values(data.errors).join(', ');
        }
        return fallback;
    },

    qs(params) {
        const p = new URLSearchParams();
        for (const [k, v] of Object.entries(params)) {
            if (v !== null && v !== undefined && v !== '') p.append(k, v);
        }
        return p.toString() ? '?' + p.toString() : '';
    },

    // Auth helpers
    async login(username, password) {
        try {
            const res = await fetch('/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });
            const data = await res.json();
            if (!res.ok) {
                const errorMsg = typeof data === 'string' ? data : (data.message || data.error || 'Login failed');
                throw new Error(errorMsg);
            }
            if (!data.token) {
                throw new Error('No token received from server');
            }
            localStorage.setItem('jwt_token', data.token);
            console.log('Token saved:', data.token.substring(0, 20) + '...'); // Debug
            return data;
        } catch (error) {
            console.error('Login API error:', error);
            throw error;
        }
    },

    async register(username, password, role = 'ROLE_USER') {
        try {
            const res = await fetch('/api/auth/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password, role })
            });
            const data = await res.text();
            if (!res.ok) {
                throw new Error(data || 'Register failed');
            }
            return data;
        } catch (error) {
            console.error('Register API error:', error);
            throw error;
        }
    },

    logout() {
        localStorage.removeItem('jwt_token');
        window.location.href = '/auth.html';
    },

    isLoggedIn() {
        return !!localStorage.getItem('jwt_token');
    }
};
