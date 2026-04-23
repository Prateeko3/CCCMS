const Employees = {
    async render(el) {
        await State.loadBranches();
        el.innerHTML = `
            <div class="hero-banner compact-hero">
                <div>
                    <span class="hero-kicker">People Management</span>
                    <h1>Build your branch team with role-based onboarding.</h1>
                    <p>Create managers, clerks, and drivers with credentials generated automatically.</p>
                </div>
                <div class="hero-stats-chip">Secure onboarding</div>
            </div>
            <div class="section-header"><h1>Employees</h1><button class="btn btn-primary" id="btn-add-emp">+ Add Employee</button></div>
            <div id="emp-form-area" class="hidden"></div>
            <div id="emp-table"></div>`;

        document.getElementById('btn-add-emp').onclick = () => this.showForm();
        this.loadTable();
    },

    async loadTable() {
        const emps = await API.get('/api/employees');
        const positionEmoji = {
            'ADMIN': '🔒',
            'MANAGER': '👔',
            'CLERK': '📋',
            'DRIVER': '🚗'
        };
        const rows = emps.length ? emps.map(e => `<tr>
            <td>${e.employeeCode}</td><td><strong>${e.name}</strong></td>
            <td>${positionEmoji[e.position] || '👤'} ${e.position || 'N/A'}</td>
            <td>${e.phoneNumber}</td>
            <td>${e.branch?.city || '-'}</td><td>Rs. ${e.basicPay?.toLocaleString()}</td>
            <td><span class="badge ${e.isActive ? 'badge-green' : 'badge-red'}">${e.isActive ? 'Active' : 'Inactive'}</span></td>
            <td>
                <button class="btn btn-sm btn-secondary" onclick="Employees.editEmployee(${e.id})">Edit</button>
                <button class="btn btn-sm btn-danger" onclick="Employees.deactivate(${e.id})">Deactivate</button>
            </td>
        </tr>`).join('') : '<tr class="empty-row"><td colspan="8">No employees added.</td></tr>';

        document.getElementById('emp-table').innerHTML = `<div class="table-wrapper"><table>
            <thead><tr><th>Code</th><th>Name</th><th>Position</th><th>Phone</th><th>Branch</th><th>Basic Pay</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>${rows}</tbody></table></div>`;
    },

    showForm(emp) {
        const area = document.getElementById('emp-form-area');
        area.classList.remove('hidden');
        area.innerHTML = `<div class="form-card elevated-card"><h3>${emp ? 'Edit' : 'Add'} Employee</h3>
            <div class="form-helper">Choose a role, branch, and salary details. Login credentials will be created automatically for new employees.</div>
            <div class="form-grid">
                <div class="form-group"><label>Name</label><input type="text" id="em-name" value="${emp?.name || ''}"></div>
                <div class="form-group"><label>Position *</label>
                    <select id="em-position" required>
                        <option value="">-- Select Position --</option>
                        <option value="ADMIN" ${emp?.position === 'ADMIN' ? 'selected' : ''}>🔒 Admin</option>
                        <option value="MANAGER" ${emp?.position === 'MANAGER' ? 'selected' : ''}>👔 Manager</option>
                        <option value="CLERK" ${emp?.position === 'CLERK' ? 'selected' : ''}>📋 Clerk</option>
                        <option value="DRIVER" ${emp?.position === 'DRIVER' ? 'selected' : ''}>🚗 Driver</option>
                    </select>
                </div>
                <div class="form-group"><label>Address</label><input type="text" id="em-addr" value="${emp?.address || ''}"></div>
                <div class="form-group"><label>Phone</label><input type="text" id="em-phone" value="${emp?.phoneNumber || ''}"></div>
                <div class="form-group"><label>Branch</label><select id="em-branch">${State.branchOptions(emp?.branch?.id)}</select></div>
                <div class="form-group"><label>Basic Pay</label><input type="number" id="em-basic" value="${emp?.basicPay || ''}"></div>
                <div class="form-group"><label>HRA</label><input type="number" id="em-hra" value="${emp?.houseRentAllowance || ''}"></div>
                <div class="form-group"><label>DA</label><input type="number" id="em-da" value="${emp?.dearnessAllowance || ''}"></div>
                <div class="form-group"><label>Travel Allowance</label><input type="number" id="em-ta" value="${emp?.travelAllowance || ''}"></div>
                <div class="form-group"><label>Medical Allowance</label><input type="number" id="em-ma" value="${emp?.medicalAllowance || ''}"></div>
                <div class="form-group"><label>Bank Account No.</label><input type="text" id="em-bank" value="${emp?.bankAccountNumber || ''}"></div>
                <div class="form-group"><label>Bank Name</label><input type="text" id="em-bankname" value="${emp?.bankName || ''}"></div>
                <div class="form-group"><label>IFSC Code</label><input type="text" id="em-ifsc" value="${emp?.ifscCode || ''}"></div>
            </div>
            <div id="employee-role-note" class="role-note"></div>
            <div class="btn-group">
                <button class="btn btn-primary" id="btn-save-emp">Save</button>
                <button class="btn btn-secondary" onclick="document.getElementById('emp-form-area').classList.add('hidden')">Cancel</button>
            </div>
        </div>`;
        document.getElementById('em-position').onchange = () => this.updateRoleNote();
        this.updateRoleNote();
        document.getElementById('btn-save-emp').onclick = () => this.saveEmployee(emp?.id);
    },

    updateRoleNote() {
        const position = document.getElementById('em-position')?.value;
        const note = document.getElementById('employee-role-note');
        if (!note) return;
        const notes = {
            ADMIN: 'Admins can manage the full system and oversee all branches.',
            MANAGER: 'Managers supervise branch operations and can create clerks and drivers.',
            CLERK: 'Clerks handle consignments and can onboard drivers.',
            DRIVER: 'Drivers get transport access credentials and can participate in delivery workflows.'
        };
        note.textContent = notes[position] || 'Select a position to see what access this employee will receive.';
    },

    async saveEmployee(id) {
        const position = document.getElementById('em-position').value;
        if (!position) {
            Toast.show('Please select a position', 'error');
            return;
        }

        const data = {
            name: document.getElementById('em-name').value,
            position: position,
            address: document.getElementById('em-addr').value,
            phoneNumber: document.getElementById('em-phone').value,
            branchId: parseInt(document.getElementById('em-branch').value),
            basicPay: parseFloat(document.getElementById('em-basic').value),
            houseRentAllowance: parseFloat(document.getElementById('em-hra').value) || null,
            dearnessAllowance: parseFloat(document.getElementById('em-da').value) || null,
            travelAllowance: parseFloat(document.getElementById('em-ta').value) || null,
            medicalAllowance: parseFloat(document.getElementById('em-ma').value) || null,
            bankAccountNumber: document.getElementById('em-bank').value,
            bankName: document.getElementById('em-bankname').value,
            ifscCode: document.getElementById('em-ifsc').value
        };
        if (!data.branchId) {
            Toast.show('Please choose a branch for the employee', 'error');
            return;
        }
        try {
            let response;
            if (id) {
                await API.put('/api/employees/' + id, data);
                Toast.show('Employee updated');
            } else {
                // Create new employee - response includes credentials
                response = await API.post('/api/employees', data);
                Toast.show('Employee added successfully');
                
                // Display credentials modal if this is a new employee
                if (response && response.credentials) {
                    this.showCredentialsModal(
                        response.employee.name,
                        response.credentials.username,
                        response.credentials.password,
                        response.employee.position
                    );
                }
            }
            document.getElementById('emp-form-area').classList.add('hidden');
            this.loadTable();
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async copyText(text, successMessage) {
        try {
            await navigator.clipboard.writeText(text);
            Toast.show(successMessage);
        } catch {
            Toast.show('Copy failed. Please copy manually.', 'error');
        }
    },

    showCredentialsModal(empName, username, password, position) {
        const positionEmoji = {
            'ADMIN': '🔒',
            'MANAGER': '👔',
            'CLERK': '📋',
            'DRIVER': '🚗'
        };
        
        const modal = document.createElement('div');
        modal.style.cssText = `
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(0,0,0,0.5);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 9999;
        `;
        
        modal.innerHTML = `
            <div style="background: white; padding: 30px; border-radius: 8px; max-width: 500px; box-shadow: 0 10px 40px rgba(0,0,0,0.3);">
                <h2 style="color: #27ae60; margin-top: 0;">✓ Employee Created Successfully</h2>
                
                <div style="background: #e7f3ff; padding: 15px; border-radius: 6px; margin: 20px 0; border-left: 4px solid #3498db;">
                    <p style="margin: 5px 0;"><strong>Employee Name:</strong> ${empName}</p>
                    <p style="margin: 5px 0;"><strong>Position:</strong> ${positionEmoji[position] || '👤'} ${position}</p>
                </div>
                
                <h3 style="margin-top: 20px; color: #e74c3c;">⚠️ Share These Credentials:</h3>
                
                <div style="background: #fff3cd; padding: 15px; border-radius: 6px; margin: 15px 0; border: 1px solid #ffc107;">
                    <p style="margin: 5px 0; color: #666;"><strong>Username:</strong></p>
                    <div style="display: flex; align-items: center; gap: 10px;">
                        <code style="background: #f5f5f5; padding: 10px; border-radius: 4px; flex: 1; font-size: 14px; border: 1px solid #ddd;">${username}</code>
                        <button onclick="Employees.copyText('${username}', 'Username copied')" style="padding: 8px 12px; background: #3498db; color: white; border: none; border-radius: 4px; cursor: pointer;">Copy</button>
                    </div>
                </div>
                
                <div style="background: #fff3cd; padding: 15px; border-radius: 6px; margin: 15px 0; border: 1px solid #ffc107;">
                    <p style="margin: 5px 0; color: #666;"><strong>Password:</strong></p>
                    <div style="display: flex; align-items: center; gap: 10px;">
                        <code style="background: #f5f5f5; padding: 10px; border-radius: 4px; flex: 1; font-size: 14px; border: 1px solid #ddd;">${password}</code>
                        <button onclick="Employees.copyText('${password}', 'Password copied')" style="padding: 8px 12px; background: #3498db; color: white; border: none; border-radius: 4px; cursor: pointer;">Copy</button>
                    </div>
                </div>
                
                <div style="background: #f0f0f0; padding: 12px; border-radius: 6px; margin: 15px 0; font-size: 13px; color: #666;">
                    <strong>📌 Important:</strong>
                    <ul style="margin: 5px 0; padding-left: 20px;">
                        <li>Share these credentials with the employee securely</li>
                        <li>They should change their password on first login</li>
                        <li>Keep these credentials confidential</li>
                        <li>They can access the system with username and password</li>
                    </ul>
                </div>
                
                <button onclick="this.closest('div').parentElement.remove()" style="width: 100%; padding: 12px; margin-top: 20px; background: #27ae60; color: white; border: none; border-radius: 4px; font-size: 16px; cursor: pointer;">✓ Done</button>
            </div>
        `;
        
        document.body.appendChild(modal);
    },

    async editEmployee(id) {
        try {
            const emp = await API.get('/api/employees/' + id);
            this.showForm(emp);
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async deactivate(id) {
        if (await Modal.confirm('Deactivate this employee?')) {
            try {
                await API.del('/api/employees/' + id);
                Toast.show('Employee deactivated');
                this.loadTable();
            } catch (e) { Toast.show(e.message, 'error'); }
        }
    }
};
