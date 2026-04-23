const Reports = {
    async render(el) {
        await State.loadBranches();
        const today = new Date().toISOString().split('T')[0];
        const yearAgo = new Date(Date.now() - 365 * 86400000).toISOString().split('T')[0];

        el.innerHTML = `
            <div class="section-header"><h1>Reports</h1></div>
            <div class="sub-tabs">
                <button class="sub-tab active" data-tab="pnl">Profit & Loss</button>
                <button class="sub-tab" data-tab="truck">Truck Usage</button>
                <button class="sub-tab" data-tab="consignment">Consignment Stats</button>
                <button class="sub-tab" data-tab="route">Route Summary</button>
            </div>
            <div class="inline-form" id="report-dates">
                <div class="form-group"><label>From</label><input type="date" id="r-from" value="${yearAgo}"></div>
                <div class="form-group"><label>To</label><input type="date" id="r-to" value="${today}"></div>
                <div id="route-fields" class="hidden" style="display:contents">
                    <div class="form-group"><label>Source</label><select id="r-src">${State.branchOptions()}</select></div>
                    <div class="form-group"><label>Destination</label><select id="r-dest">${State.branchOptions()}</select></div>
                </div>
                <button class="btn btn-primary" id="btn-report">Generate</button>
            </div>
            <div id="report-result"></div>`;

        let currentTab = 'pnl';
        el.querySelectorAll('.sub-tab').forEach(tab => {
            tab.onclick = () => {
                el.querySelectorAll('.sub-tab').forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                currentTab = tab.dataset.tab;
                document.getElementById('route-fields').classList.toggle('hidden', currentTab !== 'route');
                document.getElementById('report-result').innerHTML = '';
            };
        });

        document.getElementById('btn-report').onclick = () => {
            if (currentTab === 'pnl') this.pnlReport();
            else if (currentTab === 'truck') this.truckReport();
            else if (currentTab === 'consignment') this.consignmentReport();
            else if (currentTab === 'route') this.routeReport();
        };
    },

    async pnlReport() {
        try {
            const r = await API.get('/api/reports/profit-loss?from=' + document.getElementById('r-from').value + '&to=' + document.getElementById('r-to').value);
            const plClass = r.netProfitOrLoss >= 0 ? 'green' : 'red';
            const branchRows = (r.branchSummaries || []).map(b => `<tr>
                <td>${b.branchCity}</td><td>Rs. ${b.revenue?.toLocaleString()}</td><td>Rs. ${b.expenses?.toLocaleString()}</td>
                <td class="${b.profitOrLoss >= 0 ? '' : 'card-value red'}" style="font-weight:600">Rs. ${b.profitOrLoss?.toLocaleString()}</td>
                <td>${b.consignmentsHandled}</td>
            </tr>`).join('');

            document.getElementById('report-result').innerHTML = `
                <div class="cards-grid">
                    <div class="card"><div class="card-label">Total Revenue</div><div class="card-value green">Rs. ${r.totalRevenue?.toLocaleString()}</div></div>
                    <div class="card"><div class="card-label">Total Expenses</div><div class="card-value red">Rs. ${r.totalExpenses?.toLocaleString()}</div></div>
                    <div class="card"><div class="card-label">Net P/L</div><div class="card-value ${plClass}">Rs. ${r.netProfitOrLoss?.toLocaleString()}</div></div>
                </div>
                <div class="form-card"><h3>Expense Breakdown</h3>
                    <div class="detail-grid">
                        <div class="detail-item"><label>Staff Salaries</label><span>Rs. ${r.staffSalaries?.toLocaleString()}</span></div>
                        <div class="detail-item"><label>Branch Rentals</label><span>Rs. ${r.branchRentals?.toLocaleString()}</span></div>
                        <div class="detail-item"><label>Truck Fuel</label><span>Rs. ${r.truckFuel?.toLocaleString()}</span></div>
                        <div class="detail-item"><label>Truck Repairs</label><span>Rs. ${r.truckRepairs?.toLocaleString()}</span></div>
                        <div class="detail-item"><label>New Branches</label><span>Rs. ${r.newBranchSetup?.toLocaleString()}</span></div>
                        <div class="detail-item"><label>New Trucks</label><span>Rs. ${r.newTruckPurchases?.toLocaleString()}</span></div>
                    </div>
                </div>
                ${branchRows ? `<div class="table-wrapper"><table><thead><tr><th>Branch</th><th>Revenue</th><th>Expenses</th><th>P/L</th><th>Consignments</th></tr></thead><tbody>${branchRows}</tbody></table></div>` : ''}`;
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async truckReport() {
        try {
            const r = await API.get('/api/reports/truck-usage?from=' + document.getElementById('r-from').value + '&to=' + document.getElementById('r-to').value);
            const rows = (r.truckDetails || []).map(t => `<tr>
                <td>${t.registrationNumber}</td><td>${t.capacityCubicMeters} m3</td><td>${t.averageLoadFactor}%</td>
                <td>${t.totalKmCovered} km</td><td>${t.numberOfTrips}</td><td>${t.idleTimeHours} hrs</td>
                <td><span class="badge badge-blue">${t.currentStatus}</span></td><td>${t.currentBranchCity || '-'}</td>
            </tr>`).join('');

            document.getElementById('report-result').innerHTML = `
                <div class="cards-grid">
                    <div class="card"><div class="card-label">Avg Load Factor</div><div class="card-value blue">${r.overallAverageLoadFactor}%</div></div>
                    <div class="card"><div class="card-label">Total KM</div><div class="card-value">${r.overallTotalKmCovered?.toLocaleString()}</div></div>
                    <div class="card"><div class="card-label">Total Trips</div><div class="card-value blue">${r.totalTrips}</div></div>
                    <div class="card"><div class="card-label">Avg Idle Time</div><div class="card-value">${r.averageIdleTimeHours} hrs</div></div>
                </div>
                <div class="table-wrapper"><table><thead><tr><th>Truck</th><th>Capacity</th><th>Load Factor</th><th>KM</th><th>Trips</th><th>Idle</th><th>Status</th><th>Branch</th></tr></thead><tbody>${rows || '<tr class="empty-row"><td colspan="8">No data</td></tr>'}</tbody></table></div>`;
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async consignmentReport() {
        try {
            const r = await API.get('/api/reports/consignment-stats?from=' + document.getElementById('r-from').value + '&to=' + document.getElementById('r-to').value);
            const rows = (r.routeSummaries || []).map(s => `<tr>
                <td>${s.sourceCity}</td><td>${s.destinationCity}</td><td>${s.consignmentCount}</td>
                <td>${s.totalVolume} m3</td><td>Rs. ${s.revenue?.toLocaleString()}</td><td>${s.averageWaitingTimeHours} hrs</td>
            </tr>`).join('');

            document.getElementById('report-result').innerHTML = `
                <div class="cards-grid">
                    <div class="card"><div class="card-label">Total Consignments</div><div class="card-value blue">${r.totalConsignments}</div></div>
                    <div class="card"><div class="card-label">Volume Transported</div><div class="card-value">${r.totalVolumeTransported} m3</div></div>
                    <div class="card"><div class="card-label">Total Revenue</div><div class="card-value green">Rs. ${r.totalRevenue?.toLocaleString()}</div></div>
                    <div class="card"><div class="card-label">Avg Wait Time</div><div class="card-value">${r.averageWaitingTimeHours} hrs</div></div>
                </div>
                <div class="table-wrapper"><table><thead><tr><th>Source</th><th>Destination</th><th>Count</th><th>Volume</th><th>Revenue</th><th>Avg Wait</th></tr></thead><tbody>${rows || '<tr class="empty-row"><td colspan="6">No data</td></tr>'}</tbody></table></div>`;
        } catch (e) { Toast.show(e.message, 'error'); }
    },

    async routeReport() {
        try {
            const r = await API.get('/api/reports/route-summary?sourceBranchId=' + document.getElementById('r-src').value +
                '&destBranchId=' + document.getElementById('r-dest').value +
                '&from=' + document.getElementById('r-from').value + '&to=' + document.getElementById('r-to').value);

            document.getElementById('report-result').innerHTML = `<div class="result-card">
                <h3>${r.sourceCity} -> ${r.destinationCity}</h3>
                <div class="detail-grid">
                    <div class="detail-item"><label>Consignments</label><span>${r.consignmentCount}</span></div>
                    <div class="detail-item"><label>Total Volume</label><span>${r.totalVolume} m3</span></div>
                    <div class="detail-item"><label>Revenue</label><span>Rs. ${r.revenue?.toLocaleString()}</span></div>
                    <div class="detail-item"><label>Avg Wait Time</label><span>${r.averageWaitingTimeHours} hrs</span></div>
                </div>
            </div>`;
        } catch (e) { Toast.show(e.message, 'error'); }
    }
};
