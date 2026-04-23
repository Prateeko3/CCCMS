const Consignments = {
    async render(el) {
        await State.loadBranches();
        const isStaff = State.hasRole('CLERK,MANAGER,ADMIN');
        el.innerHTML = `
            <div class="section-header"><h1>Consignments</h1></div>
            <div class="sub-tabs">
                <button class="sub-tab active" data-tab="book">Book</button>
                <button class="sub-tab" data-tab="track">Track</button>
                <button class="sub-tab" data-tab="estimate">Estimate</button>
                ${isStaff ? '<button class="sub-tab" data-tab="list">By Status</button>' : ''}
                ${isStaff ? '<button class="sub-tab" data-tab="update">Update Status</button>' : ''}
            </div>
            <div id="con-tab-content"></div>`;

        el.querySelectorAll('.sub-tab').forEach(tab => {
            tab.onclick = () => {
                el.querySelectorAll('.sub-tab').forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                this.showTab(tab.dataset.tab);
            };
        });
        this.showTab('book');
    },

    showTab(tab) {
        const c = document.getElementById('con-tab-content');
        if (tab === 'book') this.bookTab(c);
        else if (tab === 'track') this.trackTab(c);
        else if (tab === 'estimate') this.estimateTab(c);
        else if (tab === 'list') this.listTab(c);
        else if (tab === 'update') this.updateTab(c);
    },

    bookTab(c) {
        c.innerHTML = `<div class="form-card"><h3>Book Consignment</h3>
            <div class="form-grid">
                <div class="form-group"><label>Type</label><select id="c-type"><option value="PARCEL">Parcel</option><option value="SMALL_ARTICLE">Small Article</option></select></div>
                <div class="form-group" id="c-vol-group"><label>Volume (m3)</label><input type="number" id="c-vol" step="0.01" min="0"></div>
                <div class="form-group"><label>Weight (kg/m3 for parcel, grams for article)</label><input type="number" id="c-weight" step="0.01" min="0"></div>
                <div class="form-group"><label>Source Branch</label><select id="c-src">${State.branchOptions()}</select></div>
                <div class="form-group"><label>Destination Branch</label><select id="c-dest">${State.branchOptions()}</select></div>
                <div class="form-group"><label>Sender Name</label><input type="text" id="c-sname"></div>
                <div class="form-group"><label>Sender Address</label><input type="text" id="c-saddr"></div>
                <div class="form-group"><label>Sender Phone</label><input type="text" id="c-sphone"></div>
                <div class="form-group"><label>Receiver Name</label><input type="text" id="c-rname"></div>
                <div class="form-group"><label>Receiver Address</label><input type="text" id="c-raddr"></div>
                <div class="form-group"><label>Receiver Phone</label><input type="text" id="c-rphone"></div>
            </div>
            <div class="btn-group"><button class="btn btn-primary" id="btn-book">Book</button></div>
            <div id="book-result"></div>
        </div>`;

        document.getElementById('c-type').onchange = (e) => {
            document.getElementById('c-vol-group').style.display = e.target.value === 'PARCEL' ? '' : 'none';
        };
        document.getElementById('btn-book').onclick = () => this.book();
    },

    async book() {
        const data = {
            type: document.getElementById('c-type').value,
            volumeCubicMeters: parseFloat(document.getElementById('c-vol').value) || null,
            weight: parseFloat(document.getElementById('c-weight').value),
            sourceBranchId: parseInt(document.getElementById('c-src').value),
            destinationBranchId: parseInt(document.getElementById('c-dest').value),
            senderName: document.getElementById('c-sname').value,
            senderAddress: document.getElementById('c-saddr').value,
            senderPhone: document.getElementById('c-sphone').value,
            receiverName: document.getElementById('c-rname').value,
            receiverAddress: document.getElementById('c-raddr').value,
            receiverPhone: document.getElementById('c-rphone').value
        };

        if (!data.sourceBranchId || !data.destinationBranchId) {
            Toast.show('Please select both source and destination branches', 'error');
            return;
        }

        if (data.sourceBranchId === data.destinationBranchId) {
            Toast.show('Source and destination branches must be different', 'error');
            return;
        }

        try {
            const res = await API.post('/api/consignments/book', data);
            Toast.show('Consignment booked!');
            document.getElementById('book-result').innerHTML = `<div class="result-card">
                <h3>Booking Confirmed</h3>
                <div class="detail-grid">
                    <div class="detail-item"><label>Consignment No.</label><span>${res.consignmentNumber}</span></div>
                    <div class="detail-item"><label>Charge</label><span>Rs. ${res.charge?.toFixed(2)}</span></div>
                    <div class="detail-item"><label>Distance</label><span>${res.distanceKm} km</span></div>
                    <div class="detail-item"><label>Status</label><span class="badge badge-blue">${res.status}</span></div>
                </div>
            </div>`;
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    trackTab(c) {
        c.innerHTML = `<div class="form-card"><h3>Track Consignment</h3>
            <div class="inline-form">
                <div class="form-group"><label>Consignment Number</label><input type="text" id="track-num" placeholder="CCN-XXXXXXXX"></div>
                <button class="btn btn-primary" id="btn-track">Track</button>
            </div>
            <div id="track-result"></div>
        </div>`;
        document.getElementById('btn-track').onclick = () => this.track();
    },

    async track() {
        const num = document.getElementById('track-num').value.trim();
        if (!num) return;
        try {
            const res = await API.get('/api/consignments/track/' + num);
            const statuses = ['BOOKED', 'WAITING_FOR_DISPATCH', 'IN_TRANSIT', 'FORWARDED', 'AT_DESTINATION_BRANCH', 'OUT_FOR_DELIVERY', 'DELIVERED'];
            const currentIdx = statuses.indexOf(res.status);
            const timeline = statuses.map((s, i) => {
                const cls = i < currentIdx ? 'done' : (i === currentIdx ? 'current' : '');
                const lineCls = i < currentIdx ? 'done' : '';
                return `<div class="timeline-step">
                    <div><div class="timeline-dot ${cls}">${i < currentIdx ? '&#10003;' : (i + 1)}</div>
                    <div class="timeline-label">${s.replace(/_/g, ' ')}</div></div>
                </div>${i < statuses.length - 1 ? `<div class="timeline-line ${lineCls}"></div>` : ''}`;
            }).join('');

            document.getElementById('track-result').innerHTML = `<div class="result-card">
                <h3>${res.consignmentNumber}</h3>
                <div class="timeline">${timeline}</div>
                <div class="detail-grid">
                    <div class="detail-item"><label>From</label><span>${res.sourceBranchCity}</span></div>
                    <div class="detail-item"><label>To</label><span>${res.destinationBranchCity}</span></div>
                    <div class="detail-item"><label>Current Location</label><span>${res.currentLocation || '-'}</span></div>
                    <div class="detail-item"><label>Booked</label><span>${res.bookedAt ? new Date(res.bookedAt).toLocaleString() : '-'}</span></div>
                    <div class="detail-item"><label>Dispatched</label><span>${res.dispatchedAt ? new Date(res.dispatchedAt).toLocaleString() : '-'}</span></div>
                    <div class="detail-item"><label>Delivered</label><span>${res.deliveredAt ? new Date(res.deliveredAt).toLocaleString() : '-'}</span></div>
                </div>
            </div>`;
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    estimateTab(c) {
        c.innerHTML = `<div class="form-card"><h3>Estimate Charge</h3>
            <div class="form-grid">
                <div class="form-group"><label>Type</label><select id="e-type"><option value="PARCEL">Parcel</option><option value="SMALL_ARTICLE">Small Article</option></select></div>
                <div class="form-group"><label>Volume (m3)</label><input type="number" id="e-vol" step="0.01"></div>
                <div class="form-group"><label>Weight</label><input type="number" id="e-weight" step="0.01"></div>
                <div class="form-group"><label>Source Branch</label><select id="e-src">${State.branchOptions()}</select></div>
                <div class="form-group"><label>Destination Branch</label><select id="e-dest">${State.branchOptions()}</select></div>
            </div>
            <div class="btn-group"><button class="btn btn-primary" id="btn-est">Estimate</button></div>
            <div id="est-result"></div>
        </div>`;
        document.getElementById('btn-est').onclick = async () => {
            try {
                const sourceBranchId = parseInt(document.getElementById('e-src').value);
                const destinationBranchId = parseInt(document.getElementById('e-dest').value);
                if (!sourceBranchId || !destinationBranchId) {
                    Toast.show('Please select both source and destination branches', 'error');
                    return;
                }
                if (sourceBranchId === destinationBranchId) {
                    Toast.show('Source and destination branches must be different', 'error');
                    return;
                }
                const charge = await API.post('/api/consignments/estimate', {
                    type: document.getElementById('e-type').value,
                    volumeCubicMeters: parseFloat(document.getElementById('e-vol').value) || null,
                    weight: parseFloat(document.getElementById('e-weight').value),
                    sourceBranchId,
                    destinationBranchId
                });
                document.getElementById('est-result').innerHTML = `<div class="result-card"><h3>Estimated Charge: Rs. ${parseFloat(charge).toFixed(2)}</h3></div>`;
            } catch (e) { Toast.show(e.message, 'error'); }
        };
    },

    listTab(c) {
        c.innerHTML = `<div class="form-card">
            <div class="inline-form">
                <div class="form-group"><label>Status</label><select id="ls-status">
                    <option value="BOOKED">Booked</option><option value="WAITING_FOR_DISPATCH">Waiting</option>
                    <option value="IN_TRANSIT">In Transit</option><option value="FORWARDED">Forwarded</option>
                    <option value="AT_DESTINATION_BRANCH">At Destination</option><option value="OUT_FOR_DELIVERY">Out for Delivery</option>
                    <option value="DELIVERED">Delivered</option>
                </select></div>
                <button class="btn btn-primary" id="btn-ls">Fetch</button>
            </div>
            <div id="ls-table"></div>
        </div>`;
        document.getElementById('btn-ls').onclick = async () => {
            try {
                const list = await API.get('/api/consignments/status/' + document.getElementById('ls-status').value);
                const rows = list.map(c => `<tr><td>${c.consignmentNumber}</td><td>${c.type}</td><td>${c.sourceBranchCity}</td><td>${c.destinationBranchCity}</td><td>Rs. ${c.charge?.toFixed(2)}</td><td><span class="badge badge-blue">${c.status}</span></td></tr>`).join('');
                document.getElementById('ls-table').innerHTML = rows ? `<div class="table-wrapper"><table><thead><tr><th>CN No.</th><th>Type</th><th>From</th><th>To</th><th>Charge</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table></div>` : '<p style="color:var(--text-muted);padding:16px">No consignments found.</p>';
            } catch (e) { Toast.show(e.message, 'error'); }
        };
    },

    updateTab(c) {
        c.innerHTML = `<div class="form-card"><h3>Update Consignment Status</h3>
            <div class="inline-form">
                <div class="form-group"><label>Consignment No.</label><input type="text" id="us-num"></div>
                <div class="form-group"><label>New Status</label><select id="us-status">
                    <option value="BOOKED">Booked</option><option value="WAITING_FOR_DISPATCH">Waiting</option>
                    <option value="IN_TRANSIT">In Transit</option><option value="AT_DESTINATION_BRANCH">At Destination</option>
                    <option value="OUT_FOR_DELIVERY">Out for Delivery</option><option value="DELIVERED">Delivered</option>
                </select></div>
                <button class="btn btn-primary" id="btn-us">Update</button>
            </div>
        </div>`;
        document.getElementById('btn-us').onclick = async () => {
            try {
                await API.patch('/api/consignments/' + document.getElementById('us-num').value.trim() + '/status?status=' + document.getElementById('us-status').value);
                Toast.show('Status updated');
            } catch (e) { Toast.show(e.message, 'error'); }
        };
    }
};
