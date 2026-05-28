# FirstClub Membership Program Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a runnable Java Spring Boot backend for a tiered membership program with configurable plans, tiers, benefits, and auto-promotion/demotion based on order behavior.

**Architecture:** Domain-driven modular monolith with 5 bounded packages (plan, subscription, tier, benefit, order, api). Tier evaluation uses Strategy pattern with DB-driven criteria. Async tier re-evaluation triggered by order events + nightly reconciliation job.

**Tech Stack:** Java 17, Spring Boot 3.x, Spring Data JPA, Flyway, H2 (local profile), MySQL 8 (prod profile), JUnit 5, Maven

---

## File Map

```
membership-program/
├── pom.xml
├── src/main/java/com/firstclub/membership/
│   ├── MembershipApplication.java
│   ├── config/
│   │   ├── AsyncConfig.java
│   │   └── DataInitializer.java
│   ├── plan/
│   │   ├── MembershipPlan.java
│   │   ├── MembershipTier.java
│   │   ├── PlanTierPricing.java
│   │   ├── PlanRepository.java
│   │   ├── TierRepository.java
│   │   ├── PlanTierPricingRepository.java
│   │   └── PlanService.java
│   ├── subscription/
│   │   ├── Subscription.java
│   │   ├── SubscriptionStatus.java
│   │   ├── SubscriptionRepository.java
│   │   └── SubscriptionService.java
│   ├── tier/
│   │   ├── CriteriaType.java
│   │   ├── CriteriaOperator.java
│   │   ├── TierCriteria.java
│   │   ├── OrderCountCriteria.java
│   │   ├── OrderValueCriteria.java
│   │   ├── CohortCriteria.java
│   │   ├── TierCriteriaFactory.java
│   │   ├── TierCriteriaConfig.java
│   │   ├── TierCriteriaConfigRepository.java
│   │   ├── TierEvaluationEngine.java
│   │   └── TierReconciliationJob.java
│   ├── benefit/
│   │   ├── BenefitType.java
│   │   ├── TierBenefitConfig.java
│   │   ├── TierBenefitConfigRepository.java
│   │   └── BenefitService.java
│   ├── order/
│   │   ├── UserOrderSummary.java
│   │   ├── UserOrderSummaryRepository.java
│   │   ├── OrderProcessedEvent.java
│   │   ├── OrderEventHandler.java
│   │   └── TierEvaluationListener.java
│   ├── api/
│   │   ├── PlanController.java
│   │   ├── SubscriptionController.java
│   │   ├── OrderController.java
│   │   └── AdminController.java
│   └── exception/
│       ├── SubscriptionAlreadyActiveException.java
│       ├── PlanTierPricingNotFoundException.java
│       ├── SubscriptionNotFoundException.java
│       ├── InvalidTierTransitionException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-local.yml
│   ├── application-prod.yml
│   └── db/migration/
│       └── V1__init_schema.sql
└── src/test/java/com/firstclub/membership/
    ├── plan/PlanServiceTest.java
    ├── subscription/SubscriptionServiceTest.java
    ├── tier/TierEvaluationEngineTest.java
    ├── order/OrderEventHandlerTest.java
    └── api/PlanControllerIntegrationTest.java
```

---

## Task 1: Maven Project Scaffold

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/firstclub/membership/MembershipApplication.java`
- Create: `src/main/resources/application.yml`
- Create: `src/main/resources/application-local.yml`
- Create: `src/main/resources/application-prod.yml`

- [ ] **Step 1: Create pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.5</version>
        <relativePath/>
    </parent>

    <groupId>com.firstclub</groupId>
    <artifactId>membership-program</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>membership-program</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-mysql</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create MembershipApplication.java**

```
src/main/java/com/firstclub/membership/MembershipApplication.java
```

```java
package com.firstclub.membership;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class MembershipApplication {
    public static void main(String[] args) {
        SpringApplication.run(MembershipApplication.class, args);
    }
}
```

- [ ] **Step 3: Create application.yml**

```
src/main/resources/application.yml
```

```yaml
spring:
  profiles:
    active: local
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    open-in-view: false

server:
  port: 8080
```

- [ ] **Step 4: Create application-local.yml**

```
src/main/resources/application-local.yml
```

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:membershipdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE;MODE=MySQL
    driver-class-name: org.h2.Driver
    username: sa
    password:
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    show-sql: true
  flyway:
    enabled: true
```

- [ ] **Step 5: Create application-prod.yml**

```
src/main/resources/application-prod.yml
```

```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:3306/${DB_NAME:membershipdb}?useSSL=false&serverTimezone=UTC
    driver-class-name: com.mysql.cj.jdbc.Driver
    username: ${DB_USER:root}
    password: ${DB_PASSWORD:}
  jpa:
    database-platform: org.hibernate.dialect.MySQLDialect
  flyway:
    enabled: true
```

- [ ] **Step 6: Verify project compiles**

```bash
cd /Users/dileep/workspaces/membership-program
mvn validate
```

Expected: `BUILD SUCCESS`

- [ ] **Step 7: Commit**

```bash
git init
git add pom.xml src/main/java/com/firstclub/membership/MembershipApplication.java src/main/resources/
git commit -m "feat: scaffold Spring Boot project with H2/MySQL profiles"
```

---

## Task 2: Database Schema (Flyway Migration)

**Files:**
- Create: `src/main/resources/db/migration/V1__init_schema.sql`

- [ ] **Step 1: Create V1__init_schema.sql**

```
src/main/resources/db/migration/V1__init_schema.sql
```

```sql
CREATE TABLE membership_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE membership_tier (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    level INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE plan_tier_pricing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_pricing_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(id),
    CONSTRAINT fk_pricing_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id),
    CONSTRAINT uq_plan_tier UNIQUE (plan_id, tier_id)
);

CREATE TABLE tier_criteria_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    criteria_type VARCHAR(20) NOT NULL,
    operator VARCHAR(5) NOT NULL,
    threshold_value DECIMAL(10,2),
    window_days INT NOT NULL DEFAULT 30,
    cohort_id VARCHAR(100),
    CONSTRAINT fk_criteria_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE tier_benefit_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    benefit_type VARCHAR(30) NOT NULL,
    value DECIMAL(10,2),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_benefit_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sub_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(id),
    CONSTRAINT fk_sub_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE user_order_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    order_count INT NOT NULL DEFAULT 0,
    total_order_value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    window_start_date DATE NOT NULL,
    cohort_id VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

- [ ] **Step 2: Verify migration runs cleanly**

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Expected: App starts on port 8080, Flyway logs `Successfully applied 1 migration`. H2 console at http://localhost:8080/h2-console.

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/db/
git commit -m "feat: add Flyway schema migration V1"
```

---

## Task 3: Plan & Tier Domain Entities

**Files:**
- Create: `src/main/java/com/firstclub/membership/plan/MembershipPlan.java`
- Create: `src/main/java/com/firstclub/membership/plan/MembershipTier.java`
- Create: `src/main/java/com/firstclub/membership/plan/PlanTierPricing.java`
- Create: `src/main/java/com/firstclub/membership/plan/PlanRepository.java`
- Create: `src/main/java/com/firstclub/membership/plan/TierRepository.java`
- Create: `src/main/java/com/firstclub/membership/plan/PlanTierPricingRepository.java`

