# AutoJob - Autonomous Job Application System

## Overview

AutoJob is an autonomous job application system that leverages AI and automation to streamline the job search process. It includes an Android app and a backend service that work together to:

1. Parse resumes and extract skills
2. Search for job postings across multiple platforms
3. Match candidates to relevant jobs based on skills
4. Automatically apply to matching jobs
5. Track applications and update resumes

## Features

### AI-Powered Resume Parsing
- Extract structured information from resumes
- Identify skills, experience, and education
- Match resume content to job requirements

### Job Search and Matching
- Search across popular job platforms
- AI-driven matching algorithms
- Personalized job recommendations

### Autonomous Application
- Auto-apply to matched jobs
- Track application status
- Automated resume updates

### Subscription Management
- Free and premium subscription plans
- Stripe integration for payments
- Recurring billing support

### Real-Time Analytics
- Application tracking
- Job search performance metrics
- Resume optimization suggestions

## Tech Stack

### Backend
- Node.js with Express
- MongoDB for data storage
- JWT for authentication
- Stripe API for payments
- AI resume parsing and matching

### Android App
- Kotlin with Jetpack Compose
- Material Design 3
- Hilt for dependency injection
- Retrofit for API communication
- Room for local data storage

## Architecture

The system follows a microservices architecture with:

1. **Android App**: User interface for resume upload, job search, and management
2. **Backend API**: Handles user authentication, resume parsing, and job matching
3. **AI Services**: Resume parsing and job matching algorithms
4. **Job Search Module**: Scraping and indexing job postings
5. **Payment System**: Stripe integration for subscription management
6. **Database**: MongoDB for storing user data, resumes, and job information

## Installation

### Backend Setup
1. Install Node.js and MongoDB
2. Clone the repository
3. Navigate to the `backend` directory
4. Install dependencies: `npm install`
5. Create a `.env` file with the necessary configuration
6. Start the server: `npm run dev`

### Android App Setup
1. Install Android Studio
2. Open the project
3. Sync the project with Gradle
4. Configure the backend API endpoint
5. Run the app on an emulator or device

## Usage

1. **Register/Login**: Create an account or log in
2. **Upload Resume**: Submit your resume for parsing
3. **Review Skills**: Verify extracted skills and experience
4. **Search Jobs**: Find relevant jobs based on your profile
5. **Auto-Apply**: Enable automatic job applications
6. **Track Progress**: Monitor your application status

## API Endpoints

### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `GET /auth/me` - Get user profile
- `PUT /auth/me` - Update user profile

### Resumes
- `POST /resumes` - Upload resume
- `GET /resumes` - Get user resumes
- `GET /resumes/:id` - Get resume details
- `PUT /resumes/:id` - Update resume
- `DELETE /resumes/:id` - Delete resume

### Jobs
- `GET /jobs` - Search jobs
- `GET /jobs/:id` - Get job details
- `POST /jobs/apply` - Apply to job

### Subscriptions
- `GET /subscriptions` - Get plans
- `POST /subscriptions/checkout` - Create checkout session

## Development

### Backend Development
- Run server: `npm run dev`
- Run tests: `npm run test`
- Build for production: `npm run build`

### Android Development
- Use Android Studio's built-in tools for debugging
- Run tests from the test directory

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests
5. Submit a pull request

## License

MIT License

## Contact

For support or questions, please contact the development team.