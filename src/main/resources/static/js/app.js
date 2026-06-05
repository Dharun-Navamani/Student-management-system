const loginForm = document.getElementById('loginForm');
if (loginForm) loginForm.addEventListener('submit', async (e)=>{
  e.preventDefault();
  const email = document.getElementById('email').value;
  const password = document.getElementById('password').value;
  try{
    const res = await fetch('/api/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password})});
    const data = await res.json();
    if (data.token) {
      localStorage.setItem('jwt', data.token);
      if (data.role === 'STUDENT') window.location.href = '/student.html';
      else if (data.role === 'COMPANY') window.location.href = '/company.html';
      else if (data.role === 'ADMIN') window.location.href = '/admin.html';
      else alert('Logged in');
    } else alert('Login failed');
  }catch(err){ alert('Error'); }
});

// Registration links for demo show simple prompt
document.getElementById('toStudent')?.addEventListener('click', async ()=>{
  const email = prompt('email'); const pwd = prompt('password'); const name = prompt('name');
  if (!email) return;
  const res = await fetch('/api/auth/register/student',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password:pwd,name})});
  const d = await res.json(); if (d.token) { localStorage.setItem('jwt', d.token); window.location.href = '/student.html'; }
});

document.getElementById('toCompany')?.addEventListener('click', async ()=>{
  const email = prompt('email'); const pwd = prompt('password'); const name = prompt('company name');
  if (!email) return;
  const res = await fetch('/api/auth/register/company',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password:pwd,name})});
  const d = await res.json(); if (d.token) { localStorage.setItem('jwt', d.token); window.location.href = '/company.html'; }
});