- [ ] **Step 1: Create MembershipPlan.java**

```java
package com.firstclub.membership.plan;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "membership_plan")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MembershipPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int durationDays;

    @Column(nullable = false)
    private boolean active = true;
}
```

- [ ] **Step 2: Create MembershipTier.java**

```java
package com.firstclub.membership.plan;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "membership_tier")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MembershipTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private boolean active = true;
}
```

- [ ] **Step 3: Create PlanTierPricing.java**

```java
package com.firstclub.membership.plan;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "plan_tier_pricing")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PlanTierPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean active = true;
}
```

- [ ] **Step 4: Create PlanRepository.java**

```java
package com.firstclub.membership.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlanRepository extends JpaRepository<MembershipPlan, Long> {
    List<MembershipPlan> findByActiveTrue();
}
```

- [ ] **Step 5: Create TierRepository.java**

```java
package com.firstclub.membership.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierRepository extends JpaRepository<MembershipTier, Long> {
    List<MembershipTier> findByActiveTrueOrderByLevelAsc();
    List<MembershipTier> findByActiveTrueOrderByLevelDesc();
}
```

- [ ] **Step 6: Create PlanTierPricingRepository.java**

```java
package com.firstclub.membership.plan;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PlanTierPricingRepository extends JpaRepository<PlanTierPricing, Long> {
    List<PlanTierPricing> findByPlanIdAndActiveTrue(Long planId);
    Optional<PlanTierPricing> findByPlanIdAndTierIdAndActiveTrue(Long planId, Long tierId);
}
```

- [ ] **Step 7: Commit**

```bash
git add src/main/java/com/firstclub/membership/plan/
git commit -m "feat: add plan domain entities and repositories"
```

---

## Task 4: Benefit & Tier Criteria Entities

**Files:**
- Create: `src/main/java/com/firstclub/membership/benefit/BenefitType.java`
- Create: `src/main/java/com/firstclub/membership/benefit/TierBenefitConfig.java`
- Create: `src/main/java/com/firstclub/membership/benefit/TierBenefitConfigRepository.java`
- Create: `src/main/java/com/firstclub/membership/tier/CriteriaType.java`
- Create: `src/main/java/com/firstclub/membership/tier/CriteriaOperator.java`
- Create: `src/main/java/com/firstclub/membership/tier/TierCriteriaConfig.java`
- Create: `src/main/java/com/firstclub/membership/tier/TierCriteriaConfigRepository.java`

- [ ] **Step 1: Create BenefitType.java**

```java
package com.firstclub.membership.benefit;

public enum BenefitType {
    FREE_DELIVERY,
    EXTRA_DISCOUNT,
    EXCLUSIVE_DEALS,
    PRIORITY_SUPPORT
}
```

- [ ] **Step 2: Create TierBenefitConfig.java**

```java
package com.firstclub.membership.benefit;

import com.firstclub.membership.plan.MembershipTier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tier_benefit_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TierBenefitConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BenefitType benefitType;

    @Column(precision = 10, scale = 2)
    private BigDecimal value;

    @Column(nullable = false)
    private boolean active = true;
}
```

- [ ] **Step 3: Create TierBenefitConfigRepository.java**

```java
package com.firstclub.membership.benefit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierBenefitConfigRepository extends JpaRepository<TierBenefitConfig, Long> {
    List<TierBenefitConfig> findByTierIdAndActiveTrue(Long tierId);
}
```

- [ ] **Step 4: Create CriteriaType.java**

```java
package com.firstclub.membership.tier;

public enum CriteriaType {
    ORDER_COUNT,
    ORDER_VALUE,
    COHORT
}
```

- [ ] **Step 5: Create CriteriaOperator.java**

```java
package com.firstclub.membership.tier;

public enum CriteriaOperator {
    AND,
    OR
}
```

- [ ] **Step 6: Create TierCriteriaConfig.java**

```java
package com.firstclub.membership.tier;

import com.firstclub.membership.plan.MembershipTier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "tier_criteria_config")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TierCriteriaConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaType criteriaType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CriteriaOperator operator;

    @Column(precision = 10, scale = 2)
    private BigDecimal thresholdValue;

    @Column(nullable = false)
    private int windowDays = 30;

    private String cohortId;
}
```

- [ ] **Step 7: Create TierCriteriaConfigRepository.java**

```java
package com.firstclub.membership.tier;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TierCriteriaConfigRepository extends JpaRepository<TierCriteriaConfig, Long> {
    List<TierCriteriaConfig> findByTierId(Long tierId);
}
```

- [ ] **Step 8: Commit**

```bash
git add src/main/java/com/firstclub/membership/benefit/ src/main/java/com/firstclub/membership/tier/
git commit -m "feat: add benefit and tier criteria entities"
```

---

## Task 5: Subscription & Order Summary Entities

**Files:**
- Create: `src/main/java/com/firstclub/membership/subscription/SubscriptionStatus.java`
- Create: `src/main/java/com/firstclub/membership/subscription/Subscription.java`
- Create: `src/main/java/com/firstclub/membership/subscription/SubscriptionRepository.java`
- Create: `src/main/java/com/firstclub/membership/order/UserOrderSummary.java`
- Create: `src/main/java/com/firstclub/membership/order/UserOrderSummaryRepository.java`

- [ ] **Step 1: Create SubscriptionStatus.java**

```java
package com.firstclub.membership.subscription;

public enum SubscriptionStatus {
    ACTIVE,
    CANCELLED,
    EXPIRED
}
```

- [ ] **Step 2: Create Subscription.java**

```java
package com.firstclub.membership.subscription;

import com.firstclub.membership.plan.MembershipPlan;
import com.firstclub.membership.plan.MembershipTier;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscription")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 3: Create SubscriptionRepository.java**

```java
package com.firstclub.membership.subscription;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);
    Page<Subscription> findByStatus(SubscriptionStatus status, Pageable pageable);
}
```

- [ ] **Step 4: Create UserOrderSummary.java**

```java
package com.firstclub.membership.order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_order_summary")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class UserOrderSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    @Column(nullable = false)
    private int orderCount = 0;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalOrderValue = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate windowStartDate;

    private String cohortId;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

- [ ] **Step 5: Create UserOrderSummaryRepository.java**

```java
package com.firstclub.membership.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface UserOrderSummaryRepository extends JpaRepository<UserOrderSummary, Long> {
    Optional<UserOrderSummary> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM UserOrderSummary u WHERE u.userId = :userId")
    Optional<UserOrderSummary> findByUserIdForUpdate(Long userId);
}
```

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/firstclub/membership/subscription/ src/main/java/com/firstclub/membership/order/UserOrderSummary.java src/main/java/com/firstclub/membership/order/UserOrderSummaryRepository.java
git commit -m "feat: add subscription and user order summary entities"
```

---

## Task 6: Exception Classes & Global Handler

**Files:**
- Create: `src/main/java/com/firstclub/membership/exception/SubscriptionAlreadyActiveException.java`
- Create: `src/main/java/com/firstclub/membership/exception/PlanTierPricingNotFoundException.java`
- Create: `src/main/java/com/firstclub/membership/exception/SubscriptionNotFoundException.java`
- Create: `src/main/java/com/firstclub/membership/exception/InvalidTierTransitionException.java`
- Create: `src/main/java/com/firstclub/membership/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: Create exception classes**

