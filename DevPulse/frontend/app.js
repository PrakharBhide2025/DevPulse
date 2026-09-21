const API = "http://localhost:8081/api";

const $ = (id) => document.getElementById(id);

let allBuilds = [];
let buildChart;

async function api(path, options = {}) {
    const response = await fetch(`${API}${path}`, {
        headers: { "Content-Type": "application/json", ...(options.headers || {}) },
        ...options
    });

    if (!response.ok) {
        throw new Error(`API error ${response.status}`);
    }
    return response.json();
}

function showSection(id) {
    document.querySelectorAll(".section").forEach(s => s.classList.remove("active"));
    document.querySelectorAll(".nav-item").forEach(b => b.classList.remove("active"));

    $(id).classList.add("active");
    document.querySelectorAll(`[data-section="${id}"]`).forEach(b => b.classList.add("active"));

    const titles = {
        overview: "Pipeline Overview",
        builds: "Build History",
        submit: "Submit Build",
        architecture: "System Architecture"
    };
    $("pageTitle").textContent = titles[id] || "DevPulse";
}

document.querySelectorAll("[data-section]").forEach(btn => {
    btn.addEventListener("click", () => showSection(btn.dataset.section));
});

function badge(status) {
    return `<span class="badge ${status}">${status}</span>`;
}

function formatDate(value) {
    if (!value) return "—";
    return new Date(value).toLocaleString();
}

function renderRecent(builds) {
    $("recentTable").innerHTML = builds.slice(0, 8).map(b => `
        <tr>
            <td>${escapeHtml(b.pipelineName)}</td>
            <td>${escapeHtml(b.engineerName)}</td>
            <td>${escapeHtml(b.branch)}</td>
            <td>${badge(b.status)}</td>
            <td>${b.durationSeconds ?? 0}s</td>
            <td>${formatDate(b.startedAt)}</td>
        </tr>
    `).join("");
}

function renderBuilds() {
    const filter = $("statusFilter").value;
    const data = filter === "ALL" ? allBuilds : allBuilds.filter(b => b.status === filter);

    $("buildsTable").innerHTML = data.map(b => `
        <tr>
            <td>#${b.id}</td>
            <td>${escapeHtml(b.pipelineName)}</td>
            <td>${escapeHtml(b.engineerName)}</td>
            <td>${escapeHtml(b.branch)}</td>
            <td>${badge(b.status)}</td>
            <td>${b.durationSeconds ?? 0}s</td>
            <td>${escapeHtml(b.commitHash || "")}</td>
            <td>${formatDate(b.startedAt)}</td>
        </tr>
    `).join("");
}

function renderChart(builds) {
    const success = builds.filter(b => b.status === "SUCCESS").length;
    const failed = builds.filter(b => b.status === "FAILED").length;
    const running = builds.filter(b => b.status === "RUNNING").length;
    const cancelled = builds.filter(b => b.status === "CANCELLED").length;

    if (buildChart) buildChart.destroy();

    buildChart = new Chart($("buildChart"), {
        type: "bar",
        data: {
            labels: ["Success", "Failed", "Running", "Cancelled"],
            datasets: [{
                label: "Builds",
                data: [success, failed, running, cancelled],
                borderRadius: 7
            }]
        },
        options: {
            responsive: true,
            plugins: { legend: { display: false } },
            scales: {
                y: { beginAtZero: true, ticks: { color: "#91a3ba" }, grid: { color: "#24364e" } },
                x: { ticks: { color: "#91a3ba" }, grid: { display: false } }
            }
        }
    });
}

async function loadDashboard() {
    try {
        const [stats, builds] = await Promise.all([
            api("/dashboard/stats"),
            api("/builds")
        ]);

        allBuilds = builds;

        $("totalBuilds").textContent = stats.totalBuilds;
        $("successRate").textContent = `${stats.successRate.toFixed(1)}%`;
        $("failedBuilds").textContent = stats.failedBuilds;
        $("avgDuration").textContent = `${stats.averageDurationSeconds.toFixed(1)}s`;

        renderRecent(builds);
        renderBuilds();
        renderChart(builds);
    } catch (error) {
        console.error(error);
        $("recentTable").innerHTML = `<tr><td colspan="6">Unable to connect to backend. Start Docker Compose and refresh.</td></tr>`;
    }
}

$("statusFilter").addEventListener("change", renderBuilds);

$("refreshBtn").addEventListener("click", loadDashboard);

$("buildForm").addEventListener("submit", async (event) => {
    event.preventDefault();

    const form = new FormData(event.target);
    const payload = Object.fromEntries(form.entries());
    payload.durationSeconds = Number(payload.durationSeconds);
    payload.startedAt = new Date().toISOString().slice(0, 19);
    payload.finishedAt = payload.status === "RUNNING" ? null : new Date().toISOString().slice(0, 19);

    try {
        await api("/builds", {
            method: "POST",
            body: JSON.stringify(payload)
        });

        $("formMessage").textContent = "Build event published successfully.";
        event.target.reset();
        await loadDashboard();
    } catch (error) {
        $("formMessage").textContent = "Build submission failed. Check the backend.";
        $("formMessage").style.color = "#ff6b7a";
    }
});

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

loadDashboard();
setInterval(loadDashboard, 10000);
