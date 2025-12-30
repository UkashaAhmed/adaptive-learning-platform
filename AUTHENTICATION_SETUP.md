# Authentication Setup

## Overview
The application now includes a complete user authentication system with JWT tokens, replacing the previous hardcoded user data.

## Features Added

### Backend (Java Spring Boot)
- **User Entity**: Database-backed user management
- **JWT Authentication**: Secure token-based authentication
- **Role-based Access Control**: PARENT, TEACHER, ADMIN roles
- **Authentication Endpoints**: Login and signup APIs
- **Database Migration**: Users table with proper indexing

### Frontend (React TypeScript)
- **Authentication Context**: Global auth state management
- **Login/Signup Forms**: Accessible, user-friendly forms
- **Protected Routes**: Automatic redirect to login when not authenticated
- **Child Profile Management**: Create and manage child profiles
- **Token Management**: Automatic token refresh and storage

## Quick Start

### 1. Start the Backend Services
```bash
# Start infrastructure
docker-compose up -d postgres mongodb redis influxdb kafka zookeeper

# Start user management service
cd user-management-service
mvn spring-boot:run
```

### 2. Start the Frontend
```bash
cd frontend
npm install
npm start
```

### 3. Create Your Account
1. Navigate to http://localhost:3000
2. Click "Sign up here" 
3. Fill in your details and select your role (Parent/Teacher)
4. Create child profiles for the learners you want to manage

## API Endpoints

### Authentication
- `POST /api/auth/signup` - Create new user account
- `POST /api/auth/login` - Login with email/password

### Child Management
- `GET /api/users/children` - Get child profiles for current user
- `POST /api/users/children` - Create new child profile
- `PUT /api/users/children/{id}` - Update child profile
- `DELETE /api/users/children/{id}` - Delete child profile

## Default Test Users
The system no longer uses hardcoded users. You must create accounts through the signup process.

## Security Features
- JWT tokens with configurable expiration
- Password encryption with BCrypt
- Role-based endpoint protection
- CORS configuration for frontend integration
- Automatic token validation and refresh

## Database Schema
- `users` table for authentication
- `child_profiles` table linked to users
- Proper foreign key relationships
- Indexed columns for performance

## Environment Variables
- `JWT_SECRET`: Secret key for JWT signing (default: "mySecretKey")
- `JWT_EXPIRATION`: Token expiration time in ms (default: 86400000 = 24 hours)

## Next Steps
1. The system is now ready for real user data
2. Child profiles can be created and managed through the UI
3. All learning data will be properly associated with authenticated users
4. The AI services will work with real user profiles instead of mock data