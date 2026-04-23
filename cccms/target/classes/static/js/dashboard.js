const Dashboard = {
    async render(el) {
        if (!State.hasRole('CLERK,MANAGER,ADMIN')) {
            el.innerHTML = `
                <div class="hero-banner">
                    <div>
                        <span class="hero-kicker">Customer Workspace</span>
                        <h1>Track, estimate, and book consignments without friction.</h1>
                        <p>Your account is ready for shipment booking and live tracking across every connected branch.</p>
                    </div>
                    <div class="hero-orb"></div>
                </div>
                <div class="cards-grid">
                    <div class="card spotlight-card"><div class="card-label">Logged In As</div><div class="card-value blue">${State.userName}</div><div class="card-meta">Signed in and ready</div></div>
                    <div class="card"><div class="card-label">Account Type</div><div class="card-value">${State.userRole.replace('ROLE_', '')}</div><div class="card-meta">Customer portal access</div></div>
                    <div class="card"><div class="card-label">Available Branches</div><div class="card-value green">${State.branches.length}</div><div class="card-meta">Across your route network</div></div>
                </div>
                <div class="form-card">
                    <h3>Quick Actions</h3>
                    <div class="btn-group">
                        <button class="btn btn-primary" onclick="navigate('consignments')">Book Consignment</button>
                        <button class="btn btn-secondary" onclick="navigate('consignments')">Track Shipment</button>
                    </div>
                </div>`;
            return;
        }

        let branches = [], trucks = [], booked = [], inTransit = [], delivered = [];
        try {
            [branches, trucks, booked, inTransit, delivered] = await Promise.all([
                API.get('/api/branches'),
                API.get('/api/trucks'),
                API.get('/api/consignments/status/BOOKED').catch(() => []),
                API.get('/api/consignments/status/IN_TRANSIT').catch(() => []),
                API.get('/api/consignments/status/DELIVERED').catch(() => [])
            ]);
        } catch {}

        const available = trucks.filter(t => t.status === 'AVAILABLE').length;

        el.innerHTML = `
            <div class="hero-banner">
                <div>
                    <span class="hero-kicker">Operations Hub</span>
                    <h1>Keep branches, trucks, and consignments moving in one place.</h1>
                    <p>Live operational snapshot for dispatch planning, branch coordination, and delivery throughput.</p>
                </div>
                <div class="hero-orb"></div>
            </div>
            <div class="cards-grid">
                <div class="card spotlight-card"><div class="card-label">Branches</div><div class="card-value blue">${branches.length}</div><div class="card-meta">Active network points</div></div>
                <div class="card"><div class="card-label">Total Trucks</div><div class="card-value">${trucks.length}</div><div class="card-meta">Fleet in the system</div></div>
                <div class="card"><div class="card-label">Trucks Available</div><div class="card-value green">${available}</div><div class="card-meta">Ready for dispatch</div></div>
                <div class="card"><div class="card-label">Booked</div><div class="card-value blue">${booked.length}</div><div class="card-meta">Awaiting movement</div></div>
                <div class="card"><div class="card-label">In Transit</div><div class="card-value" style="color:var(--warning)">${inTransit.length}</div><div class="card-meta">On the road now</div></div>
                <div class="card"><div class="card-label">Delivered</div><div class="card-value green">${delivered.length}</div><div class="card-meta">Completed successfully</div></div>
            </div>
            <div class="form-card">
                <h3>Quick Actions</h3>
                <div class="btn-group">
                    <button class="btn btn-primary" onclick="navigate('consignments')">Book Consignment</button>
                    <button class="btn btn-secondary" onclick="navigate('trucks')">View Trucks</button>
                    ${State.hasRole('CLERK,MANAGER,ADMIN') ? '<button class="btn btn-secondary" onclick="navigate(\'dispatch\')">Dispatch</button>' : ''}
                    <button class="btn btn-secondary" onclick="navigate('reports')">View Reports</button>
                </div>
            </div>`;
    }
};
