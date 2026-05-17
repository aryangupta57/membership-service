# Membership Service - Technical Design Document

---

## Table of Contents

1. [Overview](#overview)
2. [System Architecture](#system-architecture)
3. [Tech Stack](#tech-stack)
4. [Database Schema](#database-schema)
5. [Design Patterns](#design-patterns)
6. [Concurrency Handling](#concurrency-handling)
7. [Key Features](#key-features)
9. [API Reference](#api-reference)
9. [Running the Application](#running-the-application)
10. [Project Structure](#project-structure)

---

## Overview

A membership/subscription management service built with Spring Boot that supports:

- **Tiered Memberships**: Silver, Gold, Platinum
- **Flexible Pricing**: Multiple durations (1, 3, 6, 12 months)
- **Configurable Benefits**: Free delivery, cashback, discounts, etc.
- **Earned Upgrades**: Users can qualify for free tier upgrades based on behavior
- **Proration**: Automatic price calculation for mid-cycle changes

---

## System Architecture
<img width="1512" height="982" alt="1" src="https://github.com/user-attachments/assets/a4812feb-974f-457a-bfac-43944e1a48fc" />

---

## Tech Stack

| Component | Technology |
|-----------|------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.5 |
| **ORM** | Spring Data JPA + Hibernate |
| **Database** | H2 (dev) / MySQL (prod) |
| **Build Tool** | Maven |
| **Retry** | Spring Retry |
| **Validation** | Jakarta Validation |
| **JSON** | Jackson |

---

## Database Schema

### ER Diagram

<img width="971" height="684" alt="Screenshot 2026-05-17 at 2 54 18 PM" src="https://github.com/user-attachments/assets/6e0b2706-e2d3-4ceb-be3d-0f4f250301a9" />



### Table Details with Sample Data

#### 1. membership_tier

| tier_id | name | display_name | priority | is_active |
|---------|------|--------------|----------|-----------|
| 1 | SILVER | Silver Membership | 1 | true |
| 2 | GOLD | Gold Membership | 2 | true |
| 3 | PLATINUM | Platinum Membership | 3 | true |

> **Note**: Higher priority = better tier. Used for upgrade/downgrade validation.

---

#### 2. membership_duration

| duration_id | name | display_name | duration_days |
|-------------|------|--------------|---------------|
| 1 | MONTHLY | 1 Month | 30 |
| 2 | QUARTERLY | 3 Months | 90 |
| 3 | HALF_YEARLY | 6 Months | 180 |
| 4 | YEARLY | 12 Months | 365 |

---

#### 3. tier_pricing

| pricing_id | tier | duration | price | currency | discount_text |
|------------|------|----------|-------|----------|---------------|
| 1 | SILVER | MONTHLY | ₹99 | INR | - |
| 2 | SILVER | QUARTERLY | ₹249 | INR | Save ₹48 |
| 3 | SILVER | HALF_YEARLY | ₹449 | INR | Save ₹145 |
| 4 | SILVER | YEARLY | ₹799 | INR | Save ₹389 |
| 5 | GOLD | MONTHLY | ₹199 | INR | - |
| 6 | GOLD | QUARTERLY | ₹499 | INR | Save ₹98 |
| 7 | GOLD | HALF_YEARLY | ₹899 | INR | Save ₹295 |
| 8 | GOLD | YEARLY | ₹1499 | INR | Save ₹889 |
| 9 | PLATINUM | MONTHLY | ₹349 | INR | - |
| 10 | PLATINUM | QUARTERLY | ₹899 | INR | Save ₹148 |
| 11 | PLATINUM | HALF_YEARLY | ₹1599 | INR | Save ₹495 |
| 12 | PLATINUM | YEARLY | ₹2799 | INR | Save ₹1389 |

> **Key**: `UNIQUE(tier_id, duration_id)` - Each tier+duration combination has one price.

---

#### 4. benefit_type

| benefit_type_id | code | display_name | value_type |
|-----------------|------|--------------|------------|
| 1 | FREE_DELIVERY | Free Delivery | BOOLEAN |
| 2 | CASHBACK_PERCENT | Cashback | PERCENTAGE |
| 3 | EXTRA_DISCOUNT | Extra Discount | PERCENTAGE |
| 4 | EARLY_ACCESS | Early Sale Access | BOOLEAN |
| 5 | EXCLUSIVE_DEALS | Exclusive Deals | BOOLEAN |
| 6 | PRIORITY_SUPPORT | Priority Support | BOOLEAN |

> **Scalable**: Add new benefit types without code changes!

---

#### 5. tier_benefit

| id | tier | benefit | value | config |
|----|------|---------|-------|--------|
| 1 | SILVER | FREE_DELIVERY | true | `{"min_order_value": 199}` |
| 2 | SILVER | CASHBACK | 5% | `{"max_cap": 50}` |
| 3 | SILVER | EXCLUSIVE_DEALS | true | - |
| 4 | GOLD | FREE_DELIVERY | true | `{"min_order_value": 99}` |
| 5 | GOLD | CASHBACK | 10% | `{"max_cap": 150}` |
| 6 | GOLD | EXTRA_DISCOUNT | 5% | `{"categories": ["GROCERY"]}` |
| 7 | GOLD | EARLY_ACCESS | true | `{"hours_before": 12}` |
| 8 | PLATINUM | FREE_DELIVERY | true | `{"min_order_value": 0}` |
| 9 | PLATINUM | CASHBACK | 15% | `{"max_cap": 300}` |
| 10 | PLATINUM | EXTRA_DISCOUNT | 10% | `{"categories": ["ALL"]}` |
| 11 | PLATINUM | PRIORITY_SUPPORT | true | `{"response_hours": 1}` |

> **JSON config**: Flexible parameters without schema changes.

---

#### 6. qualification_rule_type

| rule_type_id | code | display_name | value_type | operators |
|--------------|------|--------------|------------|-----------|
| 1 | ORDER_COUNT | Order Count | NUMBER | GTE, LTE, EQ |
| 2 | ORDER_VALUE | Total Order Value | NUMBER | GTE, LTE, EQ |
| 3 | USER_COHORT | User Cohort | LIST | IN, NOT_IN |

> **Strategy Pattern**: Each rule type maps to a Strategy class.

---

#### 7. tier_qualification_rule

| id | tier | rule_type | operator | value | config |
|----|------|-----------|----------|-------|--------|
| 1 | GOLD | ORDER_COUNT | GTE | 10 | `{"period_days": 30}` |
| 2 | GOLD | ORDER_VALUE | GTE | 3000 | `{"period_days": 30}` |
| 3 | GOLD | USER_COHORT | IN | - | `{"cohorts": ["EARLY_ADOPTER"]}` |
| 4 | PLATINUM | ORDER_COUNT | GTE | 25 | `{"period_days": 30}` |
| 5 | PLATINUM | ORDER_VALUE | GTE | 8000 | `{"period_days": 30}` |
| 6 | PLATINUM | USER_COHORT | IN | - | `{"cohorts": ["VIP"]}` |

> **Logic**: `rule_combination = OR` means ANY rule match qualifies the user.

**Example**: User qualifies for GOLD if:
- 10+ orders in 30 days, OR
- ₹3000+ spend in 30 days, OR
- Belongs to EARLY_ADOPTER cohort

---

#### 8. app_user

| user_id | name | email | phone | cohort |
|---------|------|-------|-------|--------|
| 1 | Rahul Sharma | rahul@email.com | 9876543210 | REGULAR |
| 2 | Priya Patel | priya@email.com | 9876543211 | EARLY_ADOPTER |
| 3 | Amit Singh | amit@email.com | 9876543212 | VIP |

> **Cohort**: Enables targeted promotions and automatic tier qualification.

---

#### 9. user_subscription

| id | user | tier | pricing | status | start_date | expiry_date | auto_renew | source | version |
|----|------|------|---------|--------|------------|-------------|------------|--------|---------|
| 1 | 1 | GOLD | 6 | ACTIVE | 2026-05-01 | 2026-08-01 | true | PAID | 1 |
| 2 | 2 | PLATINUM | 10 | ACTIVE | 2026-04-15 | 2026-07-15 | true | EARNED | 2 |
| 3 | 3 | SILVER | 1 | CANCELLED | 2026-03-01 | 2026-04-01 | false | PAID | 3 |

> **@Version**: Optimistic locking for concurrent modifications.

---

#### 10. user_order_stats

| stats_id | user | period_start | period_end | order_count | total_order_value |
|----------|------|--------------|------------|-------------|-------------------|
| 1 | 1 | 2026-05-01 | 2026-05-31 | 12 | ₹4500 |
| 2 | 2 | 2026-05-01 | 2026-05-31 | 28 | ₹12000 |
| 3 | 3 | 2026-05-01 | 2026-05-31 | 5 | ₹1500 |

> **Purpose**: Aggregated stats for tier qualification evaluation.

---

#### 11. tier_eligibility

| id | user | tier | source | earned_at | expires_at | is_activated |
|----|------|------|--------|-----------|------------|--------------|
| 1 | 1 | GOLD | EARNED | 2026-05-15 | 2026-06-15 | false |
| 2 | 2 | PLATINUM | COHORT | 2026-04-10 | 2026-05-10 | true |

> **Flow**: User earns eligibility → Notification sent → User activates → Free upgrade!

---

#### 12. subscription_audit_log

| id | user | subscription | action | from_tier | to_tier | amount | type | idempotency_key |
|----|------|--------------|--------|-----------|---------|--------|------|-----------------|
| 1 | 1 | 1 | CREATED | - | GOLD | ₹499 | CHARGE | sub-abc-123 |
| 2 | 1 | 1 | TIER_UPGRADED | GOLD | PLATINUM | ₹150 | CHARGE | upg-def-456 |
| 3 | 3 | 3 | CANCELLED | SILVER | - | ₹33 | CREDIT | can-ghi-789 |

> **Idempotency**: `UNIQUE(idempotency_key)` prevents duplicate operations.


## Design Patterns

### 1. Strategy Pattern - Qualification Rules

**Problem**: Different qualification rules have different evaluation logic.

**Solution**: Each rule type has its own strategy class.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              STRATEGY PATTERN                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

                         ┌─────────────────────────────┐
                         │    <<interface>>            │
                         │  QualificationStrategy      │
                         ├─────────────────────────────┤
                         │ + evaluate(user, rule)      │
                         │ + getRuleTypeCode()         │
                         └─────────────────────────────┘
                                      △
                                      │
            ┌─────────────────────────┼─────────────────────────┐
            │                         │                         │
            ▼                         ▼                         ▼
┌───────────────────┐    ┌───────────────────┐    ┌───────────────────┐
│ OrderCountStrategy│    │OrderValueStrategy │    │  CohortStrategy   │
├───────────────────┤    ├───────────────────┤    ├───────────────────┤
│                   │    │                   │    │                   │
│ Code: ORDER_COUNT │    │ Code: ORDER_VALUE │    │ Code: USER_COHORT │
│                   │    │                   │    │                   │
│ Logic:            │    │ Logic:            │    │ Logic:            │
│ orders >= 10?     │    │ spend >= ₹3000?   │    │ cohort IN [VIP]?  │
│                   │    │                   │    │                   │
└───────────────────┘    └───────────────────┘    └───────────────────┘
```

**Interface**:
```java
public interface QualificationStrategy {
    boolean evaluate(AppUser user, TierQualificationRule rule);
    String getRuleTypeCode();
}
```

**Implementation**:
```java
@Component
public class OrderCountStrategy implements QualificationStrategy {
    
    @Override
    public boolean evaluate(AppUser user, TierQualificationRule rule) {
        int userOrders = getUserOrderCount(user);
        int required = Integer.parseInt(rule.getValue());
        return evaluateOperator(rule.getOperator(), userOrders, required);
    }
    
    @Override
    public String getRuleTypeCode() { 
        return "ORDER_COUNT"; 
    }
}
```

**Benefits**:
- Add new rule types without changing existing code
- Each strategy is independently testable
- Open/Closed Principle compliance

---

### 2. Factory Pattern - Strategy Resolution

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              FACTORY PATTERN                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

  ┌─────────────────────────────────────────────────────────────────────────────────┐
  │                      QualificationStrategyFactory                                │
  ├─────────────────────────────────────────────────────────────────────────────────┤
  │                                                                                  │
  │   StrategyMap:                                                                   │
  │   ┌──────────────────┬────────────────────────┐                                 │
  │   │      Key         │        Value           │                                 │
  │   ├──────────────────┼────────────────────────┤                                 │
  │   │  "ORDER_COUNT"   │  OrderCountStrategy    │                                 │
  │   │  "ORDER_VALUE"   │  OrderValueStrategy    │                                 │
  │   │  "USER_COHORT"   │  CohortStrategy        │                                 │
  │   └──────────────────┴────────────────────────┘                                 │
  │                                                                                  │
  │   + getStrategy(ruleTypeCode) : QualificationStrategy                           │
  │                                                                                  │
  └─────────────────────────────────────────────────────────────────────────────────┘
```

```java
@Component
public class QualificationStrategyFactory {
    
    private final Map<String, QualificationStrategy> strategyMap;
    
    // Spring auto-injects ALL QualificationStrategy beans
    public QualificationStrategyFactory(List<QualificationStrategy> strategies) {
        this.strategyMap = strategies.stream()
            .collect(Collectors.toMap(
                QualificationStrategy::getRuleTypeCode,
                Function.identity()
            ));
    }
    
    public QualificationStrategy getStrategy(String ruleTypeCode) {
        return strategyMap.get(ruleTypeCode);
    }
}
```

**Usage**:
```java
// In TierEvaluationService
for (TierQualificationRule rule : rules) {
    QualificationStrategy strategy = factory.getStrategy(rule.getRuleType().getCode());
    if (strategy.evaluate(user, rule)) {
        // User qualifies!
    }
}
```

---

### 3. Builder Pattern - Entity Construction

```java
UserSubscription subscription = UserSubscription.builder()
    .user(user)
    .tier(tier)
    .pricing(pricing)
    .status(SubscriptionStatus.ACTIVE)
    .startDate(LocalDate.now())
    .expiryDate(LocalDate.now().plusDays(90))
    .autoRenew(true)
    .upgradeSource(UpgradeSource.PAID)
    .build();
```

**Benefits**:
- Immutable-like construction
- Clear, readable code
- Optional fields handled gracefully

---

### 4. Repository Pattern - Data Access

```java
@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {
    
    Optional<UserSubscription> findByUserUserIdAndStatus(Long userId, SubscriptionStatus status);
    
    @Query("SELECT s FROM UserSubscription s WHERE s.expiryDate < :today AND s.status = :status")
    Slice<UserSubscription> findExpiredActiveSubscriptions(
        @Param("today") LocalDate today, 
        @Param("status") SubscriptionStatus status,
        Pageable pageable
    );
}
```

---

## Concurrency Handling

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           CONCURRENCY HANDLING                                       │
└─────────────────────────────────────────────────────────────────────────────────────┘

  ┌─────────────────────────────────────────────────────────────────────────────────┐
  │                     OPTIMISTIC LOCKING + RETRY FLOW                              │
  └─────────────────────────────────────────────────────────────────────────────────┘

     Client A                    Server                      Client B
        │                          │                            │
        │   PATCH /subscription    │                            │
        │ ─────────────────────▶   │                            │
        │                          │                            │
        │                          │   Read subscription        │
        │                          │   version = 1              │
        │                          │                            │
        │                          │                            │   PATCH /subscription
        │                          │   ◀───────────────────────────────────────────
        │                          │                            │
        │                          │   Read subscription        │
        │                          │   version = 1              │
        │                          │                            │
        │                          │                            │
        │   ◀──────────────────────│   Update successful        │
        │      version = 2         │   Client A: version 1→2    │
        │                          │                            │
        │                          │                            │
        │                          │   Update attempt           │
        │                          │   Client B: expects v1     │
        │                          │   but found v2!            │
        │                          │                            │
        │                          │      OptimisticLock        │
        │                          │      Exception             │
        │                          │                            │
        │                          │      @Retryable            │
        │                          │   Attempt 2 (100ms delay)  │
        │                          │                            │
        │                          │   Re-read: version = 2     │
        │                          │   Update: version 2→3      │
        │                          │      Success!              │
        │                          │                            │
        │                          │   ──────────────────────▶  │
        │                          │      Response              │
        │                          │                            │
```

### 1. Optimistic Locking with @Version

**Problem**: Two requests trying to modify the same subscription simultaneously.

**Solution**: JPA's `@Version` annotation.

```java
@Entity
public class UserSubscription {
    
    @Version
    @Column(name = "version")
    private Long version;  // Auto-incremented on each update
    
    // ... other fields
}
```

**How it works**:
```
Request A: Read subscription (version = 1)
Request B: Read subscription (version = 1)
Request A: Update → version becomes 2 (Valid)
Request B: Update → OptimisticLockingFailureException (Invalid) (expected version 1, found 2)
```

---

### 2. Retry Mechanism with @Retryable

**Problem**: Optimistic locking failures need graceful handling.

**Solution**: Spring Retry automatically retries failed operations.

```java
@Service
public class SubscriptionService {
    
    @Transactional
    @Retryable(
        retryFor = OptimisticLockingFailureException.class,
        maxAttempts = 3,
        backoff = @Backoff(delay = 100, multiplier = 2)
    )
    public SubscriptionResponse modifySubscription(Long userId, ModifySubscriptionRequest request) {
        // On conflict, automatically retries:
        // Attempt 1: immediate
        // Attempt 2: after 100ms
        // Attempt 3: after 200ms
    }
}
```

---

### 3. Idempotency Keys

**Problem**: Client retries (network issues) may cause duplicate operations.

**Solution**: Unique idempotency key per operation.

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              IDEMPOTENCY FLOW                                        │
└─────────────────────────────────────────────────────────────────────────────────────┘

     Client                         Server                        Database
        │                              │                              │
        │  POST /subscriptions         │                              │
        │  idempotency_key: "abc-123"  │                              │
        │  ───────────────────────▶    │                              │
        │                              │                              │
        │                              │  Check: key exists?          │
        │                              │  ─────────────────────────▶  │
        │                              │                              │
        │                              │  ◀─────────────────────────  │
        │                              │  No                          │
        │                              │                              │
        │                              │  Process subscription        │
        │                              │  Save with key "abc-123"     │
        │                              │  ─────────────────────────▶  │
        │                              │                              │
        │  ◀───────────────────────    │     Created                  │
        │  Response: subscription_id=1 │                              │
        │                              │                              │
        │                              │                              │
        │  (Network timeout - retry)   │                              │
        │                              │                              │
        │  POST /subscriptions         │                              │
        │  idempotency_key: "abc-123"  │  (Same key!)                 │
        │  ───────────────────────▶    │                              │
        │                              │                              │
        │                              │  Check: key exists?          │
        │                              │  ─────────────────────────▶  │
        │                              │                              │
        │                              │  ◀─────────────────────────  │
        │                              │  Yes! Return existing        │
        │                              │                              │
        │  ◀───────────────────────    │                              │
        │  Response: subscription_id=1 │  (Same response, no duplicate)
        │                              │                              │
```

```java
// Request
{
    "userId": 1,
    "tierId": 2,
    "durationId": 2,
    "idempotencyKey": "client-generated-uuid-123"
}

// Service
@Transactional
public SubscriptionResponse subscribe(SubscribeRequest request) {
    // Check if already processed
    if (request.getIdempotencyKey() != null) {
        Optional<SubscriptionAuditLog> existing = auditLogRepository
            .findByIdempotencyKey(request.getIdempotencyKey());
        if (existing.isPresent()) {
            // Return existing result instead of duplicate processing
            return mapToResponse(existing.get().getSubscription());
        }
    }
    
    // Process new subscription...
}
```

**Database constraint**:
```sql
idempotency_key VARCHAR(100) UNIQUE
```

---

### 4. Transaction Management

```java
@Transactional  // Entire method is atomic
public SubscriptionResponse handleUpgrade(UserSubscription subscription, ...) {
    // 1. Update subscription tier
    subscription.setTier(newTier);
    subscriptionRepository.save(subscription);
    
    // 2. Mark eligibility as used
    eligibility.setIsActivated(true);
    eligibilityRepository.save(eligibility);
    
    // 3. Create audit log
    auditLogRepository.save(auditLog);
    
    // All 3 operations succeed or all fail together
}
```

---

## Key Features

### 1. Flexible Tier Configuration

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│  Tiers are DATABASE-DRIVEN:                                                          │
│                                                                                      │
│  Add new tiers without code changes                                              │
│  Configure benefits per tier via tier_benefit                                    │
│  Set qualification rules via tier_qualification_rule                             │
│  Pricing is tier + duration combination                                          │
│  JSON config fields for flexible parameters                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘
```

### 2. Proration Calculator

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                           PRORATION CALCULATION                                      │
└─────────────────────────────────────────────────────────────────────────────────────┘

  UPGRADE SCENARIO:
  ─────────────────
  Current: SILVER @ ₹99/month
  New:     GOLD   @ ₹199/month
  
  Day 15 of 30-day cycle (15 days remaining)
  
  Calculation:
  ┌─────────────────────────────────────────┐
  │ Price difference: ₹199 - ₹99 = ₹100    │
  │ Daily rate: ₹100 / 30 = ₹3.33          │
  │ Prorated charge: ₹3.33 × 15 = ₹50      │
  └─────────────────────────────────────────┘
  
  User pays: ₹50 for immediate upgrade


  CANCELLATION SCENARIO:
  ──────────────────────
  Plan: GOLD @ ₹499/quarter (90 days)
  Cancel on day 30 (60 days remaining)
  
  Calculation:
  ┌─────────────────────────────────────────┐
  │ Daily rate: ₹499 / 90 = ₹5.54          │
  │ Refund: ₹5.54 × 60 = ₹332.67           │
  └─────────────────────────────────────────┘
  
  User gets: ₹332.67 credit
```

```java
@Component
public class ProrataCalculator {
    
    // Upgrade: User pays difference for remaining days
    public BigDecimal calculateProratedAmount(
        BigDecimal currentPrice,  // ₹99
        BigDecimal newPrice,      // ₹199  
        LocalDate switchDate,     // May 15
        LocalDate cycleEndDate,   // May 31
        int cycleTotalDays        // 30
    ) {
        long daysRemaining = ChronoUnit.DAYS.between(switchDate, cycleEndDate);
        BigDecimal priceDiff = newPrice.subtract(currentPrice);
        BigDecimal dailyRate = priceDiff.divide(BigDecimal.valueOf(cycleTotalDays), 4, HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(daysRemaining)).setScale(2, HALF_UP);
    }
    
    // Cancellation: User gets refund for unused days
    public BigDecimal calculateRefundAmount(
        BigDecimal paidPrice,
        LocalDate cancellationDate,
        LocalDate startDate,
        LocalDate expiryDate
    ) {
        long totalDays = ChronoUnit.DAYS.between(startDate, expiryDate);
        long usedDays = ChronoUnit.DAYS.between(startDate, cancellationDate);
        long remainingDays = totalDays - usedDays;
        BigDecimal dailyRate = paidPrice.divide(BigDecimal.valueOf(totalDays), 4, HALF_UP);
        return dailyRate.multiply(BigDecimal.valueOf(remainingDays)).setScale(2, HALF_UP);
    }
}
```

### 3. Scheduled Jobs

| Job | Schedule | Purpose |
|-----|----------|---------|
| `processExpiredSubscriptions` | Daily 00:01 | Mark expired subscriptions |
| `sendExpiryReminders` | Hourly | Send 7d, 3d, 1d reminders |
| `expireUnusedEligibilities` | Daily 00:30 | Cleanup unused earned upgrades |

```java
@Component
public class ExpiryScheduler {

    @Scheduled(cron = "0 1 0 * * *")  // 00:01 daily
    public void processExpiredSubscriptions() {
        // Batch process with pagination (100 at a time)
        Slice<UserSubscription> batch;
        do {
            batch = repository.findExpiredActiveSubscriptions(today, ACTIVE, pageRequest);
            batch.forEach(expiryService::expireSubscription);
        } while (batch.hasNext());
    }
    
    @Scheduled(cron = "0 0 * * * *")  // Every hour
    public void sendExpiryReminders() {
        // Send reminders for 7d, 3d, 1d before expiry
    }
}
```

### 4. Async Tier Evaluation

```java
@Async("tierEvaluationExecutor")  // Non-blocking
@Transactional
public void processOrderCompleted(OrderCompletedEvent event) {
    updateOrderStats(event);                    // Update aggregates
    evaluateTierEligibility(event.getUserId()); // Check qualification
}
```

### 5. Audit Trail

Every subscription change is logged:

```java
SubscriptionAuditLog.builder()
    .subscription(subscription)
    .userId(userId)
    .action(SubscriptionAction.TIER_UPGRADED)
    .fromTierId(1L)  // SILVER
    .toTierId(2L)    // GOLD
    .actionSource(ActionSource.USER_INITIATED)
    .proratedAmount(new BigDecimal("53.33"))
    .prorationType("CHARGE")
    .idempotencyKey("uuid-123")
    .performedBy("user-1")
    .build();
```

---

## API Reference

### Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/v1/plans` | List all tiers with pricing & benefits |
| `POST` | `/api/v1/subscriptions` | Subscribe to a plan |
| `GET` | `/api/v1/users/{id}/subscription` | Get current subscription |
| `PATCH` | `/api/v1/users/{id}/subscription` | Upgrade/Downgrade/Cancel |
| `GET` | `/api/v1/users/{id}/benefits` | Get applicable benefits |
| `GET` | `/api/v1/users/{id}/eligibility` | Check earned tier eligibility |
| `GET` | `/api/v1/users/{id}/subscription/history` | Get audit trail |
| `POST` | `/api/v1/events/order-completed` | Trigger tier evaluation |
| `GET` | `/actuator/health` | Health check |

### Request/Response Examples

#### 1. Get All Plans

```bash
GET /api/v1/plans
```

**Response:**
```json
{
  "tiers": [
    {
      "tierId": 1,
      "name": "SILVER",
      "displayName": "Silver Membership",
      "priority": 1,
      "pricingOptions": [
        {
          "pricingId": 1,
          "durationId": 1,
          "durationName": "1 Month",
          "durationDays": 30,
          "price": 99.00,
          "currency": "INR",
          "discountText": null
        },
        {
          "pricingId": 2,
          "durationId": 2,
          "durationName": "3 Months",
          "durationDays": 90,
          "price": 249.00,
          "currency": "INR",
          "discountText": "Save ₹48"
        }
      ],
      "benefits": [
        {
          "code": "FREE_DELIVERY",
          "displayName": "Free Delivery",
          "value": "true",
          "config": "{\"min_order_value\": 199}"
        },
        {
          "code": "CASHBACK_PERCENT",
          "displayName": "Cashback",
          "value": "5",
          "config": "{\"max_cap\": 50}"
        }
      ]
    }
  ],
  "durations": [
    {"durationId": 1, "name": "MONTHLY", "displayName": "1 Month", "durationDays": 30},
    {"durationId": 2, "name": "QUARTERLY", "displayName": "3 Months", "durationDays": 90}
  ]
}
```

#### 2. Subscribe

```bash
POST /api/v1/subscriptions
Content-Type: application/json

{
  "userId": 1,
  "tierId": 2,
  "durationId": 2,
  "autoRenew": true,
  "idempotencyKey": "sub-uuid-123"
}
```

**Response:**
```json
{
  "subscriptionId": 1,
  "userId": 1,
  "tier": {
    "tierId": 2,
    "name": "GOLD",
    "displayName": "Gold Membership"
  },
  "pricing": {
    "pricingId": 6,
    "durationName": "3 Months",
    "durationDays": 90,
    "price": 499.00,
    "currency": "INR"
  },
  "status": "ACTIVE",
  "startDate": "2026-05-17",
  "expiryDate": "2026-08-15",
  "daysRemaining": 90,
  "autoRenew": true,
  "upgradeSource": "PAID"
}
```

#### 3. Upgrade Subscription

```bash
PATCH /api/v1/users/1/subscription
Content-Type: application/json

{
  "action": "TIER_UPGRADED",
  "targetTierId": 3,
  "upgradeSource": "PAID",
  "idempotencyKey": "upg-uuid-456"
}
```

#### 4. Earned Upgrade (Free)

```bash
PATCH /api/v1/users/1/subscription
Content-Type: application/json

{
  "action": "TIER_UPGRADED",
  "targetTierId": 2,
  "upgradeSource": "EARNED"
}
```

#### 5. Cancel Subscription

```bash
PATCH /api/v1/users/1/subscription
Content-Type: application/json

{
  "action": "CANCELLED",
  "cancellationReason": "Too expensive",
  "idempotencyKey": "can-uuid-789"
}
```

#### 6. Get Benefits

```bash
GET /api/v1/users/1/benefits
```

**Response:**
```json
{
  "userId": 1,
  "tierName": "Gold Membership",
  "hasActiveSubscription": true,
  "benefits": [
    {
      "code": "FREE_DELIVERY",
      "displayName": "Free Delivery",
      "valueType": "BOOLEAN",
      "value": "true",
      "config": "{\"min_order_value\": 99}"
    },
    {
      "code": "CASHBACK_PERCENT",
      "displayName": "Cashback",
      "valueType": "PERCENTAGE",
      "value": "10",
      "config": "{\"max_cap\": 150}"
    }
  ]
}
```

#### 7. Trigger Tier Evaluation

```bash
POST /api/v1/events/order-completed
Content-Type: application/json

{
  "userId": 1,
  "orderId": 100,
  "orderValue": 500.00,
  "orderDate": "2026-05-17T10:30:00"
}
```

---

## Running the Application

### Prerequisites

- Java 17+
- Maven 3.8+

### Quick Start

```bash
# Clone and navigate
cd membership-service

# Run with Maven
./mvnw spring-boot:run

# Or build and run JAR
./mvnw clean package
java -jar target/membership-service-1.0.0.jar
```

### Access Points

| Resource | URL |
|----------|-----|
| **API Base** | http://localhost:8080/api/v1 |
| **H2 Console** | http://localhost:8080/h2-console |
| **Health Check** | http://localhost:8080/actuator/health |

### H2 Console Settings

```
JDBC URL: jdbc:h2:mem:membershipdb
Username: sa
Password: (empty)
```

### Test Commands

```bash
# 1. Get all plans
curl http://localhost:8080/api/v1/plans | jq

# 2. Subscribe user 1 to Gold (3 months)
curl -X POST http://localhost:8080/api/v1/subscriptions \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "tierId": 2, "durationId": 2}' | jq

# 3. Check subscription
curl http://localhost:8080/api/v1/users/1/subscription | jq

# 4. Get benefits
curl http://localhost:8080/api/v1/users/1/benefits | jq

# 5. Simulate order (triggers tier evaluation)
curl -X POST http://localhost:8080/api/v1/events/order-completed \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "orderId": 100, "orderValue": 500}' | jq

# 6. Check eligibility
curl http://localhost:8080/api/v1/users/1/eligibility | jq

# 7. Upgrade to Platinum
curl -X PATCH http://localhost:8080/api/v1/users/1/subscription \
  -H "Content-Type: application/json" \
  -d '{"action": "TIER_UPGRADED", "targetTierId": 3, "upgradeSource": "PAID"}' | jq

# 8. Get audit history
curl http://localhost:8080/api/v1/users/1/subscription/history | jq
```

### Production Configuration

```bash
# Run with production profile
java -jar target/membership-service-1.0.0.jar \
  --spring.profiles.active=prod \
  --DB_HOST=mysql-host \
  --DB_PORT=3306 \
  --DB_NAME=membershipdb \
  --DB_USERNAME=app_user \
  --DB_PASSWORD=secret
```

---

## Project Structure

```
membership-service/
├── pom.xml
├── README.md
├── DESIGN.md                          # This file
│
├── src/main/java/com/quickmart/membership/
│   │
│   ├── MembershipApplication.java     # Entry point
│   │
│   ├── config/
│   │   ├── AppConfig.java             # @EnableRetry
│   │   ├── AsyncConfig.java           # Thread pools
│   │   ├── JacksonConfig.java         # JSON config
│   │   ├── SchedulerConfig.java       # @EnableScheduling
│   │   └── WebConfig.java             # CORS
│   │
│   ├── controller/
│   │   ├── PlanController.java        # GET /plans
│   │   ├── SubscriptionController.java# Subscription CRUD
│   │   ├── BenefitController.java     # GET /benefits
│   │   └── OrderEventController.java  # POST /order-completed
│   │
│   ├── dto/
│   │   ├── request/
│   │   │   ├── SubscribeRequest.java
│   │   │   ├── ModifySubscriptionRequest.java
│   │   │   └── OrderCompletedEvent.java
│   │   └── response/
│   │       ├── SubscriptionResponse.java
│   │       ├── PlanResponse.java
│   │       ├── BenefitsResponse.java
│   │       ├── EligibilityResponse.java
│   │       └── ApiResponse.java
│   │
│   ├── entity/
│   │   ├── MembershipTier.java
│   │   ├── MembershipDuration.java
│   │   ├── TierPricing.java
│   │   ├── BenefitType.java
│   │   ├── TierBenefit.java
│   │   ├── QualificationRuleType.java
│   │   ├── TierQualificationRule.java
│   │   ├── TierQualificationConfig.java
│   │   ├── AppUser.java
│   │   ├── UserSubscription.java      # @Version for OL
│   │   ├── UserOrderStats.java
│   │   ├── TierEligibility.java
│   │   └── SubscriptionAuditLog.java  # Idempotency key
│   │
│   ├── enums/
│   │   ├── SubscriptionStatus.java    # ACTIVE, CANCELLED, EXPIRED
│   │   ├── SubscriptionAction.java    # CREATED, UPGRADED, etc.
│   │   ├── ActionSource.java          # USER, SYSTEM, EARNED
│   │   ├── UpgradeSource.java         # PAID, EARNED, COHORT
│   │   ├── RuleOperator.java          # GTE, LTE, IN, etc.
│   │   ├── ValueType.java             # BOOLEAN, PERCENTAGE, etc.
│   │   └── EligibilitySource.java     # EARNED, COHORT
│   │
│   ├── exception/
│   │   ├── SubscriptionNotFoundException.java
│   │   ├── InvalidOperationException.java
│   │   └── GlobalExceptionHandler.java
│   │
│   ├── repository/
│   │   ├── MembershipTierRepository.java
│   │   ├── MembershipDurationRepository.java
│   │   ├── TierPricingRepository.java
│   │   ├── TierBenefitRepository.java
│   │   ├── QualificationRuleTypeRepository.java
│   │   ├── TierQualificationRuleRepository.java
│   │   ├── TierQualificationConfigRepository.java
│   │   ├── AppUserRepository.java
│   │   ├── UserSubscriptionRepository.java
│   │   ├── UserOrderStatsRepository.java
│   │   ├── TierEligibilityRepository.java
│   │   └── SubscriptionAuditLogRepository.java
│   │
│   ├── scheduler/
│   │   └── ExpiryScheduler.java       # Cron jobs
│   │
│   ├── service/
│   │   ├── PlanService.java
│   │   ├── SubscriptionService.java   # @Retryable
│   │   ├── BenefitService.java
│   │   ├── TierEvaluationService.java # @Async
│   │   ├── SubscriptionExpiryService.java
│   │   ├── AuditService.java
│   │   └── ProrataCalculator.java     # Pure function
│   │
│   └── strategy/
│       ├── QualificationStrategy.java      # Interface
│       ├── OrderCountStrategy.java         # ORDER_COUNT
│       ├── OrderValueStrategy.java         # ORDER_VALUE
│       ├── CohortStrategy.java             # USER_COHORT
│       └── QualificationStrategyFactory.java
│
├── src/main/resources/
│   ├── application.yml                # Main config
│   ├── application-prod.yml           # Production config
│   ├── schema.sql                     # DDL
│   └── data.sql                       # Seed data
│
└── src/test/java/com/quickmart/membership/
    ├── MembershipApplicationTests.java
    ├── service/
    │   └── ProrataCalculatorTest.java
    └── strategy/
        └── QualificationStrategyTest.java
```

---

## Summary

| Aspect | Implementation |
|--------|----------------|
| **Architecture** | Layered (Controller → Service → Repository) |
| **Design Patterns** | Strategy, Factory, Builder, Repository |
| **Concurrency** | @Version + @Retryable + Idempotency Keys |
| **Extensibility** | DB-driven config, Strategy pattern |
| **Audit** | Complete change history with idempotency |
| **Scheduling** | Expiry, reminders, cleanup jobs |
| **Async** | Non-blocking tier evaluation |
| **Database** | 13 normalized tables |

---

## Quick Reference Card

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              QUICK REFERENCE                                         │
└─────────────────────────────────────────────────────────────────────────────────────┘

  TIERS:           SILVER (1) → GOLD (2) → PLATINUM (3)
  
  DURATIONS:       MONTHLY (30d) | QUARTERLY (90d) | HALF_YEARLY (180d) | YEARLY (365d)
  
  STATUSES:        ACTIVE | CANCELLED | EXPIRED
  
  ACTIONS:         CREATED | TIER_UPGRADED | TIER_DOWNGRADED | RENEWED | CANCELLED | EXPIRED
  
  UPGRADE SOURCE:  PAID | EARNED | COHORT
  
  RULE OPERATORS:  GTE | LTE | EQ | GT | LT | IN | NOT_IN
  
  BENEFIT TYPES:   FREE_DELIVERY | CASHBACK_PERCENT | EXTRA_DISCOUNT | 
                   EARLY_ACCESS | EXCLUSIVE_DEALS | PRIORITY_SUPPORT

  ENDPOINTS:
  ┌────────┬─────────────────────────────────────┬─────────────────────────────────┐
  │ Method │ Endpoint                            │ Description                     │
  ├────────┼─────────────────────────────────────┼─────────────────────────────────┤
  │ GET    │ /api/v1/plans                       │ List all plans                  │
  │ POST   │ /api/v1/subscriptions               │ Subscribe                       │
  │ GET    │ /api/v1/users/{id}/subscription     │ Get subscription                │
  │ PATCH  │ /api/v1/users/{id}/subscription     │ Modify subscription             │
  │ GET    │ /api/v1/users/{id}/benefits         │ Get benefits                    │
  │ GET    │ /api/v1/users/{id}/eligibility      │ Check eligibility               │
  │ POST   │ /api/v1/events/order-completed      │ Order event                     │
  │ GET    │ /actuator/health                    │ Health check                    │
  └────────┴─────────────────────────────────────┴─────────────────────────────────┘

  RUN:   ./mvnw spring-boot:run
  TEST:  curl http://localhost:8080/api/v1/plans | jq
  H2:    http://localhost:8080/h2-console (jdbc:h2:mem:membershipdb, sa, <empty>)
```

---
