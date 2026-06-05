const token = localStorage.getItem('jwt');
const jsonHeaders = () => ({ 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` });
const authHeaders = () => ({ 'Authorization': `Bearer ${token}` });

function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, (char) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;'
  }[char]));
}

function showMessage(container, message, type = 'muted') {
  if (container) container.innerHTML = `<tr><td colspan="6" class="text-${type} py-3">${escapeHtml(message)}</td></tr>`;
}

function showBlockMessage(container, message, type = 'muted') {
  if (container) container.innerHTML = `<div class="text-${type} py-3">${escapeHtml(message)}</div>`;
}

function getErrorMessage(text) {
  try {
    const parsed = JSON.parse(text);
    return parsed.error || parsed.message || text;
  } catch {
    return text;
  }
}

function logout() {
  localStorage.removeItem('jwt');
  window.location.href = '/';
}

function initDarkMode() {
  const enabled = localStorage.getItem('darkMode') === 'true';
  document.body.classList.toggle('dark-mode', enabled);
  const btn = document.getElementById('darkModeBtn');
  if (!btn) return;
  btn.textContent = enabled ? 'Light' : 'Dark';
  btn.addEventListener('click', () => {
    const next = !document.body.classList.contains('dark-mode');
    document.body.classList.toggle('dark-mode', next);
    localStorage.setItem('darkMode', String(next));
    btn.textContent = next ? 'Light' : 'Dark';
  });
}

document.getElementById('logoutBtn')?.addEventListener('click', logout);

async function fetchJson(url, options = {}) {
  const res = await fetch(url, { headers: jsonHeaders(), ...options });
  if (!res.ok) {
    throw new Error(getErrorMessage(await res.text()) || 'Request failed');
  }
  return res.json();
}

async function fetchBlob(url) {
  const res = await fetch(url, { headers: authHeaders() });
  if (!res.ok) throw new Error(getErrorMessage(await res.text()) || 'Download failed');
  return res.blob();
}

function downloadBlob(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(url);
}

async function initStudentPage() {
  if (!token) return logout();
  const searchInput = document.getElementById('searchInput');
  const cgpaInput = document.getElementById('cgpaInput');
  const sortSelect = document.getElementById('sortSelect');
  const jobsList = document.getElementById('jobsList');
  const statsRow = document.getElementById('statsRow');
  const applicationRows = document.getElementById('applicationRows');

  async function loadApplications() {
    try {
      showMessage(applicationRows, 'Loading applications...');
      const apps = await fetchJson('/api/student/me/applications');
      if (!apps.length) {
        showMessage(applicationRows, 'No applications yet.');
        return;
      }
      applicationRows.innerHTML = apps.map(app => `
        <tr>
          <td>${escapeHtml(app.job?.title)}</td>
          <td>${escapeHtml(app.job?.company?.name)}</td>
          <td><span class="badge bg-secondary">${escapeHtml(app.status)}</span></td>
          <td>${escapeHtml(app.appliedAt ? new Date(app.appliedAt).toLocaleString() : '')}</td>
        </tr>
      `).join('');
    } catch (err) {
      showMessage(applicationRows, err.message || 'Unable to load applications.', 'danger');
    }
  }

  async function loadJobs() {
    try {
      showBlockMessage(jobsList, 'Loading jobs...');
      const q = searchInput.value.trim();
      const minCgpa = cgpaInput.value;
      const [sortBy, sortDir] = sortSelect.value.split(',');
      const resp = await fetchJson(`/api/jobs?q=${encodeURIComponent(q)}&page=0&size=12&sortBy=${sortBy}&sortDir=${sortDir}${minCgpa ? `&minCgpa=${minCgpa}` : ''}`);
      if (!resp.content.length) {
        showBlockMessage(jobsList, 'No matching jobs found.');
      } else {
        jobsList.innerHTML = resp.content.map(job => `
          <div class="col-md-6 mb-4">
            <div class="card p-3 job-card h-100">
              <h5>${escapeHtml(job.title)}</h5>
              <p>${escapeHtml(job.description)}</p>
              <p>Company: ${escapeHtml(job.company?.name || 'Not listed')}</p>
              <p>Min CGPA: ${job.minCgpa ?? 'Any'}</p>
              <button class="btn btn-sm btn-primary" onclick="applyJob(${job.id})">Apply</button>
            </div>
          </div>
        `).join('');
      }
      statsRow.innerHTML = `<div class="col-md-4"><div class="card p-3 shadow-sm"><h6>Total Jobs</h6><strong>${resp.totalElements}</strong></div></div>`;
    } catch (err) {
      showBlockMessage(jobsList, err.message || 'Unable to load jobs.', 'danger');
    }
  }

  window.applyJob = async function(jobId) {
    try {
      const student = await fetchJson('/api/student/me');
      await fetchJson('/api/applications/apply', { method: 'POST', body: JSON.stringify({ studentId: student.id, jobId }) });
      await loadApplications();
      alert('Applied successfully');
    } catch (err) {
      alert(err.message || 'Unable to apply for this job');
    }
  };

  document.getElementById('searchBtn').addEventListener('click', loadJobs);
  sortSelect.addEventListener('change', loadJobs);
  await loadJobs();
  await loadApplications();
}

async function initCompanyPage() {
  if (!token) return logout();
  const jobsContainer = document.getElementById('companyJobs');
  const applicantList = document.getElementById('applicantList');
  const company = await fetchJson('/api/company/me');

  const fields = {
    id: document.getElementById('jobId'),
    title: document.getElementById('jobTitle'),
    description: document.getElementById('jobDescription'),
    cgpa: document.getElementById('jobCgpa'),
    save: document.getElementById('postJobBtn'),
    cancel: document.getElementById('cancelEditBtn')
  };

  function resetJobForm() {
    fields.id.value = '';
    fields.title.value = '';
    fields.description.value = '';
    fields.cgpa.value = '';
    fields.save.textContent = 'Publish Job';
    fields.cancel.classList.add('d-none');
  }

  async function loadJobs() {
    try {
      showBlockMessage(jobsContainer, 'Loading openings...');
      const resp = await fetchJson(`/api/jobs/company/${company.id}?page=0&size=12`);
      if (!resp.content.length) {
        showBlockMessage(jobsContainer, 'No openings posted yet.');
        return;
      }
      jobsContainer.innerHTML = resp.content.map(job => `
        <div class="card mb-3 p-3">
          <h6>${escapeHtml(job.title)}</h6>
          <p>${escapeHtml(job.description)}</p>
          <p>CGPA ${job.minCgpa ?? 'Any'}</p>
          <button class="btn btn-sm btn-outline-secondary" onclick="loadApplicants(${job.id})">View Applicants</button>
          <button class="btn btn-sm btn-outline-primary" onclick="editJob(${job.id}, '${escapeHtml(job.title)}', '${escapeHtml(job.description)}', '${job.minCgpa ?? ''}')">Edit</button>
          <button class="btn btn-sm btn-outline-danger" onclick="deleteJob(${job.id})">Delete</button>
        </div>
      `).join('');
    } catch (err) {
      showBlockMessage(jobsContainer, err.message || 'Unable to load openings.', 'danger');
    }
  }

  window.editJob = function(id, title, description, minCgpa) {
    fields.id.value = id;
    fields.title.value = title;
    fields.description.value = description;
    fields.cgpa.value = minCgpa;
    fields.save.textContent = 'Update Job';
    fields.cancel.classList.remove('d-none');
    fields.title.focus();
  };

  window.deleteJob = async function(id) {
    if (!confirm('Delete this job posting?')) return;
    await fetchJson(`/api/jobs/${id}`, { method: 'DELETE' });
    await loadJobs();
  };

  window.loadApplicants = async function(jobId) {
    try {
      showBlockMessage(applicantList, 'Loading applicants...');
      const apps = await fetchJson(`/api/applications/job/${jobId}`);
      if (!apps.length) {
        showBlockMessage(applicantList, 'No applicants yet.');
        return;
      }
      applicantList.innerHTML = apps.map(app => `
        <div class="border rounded p-3 mb-2">
          <strong>${escapeHtml(app.student?.name)}</strong> - ${escapeHtml(app.status)}<br>
          CGPA: ${escapeHtml(app.student?.cgpa ?? 'N/A')} | Branch: ${escapeHtml(app.student?.branch ?? 'N/A')}<br>
          <button class="btn btn-sm btn-success" onclick="updateStatus(${app.id}, 'SHORTLISTED')">Shortlist</button>
          <button class="btn btn-sm btn-danger" onclick="updateStatus(${app.id}, 'REJECTED')">Reject</button>
          <button class="btn btn-sm btn-primary" onclick="updateStatus(${app.id}, 'HIRED')">Hire</button>
        </div>
      `).join('');
    } catch (err) {
      showBlockMessage(applicantList, err.message || 'Unable to load applicants.', 'danger');
    }
  };

  window.updateStatus = async function(appId, status) {
    try {
      await fetchJson(`/api/applications/status/${appId}`, { method: 'POST', body: JSON.stringify({ status }) });
      alert('Status updated');
    } catch (err) {
      alert(err.message || 'Unable to update status');
    }
  };

  fields.save.addEventListener('click', async () => {
    const payload = {
      title: fields.title.value.trim(),
      description: fields.description.value.trim(),
      minCgpa: fields.cgpa.value ? parseFloat(fields.cgpa.value) : null,
      companyId: company.id
    };
    if (!payload.title || !payload.description) {
      alert('Job title and description are required');
      return;
    }
    const editingId = fields.id.value;
    await fetchJson(editingId ? `/api/jobs/${editingId}` : '/api/jobs', {
      method: editingId ? 'PUT' : 'POST',
      body: JSON.stringify(payload)
    });
    resetJobForm();
    await loadJobs();
    alert(editingId ? 'Job updated' : 'Job posted');
  });

  fields.cancel.addEventListener('click', resetJobForm);
  await loadJobs();
}

async function initAdminPage() {
  if (!token) return logout();

  async function loadStats() {
    const stats = await fetchJson('/api/admin/stats');
    document.getElementById('studentCount').innerText = stats.students;
    document.getElementById('companyCount').innerText = stats.companies;
    document.getElementById('jobCount').innerText = stats.jobs;
    document.getElementById('adminReport').innerHTML = `<p>Total users: ${stats.users}</p><p>Students: ${stats.students}</p><p>Companies: ${stats.companies}</p><p>Jobs: ${stats.jobs}</p>`;

    const chartEl = document.getElementById('adminChart');
    if (chartEl && window.Chart) {
      new Chart(chartEl, {
        type: 'bar',
        data: {
          labels: ['Students', 'Companies', 'Jobs'],
          datasets: [{ label: 'Portal Count', data: [stats.students, stats.companies, stats.jobs], backgroundColor: ['#0d6efd', '#198754', '#6f42c1'] }]
        },
        options: { responsive: true, plugins: { legend: { display: false } } }
      });
    }
  }

  async function loadAdminTables() {
    const [students, companies, jobs] = await Promise.all([
      fetchJson('/api/admin/students'),
      fetchJson('/api/admin/companies'),
      fetchJson('/api/admin/jobs')
    ]);
    document.getElementById('studentRows').innerHTML = students.map(s => `
      <tr><td>${escapeHtml(s.name)}</td><td>${escapeHtml(s.branch)}</td><td>${s.cgpa ?? ''}</td><td><button class="btn btn-sm btn-outline-danger" onclick="adminDelete('/api/admin/students/${s.id}')">Delete</button></td></tr>
    `).join('');
    document.getElementById('companyRows').innerHTML = companies.map(c => `
      <tr><td>${escapeHtml(c.name)}</td><td>${escapeHtml(c.website)}</td><td><button class="btn btn-sm btn-outline-danger" onclick="adminDelete('/api/admin/companies/${c.id}')">Delete</button></td></tr>
    `).join('');
    document.getElementById('jobRows').innerHTML = jobs.map(j => `
      <tr><td>${escapeHtml(j.title)}</td><td>${escapeHtml(j.company?.name)}</td><td>${j.minCgpa ?? ''}</td><td><button class="btn btn-sm btn-outline-danger" onclick="adminDelete('/api/admin/jobs/${j.id}')">Delete</button></td></tr>
    `).join('');
  }

  window.adminDelete = async function(url) {
    if (!confirm('Delete this record?')) return;
    await fetchJson(url, { method: 'DELETE' });
    await loadStats();
    await loadAdminTables();
  };

  document.getElementById('exportBtn').addEventListener('click', async () => {
    downloadBlob(await fetchBlob('/api/admin/report/excel'), 'placement_report.xlsx');
  });
  document.getElementById('exportPdfBtn').addEventListener('click', async () => {
    downloadBlob(await fetchBlob('/api/admin/report/pdf'), 'placement_report.pdf');
  });

  await loadStats();
  await loadAdminTables();
}

async function initStudentProfilePage() {
  if (!token) return logout();
  const profile = await fetchJson('/api/student/me');
  document.getElementById('name').value = profile.name || '';
  document.getElementById('branch').value = profile.branch || '';
  document.getElementById('cgpa').value = profile.cgpa || '';
  document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const updated = {
      name: document.getElementById('name').value.trim(),
      branch: document.getElementById('branch').value.trim(),
      cgpa: parseFloat(document.getElementById('cgpa').value || '0')
    };
    await fetchJson('/api/student/me', { method: 'PUT', body: JSON.stringify(updated) });
    alert('Profile updated');
  });

  document.getElementById('resumeForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      const file = document.getElementById('resumeFile').files[0];
      if (!file) {
        alert('Choose a PDF resume first');
        return;
      }
      const formData = new FormData();
      formData.append('file', file);
      const res = await fetch('/api/student/me/resume', { method: 'POST', headers: authHeaders(), body: formData });
      if (!res.ok) throw new Error(getErrorMessage(await res.text()) || 'Resume upload failed');
      alert('Resume uploaded');
    } catch (err) {
      alert(err.message || 'Resume upload failed');
    }
  });
}

async function initCompanyProfilePage() {
  if (!token) return logout();
  const profile = await fetchJson('/api/company/me');
  document.getElementById('name').value = profile.name || '';
  document.getElementById('description').value = profile.description || '';
  document.getElementById('website').value = profile.website || '';
  document.getElementById('profileForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const updated = {
      name: document.getElementById('name').value.trim(),
      description: document.getElementById('description').value.trim(),
      website: document.getElementById('website').value.trim()
    };
    await fetchJson('/api/company/me', { method: 'PUT', body: JSON.stringify(updated) });
    alert('Profile updated');
  });
}

window.addEventListener('DOMContentLoaded', () => {
  initDarkMode();
  if (window.location.pathname.endsWith('/student.html')) initStudentPage();
  if (window.location.pathname.endsWith('/company.html')) initCompanyPage();
  if (window.location.pathname.endsWith('/admin.html')) initAdminPage();
  if (window.location.pathname.endsWith('/student-profile.html')) initStudentProfilePage();
  if (window.location.pathname.endsWith('/company-profile.html')) initCompanyProfilePage();
});
