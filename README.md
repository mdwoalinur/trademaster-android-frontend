# TradeMaster Mobile

TradeMaster Mobile is the Android client foundation for the existing TradeMaster Inventory Management System. This project is intentionally limited to a clean, buildable Android starter app; business logic stays in the Spring Boot backend.

## Technology Stack

- Java
- XML layouts
- AndroidX
- AppCompat
- Material Components
- ConstraintLayout
- Volley
- SwipeRefreshLayout
- Glide
- View Binding
- Gradle with Android Gradle Plugin 9.2.1
- Compile SDK 35 and target SDK 35
- Java 17 source compatibility

## Package Structure

```text
com.trademaster.mobile
├── adapter
├── constants
├── controller
├── database
├── model
├── network
├── receiver
├── service
├── session
└── util
```

## Backend Access During Development

Android Emulator requests to the Spring Boot backend should use:

```text
http://10.0.2.2:8080/api/
```

Physical Android devices should use the computer's local IPv4 address, for example:

```text
http://192.168.0.100:8080/api/
```

The phone and computer must be connected to the same network, and the backend must be reachable through the computer firewall.

## Permissions

`INTERNET` is required for future backend API calls. `ACCESS_NETWORK_STATE` is used to safely check whether a network connection is available before making requests.

## Cleartext HTTP Warning

The project allows HTTP only for documented local development hosts. Production builds must use HTTPS and must not rely on cleartext backend traffic.

## Backend Responsibility

Business rules, database access, authentication, authorization, approvals, and integrations remain in the Spring Boot backend. The Android app will consume backend APIs as a client.

## Future Implementation Order

1. Splash
2. Login and JWT
3. Dashboard
4. Products
5. Customers
6. Stock
7. Expenses
8. Payments and approvals
