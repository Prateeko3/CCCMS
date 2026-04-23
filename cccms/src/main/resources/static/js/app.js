const State = {
    branches: [],
    userRole: 'ROLE_USER',
    userName: 'User',
    userRoles: ['ROLE_USER'],
    
    async loadBranches() {
        try { this.branches = await API.get('/api/branches'); } catch { this.branches = []; }
    },
    
    async loadUserInfo() {
        try {
            const token = localStorage.getItem('jwt_token');
            if (!token) {
                window.location.href = '/auth.html';
                return;
            }
            const payload = this.decodeToken(token);
            if (!payload) {
                API.logout();
                return;
            }

            this.userName = payload.sub || 'User';
            const roles = Array.isArray(payload.roles || payload.authorities)
                ? (payload.roles || payload.authorities)
                : ['ROLE_USER'];
            this.userRoles = roles.length ? roles : ['ROLE_USER'];
            this.userRole = this.getHighestPriorityRole(this.userRoles);
            document.getElementById('userName').textContent = this.userName;
            document.getElementById('userRole').textContent = this.userRole.replace('ROLE_', '');
        } catch (e) {
            console.error('Error loading user info:', e);
            API.logout();
        }
    },

    decodeToken(token) {
        try {
            const parts = token.split('.');
            if (parts.length !== 3) return null;
            const normalized = parts[1].replace(/-/g, '+').replace(/_/g, '/');
            const padded = normalized.padEnd(normalized.length + ((4 - normalized.length % 4) % 4), '=');
            return JSON.parse(atob(padded));
        } catch {
            return null;
        }
    },

    getHighestPriorityRole(roles) {
        const priority = ['ROLE_ADMIN', 'ROLE_MANAGER', 'ROLE_CLERK', 'ROLE_DRIVER', 'ROLE_USER'];
        return priority.find(role => roles.includes(role)) || roles[0] || 'ROLE_USER';
    },
    
    branchOptions(selected) {
        return '<option value="">-- Select Branch --</option>' +
            this.branches.map(b =>
                `<option value="${b.id}" ${b.id == selected ? 'selected' : ''}>${b.city}</option>`
            ).join('');
    },
    
    hasRole(roles) {
        if (!roles) return true;
        const roleList = roles.split(',').map(r => r.trim());
        return roleList.some(r => this.userRoles.some(userRole => userRole.endsWith(r)));
    },

    getDefaultSection() {
        if (this.hasRole('CLERK,MANAGER,ADMIN')) return 'dashboard';
        return 'consignments';
    }
};

const Toast = {
    show(message, type = 'success') {
        const el = document.getElementById('toast');
        el.textContent = message;
        el.className = 'toast ' + type;
        el.classList.remove('hidden');
        clearTimeout(this._t);
        this._t = setTimeout(() => el.classList.add('hidden'), 3500);
    }
};

const Modal = {
    confirm(message) {
        return new Promise(resolve => {
            const overlay = document.getElementById('modal-overlay');
            document.getElementById('modal-message').textContent = message;
            overlay.classList.remove('hidden');
            document.getElementById('modal-confirm').onclick = () => { overlay.classList.add('hidden'); resolve(true); };
            document.getElementById('modal-cancel').onclick = () => { overlay.classList.add('hidden'); resolve(false); };
        });
    }
};

const sections = { dashboard: Dashboard, branches: Branches, consignments: Consignments, trucks: Trucks, dispatch: Dispatch, employees: Employees, payroll: Payroll, finance: Finance, reports: Reports };

function showOnlyAllowedMenuItems() {
    document.querySelectorAll('nav ul li[data-role]').forEach(li => {
        const roles = li.getAttribute('data-role');
        if (roles === '*') {
            li.style.display = 'block';
        } else {
            li.style.display = State.hasRole(roles) ? 'block' : 'none';
        }
    });
}

function navigate(section) {
    // Check if user has access to this section
    const navLink = document.querySelector(`[data-section="${section}"]`);
    if (navLink) {
        const parentLi = navLink.closest('li');
        if (parentLi && parentLi.style.display === 'none') {
            Toast.show('❌ You do not have permission to access this section', 'error');
            navigate('dashboard');
            return;
        }
    }
    
    document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
    document.querySelector(`[data-section="${section}"]`)?.classList.add('active');
    const content = document.getElementById('content');
    content.innerHTML = '<div class="loading-spinner">Loading...</div>';
    if (sections[section]) sections[section].render(content);
}

document.addEventListener('DOMContentLoaded', async () => {
    if (!localStorage.getItem('jwt_token')) {
        window.location.href = '/auth.html';
        return;
    }
    
    await State.loadUserInfo();
    await State.loadBranches();
    showOnlyAllowedMenuItems();
    
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', e => {
            e.preventDefault();
            navigate(link.dataset.section);
        });
    });
    navigate(State.getDefaultSection());
});
