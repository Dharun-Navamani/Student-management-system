# Deploy Placement Management System to Render

## Prerequisites
1. GitHub account (already done ✓)
2. Render account (free at https://render.com)
3. MySQL database (options below)

---

## Step 1: Set Up MySQL Database

Choose ONE of these options:

### Option A: Use Render's PostgreSQL (Easier, Free)
Skip this step and use PostgreSQL instead of MySQL - we can update the project later.

### Option B: Use a Free MySQL Host (JawsDB or PlanetScale)
**Recommended for MySQL:**
- Go to https://www.jawsdb.com or https://www.planetscale.com
- Create a free MySQL database
- Get connection string in format:
  ```
  jdbc:mysql://hostname:3306/dbname
  ```
- Save these credentials

### Option C: Self-hosted MySQL (Advanced)
- Use AWS RDS, DigitalOcean, or other cloud providers
- Ensure it's publicly accessible

---

## Step 2: Deploy on Render

### A. Connect GitHub Repository
1. Go to https://dashboard.render.com
2. Click **"New +"** → Select **"Web Service"**
3. Select **"Build and deploy from a Git repository"**
4. Click **"Connect account"** and authorize GitHub
5. Select repository: `Student-management-system`
6. Click **"Connect"**

### B. Configure Service
Fill in these fields:

| Field | Value |
|-------|-------|
| **Name** | `placement-management` |
| **Runtime** | `Java` |
| **Build Command** | `mvn clean package -DskipTests` |
| **Start Command** | `java -Dserver.port=$PORT -jar target/placement-management-1.0.0.jar` |
| **Plan** | `Free` or `Starter` |

### C. Add Environment Variables
Click **"Advanced"** → **"Add Environment Variable"**

Add these variables:

```
DATABASE_URL = jdbc:mysql://your-host:3306/your_db
DB_USERNAME = your_username
DB_PASSWORD = your_password
SHOW_SQL = false
```

**Replace with your actual MySQL credentials from Step 1.**

### D. Deploy
1. Click **"Create Web Service"**
2. Render will automatically build and deploy
3. Watch the deployment logs (should take 2-5 minutes)
4. Once deployed, you'll get a URL like: `https://placement-management-xxxxx.onrender.com`

---

## Step 3: Test Your Deployment

After deployment completes, test these endpoints:

```bash
# Test backend is running
curl https://placement-management-xxxxx.onrender.com/

# Test login endpoint
curl -X POST https://placement-management-xxxxx.onrender.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin123"}'
```

---

## Step 4: Deploy Frontend (Optional)

If you want to deploy the HTML/JS frontend to Vercel:

1. Extract frontend files from `src/main/resources/static/` to a new folder
2. Deploy to Vercel as a static site
3. Update the frontend to call your Render API: `https://placement-management-xxxxx.onrender.com/api/...`

---

## Common Issues & Fixes

### ❌ "Build failed - Maven not found"
**Solution:** Render automatically installs Maven for Java projects. If it fails:
- Check `pom.xml` syntax
- Verify Java version in `pom.xml` matches Render's Java 21

### ❌ "Connection refused - Database error"
**Solution:** 
- Verify DATABASE_URL format is correct
- Ensure MySQL database is publicly accessible
- Check DB_USERNAME and DB_PASSWORD are correct
- Wait 2-3 minutes after creating database

### ❌ "Application crashes on startup"
**Solution:**
- Check logs in Render dashboard (Logs tab)
- Verify environment variables are set correctly
- Ensure database schema exists

### ⚠️ "App goes to sleep after 15 minutes"
This is normal on free tier. Upgrade to Starter plan for continuous running.

---

## Monitoring & Logs

1. Go to your Render service dashboard
2. Click **"Logs"** tab to see real-time application logs
3. Check for errors and database connectivity issues
4. Scale resources if needed

---

## Update Your GitHub README

Add this to your README.md:

```markdown
## Deployment

**Live Demo:** https://placement-management-xxxxx.onrender.com

### Backend: Render
- Java 21 + Spring Boot 3.2
- MySQL Database

### Frontend: Static Pages
- Bootstrap 5
- Vanilla JavaScript

### To Deploy:
1. Push code to GitHub
2. Render auto-deploys on push to main branch
```

---

## Getting Help

- Render Docs: https://render.com/docs
- Spring Boot on Render: https://render.com/docs/deploy-spring
- MySQL Connection Issues: Check Render logs and database connection string format

**Status:** Ready to deploy! 🚀
