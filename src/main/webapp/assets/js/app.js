document.addEventListener('DOMContentLoaded', () => {
    setupThemeToggle();
    setupPasswordToggles();
    setupToasts();
    setupChart();
    setupAjaxSearch();
});

function setupThemeToggle() {
    const toggles = document.querySelectorAll('#themeToggle, #themeToggleAuth');
    toggles.forEach((toggle) => {
        toggle.addEventListener('click', () => {
            const currentTheme = document.documentElement.getAttribute('data-theme') || 'light';
            const nextTheme = currentTheme === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', nextTheme);
            localStorage.setItem('todo-theme', nextTheme);
        });
    });
}

function setupPasswordToggles() {
    document.querySelectorAll('[data-toggle-password]').forEach((button) => {
        button.addEventListener('click', () => {
            const input = document.querySelector(button.getAttribute('data-toggle-password'));
            if (!input) {
                return;
            }
            const isPassword = input.type === 'password';
            input.type = isPassword ? 'text' : 'password';
            button.textContent = isPassword ? 'Hide' : 'Show';
        });
    });
}

function setupToasts() {
    const alerts = document.querySelectorAll('.alert-success, .alert-danger, .alert-info, .alert-warning, .alert-glass');
    const toastArea = document.getElementById('toastArea');
    if (!toastArea || alerts.length === 0) {
        return;
    }

    alerts.forEach((alert) => {
        const message = alert.textContent.trim();
        const isDanger = alert.classList.contains('alert-danger');
        const isSuccess = alert.classList.contains('alert-success');
        const toast = document.createElement('div');
        toast.className = `toast text-bg-${isDanger ? 'danger' : isSuccess ? 'success' : 'dark'} border-0 mb-2`;
        toast.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        `;
        toastArea.appendChild(toast);
        new bootstrap.Toast(toast, { delay: 3500 }).show();
    });
}

function setupChart() {
    const chartCanvas = document.getElementById('priorityChart');
    if (!chartCanvas || typeof Chart === 'undefined' || !window.todoChartData) {
        return;
    }

    new Chart(chartCanvas, {
        type: 'doughnut',
        data: {
            labels: window.todoChartData.labels,
            datasets: [{
                data: window.todoChartData.values,
                backgroundColor: ['#22c55e', '#f59e0b', '#ef4444'],
                borderWidth: 0
            }]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    position: 'bottom'
                }
            }
        }
    });
}

function setupAjaxSearch() {
    const input = document.getElementById('todoSearch');
    const resultsContainer = document.getElementById('ajaxSearchResults');
    if (!input || !resultsContainer) {
        return;
    }

    let debounceTimer;
    input.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(async () => {
            const query = input.value.trim();
            if (!query) {
                resultsContainer.innerHTML = '';
                return;
            }

            try {
                const response = await fetch(`${window.location.origin}${window.location.pathname.replace('/todos', '')}/todos/search?q=${encodeURIComponent(query)}`, {
                    headers: { 'Accept': 'application/json' }
                });
                const data = await response.json();
                renderSearchResults(resultsContainer, data.items || []);
            } catch (error) {
                resultsContainer.innerHTML = '<div class="text-muted small">Search unavailable right now.</div>';
            }
        }, 250);
    });
}

function renderSearchResults(container, items) {
    if (!items.length) {
        container.innerHTML = '<div class="text-muted small">No tasks matched your search.</div>';
        return;
    }

    container.innerHTML = items.map((item) => `
        <div class="ajax-result-item">
            <div class="fw-semibold">${escapeHtml(item.title || '')}</div>
            <div class="small text-muted">${escapeHtml(item.priority || '')} · ${escapeHtml(item.status || '')} · ${escapeHtml(item.categoryName || '')}</div>
        </div>
    `).join('');
}

function escapeHtml(value) {
    return value
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}
