let allProblems = [];
let visibleProblems = [];
let activeProblem = null;
let activeDifficulty = "";

const problemList = document.querySelector("#problemList");
const problemSearch = document.querySelector("#problemSearch");
const submitForm = document.querySelector("#submitForm");
const resultMessage = document.querySelector("#resultMessage");
const sourceCode = document.querySelector("#sourceCode");

const leaderboard = [
    { name: "Ayush", solved: 38, score: 1840 },
    { name: "Neha", solved: 34, score: 1715 },
    { name: "Rohan", solved: 31, score: 1600 },
    { name: "Priya", solved: 27, score: 1485 },
    { name: "Karan", solved: 25, score: 1390 }
];

async function fetchJson(url, options) {
    const response = await fetch(url, options);
    if (!response.ok) {
        const body = await response.json().catch(() => ({ message: "Request failed" }));
        throw new Error(body.message || "Request failed");
    }
    return response.json();
}

async function loadStats() {
    const stats = await fetchJson("/api/stats/overview");
    document.querySelector("#totalProblems").textContent = stats.totalProblems;
    document.querySelector("#totalSubmissions").textContent = stats.totalSubmissions;
    document.querySelector("#acceptedSubmissions").textContent = stats.acceptedSubmissions;
    document.querySelector("#acceptanceRate").textContent = `${stats.acceptanceRate.toFixed(1)}%`;
}

async function loadProblems() {
    allProblems = await fetchJson("/api/problems");
    updateProgress();
    applyFilters();

    if (visibleProblems.length > 0) {
        await loadProblem(visibleProblems[0].slug);
        updateDailyChallenge();
    }
}

function applyFilters() {
    const query = problemSearch.value.trim().toLowerCase();
    visibleProblems = allProblems.filter(problem => {
        const matchesDifficulty = !activeDifficulty || problem.difficulty === activeDifficulty;
        const searchable = `${problem.title} ${problem.difficulty} ${problem.tags.join(" ")}`.toLowerCase();
        return matchesDifficulty && searchable.includes(query);
    });
    renderProblemList();
    document.querySelector("#problemCountLabel").textContent = `${visibleProblems.length} listed`;
}

function renderProblemList() {
    if (visibleProblems.length === 0) {
        problemList.innerHTML = `<p class="empty-state">No problems match the current filters.</p>`;
        return;
    }

    problemList.innerHTML = visibleProblems.map(problem => `
        <button class="problem-row ${activeProblem?.slug === problem.slug ? "active" : ""}" data-slug="${problem.slug}">
            <span class="problem-name">
                <strong>${problem.title}</strong>
                <small>${problem.slug}</small>
            </span>
            <span class="badge ${problem.difficulty}">${problem.difficulty}</span>
            <span class="tags">${problem.tags.map(tag => `<span>${tag}</span>`).join("")}</span>
            <span>${problem.totalTestCases}</span>
        </button>
    `).join("");
}

async function loadProblem(slug) {
    activeProblem = await fetchJson(`/api/problems/${slug}`);
    renderProblemList();

    document.querySelector("#activeTitle").textContent = activeProblem.title;
    const badge = document.querySelector("#activeDifficulty");
    badge.textContent = activeProblem.difficulty;
    badge.className = `badge ${activeProblem.difficulty}`;
    document.querySelector("#activeStatement").textContent = activeProblem.statement;
    document.querySelector("#activeInput").textContent = activeProblem.inputFormat;
    document.querySelector("#activeOutput").textContent = activeProblem.outputFormat;
    document.querySelector("#activeConstraints").textContent = activeProblem.constraintsText;
    document.querySelector("#activeTags").innerHTML = activeProblem.tags.map(tag => `<span>${tag}</span>`).join("");
    sourceCode.value = activeProblem.starterCode;
    resultMessage.className = "result-message";
    resultMessage.textContent = "";

    document.querySelector("#sampleTests").innerHTML = activeProblem.sampleTestCases.map((test, index) => `
        <section class="sample">
            <h3>Sample ${index + 1}</h3>
            <pre>Input:\n${test.input}\n\nExpected Output:\n${test.expectedOutput}</pre>
        </section>
    `).join("");
}

function updateProgress() {
    const counts = allProblems.reduce((acc, problem) => {
        acc[problem.difficulty] = (acc[problem.difficulty] || 0) + 1;
        return acc;
    }, { EASY: 0, MEDIUM: 0, HARD: 0 });

    setLevel("easy", counts.EASY);
    setLevel("medium", counts.MEDIUM);
    setLevel("hard", counts.HARD);
}

