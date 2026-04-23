const Trucks = {
    async render(el) {
        await State.loadBranches();
        el.innerHTML = `
            <div class="section-header"><h1>Trucks</h1><button class="btn btn-primary" id="btn-add-truck">+ Register Truck</button></div>
            <div id="truck-form-area" class="hidden"></div>
            <div id="truck-table"></div>
            <div class="form-card" style="margin-top:24px">
                <h3>Record Truck Arrival</h3>
                <div class="inline-form">
                    <div class="form-group"><label>Truck ID</label><input type="number" id="arr-truck"></div>
                    <div class="form-group"><label>Branch</label><select id="arr-branch">${State.branchOptions()}</select></div>
                    <button class="btn btn-primary" id="btn-arrival">Record Arrival</button>
                </div>
            </div>
            <div class="form-card">
                <h3>Add Truck Expense</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Truck ID</label><input type="number" id="exp-truck"></div>
                    <div class="form-group"><label>Branch</label><select id="exp-branch">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Fuel Charge</label><input type="number" id="exp-fuel" step="0.01"></div>
                    <div class="form-group"><label>Repair Charge</label><input type="number" id="exp-repair" step="0.01"></div>
                    <div class="form-group"><label>Description</label><input type="text" id="exp-desc"></div>
                    <div class="form-group"><label>Date</label><input type="date" id="exp-date"></div>
                </div>
                <div class="btn-group"><button class="btn btn-primary" id="btn-expense">Add Expense</button></div>
            </div>`;

        document.getElementById('btn-add-truck').onclick = () => this.showForm();
        document.getElementById('btn-arrival').onclick = () => this.recordArrival();
        document.getElementById('btn-expense').onclick = () => this.addExpense();
        this.loadTable();
    },

    async loadTable() {
        const trucks = await API.get('/api/trucks');
        const statusBadge = s => {
            const m = { AVAILABLE: 'badge-green', IN_TRANSIT: 'badge-blue', LOADING: 'badge-yellow', WAITING_AT_BRANCH: 'badge-purple' };
            return `<span class="badge ${m[s] || 'badge-gray'}">${s}</span>`;
        };
        const rows = trucks.length ? trucks.map(t => `<tr>
            <td>${t.id}</td><td><strong>${t.registrationNumber}</strong></td><td>${t.capacityCubicMeters} m3</td>
            <td>${t.currentBranchCity || '-'}</td><td>${statusBadge(t.status)}</td><td>${t.totalKmCovered?.toFixed(0) || 0} km</td>
            <td>${t.fromBranchCity && t.toBranchCity ? t.fromBranchCity + ' -> ' + t.toBranchCity : '-'}</td>
        </tr>`).join('') : '<tr class="empty-row"><td colspan="7">No trucks registered.</td></tr>';

        document.getElementById('truck-table').innerHTML = `<div class="table-wrapper"><table>
            <thead><tr><th>ID</th><th>Reg. No.</th><th>Capacity</th><th>Branch</th><th>Status</th><th>KM</th><th>Route</th></tr></thead>
            <tbody>${rows}</tbody></table></div>`;
    },

    showForm() {
        const area = document.getElementById('truck-form-area');
        area.classList.remove('hidden');
        area.innerHTML = `<div class="form-card"><h3>Register Truck</h3>
            <div class="form-grid">
                <div class="form-group"><label>Registration Number</label><input type="text" id="t-reg"></div>
                <div class="form-group"><label>Capacity (m3)</label><input type="number" id="t-cap" step="0.01"></div>
                <div class="form-group"><label>Current Branch</label><select id="t-branch">${State.branchOptions()}</select></div>
            </div>
            <div class="btn-group">
                <button class="btn btn-primary" id="btn-save-truck">Save</button>
                <button class="btn btn-secondary" onclick="document.getElementById('truck-form-area').classList.add('hidden')">Cancel</button>
            </div>
        </div>`;
        document.getElementById('btn-save-truck').onclick = async () => {
            try {
                await API.post('/api/trucks', {
                    registrationNumber: document.getElementById('t-reg').value,
                    capacityCubicMeters: parseFloat(document.getElementById('t-cap').value),
                    currentBranchId: parseInt(document.getElementById('t-branch').value)
                });
                Toast.show('Truck registered');
                area.classList.add('hidden');
                this.loadTable();
            } catch (e) { Toast.show(e.message, 'error'); }
        };
    },

    async recordArrival() {
        try {
            await API.post('/api/trucks/' + document.getElementById('arr-truck').value + '/arrival?branchId=' + document.getElementById('arr-branch').value);
            Toast.show('Arrival recorded');
            this.loadTable();
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async addExpense() {
        try {
            await API.post('/api/trucks/expense', {
                truckId: parseInt(document.getElementById('exp-truck').value),
                branchId: parseInt(document.getElementById('exp-branch').value),
                fuelCharge: parseFloat(document.getElementById('exp-fuel').value) || 0,
                repairCharge: parseFloat(document.getElementById('exp-repair').value) || 0,
                description: document.getElementById('exp-desc').value,
                date: document.getElementById('exp-date').value
            });
            Toast.show('Expense added');
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
