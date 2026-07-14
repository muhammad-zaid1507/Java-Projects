document.addEventListener('DOMContentLoaded', function () {
    const toggle = document.getElementById('toggleSidebar');
    const body = document.body;
    const sidebar = document.getElementById('sidebar');

    const isMobile = () => window.innerWidth < 768;

    // On mobile: start with sidebar hidden
    if (isMobile()) {
        body.classList.add('sidebar-mobile-hidden');
    }

    if (toggle) {
        toggle.addEventListener('click', () => {
            if (isMobile()) {
                body.classList.toggle('sidebar-mobile-open');
            } else {
                body.classList.toggle('sidebar-collapsed');
            }
        });
    }

    // Close sidebar on mobile when a nav link is clicked
    document.querySelectorAll('.sidebar-nav .nav-link').forEach(link => {
        link.addEventListener('click', () => {
            if (isMobile()) {
                body.classList.remove('sidebar-mobile-open');
            }
        });
    });

    // Close sidebar when clicking overlay on mobile
    const overlay = document.getElementById('sidebar-overlay');
    if (overlay) {
        overlay.addEventListener('click', () => {
            body.classList.remove('sidebar-mobile-open');
        });
    }

    // Handle resize
    window.addEventListener('resize', () => {
        if (!isMobile()) {
            body.classList.remove('sidebar-mobile-hidden');
            body.classList.remove('sidebar-mobile-open');
        } else {
            body.classList.add('sidebar-mobile-hidden');
        }
    });

    // Agent → Customer dynamic loader
    const agentSelect = document.getElementById('agentSelect');
    const customerSelect = document.getElementById('customerSelect');
    if (agentSelect && customerSelect) {
        agentSelect.addEventListener('change', function () {
            const agentId = this.value;
            if (!agentId) { customerSelect.innerHTML = '<option value="">-- Select Customer --</option>'; return; }
            fetch('/bookings/customers-by-agent?agentId=' + agentId)
                .then(r => r.json())
                .then(customers => {
                    customerSelect.innerHTML = '<option value="">-- Select Customer --</option>';
                    customers.forEach(c => {
                        const opt = document.createElement('option');
                        opt.value = c.id;
                        opt.textContent = c.name;
                        customerSelect.appendChild(opt);
                    });
                });
        });
    }

    // Auto-dismiss alerts after 4s
    document.querySelectorAll('.alert').forEach(el => {
        setTimeout(() => {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(el);
            if (bsAlert) bsAlert.close();
        }, 4000);
    });
});