```java
// SubscriptionAlreadyActiveException.java
package com.firstclub.membership.exception;
public class SubscriptionAlreadyActiveException extends RuntimeException {
    public SubscriptionAlreadyActiveException(Long userId) {
        super("User " + userId + " already has an active subscription");
    }
}

// PlanTierPricingNotFoundException.java
package com.firstclub.membership.exception;
public class PlanTierPricingNotFoundException extends RuntimeException {
    public PlanTierPricingNotFoundException(Long planId, Long tierId) {
        super("No active pricing found for plan " + planId + " and tier " + tierId);
    }
}

// SubscriptionNotFoundException.java
package com.firstclub.membership.exception;
public class SubscriptionNotFoundException extends RuntimeException {
    public SubscriptionNotFoundException(Long id) {
        super("Subscription not found: " + id);
    }
}

// InvalidTierTransitionException.java
package com.firstclub.membership.exception;
public class InvalidTierTransitionException extends RuntimeException {
    public InvalidTierTransitionException(String message) {
        super(message);
    }
}
```

- [ ] **Step 2: Create GlobalExceptionHandler.java**

```java
package com.firstclub.membership.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SubscriptionAlreadyActiveException.class)
    public ProblemDetail handleAlreadyActive(SubscriptionAlreadyActiveException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Subscription Already Active");
        return pd;
    }

    @ExceptionHandler(PlanTierPricingNotFoundException.class)
    public ProblemDetail handlePricingNotFound(PlanTierPricingNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Pricing Not Found");
        return pd;
    }

    @ExceptionHandler(SubscriptionNotFoundException.class)
    public ProblemDetail handleSubNotFound(SubscriptionNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Subscription Not Found");
        return pd;
    }

    @ExceptionHandler(InvalidTierTransitionException.class)
    public ProblemDetail handleInvalidTier(InvalidTierTransitionException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Invalid Tier Transition");
        return pd;
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/firstclub/membership/exception/
git commit -m "feat: add exception classes and global handler"
```

---

## Task 7: Tier Evaluation Engine (Strategy Pattern)

**Files:**
- Create: `src/main/java/com/firstclub/membership/tier/TierCriteria.java`
- Create: `src/main/java/com/firstclub/membership/tier/OrderCountCriteria.java`
- Create: `src/main/java/com/firstclub/membership/tier/OrderValueCriteria.java`
- Create: `src/main/java/com/firstclub/membership/tier/CohortCriteria.java`
- Create: `src/main/java/com/firstclub/membership/tier/TierCriteriaFactory.java`
- Create: `src/main/java/com/firstclub/membership/tier/TierEvaluationEngine.java`
- Test: `src/test/java/com/firstclub/membership/tier/TierEvaluationEngineTest.java`

- [ ] **Step 1: Write failing test first**

```java
// src/test/java/com/firstclub/membership/tier/TierEvaluationEngineTest.java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import com.firstclub.membership.order.UserOrderSummaryRepository;
import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.plan.TierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TierEvaluationEngineTest {

    @Mock private TierRepository tierRepository;
    @Mock private TierCriteriaConfigRepository criteriaConfigRepository;
    @Mock private UserOrderSummaryRepository orderSummaryRepository;
    @Mock private TierCriteriaFactory criteriaFactory;
    @InjectMocks private TierEvaluationEngine engine;

    private MembershipTier silver;
    private MembershipTier gold;
    private UserOrderSummary summary;

    @BeforeEach
    void setUp() {
        silver = new MembershipTier(1L, "SILVER", 1, true);
        gold = new MembershipTier(2L, "GOLD", 2, true);

        summary = new UserOrderSummary();
        summary.setUserId(42L);
        summary.setOrderCount(10);
        summary.setTotalOrderValue(new BigDecimal("3000"));
        summary.setWindowStartDate(LocalDate.now().minusDays(10));
        summary.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void evaluateShouldReturnGoldWhenOrderCountMeetsOrCriteria() {
        TierCriteriaConfig goldCriteria = new TierCriteriaConfig();
        goldCriteria.setTier(gold);
        goldCriteria.setCriteriaType(CriteriaType.ORDER_COUNT);
        goldCriteria.setOperator(CriteriaOperator.OR);
        goldCriteria.setThresholdValue(new BigDecimal("5"));
        goldCriteria.setWindowDays(30);

        when(orderSummaryRepository.findByUserId(42L)).thenReturn(Optional.of(summary));
        when(tierRepository.findByActiveTrueOrderByLevelDesc()).thenReturn(List.of(gold, silver));
        when(criteriaConfigRepository.findByTierId(2L)).thenReturn(List.of(goldCriteria));
        when(criteriaConfigRepository.findByTierId(1L)).thenReturn(List.of());
        when(criteriaFactory.getStrategy(CriteriaType.ORDER_COUNT)).thenReturn(new OrderCountCriteria());

        MembershipTier result = engine.evaluate(42L);

        assertThat(result.getName()).isEqualTo("GOLD");
    }

    @Test
    void evaluateShouldReturnSilverWhenNoSummaryExists() {
        when(orderSummaryRepository.findByUserId(99L)).thenReturn(Optional.empty());
        when(tierRepository.findByActiveTrueOrderByLevelDesc()).thenReturn(List.of(gold, silver));
        when(criteriaConfigRepository.findByTierId(2L)).thenReturn(List.of());
        when(criteriaConfigRepository.findByTierId(1L)).thenReturn(List.of());

        MembershipTier result = engine.evaluate(99L);

        assertThat(result.getName()).isEqualTo("SILVER");
    }
}
```

