const Branches = {
    async render(el) {
        el.innerHTML = `
            <div class="section-header">
                <h1>Branches</h1>
                <button class="btn btn-primary" id="btn-add-branch">+ Add Branch</button>
            </div>
            <div id="branch-form-area" class="hidden"></div>
            <div id="branch-table"></div>
            <div class="form-card" style="margin-top:24px">
                <h3>Set Distance Between Branches</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Source Branch</label><select id="dist-source">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Destination Branch</label><select id="dist-dest">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Distance (km)</label><input type="number" id="dist-km" min="1"></div>
                </div>
                <div class="btn-group"><button class="btn btn-primary" id="btn-set-dist">Set Distance</button></div>
            </div>`;

        document.getElementById('btn-add-branch').onclick = () => this.showForm();
        document.getElementById('btn-set-dist').onclick = () => this.setDistance();
        this.loadTable();
    },

    async loadTable() {
        const branches = await API.get('/api/branches');
        State.branches = branches;
        const rows = branches.length ? branches.map(b => `<tr>
            <td>${b.id}</td><td><strong>${b.city}</strong></td><td>${b.address}</td>
            <td>${b.contactNumber}</td><td>${b.rentalCharge || '-'}</td>
            <td><button class="btn btn-sm btn-secondary" onclick="Branches.showForm(${JSON.stringify(b).replace(/"/g, '&quot;')})">Edit</button></td>
        </tr>`).join('') : '<tr class="empty-row"><td colspan="6">No branches yet. Add one above.</td></tr>';

        document.getElementById('branch-table').innerHTML = `<div class="table-wrapper"><table>
            <thead><tr><th>ID</th><th>City</th><th>Address</th><th>Contact</th><th>Rent</th><th>Actions</th></tr></thead>
            <tbody>${rows}</tbody></table></div>`;
    },

    showForm(branch) {
        const area = document.getElementById('branch-form-area');
        area.classList.remove('hidden');
        area.innerHTML = `<div class="form-card">
            <h3>${branch ? 'Edit' : 'Add'} Branch</h3>
            <div class="form-grid">
                <div class="form-group"><label>City</label><input type="text" id="br-city" value="${branch?.city || ''}"></div>
                <div class="form-group"><label>Address</label><input type="text" id="br-addr" value="${branch?.address || ''}"></div>
                <div class="form-group"><label>Contact Number</label><input type="text" id="br-phone" value="${branch?.contactNumber || ''}"></div>
                <div class="form-group"><label>Rental Charge</label><input type="number" id="br-rent" value="${branch?.rentalCharge || ''}"></div>
            </div>
            <div class="btn-group">
                <button class="btn btn-primary" id="btn-save-branch">Save</button>
                <button class="btn btn-secondary" onclick="document.getElementById('branch-form-area').classList.add('hidden')">Cancel</button>
            </div>
        </div>`;
        document.getElementById('btn-save-branch').onclick = () => this.saveBranch(branch?.id);
    },

    async saveBranch(id) {
        const data = {
            city: document.getElementById('br-city').value,
            address: document.getElementById('br-addr').value,
            contactNumber: document.getElementById('br-phone').value,
            rentalCharge: parseFloat(document.getElementById('br-rent').value) || null
        };
        try {
            if (id) await API.put('/api/branches/' + id, data);
            else await API.post('/api/branches', data);
            Toast.show(id ? 'Branch updated' : 'Branch created');
            document.getElementById('branch-form-area').classList.add('hidden');
            await State.loadBranches();
            this.loadTable();
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async setDistance() {
        const data = {
            sourceBranchId: parseInt(document.getElementById('dist-source').value),
            destinationBranchId: parseInt(document.getElementById('dist-dest').value),
            distanceKm: parseFloat(document.getElementById('dist-km').value)
        };
        try {
            await API.post('/api/branches/distance', data);
            Toast.show('Distance set successfully');
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
