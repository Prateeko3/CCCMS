const Finance = {
    async render(el) {
        await State.loadBranches();
        const today = new Date().toISOString().split('T')[0];
        const monthAgo = new Date(Date.now() - 30 * 86400000).toISOString().split('T')[0];

        el.innerHTML = `
            <div class="section-header"><h1>Finance</h1></div>
            <div class="form-card">
                <h3>Record Payment / Receipt</h3>
                <div class="form-grid">
                    <div class="form-group"><label>Type</label><select id="f-type">
                        <option value="RECEIPT">Receipt (Income)</option><option value="EXPENSE">Expense</option>
                    </select></div>
                    <div class="form-group"><label>Category</label><select id="f-cat">
                        <option value="CONSIGNMENT_CHARGE">Consignment Charge</option>
                        <option value="OTHER_INCOME">Other Income</option>
                        <option value="STAFF_SALARY">Staff Salary</option>
                        <option value="BRANCH_RENTAL">Branch Rental</option>
                        <option value="TRUCK_FUEL">Truck Fuel</option>
                        <option value="TRUCK_REPAIR">Truck Repair</option>
                        <option value="NEW_BRANCH_SETUP">New Branch Setup</option>
                        <option value="NEW_TRUCK_PURCHASE">New Truck Purchase</option>
                        <option value="OTHER_EXPENSE">Other Expense</option>
                    </select></div>
                    <div class="form-group"><label>Branch (optional)</label><select id="f-branch">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Amount (Rs.)</label><input type="number" id="f-amount" step="0.01"></div>
                    <div class="form-group"><label>Description</label><input type="text" id="f-desc"></div>
                    <div class="form-group"><label>Date</label><input type="date" id="f-date" value="${today}"></div>
                    <div class="form-group"><label>Reference No.</label><input type="text" id="f-ref"></div>
                </div>
                <div class="btn-group"><button class="btn btn-primary" id="btn-record">Record</button></div>
            </div>
            <div class="form-card">
                <h3>View Payments</h3>
                <div class="inline-form">
                    <div class="form-group"><label>From</label><input type="date" id="fv-from" value="${monthAgo}"></div>
                    <div class="form-group"><label>To</label><input type="date" id="fv-to" value="${today}"></div>
                    <button class="btn btn-secondary" id="btn-view-pay">Fetch</button>
                </div>
                <div id="payment-table"></div>
            </div>`;

        document.getElementById('btn-record').onclick = () => this.record();
        document.getElementById('btn-view-pay').onclick = () => this.viewPayments();
    },

    async record() {
        try {
            await API.post('/api/finance/payment', {
                type: document.getElementById('f-type').value,
                category: document.getElementById('f-cat').value,
                branchId: parseInt(document.getElementById('f-branch').value) || null,
                amount: parseFloat(document.getElementById('f-amount').value),
                description: document.getElementById('f-desc').value,
                date: document.getElementById('f-date').value,
                referenceNumber: document.getElementById('f-ref').value || null
            });
            Toast.show('Payment recorded');
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async viewPayments() {
        try {
            const payments = await API.get('/api/finance/payments?from=' + document.getElementById('fv-from').value + '&to=' + document.getElementById('fv-to').value);
            const typeBadge = t => t === 'RECEIPT' ? '<span class="badge badge-green">RECEIPT</span>' : '<span class="badge badge-red">EXPENSE</span>';
            const rows = payments.map(p => `<tr>
                <td>${p.date}</td><td>${typeBadge(p.type)}</td><td>${p.category}</td>
                <td>${p.branch?.city || '-'}</td><td>Rs. ${p.amount?.toLocaleString()}</td><td>${p.description || '-'}</td>
            </tr>`).join('');

            document.getElementById('payment-table').innerHTML = rows
                ? `<div class="table-wrapper" style="margin-top:16px"><table><thead><tr><th>Date</th><th>Type</th><th>Category</th><th>Branch</th><th>Amount</th><th>Description</th></tr></thead><tbody>${rows}</tbody></table></div>`
                : '<p style="color:var(--text-muted);padding:16px">No payments found.</p>';
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