- [ ] **Step 2: Run test — expect compile failure (classes don't exist yet)**

```bash
mvn test -pl . -Dtest=TierEvaluationEngineTest 2>&1 | tail -20
```

Expected: compilation errors — TierCriteria, OrderCountCriteria, etc. not yet defined.

- [ ] **Step 3: Create TierCriteria.java (interface)**

```java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;

public interface TierCriteria {
    boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config);
}
```

- [ ] **Step 4: Create strategy implementations**

```java
// OrderCountCriteria.java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import org.springframework.stereotype.Component;

@Component
public class OrderCountCriteria implements TierCriteria {
    @Override
    public boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config) {
        return summary.getOrderCount() >= config.getThresholdValue().intValue();
    }
}

// OrderValueCriteria.java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import org.springframework.stereotype.Component;

@Component
public class OrderValueCriteria implements TierCriteria {
    @Override
    public boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config) {
        return summary.getTotalOrderValue().compareTo(config.getThresholdValue()) >= 0;
    }
}

// CohortCriteria.java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import org.springframework.stereotype.Component;

@Component
public class CohortCriteria implements TierCriteria {
    @Override
    public boolean evaluate(UserOrderSummary summary, TierCriteriaConfig config) {
        return config.getCohortId() != null && config.getCohortId().equals(summary.getCohortId());
    }
}
```

- [ ] **Step 5: Create TierCriteriaFactory.java**

```java
package com.firstclub.membership.tier;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class TierCriteriaFactory {

    private final Map<CriteriaType, TierCriteria> strategies;

    public TierCriteriaFactory(OrderCountCriteria orderCount,
                                OrderValueCriteria orderValue,
                                CohortCriteria cohort) {
        this.strategies = Map.of(
            CriteriaType.ORDER_COUNT, orderCount,
            CriteriaType.ORDER_VALUE, orderValue,
            CriteriaType.COHORT, cohort
        );
    }

    public TierCriteria getStrategy(CriteriaType type) {
        TierCriteria strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No strategy for criteria type: " + type);
        }
        return strategy;
    }
}
```

- [ ] **Step 6: Create TierEvaluationEngine.java**

```java
package com.firstclub.membership.tier;

import com.firstclub.membership.order.UserOrderSummary;
import com.firstclub.membership.order.UserOrderSummaryRepository;
import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.plan.TierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TierEvaluationEngine {

    private final TierRepository tierRepository;
    private final TierCriteriaConfigRepository criteriaConfigRepository;
    private final UserOrderSummaryRepository orderSummaryRepository;
    private final TierCriteriaFactory criteriaFactory;

    @Transactional(readOnly = true)
    public MembershipTier evaluate(Long userId) {
        Optional<UserOrderSummary> summaryOpt = orderSummaryRepository.findByUserId(userId);

        List<MembershipTier> tiersHighToLow = tierRepository.findByActiveTrueOrderByLevelDesc();

        for (MembershipTier tier : tiersHighToLow) {
            List<TierCriteriaConfig> configs = criteriaConfigRepository.findByTierId(tier.getId());
            if (configs.isEmpty()) {
                return tier;
            }
            if (summaryOpt.isEmpty()) {
                continue;
            }
            if (qualifies(summaryOpt.get(), configs)) {
                return tier;
            }
        }

        return tiersHighToLow.get(tiersHighToLow.size() - 1);
    }

    private boolean qualifies(UserOrderSummary summary, List<TierCriteriaConfig> configs) {
        CriteriaOperator operator = configs.get(0).getOperator();
        if (operator == CriteriaOperator.OR) {
            return configs.stream().anyMatch(c -> criteriaFactory.getStrategy(c.getCriteriaType()).evaluate(summary, c));
        } else {
            return configs.stream().allMatch(c -> criteriaFactory.getStrategy(c.getCriteriaType()).evaluate(summary, c));
        }
    }
}
```

- [ ] **Step 7: Run tests — expect PASS**

```bash
mvn test -Dtest=TierEvaluationEngineTest -q
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 8: Commit**

```bash
git add src/main/java/com/firstclub/membership/tier/ src/test/java/com/firstclub/membership/tier/
git commit -m "feat: add tier evaluation engine with strategy pattern"
```

---

## Task 8: PlanService & BenefitService

**Files:**
- Create: `src/main/java/com/firstclub/membership/plan/PlanService.java`
- Create: `src/main/java/com/firstclub/membership/benefit/BenefitService.java`
- Test: `src/test/java/com/firstclub/membership/plan/PlanServiceTest.java`

- [ ] **Step 1: Write failing test**

```java
// src/test/java/com/firstclub/membership/plan/PlanServiceTest.java
package com.firstclub.membership.plan;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanServiceTest {

    @Mock private PlanRepository planRepository;
    @Mock private TierRepository tierRepository;
    @Mock private PlanTierPricingRepository pricingRepository;
    @InjectMocks private PlanService planService;

    @Test
    void getActivePlansShouldReturnAllActivePlans() {
        MembershipPlan monthly = new MembershipPlan(1L, "Monthly", 30, true);
        when(planRepository.findByActiveTrue()).thenReturn(List.of(monthly));

        List<MembershipPlan> plans = planService.getActivePlans();

        assertThat(plans).hasSize(1);
        assertThat(plans.get(0).getName()).isEqualTo("Monthly");
    }

    @Test
    void getTiersForPlanShouldReturnPricingRows() {
        MembershipTier gold = new MembershipTier(2L, "GOLD", 2, true);
        MembershipPlan monthly = new MembershipPlan(1L, "Monthly", 30, true);
        PlanTierPricing pricing = new PlanTierPricing(1L, monthly, gold, new BigDecimal("199"), true);

        when(pricingRepository.findByPlanIdAndActiveTrue(1L)).thenReturn(List.of(pricing));

        List<PlanTierPricing> result = planService.getTiersForPlan(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPrice()).isEqualByComparingTo("199");
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
mvn test -Dtest=PlanServiceTest 2>&1 | tail -10
```

Expected: `PlanService` not found.

- [ ] **Step 3: Create PlanService.java**

```java
package com.firstclub.membership.plan;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final PlanRepository planRepository;
    private final TierRepository tierRepository;
    private final PlanTierPricingRepository pricingRepository;

    public List<MembershipPlan> getActivePlans() {
        return planRepository.findByActiveTrue();
    }

    public List<PlanTierPricing> getTiersForPlan(Long planId) {
        return pricingRepository.findByPlanIdAndActiveTrue(planId);
    }

    public Optional<PlanTierPricing> getPricing(Long planId, Long tierId) {
        return pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId);
    }

    public List<MembershipTier> getActiveTiers() {
        return tierRepository.findByActiveTrueOrderByLevelAsc();
    }

    @Transactional
    public MembershipPlan createPlan(String name, int durationDays) {
        MembershipPlan plan = new MembershipPlan();
        plan.setName(name);
        plan.setDurationDays(durationDays);
        plan.setActive(true);
        return planRepository.save(plan);
    }

    @Transactional
    public MembershipTier createTier(String name, int level) {
        MembershipTier tier = new MembershipTier();
        tier.setName(name);
        tier.setLevel(level);
        tier.setActive(true);
        return tierRepository.save(tier);
    }

    @Transactional
    public PlanTierPricing setPricing(Long planId, Long tierId, BigDecimal price) {
        MembershipPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        PlanTierPricing pricing = pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId)
            .orElse(new PlanTierPricing());
        pricing.setPlan(plan);
        pricing.setTier(tier);
        pricing.setPrice(price);
        pricing.setActive(true);
        return pricingRepository.save(pricing);
    }
}
```

- [ ] **Step 4: Create BenefitService.java**

```java
package com.firstclub.membership.benefit;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BenefitService {

    private final TierBenefitConfigRepository benefitConfigRepository;

    public List<TierBenefitConfig> getBenefitsForTier(Long tierId) {
        return benefitConfigRepository.findByTierIdAndActiveTrue(tierId);
    }

    @Transactional
    public TierBenefitConfig addBenefit(com.firstclub.membership.plan.MembershipTier tier,
                                         BenefitType benefitType, BigDecimal value) {
        TierBenefitConfig config = new TierBenefitConfig();
        config.setTier(tier);
        config.setBenefitType(benefitType);
        config.setValue(value);
        config.setActive(true);
        return benefitConfigRepository.save(config);
    }
}
```

- [ ] **Step 5: Run tests — expect PASS**

```bash
mvn test -Dtest=PlanServiceTest -q
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/firstclub/membership/plan/PlanService.java src/main/java/com/firstclub/membership/benefit/BenefitService.java src/test/java/com/firstclub/membership/plan/PlanServiceTest.java
git commit -m "feat: add PlanService and BenefitService"
```

---

## Task 9: SubscriptionService

**Files:**
- Create: `src/main/java/com/firstclub/membership/subscription/SubscriptionService.java`
- Test: `src/test/java/com/firstclub/membership/subscription/SubscriptionServiceTest.java`

- [ ] **Step 1: Write failing test**

```java
// src/test/java/com/firstclub/membership/subscription/SubscriptionServiceTest.java
package com.firstclub.membership.subscription;

