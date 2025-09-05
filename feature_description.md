# Bond Calculator Service

## General Description
The service provides a **REST API** that performs simulations for compound bond investment calculations.  
It supports parameters such as:

- Initial investment
- Monthly investment
- Bond coupon
- Frequency of payments
- Number of payments
- Bond issue date
- Investment start date

---

## Data Structures

### API Request Structure
```json
{
  "initial": "Initial investment, optional. Defaults to 0 if 'monthly' is present, otherwise required.",
  "monthly": "Monthly investment, optional. Defaults to 0 if 'initial' is present, otherwise required.",
  "basePrice": "Bond base price, required.",
  "coupon": "Bond coupon payment amount, required.",
  "issued": "Date of bond issuance, required.",
  "interval": "Whole number of months between coupons, required.",
  "couponQt": "Total quantity of coupons, required.",
  "start": "Date of starting investment, optional. Defaults to current date."
}
```

### API Response Structure
```json
{
  "bondActions": "An array of bond actions in chronological order.",
  "totalCapital": "Total amount of money, including bonds and leftover balance.",
  "totalDividendsPaid": "Total amount of dividends paid during the course of investment.",
  "totalInvested": "Total amount of directly invested money.",
  "initialRequest": "Initial user request for future reference."
}
```

### Bond Action Structure
```json
{
  "date": "Date of the action.",
  "actionType": "Enum: [MONTH_TICK, DIVIDEND_PAYMENT, BOND_PURCHASE, INITIAL_STATE]",
  "currentBonds": "Number of bonds currently owned.",
  "currentBalance": "Current financial balance.",
  "actionAmount": "Financial amount of the action."
}
```

**Note**: All financial amounts are truncated to `.01` precision using **downward rounding**, to avoid calculation errors.

---

## Behavior Description

### Validation Rules
1. **Investment Requirement**: At least one of `initial` or `monthly` must be present.
    - Zero total investment is not allowed.
    - The user can choose an initial lump sum, a monthly contribution, or both.
2. **Monetary Format**: All monetary values must have **.01 precision**.
3. **Date Format**: Dates must follow **DD/MM/YYYY** format.

If validation fails:
- The user receives an API error with a descriptive message.
- If multiple validation failures occur, **all errors are returned at once**.

### Response Structuring
1. All monetary values must use `.01` precision.
2. All dates must be returned in **DD/MM/YYYY** format.

---

## Bond Action Logic
Each bond action represents one of four possible investment events:

1. **Initial Investment**
    - Always the first action.
    - `currentBonds` = 0, but `currentBalance` increases by `initial`.
    - The date is equal to `start`.
    - If `initial` = 0, this is still included but with all-zero values.
    - Purpose: Show the initial state before investment cycles begin.

2. **Monthly Investment**
    - Only occurs if `monthly` > 0.
    - Must always happen **before a bond purchase** in a given month.
    - If the date coincides with a dividend, the order may vary (before/after dividend).
    - Increases `currentBalance` by `monthly`.
    - Occurs **exactly once per month**, starting at `start` and repeating monthly.

3. **Dividend Payment (Coupon)**
    - Occurs on dates determined by `issued`, `interval`, and `couponQt`.
    - First coupon is `interval` months after `start`.
    - Repeats every `interval` months until `couponQt` is reached.
    - Always occurs **before bond purchases**.

4. **Bond Purchase**
    - Occurs if `currentBalance` is sufficient to buy at least one bond.
    - At most **once per month**, after all balance updates.
    - Takes place after both **monthly payments** and **dividends**.
    - Price of bonds is adjusted daily (see below).

---

## Main Loop

If the **day of `start` ≤ coupon date** (based on `issued`):
```
INITIAL_STATE → MONTH_TICK (optional) → DIVIDEND_PAYMENT (optional) → BOND_PURCHASE (optional) → MONTH_TICK (optional) → ...
```

If the **day of `start` > coupon date** (based on `issued`):
```
INITIAL_STATE → DIVIDEND_PAYMENT (optional) → MONTH_TICK (optional) → BOND_PURCHASE (optional) → DIVIDEND_PAYMENT (optional) → ...
```

---

## Price Adjustment
- **Minimum Price**: `basePrice`
- **Maximum Price**: Approaches `basePrice + coupon`, but never reaches it.
- **Daily Adjustment Formula**:
  ```
  price = basePrice + coupon * (daysFromLastCoupon / daysBetweenCoupons)
  ```
- On the day before a coupon, the price is highest, but still less than `basePrice + coupon`.
- If coupon date and bond purchase fall on the same day, the bond price equals `basePrice`.

---

## Totals Calculation
1. **Total Capital**
    - Final amount of money.
    - = `currentBalance` + (`currentBonds` × `basePrice`).
    - Represents the “bond ended, got back everything” scenario.

2. **Total Dividends Paid**
    - Sum of all coupon (dividend) payments.

3. **Total Invested**
    - Sum of `initial` + all `monthly` payments.  