function setLevel(level, count) {
    document.querySelector(`#${level}Meter`).value = count;
    document.querySelector(`#${level}Count`).textContent = `${count}/15`;
}

function updateDailyChallenge() {
    const dayIndex = new Date().getDate() % allProblems.length;
    const challenge = allProblems[dayIndex];
    document.querySelector("#dailyTitle").textContent = challenge.title;
    document.querySelector("#dailyMeta").textContent = `${challenge.difficulty} - ${challenge.tags.slice(0, 2).join(", ")}`;
    document.querySelector("#startDaily").dataset.slug = challenge.slug;
}

async function submitSolution(event) {
    event.preventDefault();
    if (!activeProblem) {
        return;
    }

    resultMessage.textContent = "Submitting...";
    const payload = {
        problemSlug: activeProblem.slug,
        authorName: document.querySelector("#authorName").value,
        language: document.querySelector("#language").value,
        sourceCode: sourceCode.value
    };

    try {
        const result = await fetchJson("/api/submissions", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        renderSubmissionResult(result);
        await Promise.all([loadStats(), loadSubmissions()]);
    } catch (error) {
        resultMessage.className = "result-message result-error";
        resultMessage.textContent = error.message;
    }
}

function renderSubmissionResult(result) {
    const passed = result.status === "ACCEPTED";
    resultMessage.className = `result-message ${passed ? "result-success" : "result-error"}`;
    resultMessage.textContent = passed
            ? `Accepted: ${result.passedTests}/${result.totalTests} tests, ${result.runtimeMs}ms, ${result.memoryKb}KB`
            : `${formatStatus(result.status)}: ${result.errorMessage || "Your output did not match the expected answer."}`;
}

function formatStatus(status) {
    return status.toLowerCase()
            .split("_")
            .map(word => word[0].toUpperCase() + word.slice(1))
            .join(" ");
}

async function loadSubmissions() {
    const submissions = await fetchJson("/api/submissions/recent");
    const list = document.querySelector("#submissionList");
    if (submissions.length === 0) {
        list.innerHTML = `<p class="empty-state">No submissions yet.</p>`;
        return;
    }

    list.innerHTML = submissions.map(submission => `
        <article class="submission-row">
            <div>
                <strong>${submission.problemTitle}</strong>
                <p>${submission.authorName} in ${submission.language}${submission.errorMessage ? ` - ${submission.errorMessage}` : ""}</p>
            </div>
            <strong class="status-${submission.status}">${submission.status}</strong>
            <span>${submission.passedTests}/${submission.totalTests} tests</span>
        </article>
    `).join("");
}

function renderLeaderboard() {
    document.querySelector("#leaderboardList").innerHTML = leaderboard.map((entry, index) => `
        <article class="leaderboard-row">
            <span class="rank">${index + 1}</span>
            <div>
                <strong>${entry.name}</strong>
                <p>${entry.solved} solved</p>
            </div>
            <strong>${entry.score}</strong>
        </article>
    `).join("");
}

problemList.addEventListener("click", event => {
    const row = event.target.closest("[data-slug]");
    if (row) {
        loadProblem(row.dataset.slug);
    }
});

document.querySelectorAll(".filter-tab").forEach(tab => {
    tab.addEventListener("click", () => {
        document.querySelectorAll(".filter-tab").forEach(item => item.classList.remove("active"));
        tab.classList.add("active");
        activeDifficulty = tab.dataset.difficulty;
        applyFilters();
    });
});

problemSearch.addEventListener("input", applyFilters);
submitForm.addEventListener("submit", submitSolution);
document.querySelector("#refreshSubmissions").addEventListener("click", loadSubmissions);
document.querySelector("#resetCode").addEventListener("click", () => {
    if (activeProblem) {
        sourceCode.value = activeProblem.starterCode;
        resultMessage.className = "result-message";
        resultMessage.textContent = "";
    }
});
document.querySelector("#startDaily").addEventListener("click", event => {
    const slug = event.currentTarget.dataset.slug;
    if (slug) {
        loadProblem(slug);
        document.querySelector("#workspace").scrollIntoView({ behavior: "smooth" });
    }
});

renderLeaderboard();
Promise.all([loadStats(), loadProblems(), loadSubmissions()]).catch(error => {
    resultMessage.textContent = error.message;
});