import com.firstclub.membership.exception.SubscriptionAlreadyActiveException;
import com.firstclub.membership.exception.PlanTierPricingNotFoundException;
import com.firstclub.membership.plan.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock private SubscriptionRepository subscriptionRepository;
    @Mock private PlanRepository planRepository;
    @Mock private TierRepository tierRepository;
    @Mock private PlanTierPricingRepository pricingRepository;
    @InjectMocks private SubscriptionService subscriptionService;

    @Test
    void subscribeShouldCreateActiveSubscription() {
        MembershipPlan plan = new MembershipPlan(1L, "Monthly", 30, true);
        MembershipTier tier = new MembershipTier(2L, "GOLD", 2, true);
        PlanTierPricing pricing = new PlanTierPricing(1L, plan, tier, new BigDecimal("199"), true);

        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(planRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(2L)).thenReturn(Optional.of(tier));
        when(pricingRepository.findByPlanIdAndTierIdAndActiveTrue(1L, 2L))
            .thenReturn(Optional.of(pricing));
        when(subscriptionRepository.save(any())).thenAnswer(inv -> {
            Subscription s = inv.getArgument(0);
            s.setId(100L);
            return s;
        });

        Subscription result = subscriptionService.subscribe(42L, 1L, 2L);

        assertThat(result.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(result.getUserId()).isEqualTo(42L);
    }

    @Test
    void subscribeShouldThrowWhenAlreadyActive() {
        Subscription existing = new Subscription();
        existing.setStatus(SubscriptionStatus.ACTIVE);
        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> subscriptionService.subscribe(42L, 1L, 2L))
            .isInstanceOf(SubscriptionAlreadyActiveException.class);
    }

    @Test
    void subscribeShouldThrowWhenNoPricingExists() {
        MembershipPlan plan = new MembershipPlan(1L, "Monthly", 30, true);
        MembershipTier tier = new MembershipTier(2L, "GOLD", 2, true);

        when(subscriptionRepository.findByUserIdAndStatus(42L, SubscriptionStatus.ACTIVE))
            .thenReturn(Optional.empty());
        when(planRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(tierRepository.findById(2L)).thenReturn(Optional.of(tier));
        when(pricingRepository.findByPlanIdAndTierIdAndActiveTrue(1L, 2L))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.subscribe(42L, 1L, 2L))
            .isInstanceOf(PlanTierPricingNotFoundException.class);
    }
}
```

- [ ] **Step 2: Run test — expect compile failure**

```bash
mvn test -Dtest=SubscriptionServiceTest 2>&1 | tail -10
```

Expected: `SubscriptionService` not found.

- [ ] **Step 3: Create SubscriptionService.java**

```java
package com.firstclub.membership.subscription;

import com.firstclub.membership.exception.*;
import com.firstclub.membership.plan.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TierRepository tierRepository;
    private final PlanTierPricingRepository pricingRepository;

    @Transactional
    public Subscription subscribe(Long userId, Long planId, Long tierId) {
        subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
            .ifPresent(s -> { throw new SubscriptionAlreadyActiveException(userId); });

        MembershipPlan plan = planRepository.findById(planId)
            .orElseThrow(() -> new IllegalArgumentException("Plan not found: " + planId));
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        pricingRepository.findByPlanIdAndTierIdAndActiveTrue(planId, tierId)
            .orElseThrow(() -> new PlanTierPricingNotFoundException(planId, tierId));

        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setPlan(plan);
        sub.setTier(tier);
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setStartDate(LocalDateTime.now());
        sub.setEndDate(LocalDateTime.now().plusDays(plan.getDurationDays()));

        return subscriptionRepository.save(sub);
    }

    @Transactional
    public Subscription updateTier(Long subscriptionId, MembershipTier newTier) {
        int maxRetries = 2;
        for (int attempt = 0; attempt < maxRetries; attempt++) {
            try {
                Subscription sub = subscriptionRepository.findById(subscriptionId)
                    .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
                if (sub.getTier().getId().equals(newTier.getId())) {
                    return sub;
                }
                log.info("Tier change for subscription {}: {} -> {}", subscriptionId,
                    sub.getTier().getName(), newTier.getName());
                sub.setTier(newTier);
                return subscriptionRepository.save(sub);
            } catch (ObjectOptimisticLockingFailureException e) {
                if (attempt == maxRetries - 1) throw e;
                log.warn("Optimistic lock conflict on subscription {}, retrying...", subscriptionId);
            }
        }
        throw new IllegalStateException("Failed to update tier after retries");
    }

    @Transactional
    public Subscription upgradeTier(Long subscriptionId, Long newTierId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        MembershipTier newTier = tierRepository.findById(newTierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + newTierId));

        if (newTier.getLevel() <= sub.getTier().getLevel()) {
            throw new InvalidTierTransitionException(
                "Upgrade requires higher tier level. Current: " + sub.getTier().getName());
        }
        return updateTier(subscriptionId, newTier);
    }

    @Transactional
    public Subscription downgradeTier(Long subscriptionId, Long newTierId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        MembershipTier newTier = tierRepository.findById(newTierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + newTierId));

        if (newTier.getLevel() >= sub.getTier().getLevel()) {
            throw new InvalidTierTransitionException(
                "Downgrade requires lower tier level. Current: " + sub.getTier().getName());
        }
        return updateTier(subscriptionId, newTier);
    }

    @Transactional
    public Subscription cancel(Long subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
            .orElseThrow(() -> new SubscriptionNotFoundException(subscriptionId));
        sub.setStatus(SubscriptionStatus.CANCELLED);
        return subscriptionRepository.save(sub);
    }

    public Subscription getActiveSubscription(Long userId) {
        return subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
            .orElseThrow(() -> new SubscriptionNotFoundException(userId));
    }
}
```

- [ ] **Step 4: Run tests — expect PASS**

```bash
mvn test -Dtest=SubscriptionServiceTest -q
```

Expected: `Tests run: 3, Failures: 0, Errors: 0`

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/firstclub/membership/subscription/SubscriptionService.java src/test/java/com/firstclub/membership/subscription/SubscriptionServiceTest.java
git commit -m "feat: add SubscriptionService with lifecycle management and optimistic locking"
```

---

## Task 10: Order Event Handler & Tier Evaluation Listener

**Files:**
- Create: `src/main/java/com/firstclub/membership/order/OrderProcessedEvent.java`
- Create: `src/main/java/com/firstclub/membership/order/OrderEventHandler.java`
- Create: `src/main/java/com/firstclub/membership/order/TierEvaluationListener.java`
- Test: `src/test/java/com/firstclub/membership/order/OrderEventHandlerTest.java`

- [ ] **Step 1: Create OrderProcessedEvent.java**

