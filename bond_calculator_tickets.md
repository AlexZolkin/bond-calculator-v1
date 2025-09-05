# 📋 Bond Calculator Service – Development Tickets (Based on Original Spec)

## 🏗️ API & Data Structures
### Ticket 1: Define API Request Schema - DONE
- **Description**: Implement request validation structure with required/optional fields (`initial`, `monthly`, `basePrice`, `coupon`, etc.).  
- **Acceptance Criteria**:  
  - API accepts JSON payload matching documented schema.  
  - Defaults (`initial=0`, `monthly=0`, `start=today`) are applied correctly.  
  - Missing required fields trigger validation errors.  
- **Result**
  - added Request dto with validation and comprehensive test suite for it 

### Ticket 2: Define API Response Schema
- **Description**: Structure API response with `bondActions`, `totalCapital`, `totalDividendsPaid`, `totalInvested`, `initialRequest`.  
- **Acceptance Criteria**:  
  - All required fields are returned.  
  - Monetary values have `.01` precision.  
  - Dates are formatted as `DD/MM/YYYY`.  

### Ticket 3: Implement Bond Action Model
- **Description**: Create internal model for bond actions (`date`, `actionType`, `currentBonds`, `currentBalance`, `actionAmount`).  
- **Acceptance Criteria**:  
  - Supports `MONTH_TICK`, `DIVIDEND_PAYMENT`, `BOND_PURCHASE`, `INITIAL_STATE`.  
  - All fields populated per action.  

---

## ✅ Validation & Error Handling
### Ticket 4: Implement Investment Validation Rules
- **Description**: Ensure at least one of `initial` or `monthly` is provided.  
- **Acceptance Criteria**:  
  - If both are `0`, API returns error message.  
  - Error messages are descriptive and returned as an array if multiple validation issues exist.  

### Ticket 5: Validate Monetary Precision
- **Description**: Require `.01` precision for all monetary values.  
- **Acceptance Criteria**:  
  - Input with incorrect precision is rejected.  
  - Error messages identify the invalid fields.  

### Ticket 6: Validate Date Format
- **Description**: Require dates in `DD/MM/YYYY` format.  
- **Acceptance Criteria**:  
  - Invalid or mismatched formats return error messages.  
  - Multiple invalid dates return all errors in one response.  

---

## 🔄 Bond Action Logic
### Ticket 7: Implement Initial Investment Action
- **Description**: Generate `INITIAL_STATE` bond action at `start` date.  
- **Acceptance Criteria**:  
  - If `initial > 0`, `currentBalance` increases by `initial`.  
  - If `initial = 0`, action still recorded with zero values.  

### Ticket 8: Implement Monthly Investment Action
- **Description**: Add recurring monthly investment actions.  
- **Acceptance Criteria**:  
  - Runs once per month from `start`.  
  - Always occurs before bond purchase in that month.  
  - Updates `currentBalance` correctly.  

### Ticket 9: Implement Dividend Payment Action
- **Description**: Add dividend (coupon) payment logic.  
- **Acceptance Criteria**:  
  - First coupon at `interval` months after `start`.  
  - Repeats until `couponQt` is reached.  
  - Always occurs before bond purchases.  

### Ticket 10: Implement Bond Purchase Action
- **Description**: Add bond purchase logic when `currentBalance` ≥ bond price.  
- **Acceptance Criteria**:  
  - At most one purchase per month.  
  - Occurs after dividends and monthly investment.  
  - Updates `currentBonds` and `currentBalance`.  

---

## 🔄 Main Loop & Flow Control
### Ticket 11: Implement Main Loop Ordering
- **Description**: Ensure correct order of actions based on relation between `start` date and coupon schedule.  
- **Acceptance Criteria**:  
  - If `start` day ≤ coupon date → `INITIAL_STATE → MONTH_TICK → DIVIDEND_PAYMENT → BOND_PURCHASE`.  
  - If `start` day > coupon date → `INITIAL_STATE → DIVIDEND_PAYMENT → MONTH_TICK → BOND_PURCHASE`.  

---

## 💰 Price & Totals
### Ticket 12: Implement Bond Price Adjustment
- **Description**: Adjust bond price daily based on coupon accrual.  
- **Acceptance Criteria**:  
  - Price formula:  
    ```
    price = basePrice + coupon * (daysFromLastCoupon / daysBetweenCoupons)
    ```  
  - On coupon date, price = `basePrice`.  
  - Max price < `basePrice + coupon`.  

### Ticket 13: Implement Totals Calculation
- **Description**: Calculate totals at end of simulation.  
- **Acceptance Criteria**:  
  - `totalCapital` = `currentBalance + currentBonds × basePrice`.  
  - `totalDividendsPaid` = sum of all dividend payments.  
  - `totalInvested` = sum of `initial + all monthly`.  
