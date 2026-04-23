const Dispatch = {
    async render(el) {
        await State.loadBranches();
        el.innerHTML = `
            <div class="section-header"><h1>Dispatch</h1></div>
            <div class="form-card">
                <h3>Manual Dispatch</h3>
                <div class="inline-form">
                    <div class="form-group"><label>From Branch</label><select id="d-from">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>To Branch</label><select id="d-to">${State.branchOptions()}</select></div>
                    <button class="btn btn-primary" id="btn-dispatch">Dispatch Truck</button>
                </div>
                <div id="dispatch-result"></div>
            </div>
            <div class="form-card">
                <h3>Forward Delayed Consignments</h3>
                <p style="color:var(--text-muted);margin-bottom:12px">Forwards consignments waiting more than 3 days to a closer branch.</p>
                <button class="btn btn-success" id="btn-forward">Forward Delayed</button>
            </div>`;

        document.getElementById('btn-dispatch').onclick = () => this.dispatch();
        document.getElementById('btn-forward').onclick = () => this.forward();
    },

    async dispatch() {
        const from = parseInt(document.getElementById('d-from').value);
        const to = parseInt(document.getElementById('d-to').value);

        if (!from || !to) {
            Toast.show('Please select both branches before dispatching', 'error');
            return;
        }

        if (from === to) {
            Toast.show('From branch and to branch must be different', 'error');
            return;
        }

        try {
            const manifest = await API.post('/api/dispatch/send?fromBranchId=' + from + '&toBranchId=' + to);
            const items = manifest.items?.map(i => `<tr><td>${i.consignmentNumber}</td><td>${i.volume || '-'}</td><td>${i.senderName}</td><td>${i.receiverName}</td><td>${i.receiverAddress}</td></tr>`).join('') || '';
            document.getElementById('dispatch-result').innerHTML = `<div class="result-card">
                <h3>Dispatch Manifest</h3>
                <div class="detail-grid">
                    <div class="detail-item"><label>Truck</label><span>${manifest.truckRegistrationNumber}</span></div>
                    <div class="detail-item"><label>Route</label><span>${manifest.fromBranchCity} -> ${manifest.toBranchCity}</span></div>
                    <div class="detail-item"><label>Total Volume</label><span>${manifest.totalVolume} m3</span></div>
                    <div class="detail-item"><label>Departure</label><span>${manifest.departureTime ? new Date(manifest.departureTime).toLocaleString() : '-'}</span></div>
                </div>
                ${items ? `<div class="table-wrapper" style="margin-top:16px"><table><thead><tr><th>CN No.</th><th>Volume</th><th>Sender</th><th>Receiver</th><th>Receiver Addr</th></tr></thead><tbody>${items}</tbody></table></div>` : ''}
            </div>`;
            Toast.show('Truck dispatched!');
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async forward() {
        try {
            await API.post('/api/dispatch/forward-delayed');
            Toast.show('Delayed consignments forwarded');
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