```java
package com.firstclub.membership.order;

public record OrderProcessedEvent(Long userId) {}
```

- [ ] **Step 2: Write failing test**

```java
// src/test/java/com/firstclub/membership/order/OrderEventHandlerTest.java
package com.firstclub.membership.order;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderEventHandlerTest {

    @Mock private UserOrderSummaryRepository summaryRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    @InjectMocks private OrderEventHandler handler;

    @Test
    void handleOrderShouldIncrementCountAndValue() {
        UserOrderSummary existing = new UserOrderSummary();
        existing.setUserId(42L);
        existing.setOrderCount(3);
        existing.setTotalOrderValue(new BigDecimal("500"));
        existing.setWindowStartDate(LocalDate.now().minusDays(5));
        existing.setUpdatedAt(LocalDateTime.now());

        when(summaryRepository.findByUserIdForUpdate(42L)).thenReturn(Optional.of(existing));
        when(summaryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handleOrder(42L, new BigDecimal("200"), null);

        assertThat(existing.getOrderCount()).isEqualTo(4);
        assertThat(existing.getTotalOrderValue()).isEqualByComparingTo("700");
        verify(eventPublisher).publishEvent(any(OrderProcessedEvent.class));
    }

    @Test
    void handleOrderShouldCreateSummaryIfNotExists() {
        when(summaryRepository.findByUserIdForUpdate(99L)).thenReturn(Optional.empty());
        when(summaryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handler.handleOrder(99L, new BigDecimal("300"), "cohort-A");

        verify(summaryRepository).save(argThat(s ->
            s.getOrderCount() == 1 &&
            s.getTotalOrderValue().compareTo(new BigDecimal("300")) == 0 &&
            "cohort-A".equals(s.getCohortId())
        ));
    }
}
```

- [ ] **Step 3: Run test — expect compile failure**

```bash
mvn test -Dtest=OrderEventHandlerTest 2>&1 | tail -10
```

Expected: `OrderEventHandler` not found.

- [ ] **Step 4: Create OrderEventHandler.java**

```java
package com.firstclub.membership.order;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderEventHandler {

    private final UserOrderSummaryRepository summaryRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void handleOrder(Long userId, BigDecimal orderValue, String cohortId) {
        UserOrderSummary summary = summaryRepository.findByUserIdForUpdate(userId)
            .orElseGet(() -> createNewSummary(userId, cohortId));

        summary.setOrderCount(summary.getOrderCount() + 1);
        summary.setTotalOrderValue(summary.getTotalOrderValue().add(orderValue));
        if (cohortId != null) {
            summary.setCohortId(cohortId);
        }
        summaryRepository.save(summary);

        eventPublisher.publishEvent(new OrderProcessedEvent(userId));
    }

    private UserOrderSummary createNewSummary(Long userId, String cohortId) {
        UserOrderSummary s = new UserOrderSummary();
        s.setUserId(userId);
        s.setOrderCount(0);
        s.setTotalOrderValue(BigDecimal.ZERO);
        s.setWindowStartDate(LocalDate.now());
        s.setCohortId(cohortId);
        s.setUpdatedAt(LocalDateTime.now());
        return s;
    }
}
```

- [ ] **Step 5: Create TierEvaluationListener.java**

```java
package com.firstclub.membership.order;

import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionService;
import com.firstclub.membership.subscription.SubscriptionStatus;
import com.firstclub.membership.subscription.SubscriptionRepository;
import com.firstclub.membership.tier.TierEvaluationEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TierEvaluationListener {

    private final TierEvaluationEngine evaluationEngine;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionService subscriptionService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderProcessed(OrderProcessedEvent event) {
        Long userId = event.userId();
        try {
            Optional<Subscription> subOpt = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);
            if (subOpt.isEmpty()) return;

            MembershipTier recommended = evaluationEngine.evaluate(userId);
            Subscription sub = subOpt.get();

            if (!recommended.getId().equals(sub.getTier().getId())) {
                log.info("Auto tier change for user {}: {} -> {}", userId,
                    sub.getTier().getName(), recommended.getName());
                subscriptionService.updateTier(sub.getId(), recommended);
            }
        } catch (Exception e) {
            log.error("Tier evaluation failed for user {}: {}", userId, e.getMessage());
        }
    }
}
```

- [ ] **Step 6: Run tests — expect PASS**

```bash
mvn test -Dtest=OrderEventHandlerTest -q
```

Expected: `Tests run: 2, Failures: 0, Errors: 0`

- [ ] **Step 7: Commit**

```bash
git add src/main/java/com/firstclub/membership/order/ src/test/java/com/firstclub/membership/order/
git commit -m "feat: add order event handler and async tier evaluation listener"
```

---

## Task 11: Scheduled Reconciliation Job & Async Config

**Files:**
- Create: `src/main/java/com/firstclub/membership/tier/TierReconciliationJob.java`
- Create: `src/main/java/com/firstclub/membership/config/AsyncConfig.java`

- [ ] **Step 1: Create AsyncConfig.java**

```java
package com.firstclub.membership.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

    @Bean(name = "tierEvaluationExecutor")
    public Executor tierEvaluationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("tier-eval-");
        executor.initialize();
        return executor;
    }

    @Bean(name = "tierReconciliationExecutor")
    public Executor tierReconciliationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(10);
        executor.setThreadNamePrefix("tier-recon-");
        executor.initialize();
        return executor;
    }
}
```

- [ ] **Step 2: Create TierReconciliationJob.java**

```java
package com.firstclub.membership.tier;

import com.firstclub.membership.plan.MembershipTier;
import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionRepository;
import com.firstclub.membership.subscription.SubscriptionService;
import com.firstclub.membership.subscription.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TierReconciliationJob {

    private final SubscriptionRepository subscriptionRepository;
    private final TierEvaluationEngine evaluationEngine;
    private final SubscriptionService subscriptionService;

    @Async("tierReconciliationExecutor")
    @Scheduled(cron = "0 0 2 * * *")
    public void run() {
        log.info("Starting tier reconciliation job");
        int page = 0;
        int pageSize = 100;
        int totalUpdated = 0;

        Page<Subscription> subs;
        do {
            subs = subscriptionRepository.findByStatus(
                SubscriptionStatus.ACTIVE, PageRequest.of(page, pageSize));

            for (Subscription sub : subs.getContent()) {
                try {
                    MembershipTier recommended = evaluationEngine.evaluate(sub.getUserId());
                    if (!recommended.getId().equals(sub.getTier().getId())) {
                        subscriptionService.updateTier(sub.getId(), recommended);
                        totalUpdated++;
                        log.info("Reconciliation: user {} tier {} -> {}",
                            sub.getUserId(), sub.getTier().getName(), recommended.getName());
                    }
                } catch (Exception e) {
                    log.error("Reconciliation failed for subscription {}: {}", sub.getId(), e.getMessage());
                }
            }
            page++;
        } while (subs.hasNext());

        log.info("Tier reconciliation complete. Updated: {}", totalUpdated);
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/main/java/com/firstclub/membership/tier/TierReconciliationJob.java src/main/java/com/firstclub/membership/config/AsyncConfig.java
git commit -m "feat: add scheduled tier reconciliation job and async thread pools"
```

