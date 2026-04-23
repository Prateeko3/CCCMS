const Payroll = {
    async render(el) {
        await State.loadBranches();
        const now = new Date();
        const defMonth = now.getFullYear() + '-' + String(now.getMonth() + 1).padStart(2, '0');

        el.innerHTML = `
            <div class="section-header"><h1>Payroll</h1></div>
            <div class="form-card">
                <h3>Generate Pay Slips</h3>
                <div class="inline-form">
                    <div class="form-group"><label>Branch</label><select id="pg-branch">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Month</label><input type="month" id="pg-month" value="${defMonth}"></div>
                    <button class="btn btn-primary" id="btn-generate">Generate</button>
                </div>
            </div>
            <div class="form-card">
                <h3>Credit Salaries</h3>
                <div class="inline-form">
                    <div class="form-group"><label>Month</label><input type="month" id="pc-month" value="${defMonth}"></div>
                    <button class="btn btn-success" id="btn-credit">Credit All</button>
                </div>
            </div>
            <div class="form-card">
                <h3>View Pay Slips</h3>
                <div class="inline-form">
                    <div class="form-group"><label>Branch</label><select id="pv-branch">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Month</label><input type="month" id="pv-month" value="${defMonth}"></div>
                    <button class="btn btn-secondary" id="btn-view-slips">View</button>
                </div>
                <div id="payslip-table"></div>
            </div>`;

        document.getElementById('btn-generate').onclick = async () => {
            try {
                const slips = await API.post('/api/payroll/generate?branchId=' + document.getElementById('pg-branch').value + '&month=' + document.getElementById('pg-month').value);
                Toast.show('Generated ' + slips.length + ' pay slips');
            } catch (e) { Toast.show(e.message, 'error'); }
        };

        document.getElementById('btn-credit').onclick = async () => {
            try {
                const res = await API.post('/api/payroll/credit?month=' + document.getElementById('pc-month').value);
                Toast.show(res);
            } catch (e) { Toast.show(e.message, 'error'); }
        };

        document.getElementById('btn-view-slips').onclick = () => this.viewSlips();
    },

    async viewSlips() {
        const branchId = document.getElementById('pv-branch').value;
        const month = document.getElementById('pv-month').value;
        try {
            const slips = await API.get('/api/payroll/branch/' + branchId + '?month=' + month);
            const rows = slips.map(s => `<tr>
                <td>${s.employeeCode}</td><td>${s.employeeName}</td>
                <td>Rs. ${s.grossSalary?.toLocaleString()}</td>
                <td>Rs. ${s.totalDeductions?.toLocaleString()}</td>
                <td><strong>Rs. ${s.netSalary?.toLocaleString()}</strong></td>
                <td><span class="badge ${s.isCredited ? 'badge-green' : 'badge-yellow'}">${s.isCredited ? 'Credited' : 'Pending'}</span></td>
            </tr>`).join('');

            document.getElementById('payslip-table').innerHTML = rows
                ? `<div class="table-wrapper" style="margin-top:16px"><table><thead><tr><th>Code</th><th>Name</th><th>Gross</th><th>Deductions</th><th>Net</th><th>Status</th></tr></thead><tbody>${rows}</tbody></table></div>`
                : '<p style="color:var(--text-muted);padding:16px">No pay slips found for this month.</p>';
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
