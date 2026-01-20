# 🎟️ RevTicket Microservices

A comprehensive ticket booking platform built with microservices architecture using Spring Boot and Angular.

## 🏗️ Architecture

### Backend Services (Spring Boot + Java 17)
- **API Gateway** (Port 8080) - Single entry point with routing
- **Auth Service** (Port 8086) - JWT authentication & authorization  
- **User Service** (Port 8081) - User management
- **Event Service** (Port 8082) - Events, venues, shows
- **Booking Service** (Port 8083) - Bookings & seat management
- **Payment Service** (Port 8084) - Payment processing
- **Notification Service** (Port 8085) - User notifications
- **Review Service** (Port 8087) - Reviews & ratings

### Frontend (Angular 18)
- Modern Angular application with Material Design
- Responsive UI for all devices
- QR code ticket generation

## 🚀 Quick Start

### Using Docker (Recommended)
```bash
cd microservices-backend
docker-compose up --build
```

### Access Points
- **Frontend**: http://localhost:4200
- **API Gateway**: http://localhost:8090
- **Consul UI**: http://localhost:8500

## 🎭 Features

### Public Features
- Browse events by categories (Movies, Concerts, Sports, Comedy)
- Search and filter events
- View event details and show timings

### User Features  
- User registration/login with JWT
- Interactive seat selection
- Booking management and history
- Digital tickets with QR codes
- Profile management

### Admin Features
- Event management (CRUD)
- Venue and show management
- User management
- Analytics dashboard

## 🛠️ Technology Stack

**Backend:**
- Spring Boot 3.2.0, Java 17
- MySQL 8.0 & MongoDB 7.0
- Spring Cloud Gateway
- Consul for service discovery
- Docker containerization

**Frontend:**
- Angular 18 with TypeScript
- Angular Material UI
- RxJS for reactive programming

## 📦 Project Structure

```
RevTicket-MS/
├── microservices-backend/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── user-service/
│   ├── event-service/
│   ├── booking-service/
│   ├── payment-service/
│   ├── notification-service/
│   ├── review-service/
│   └── docker-compose.yml
├── monolithic-frontend/
├── docs/
└── mysql-init/
```

## 🔧 Development Setup

### Prerequisites
- Java 17+
- Maven 3.6+
- Node.js 18+
- Docker & Docker Compose

### Local Development
1. Start databases (MySQL, MongoDB)
2. Start Consul
3. Run each service individually
4. Start Angular frontend

## 🐳 Docker Services

The docker-compose.yml includes:
- MySQL (Port 3307)
- MongoDB (Port 27018)  
- Consul (Port 8500)
- All microservices
- Angular frontend (Port 4200)

## 📊 Database Schema

Each service has its own database:
- **user_db**: User profiles and authentication
- **event_db**: Events, venues, shows
- **booking_db**: Bookings and seat management
- **payment_db**: Payment transactions
- **notification_db**: Notifications (MongoDB)
- **review_db**: Reviews and ratings (MongoDB)

## 🔐 Security

- JWT-based authentication
- Role-based access control (USER/ADMIN)
- API Gateway routing with security
- CORS configuration

## 🚦 API Endpoints

All requests go through API Gateway at `http://localhost:8090`

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration

### Events  
- `GET /api/events` - Get all events
- `GET /api/events/{id}` - Get event by ID
- `POST /api/events` - Create event (Admin)

### Bookings
- `POST /api/bookings` - Create booking
- `GET /api/bookings/user/{userId}` - Get user bookings

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License.

---

**Built with ❤️ using Spring Boot Microservices and Angular**