---

## Task 12: REST Controllers

**Files:**
- Create: `src/main/java/com/firstclub/membership/api/PlanController.java`
- Create: `src/main/java/com/firstclub/membership/api/SubscriptionController.java`
- Create: `src/main/java/com/firstclub/membership/api/OrderController.java`
- Create: `src/main/java/com/firstclub/membership/api/AdminController.java`

- [ ] **Step 1: Create PlanController.java**

```java
package com.firstclub.membership.api;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.TierBenefitConfig;
import com.firstclub.membership.plan.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PlanController {

    private final PlanService planService;
    private final BenefitService benefitService;

    @GetMapping("/plans")
    public ResponseEntity<List<MembershipPlan>> getPlans() {
        return ResponseEntity.ok(planService.getActivePlans());
    }

    @GetMapping("/plans/{planId}/tiers")
    public ResponseEntity<List<PlanTierPricing>> getTiersForPlan(@PathVariable Long planId) {
        return ResponseEntity.ok(planService.getTiersForPlan(planId));
    }

    @GetMapping("/tiers")
    public ResponseEntity<List<MembershipTier>> getTiers() {
        return ResponseEntity.ok(planService.getActiveTiers());
    }

    @GetMapping("/tiers/{tierId}/benefits")
    public ResponseEntity<List<TierBenefitConfig>> getBenefits(@PathVariable Long tierId) {
        return ResponseEntity.ok(benefitService.getBenefitsForTier(tierId));
    }
}
```

- [ ] **Step 2: Create SubscriptionController.java**

```java
package com.firstclub.membership.api;

import com.firstclub.membership.subscription.Subscription;
import com.firstclub.membership.subscription.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    public ResponseEntity<Subscription> subscribe(@RequestBody Map<String, Long> body) {
        Subscription sub = subscriptionService.subscribe(
            body.get("userId"), body.get("planId"), body.get("tierId"));
        return ResponseEntity.status(HttpStatus.CREATED).body(sub);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Subscription> getSubscription(@PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscription(userId));
    }

    @PutMapping("/{id}/upgrade")
    public ResponseEntity<Subscription> upgrade(@PathVariable Long id,
                                                  @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(subscriptionService.upgradeTier(id, body.get("newTierId")));
    }

    @PutMapping("/{id}/downgrade")
    public ResponseEntity<Subscription> downgrade(@PathVariable Long id,
                                                    @RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(subscriptionService.downgradeTier(id, body.get("newTierId")));
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Subscription> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.cancel(id));
    }
}
```

- [ ] **Step 3: Create OrderController.java**

```java
package com.firstclub.membership.api;

import com.firstclub.membership.order.OrderEventHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderEventHandler orderEventHandler;

    @PostMapping("/events")
    public ResponseEntity<Map<String, String>> recordOrder(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        BigDecimal orderValue = new BigDecimal(body.get("orderValue").toString());
        String cohortId = body.containsKey("cohortId") ? body.get("cohortId").toString() : null;

        orderEventHandler.handleOrder(userId, orderValue, cohortId);
        return ResponseEntity.ok(Map.of("status", "processed"));
    }
}
```

- [ ] **Step 4: Create AdminController.java**

```java
package com.firstclub.membership.api;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.benefit.TierBenefitConfig;
import com.firstclub.membership.plan.*;
import com.firstclub.membership.tier.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlanService planService;
    private final BenefitService benefitService;
    private final TierCriteriaConfigRepository criteriaConfigRepository;
    private final TierRepository tierRepository;

    @PostMapping("/plans")
    public ResponseEntity<MembershipPlan> createPlan(@RequestBody Map<String, Object> body) {
        MembershipPlan plan = planService.createPlan(
            body.get("name").toString(),
            Integer.parseInt(body.get("durationDays").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }

    @PostMapping("/tiers")
    public ResponseEntity<MembershipTier> createTier(@RequestBody Map<String, Object> body) {
        MembershipTier tier = planService.createTier(
            body.get("name").toString(),
            Integer.parseInt(body.get("level").toString()));
        return ResponseEntity.status(HttpStatus.CREATED).body(tier);
    }

    @PutMapping("/pricing/{planId}/{tierId}")
    public ResponseEntity<PlanTierPricing> setPricing(@PathVariable Long planId,
                                                        @PathVariable Long tierId,
                                                        @RequestBody Map<String, Object> body) {
        BigDecimal price = new BigDecimal(body.get("price").toString());
        return ResponseEntity.ok(planService.setPricing(planId, tierId, price));
    }

    @PostMapping("/tiers/{tierId}/criteria")
    public ResponseEntity<TierCriteriaConfig> addCriteria(@PathVariable Long tierId,
                                                           @RequestBody Map<String, Object> body) {
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        TierCriteriaConfig config = new TierCriteriaConfig();
        config.setTier(tier);
        config.setCriteriaType(CriteriaType.valueOf(body.get("criteriaType").toString()));
        config.setOperator(CriteriaOperator.valueOf(body.get("operator").toString()));
        if (body.containsKey("thresholdValue")) {
            config.setThresholdValue(new BigDecimal(body.get("thresholdValue").toString()));
        }
        config.setWindowDays(body.containsKey("windowDays") ?
            Integer.parseInt(body.get("windowDays").toString()) : 30);
        if (body.containsKey("cohortId")) {
            config.setCohortId(body.get("cohortId").toString());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(criteriaConfigRepository.save(config));
    }

    @PostMapping("/tiers/{tierId}/benefits")
    public ResponseEntity<TierBenefitConfig> addBenefit(@PathVariable Long tierId,
                                                          @RequestBody Map<String, Object> body) {
        MembershipTier tier = tierRepository.findById(tierId)
            .orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));
        BenefitType benefitType = BenefitType.valueOf(body.get("benefitType").toString());
        BigDecimal value = body.containsKey("value") ?
            new BigDecimal(body.get("value").toString()) : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(
            benefitService.addBenefit(tier, benefitType, value));
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/firstclub/membership/api/
git commit -m "feat: add REST controllers for plans, subscriptions, orders, and admin"
```

---

## Task 13: Data Initializer (Local Profile Seed Data)

**Files:**
- Create: `src/main/java/com/firstclub/membership/config/DataInitializer.java`

- [ ] **Step 1: Create DataInitializer.java**

