# AutoJob Backend API

## Overview

Backend API for the AutoJob autonomous job application system. Provides endpoints for user management, resume upload and parsing, job search and matching, and subscription management.

## Tech Stack

- **Node.js** with Express.js
- **MongoDB** with Mongoose ORM
- **JWT** for authentication
- **Stripe** for payment processing
- **Multer** for file uploads
- **bcrypt** for password hashing

## Project Structure

```
backend/
├── src/
│   ├── server.js          # Server entry point
│   ├── models/            # Database schemas
│   │   ├── User.js
│   │   ├── Resume.js
│   │   └── Job.js
│   ├── routes/            # API routes
│   │   ├── auth.js
│   │   ├── resumes.js
│   │   ├── jobs.js
│   │   └── payments.js
│   ├── middleware/        # Middleware functions
│   │   └── auth.js
│   └── services/          # Business logic
│       ├── resumeParser.js
│       ├── jobMatcher.js
│       └── jobScraper.js
├── uploads/               # Resume storage
├── package.json
└── .env                   # Environment variables
```

## Installation

1. Install dependencies:
   ```bash
   npm install
   ```

2. Set up environment variables in `.env`:
   ```env
   PORT=5000
   MONGODB_URI=mongodb://localhost:27017/autojob
   JWT_SECRET=your_jwt_secret_key
   STRIPE_SECRET_KEY=your_stripe_secret_key
   STRIPE_WEBHOOK_SECRET=your_stripe_webhook_secret
   FRONTEND_URL=http://localhost:3000
   ```

3. Start the server:
   ```bash
   npm run dev
   ```

## API Endpoints

### Authentication

- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `GET /api/auth/profile` - Get user profile
- `PUT /api/auth/profile` - Update user profile

### Resumes

- `POST /api/resumes` - Upload and parse resume
- `GET /api/resumes` - Get user's resumes
- `GET /api/resumes/:id` - Get specific resume
- `PUT /api/resumes/:id/activate` - Set active resume
- `DELETE /api/resumes/:id` - Delete resume

### Jobs

- `GET /api/jobs/search` - Search and match jobs
- `GET /api/jobs` - Get all jobs
- `GET /api/jobs/:id` - Get specific job
- `POST /api/jobs/scrape` - Scrape job sites
- `POST /api/jobs/apply` - Apply to job

### Payments

- `POST /api/payments/create-checkout-session` - Create Stripe checkout session
- `POST /api/payments/webhook` - Stripe webhook
- `GET /api/payments/plans` - Get subscription plans
- `GET /api/payments/subscription` - Get user's subscription

## Database Models

### User
Stores user information, profile details, and subscription status.

### Resume
Stores uploaded resumes and parsed information including skills, experience, education, etc.

### Job
Stores job postings with details like title, company, requirements, skills, and application information.

## Services

### Resume Parser
Extracts structured information from uploaded resumes using regular expressions and natural language processing.

### Job Matcher
Matches user's resume skills with job requirements to find relevant positions.

### Job Scraper
Scrapes job postings from popular job sites (Indeed, LinkedIn, Glassdoor) and stores them in the database.

## Security

- JWT authentication
- Password hashing with bcrypt
- CORS configuration
- Input validation and sanitization
- File type validation
- Rate limiting

## Payment Integration

Uses Stripe API for subscription management. Supports monthly subscriptions with different plans (free, premium, enterprise).