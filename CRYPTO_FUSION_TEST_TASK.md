# CryptoFusion Platform - Developer Test Task

## Overview
You will be working with the **existing CryptoFusion codebase** to add new features, improve existing functionality, and fix issues. This task evaluates your ability to understand existing code, work with Spring Boot, JPA, and React, and implement features following the project's architecture.

**Time Limit:** 4-6 hours  
**Primary Focus:** Backend API Development (Spring Boot)  
**Secondary Focus:** Frontend Integration (React)  
**Tech Stack:** Spring Boot 3.x, Java 17+, JPA/Hibernate, React, Redux

---

## Task Requirements

### Task 1: Enhance Wallet Deposit Functionality (Backend + Frontend)

#### Current Issue
The `WalletController` has a deposit endpoint (`PUT /api/wallet/deposit/amount/{amount}`) that directly adds money without proper validation and transaction logging.

#### Your Tasks:

**Backend:**
1. **Improve the deposit endpoint** (`PUT /api/wallet/deposit/amount/{amount}`):
   - Add proper **input validation** (amount must be > 0)
   - Ensure the amount is passed as **BigDecimal** (not Long) for precision
   - Create a **WalletTransaction** record for every deposit
   - Add proper **error handling** (insufficient balance checks, validation errors)
   - Return a proper response DTO instead of exposing the entity directly

2. **Create a new endpoint** `POST /api/wallet/deposit`:
   - Accept request body: `{ amount: BigDecimal, description?: String }`
   - Validate amount > 0
   - Create wallet transaction with type `DEPOSIT`
   - Update wallet balance
   - Return updated wallet with transaction details

3. **Add validation and error handling**:
   - Use Bean Validation (`@Valid`, `@NotNull`, `@Min`)
   - Create custom exceptions if needed
   - Return proper HTTP status codes (400 for validation errors, 500 for server errors)

**Frontend:**
1. **Update the Wallet deposit form** (if exists) or create a new one:
   - Add input field for amount (with validation)
   - Add optional description field
   - Show loading state during API call
   - Display success/error messages
   - Refresh wallet balance after successful deposit

2. **Display transaction history**:
   - Show list of wallet transactions (deposits, withdrawals, transfers)
   - Filter by transaction type (optional)
   - Show transaction date, amount, and description

---

### Task 2: Add Order Cancellation Feature

#### Current Issue
The `Order` entity has a `CANCELLED` status, but there's no endpoint to cancel orders. Orders can only be created and retrieved.

#### Your Tasks:

**Backend:**
1. **Add cancel order endpoint** `PUT /api/orders/{orderId}/cancel`:
   - Headers: `Authorization: Bearer {jwt}`
   - **Business Logic:**
     - Only allow cancellation if order status is `PENDING`
     - Verify the order belongs to the authenticated user
     - If it's a BUY order that was already paid: refund the amount to wallet
     - Update order status to `CANCELLED`
     - Create a wallet transaction record for refund (if applicable)
   - Return updated order
   - Error: 400 if order cannot be cancelled, 404 if not found, 403 if not authorized

2. **Update OrderService**:
   - Add `cancelOrder(Long orderId, User user)` method
   - Implement the cancellation logic with proper wallet refund handling

**Frontend:**
1. **Add cancel button** to order list/details:
   - Show cancel button only for orders with `PENDING` status
   - Add confirmation dialog before cancelling
   - Call the cancel API endpoint
   - Show success/error messages
   - Refresh order list after cancellation

---

### Task 3: Improve Order Filtering and Search

#### Current Issue
The `GET /api/orders` endpoint has basic filtering but could be enhanced.

#### Your Tasks:

**Backend:**
1. **Enhance `GET /api/orders` endpoint**:
   - Add query parameters:
     - `orderType` - Filter by BUY/SELL (already exists, keep it)
     - `status` - Filter by PENDING/COMPLETED/CANCELLED (new)
     - `coinSymbol` - Filter by coin symbol (already exists, keep it)
     - `startDate` - Filter orders from this date (new)
     - `endDate` - Filter orders to this date (new)
     - `sortBy` - Sort by createdAt, price, totalAmount (new)
     - `sortOrder` - ASC or DESC (new)
     - `page` - Page number for pagination (new)
     - `size` - Page size (new, default: 10)
   - Return paginated response with total count

2. **Update OrderService**:
   - Add method to handle all filter parameters
   - Use Spring Data JPA `Specification` or `QueryDSL` for dynamic queries
   - Implement pagination using `Pageable`

**Frontend:**
1. **Enhance order list page**:
   - Add filter dropdowns for status, orderType
   - Add date range picker for startDate/endDate
   - Add sort dropdown (sortBy and sortOrder)
   - Display orders in a table with pagination
   - Show loading state while fetching
   - Handle empty states (no orders found)

---

### Task 4: Add Input Validation and Error Handling

#### Current Issue
Many endpoints lack proper validation and consistent error responses.

#### Your Tasks:

**Backend:**
1. **Create Request DTOs** for endpoints that currently accept entities directly:
   - `DepositRequest` - for wallet deposit
   - `TransferRequest` - for wallet transfer
   - `CreateOrderRequest` - (may already exist, review and improve)

2. **Add Bean Validation**:
   - Use `@Valid` in controller methods
   - Add validation annotations (`@NotNull`, `@Min`, `@Size`, `@Email`, etc.)
   - Create custom validators if needed