```java
package com.firstclub.membership.config;

import com.firstclub.membership.benefit.BenefitService;
import com.firstclub.membership.benefit.BenefitType;
import com.firstclub.membership.plan.*;
import com.firstclub.membership.tier.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@Profile("local")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PlanService planService;
    private final BenefitService benefitService;
    private final TierCriteriaConfigRepository criteriaConfigRepository;

    @Override
    public void run(String... args) {
        if (!planService.getActivePlans().isEmpty()) {
            log.info("Seed data already present, skipping.");
            return;
        }

        // Plans
        MembershipPlan monthly = planService.createPlan("Monthly", 30);
        MembershipPlan quarterly = planService.createPlan("Quarterly", 90);
        MembershipPlan yearly = planService.createPlan("Yearly", 365);

        // Tiers
        MembershipTier silver = planService.createTier("SILVER", 1);
        MembershipTier gold = planService.createTier("GOLD", 2);
        MembershipTier platinum = planService.createTier("PLATINUM", 3);

        // Pricing matrix
        planService.setPricing(monthly.getId(), silver.getId(), new BigDecimal("99"));
        planService.setPricing(monthly.getId(), gold.getId(), new BigDecimal("199"));
        planService.setPricing(monthly.getId(), platinum.getId(), new BigDecimal("399"));
        planService.setPricing(quarterly.getId(), silver.getId(), new BigDecimal("249"));
        planService.setPricing(quarterly.getId(), gold.getId(), new BigDecimal("499"));
        planService.setPricing(quarterly.getId(), platinum.getId(), new BigDecimal("999"));
        planService.setPricing(yearly.getId(), silver.getId(), new BigDecimal("799"));
        planService.setPricing(yearly.getId(), gold.getId(), new BigDecimal("1599"));
        planService.setPricing(yearly.getId(), platinum.getId(), new BigDecimal("2999"));

        // Gold criteria: orderCount > 5 OR orderValue > 2000 (30-day window)
        TierCriteriaConfig goldCount = new TierCriteriaConfig();
        goldCount.setTier(gold);
        goldCount.setCriteriaType(CriteriaType.ORDER_COUNT);
        goldCount.setOperator(CriteriaOperator.OR);
        goldCount.setThresholdValue(new BigDecimal("5"));
        goldCount.setWindowDays(30);
        criteriaConfigRepository.save(goldCount);

        TierCriteriaConfig goldValue = new TierCriteriaConfig();
        goldValue.setTier(gold);
        goldValue.setCriteriaType(CriteriaType.ORDER_VALUE);
        goldValue.setOperator(CriteriaOperator.OR);
        goldValue.setThresholdValue(new BigDecimal("2000"));
        goldValue.setWindowDays(30);
        criteriaConfigRepository.save(goldValue);

        // Platinum criteria: orderCount > 20 AND orderValue > 10000 (30-day window)
        TierCriteriaConfig platCount = new TierCriteriaConfig();
        platCount.setTier(platinum);
        platCount.setCriteriaType(CriteriaType.ORDER_COUNT);
        platCount.setOperator(CriteriaOperator.AND);
        platCount.setThresholdValue(new BigDecimal("20"));
        platCount.setWindowDays(30);
        criteriaConfigRepository.save(platCount);

        TierCriteriaConfig platValue = new TierCriteriaConfig();
        platValue.setTier(platinum);
        platValue.setCriteriaType(CriteriaType.ORDER_VALUE);
        platValue.setOperator(CriteriaOperator.AND);
        platValue.setThresholdValue(new BigDecimal("10000"));
        platValue.setWindowDays(30);
        criteriaConfigRepository.save(platValue);

        // Benefits
        benefitService.addBenefit(silver, BenefitType.FREE_DELIVERY, null);

        benefitService.addBenefit(gold, BenefitType.FREE_DELIVERY, null);
        benefitService.addBenefit(gold, BenefitType.EXTRA_DISCOUNT, new BigDecimal("10"));

        benefitService.addBenefit(platinum, BenefitType.FREE_DELIVERY, null);
        benefitService.addBenefit(platinum, BenefitType.EXTRA_DISCOUNT, new BigDecimal("15"));
        benefitService.addBenefit(platinum, BenefitType.PRIORITY_SUPPORT, null);

        log.info("Seed data loaded: 3 plans, 3 tiers, 9 pricing rows, 2 criteria sets, 6 benefits");
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/main/java/com/firstclub/membership/config/DataInitializer.java
git commit -m "feat: add local profile seed data initializer"
```

---

## Task 14: Integration Test & Full Run Verification

**Files:**
- Create: `src/test/java/com/firstclub/membership/api/PlanControllerIntegrationTest.java`

- [ ] **Step 1: Write integration test**

```java
package com.firstclub.membership.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class PlanControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getPlansReturns200WithSeededData() throws Exception {
        mockMvc.perform(get("/api/v1/plans"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].name").value("Monthly"));
    }

    @Test
    void getTiersReturns200WithThreeTiers() throws Exception {
        mockMvc.perform(get("/api/v1/tiers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void subscribeAndGetSubscriptionFullFlow() throws Exception {
        // Get plan and tier IDs first
        String plansJson = mockMvc.perform(get("/api/v1/plans"))
            .andReturn().getResponse().getContentAsString();

        // Subscribe user 1 to plan 1, tier 1 (Silver Monthly)
        mockMvc.perform(post("/api/v1/subscriptions")
                .contentType("application/json")
                .content("{\"userId\":1,\"planId\":1,\"tierId\":1}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.userId").value(1));

        // Get subscription
        mockMvc.perform(get("/api/v1/subscriptions/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));

        // Record order event
        mockMvc.perform(post("/api/v1/orders/events")
                .contentType("application/json")
                .content("{\"userId\":1,\"orderValue\":500}"))
            .andExpect(status().isOk());
    }
}
```

- [ ] **Step 2: Run all tests**

```bash
mvn test -q
```

Expected: All tests pass. Output ends with `BUILD SUCCESS`.

- [ ] **Step 3: Run the app and verify H2 console**

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Expected: App starts. Verify at http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:membershipdb`).

Run sample cURL:
```bash
curl -s http://localhost:8080/api/v1/plans | python3 -m json.tool
```
Expected: JSON array with 3 plans (Monthly, Quarterly, Yearly), each with `id`, `name`, `durationDays`, `active`.

- [ ] **Step 4: Final commit**

```bash
git add src/test/
git commit -m "feat: add integration tests and verify full app startup"
```

---

## Self-Review Results

**Spec coverage check:**
- ✅ Plans (Monthly/Quarterly/Yearly) — Task 1, 3, 13
- ✅ Tiers (Silver/Gold/Platinum) with levels — Task 3, 13
- ✅ Plan × Tier pricing matrix — Task 3, 8, 13
- ✅ Benefits per tier (FREE_DELIVERY, EXTRA_DISCOUNT, EXCLUSIVE_DEALS, PRIORITY_SUPPORT) — Task 4, 8
- ✅ Subscribe to plan + tier — Task 9, 12
- ✅ Upgrade, downgrade, cancel subscription — Task 9, 12
- ✅ Track subscription + expiry — Task 5, 9
- ✅ Configurable tier criteria (ORDER_COUNT, ORDER_VALUE, COHORT) — Task 4, 7
- ✅ AND/OR criteria combining — Task 7
- ✅ Auto tier promotion/demotion on order event — Task 10
- ✅ Nightly reconciliation job — Task 11
- ✅ Optimistic locking on Subscription — Task 5, 9
- ✅ Pessimistic lock on UserOrderSummary — Task 5
- ✅ H2 (local) + MySQL (prod) profiles — Task 1
- ✅ Flyway migrations — Task 2
- ✅ RFC 7807 error responses — Task 6
- ✅ Admin APIs for config — Task 12
- ✅ Seed data — Task 13

**No placeholders found.** All code blocks are complete.

**Type consistency verified:** `MembershipTier`, `MembershipPlan`, `PlanTierPricing`, `Subscription`, `UserOrderSummary`, `TierCriteriaConfig`, `TierBenefitConfig` — all names consistent across tasks.
