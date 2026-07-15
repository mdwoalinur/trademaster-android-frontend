# TradeMaster Android Frontend

Native Android frontend for the **TradeMaster Inventory and Stock Management System**, developed with Java and XML.

<p>
  <img src="https://img.shields.io/badge/Java-17-orange?style=flat-square" alt="Java 17">
  <img src="https://img.shields.io/badge/Android-Native-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/XML-Layouts-FF6600?style=flat-square" alt="XML Layouts">
  <img src="https://img.shields.io/badge/Backend-Spring%20Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot">
</p>

## Overview

TradeMaster Android Frontend is the native Android client for the TradeMaster Inventory and Stock Management System.

The application communicates with a secured Spring Boot REST API backend and provides mobile access to authentication, products, customers, sales, and business data.

Core business rules, database operations, authorization, payment processing, and other sensitive operations remain controlled by the backend.

## Related Repository

- Spring Boot Backend: https://github.com/mdwoalinur/trademaster-android-backend

## Main Features

- Splash screen
- Secure login with JWT authentication
- Persistent login session
- User profile retrieval
- Logout support
- Dashboard with quick actions
- Product listing
- Product search
- Product details
- Product image loading
- Customer listing
- Customer search
- Customer details
- Customer image loading
- Sales listing
- Sales search
- Sales details
- REST API integration
- Authenticated API requests
- Network connectivity handling
- Backend-driven business logic
- Responsive Android layouts

## Technology Stack

- Java 17
- XML Layouts
- AndroidX
- AppCompat
- Material Components
- ConstraintLayout
- Volley
- Glide
- SwipeRefreshLayout
- View Binding
- Gradle
- Android Gradle Plugin 9.2.1
- Compile SDK 35
- Target SDK 35
- Minimum SDK 26
- REST API
- JWT Authentication

## Requirements

- Android Studio
- Java 17
- Android SDK
- Gradle
- Running TradeMaster Spring Boot backend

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