3. **Improve Error Handling**:
   - Create consistent error response format: `{ message, status, timestamp, errors? }`
   - Use `@ControllerAdvice` for global exception handling
   - Handle validation errors, not found errors, unauthorized errors
   - Return proper HTTP status codes

4. **Review and fix** existing endpoints:
   - `POST /api/orders/pay` - Add validation for CreateOrderRequest
   - `PUT /api/wallet/{walletId}/transfer` - Add validation for transfer amount
   - Any other endpoints that need improvement

---

### Task 5: Frontend - Improve User Experience

#### Your Tasks:

1. **Add loading states**:
   - Show spinners/loading indicators for all API calls
   - Disable buttons during API calls to prevent duplicate requests

2. **Add error handling**:
   - Display user-friendly error messages from API responses
   - Handle network errors gracefully
   - Show toast notifications for success/error actions

3. **Improve form validation**:
   - Add client-side validation for all forms
   - Show inline error messages
   - Disable submit buttons until form is valid

4. **Add confirmation dialogs**:
   - For critical actions (cancel order, transfer money, etc.)
   - Use a modal/dialog component

---

## Technical Requirements

### Backend
- ✅ Follow existing code structure and patterns
- ✅ Use existing entities, repositories, and services
- ✅ Add new DTOs in the `request` and `response` packages
- ✅ Add new exceptions in the `exception` package
- ✅ Use Spring Data JPA for database operations
- ✅ Implement proper transaction management (`@Transactional`)
- ✅ Use BigDecimal for all monetary calculations
- ✅ Add logging for important operations
- ✅ Maintain existing security configuration (JWT authentication)

### Frontend
- ✅ Follow existing component structure
- ✅ Use existing Redux actions/reducers if applicable
- ✅ Use existing API service patterns
- ✅ Maintain existing styling (Tailwind CSS)
- ✅ Use existing UI components from `components/ui`
- ✅ Ensure responsive design

---

## Code Quality Standards

1. **Follow existing patterns**:
   - Study how existing controllers, services, and repositories are structured
   - Maintain naming conventions
   - Use the same annotation patterns

2. **Error Handling**:
   - Don't expose internal errors to users
   - Log errors properly
   - Return meaningful error messages

3. **Validation**:
   - Validate all user inputs
   - Use both client-side and server-side validation
   - Show clear validation error messages

4. **Security**:
   - Ensure all protected endpoints require JWT
   - Verify user ownership before operations (e.g., cancel order)
   - Never trust client-side data

5. **Documentation**:
   - Add JavaDoc comments for new methods
   - Update README if needed
   - Document any assumptions or design decisions

---

## Submission Guidelines

### 1. Code Changes
- Make your changes in the existing codebase
- **DO NOT** create a separate project
- Commit your changes with clear commit messages
- If using Git, create a feature branch: `feature/test-task-improvements`

### 2. Testing
- Ensure the application compiles and runs
- Test all new endpoints using Postman or the frontend
- Verify existing functionality still works (no breaking changes)

### 3. Documentation
- Update or create a `TEST_TASK_CHANGES.md` file documenting:
  - What you implemented
  - New endpoints added
  - Changes made to existing endpoints
  - Any assumptions or design decisions
  - How to test the new features

### 4. Deliverables
- **Modified codebase** (GitHub repository or zip file)
- **TEST_TASK_CHANGES.md** - Documentation of changes
- **Screenshots or video** demonstrating the new features
- **Postman collection** (optional) - For testing new endpoints

---

## Evaluation Criteria

### Backend (70%)
- ✅ **Feature Implementation** - Correct implementation of all required features (30%)
- ✅ **Code Quality** - Following existing patterns, clean code, proper structure (15%)
- ✅ **Error Handling** - Proper validation, exception handling, error responses (15%)
- ✅ **Business Logic** - Correct wallet operations, order cancellation logic (10%)

### Frontend (30%)
- ✅ **UI Implementation** - Forms, lists, filters working correctly (15%)
- ✅ **User Experience** - Loading states, error messages, confirmations (10%)
- ✅ **Code Quality** - Following existing patterns, clean code (5%)

---

## Getting Started

1. **Study the codebase**:
   - Review existing controllers, services, and models
   - Understand the authentication flow (JWT)
   - Check existing API endpoints and their patterns

2. **Set up the project**:
   - Configure database in `application.properties`
   - Run the backend: `mvn spring-boot:run`
   - Run the frontend: `npm install && npm run dev`

3. **Start implementing**:
   - Begin with Task 1 (Wallet Deposit) as it's foundational
   - Then move to Task 2 (Order Cancellation)
   - Continue with remaining tasks based on priority

4. **Test as you go**:
   - Test each feature after implementation
   - Use Postman or frontend to verify endpoints
   - Fix any issues before moving to the next task

---

## Important Notes

1. **Don't break existing functionality** - Ensure existing features still work
2. **Follow existing patterns** - Maintain code consistency
3. **Focus on quality** - Better to implement fewer features well than many features poorly
4. **Ask questions** - If something is unclear about the existing codebase, make reasonable assumptions and document them
5. **Time management** - Prioritize core features (Tasks 1-3) over enhancements (Tasks 4-5)

---

## Questions to Consider

- How does the current authentication work?
- What is the structure of WalletTransaction?
- How are orders currently processed?
- What DTOs already exist?
- How is error handling currently implemented?

Study the codebase to answer these questions before starting implementation.

---

**Good luck! 🚀**

*This task evaluates your ability to work with existing codebases, understand architecture, and implement features following established patterns.*
