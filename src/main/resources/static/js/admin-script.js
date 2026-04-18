document.addEventListener('DOMContentLoaded', function() {
    const sidebarToggle = document.getElementById('sidebar-toggle');
    const sidebar = document.getElementById('sidebar');
    const mainContent = document.querySelector('.main-content');

    if (sidebarToggle && sidebar) {
        sidebarToggle.addEventListener('click', function() {
            sidebar.classList.toggle('collapsed');
            
            // Adjust body overflow if necessary
            if (window.innerWidth < 992) {
              if (sidebar.classList.contains('collapsed')) {
                sidebar.style.marginLeft = "-280px";
              } else {
                sidebar.style.marginLeft = "0";
              }
            }
        });
    }

    // Chart.js example initialization (to be used later)
    window.initDashboardCharts = function() {
      const salesCtx = document.getElementById('salesChart');
      if (salesCtx) {
        new Chart(salesCtx, {
          type: 'line',
          data: {
            labels: ['Th 1', 'Th 2', 'Th 3', 'Th 4', 'Th 5', 'Th 6'],
            datasets: [{
              label: 'Doanh thu (triệu VNĐ)',
              data: [12, 19, 13, 17, 21, 24],
              borderColor: '#4f46e5',
              backgroundColor: 'rgba(79, 70, 229, 0.1)',
              fill: true,
              tension: 0.4
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { display: false }
            },
            scales: {
              y: { beginAtZero: true, grid: { color: '#f1f5f9' } },
              x: { grid: { display: false } }
            }
          }
        });
      }

      const categoryCtx = document.getElementById('categoryChart');
      if (categoryCtx) {
        new Chart(categoryCtx, {
          type: 'doughnut',
          data: {
            labels: ['Laptop Gaming', 'Văn phòng', 'MacBook', 'Workstation'],
            datasets: [{
              data: [45, 25, 20, 10],
              backgroundColor: ['#4f46e5', '#818cf8', '#c7d2fe', '#e2e8f0'],
              hoverOffset: 4
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { position: 'bottom' }
            }
          }
        });
      }
    };
});
