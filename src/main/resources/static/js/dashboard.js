const token = localStorage.getItem('jwt');
const headers = () => ({ 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` });

function logout() {
  localStorage.removeItem('jwt');
  window.location.href = '/';
}

document.getElementById('logoutBtn')?.addEventListener('click', logout);

async function fetchJson(url, options = {}) {
  const res = await fetch(url, { headers: headers(), ...options });
  if (!res.ok) {
    const err = await res.text();
    throw new Error(err || 'Request failed');
  }
  return res.json();
}

async function fetchBlob(url) {
  const res = await fetch(url, { headers: headers() });
  if (!res.ok) throw new Error('Download failed');
  return res.blob();
}

async function initStudentPage() {
  if (!token) return logout();
  const searchInput = document.getElementById('searchInput');
  const cgpaInput = document.getElementById('cgpaInput');
  const jobsList = document.getElementById('jobsList');
  const statsRow = document.getElementById('statsRow');

  async function loadJobs() {
    const q = searchInput.value;
    const minCgpa = cgpaInput.value;
    const resp = await fetchJson(`/api/jobs?q=${encodeURIComponent(q)}&page=0&size=12${minCgpa?`&minCgpa=${minCgpa}`:''}`);
    jobsList.innerHTML = resp.content.map(job => {
      return `<div class="col-md-6 mb-4"><div class="card p-3 job-card"><h5>${job.title}</h5><p>${job.description}</p><p>Min CGPA: ${job.minCgpa || 'Any'}</p><button class="btn btn-sm btn-primary" onclick="applyJob(${job.id})">Apply</button></div></div>`;
    }).join('');
    statsRow.innerHTML = `<div class="col-md-4"><div class="card p-3 shadow-sm"><h6>Total Jobs</h6><strong>${resp.totalElements}</strong></div></div>`;
  }

  window.applyJob = async function(jobId) {
    const student = await fetchJson('/api/student/me');
    await fetchJson('/api/applications/apply', { method: 'POST', body: JSON.stringify({ studentId: student.id, jobId }) });
    alert('Applied successfully');
  }

  document.getElementById('searchBtn').addEventListener('click', loadJobs);
  await loadJobs();
}

async function initCompanyPage() {
  if (!token) return logout();
  const jobsContainer = document.getElementById('companyJobs');
  const applicantList = document.getElementById('applicantList');
  const company = await fetchJson('/api/company/me');

  async function loadJobs() {
    const resp = await fetchJson(`/api/jobs/company/${company.id}?page=0&size=12`);
    jobsContainer.innerHTML = resp.content.map(job => `<div class="card mb-3 p-3"><h6>${job.title}</h6><p>${job.description}</p><p>CGPA ${job.minCgpa || 'Any'}</p><button class="btn btn-sm btn-outline-secondary" onclick="loadApplicants(${job.id})">View Applicants</button></div>`).join('');
  }

  window.loadApplicants = async function(jobId) {
    const apps = await fetchJson(`/api/applications/job/${jobId}`);
    applicantList.innerHTML = apps.map(app => `<div class="border rounded p-3 mb-2"><strong>${app.student.name}</strong> - ${app.status}<br><button class="btn btn-sm btn-success" onclick="updateStatus(${app.id}, 'SHORTLISTED')">Shortlist</button> <button class="btn btn-sm btn-danger" onclick="updateStatus(${app.id}, 'REJECTED')">Reject</button></div>`).join('');
  }

  window.updateStatus = async function(appId, status) {
    await fetchJson(`/api/applications/status/${appId}`, { method: 'POST', body: JSON.stringify({ status }) });
    alert('Status updated');
  }

  document.getElementById('postJobBtn').addEventListener('click', async () => {
    const title = document.getElementById('jobTitle').value;
    const description = document.getElementById('jobDescription').value;
    const minCgpa = parseFloat(document.getElementById('jobCgpa').value || '0');
    await fetchJson('/api/jobs', { method: 'POST', body: JSON.stringify({ title, description, minCgpa, company: { id: company.id } }) });
    await loadJobs();
    alert('Job posted');
  });

  await loadJobs();
}

async function initAdminPage() {
  if (!token) return logout();
  const stats = await fetchJson('/api/admin/stats');
  document.getElementById('studentCount').innerText = stats.students;
  document.getElementById('companyCount').innerText = stats.companies;
  document.getElementById('jobCount').innerText = stats.jobs;
  document.getElementById('adminReport').innerHTML = `<p>Total users: ${stats.users}</p><p>Students: ${stats.students}</p><p>Companies: ${stats.companies}</p><p>Jobs: ${stats.jobs}</p>`;
  document.getElementById('exportBtn').addEventListener('click', async () => {
    const blob = await fetchBlob('/api/admin/report/excel');
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'placement_report.xlsx';
    document.body.appendChild(a);
    a.click();
    a.remove();
  });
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
      name: document.getElementById('name').value,
      branch: document.getElementById('branch').value,
      cgpa: parseFloat(document.getElementById('cgpa').value || '0')
    };
    await fetchJson('/api/student/me', { method: 'PUT', body: JSON.stringify(updated) });
    alert('Profile updated');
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
      name: document.getElementById('name').value,
      description: document.getElementById('description').value,
      website: document.getElementById('website').value
    };
    await fetchJson('/api/company/me', { method: 'PUT', body: JSON.stringify(updated) });
    alert('Profile updated');
  });
}

window.addEventListener('DOMContentLoaded', () => {
  if (window.location.pathname.endsWith('/student.html')) initStudentPage();
  if (window.location.pathname.endsWith('/company.html')) initCompanyPage();
  if (window.location.pathname.endsWith('/admin.html')) initAdminPage();
  if (window.location.pathname.endsWith('/student-profile.html')) initStudentProfilePage();
  if (window.location.pathname.endsWith('/company-profile.html')) initCompanyProfilePage();
});
