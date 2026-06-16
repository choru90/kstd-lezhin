# 휴가 쿠폰 추첨 응모 시스템

키다리스튜디오·레진엔터테인먼트 백엔드 기술과제. 코인 900개를 동시성 환경에서
음수 없이 정확히 차감하고, 그 코인으로 휴가 쿠폰에 응모/취소/조회하는 시스템.

## 기술 스택
- **개발 언어:** Kotlin 1.9.25 (JVM 17 타깃)
- **프레임워크:** Spring Boot 3.3.5, Spring Data JPA
- **RDBMS:** MySQL 8 (스키마/DDL은 Flyway가 버전 관리: `app/src/main/resources/db/migration`)
- **빌드:** Gradle (Kotlin DSL) 멀티모듈 / **테스트:** JUnit5, MockK, Testcontainers
- **문서:** springdoc-openapi (Swagger UI)

## 아키텍처 — 모듈러 모놀리스
도메인 간 의존이 **제로**인 모듈러 모놀리스. `member`·`coin`·`coupon`은 서로를 모르며
`common`에만 의존한다. `app`이 합성 루트로서 REST 어댑터 + 오케스트레이터(트랜잭션 경계)를 담당한다.

```
        ┌─ member ─┐
common ─┼─ coin   ─┤   (세 도메인은 서로 모르고 common 에만 의존)
        └─ coupon ─┘
             │
            app             (전 도메인 조립 · REST 어댑터 · 오케스트레이션/트랜잭션 경계)
```
→ 각 도메인은 그대로 마이크로서비스로 추출 가능 (MSA 확장 경로는 아래 참고).

## 동시성 설계 (핵심)
두 종류의 한정 자원 경합에 각각 알맞은 전략을 적용했다.

| 경로 | 전략 | 이유 |
|---|---|---|
| 코인 획득 | **원자적 조건부 UPDATE** (`UPDATE ... SET remaining = remaining - 1 WHERE remaining >= 1`) | 음수 원천 차단, 단일 재고 row가 전역 직렬화 지점 = "모든 요청 순차 처리" |
| 쿠폰 응모/취소 | **비관적 락** (holding row `SELECT ... FOR UPDATE`) | 보유/응모 정합성(free = held − applied) 계산 후 갱신 |

- DB CHECK 제약(`remaining >= 0`, `applied <= held`)을 2차 안전망으로 이중 보장.
- 동시성 검증: `CoinConcurrencyTest` — 1000 동시 획득 시 **정확히 900 발급 / remaining = 0 / 음수 0회**, 단일 사용자 20 동시 획득 시 **보유 정확히 3**.

### 벤치마크 — B(원자 UPDATE) vs A(비관적 락)
동일 시나리오(1000 동시 코인 획득, 64 스레드)를 두 전략으로 측정 (`StrategyBenchmarkTest`). 두 전략 모두 정확히 900개를 발급하며, 처리 시간은:

| 전략 | 1000 동시 획득 처리시간 | 발급 수 |
|---|---|---|
| B. 원자적 조건부 UPDATE (운영 채택) | **약 10,900ms** | 900 (정확) |
| A. 비관적 락 SELECT ... FOR UPDATE | **약 10,000ms** | 900 (정확) |

**해석:** 두 전략의 처리시간은 사실상 동률이다(측정 노이즈 범위 내). 이유는 명확하다 — 코인 재고가 **단일 row**이므로 어떤 전략을 쓰든 모든 획득 요청이 그 row에서 직렬화되어, 락 방식의 차이보다 **단일 row 직렬화 자체가 처리시간을 지배**하기 때문이다. (요구사항의 "모든 요청 순차 처리"가 구조적으로 보장되는 셈이다.)

따라서 운영 전략으로 **B(원자적 UPDATE)** 를 택한 근거는 *성능 우위*가 아니라 다음과 같다:
- **정확성:** `WHERE remaining >= 1` 로 음수를 SQL 레벨에서 원천 차단 — 애플리케이션 로직 실수와 무관하게 음수 불가.
- **단순성:** 명시적 락 조회·해제 없이 단일 문장으로 차감 → 락 관리 코드 부재, 데드락 가능성 없음, 왕복(round-trip) 1회.
- A(비관적 락)는 `SELECT ... FOR UPDATE` → 검증 → `UPDATE`로 왕복이 더 많고 락 보유 구간이 길지만, 본 시나리오처럼 직렬화가 지배적이면 그 차이가 묻힌다.

> 실제 대규모 트래픽에서 이 단일 row가 병목이 된다면, 재고를 N개 샤드로 쪼개(분산 카운터) 경합을 분산하거나 Redis 원자 연산으로 옮기는 것이 다음 단계다. (측정값은 실행 환경·Testcontainers 오버헤드에 따라 달라질 수 있음)

## 실행 방법
```bash
# 1) MySQL 기동
docker compose up -d mysql
# 2) 애플리케이션 실행 (Flyway가 스키마 + 시드 자동 적용)
./gradlew :app:bootRun
# 3) 전체 테스트 (동시성·벤치마크 포함, Docker 필요 — Testcontainers가 MySQL 자동 기동)
./gradlew build
```

## API Documentation
앱 기동 후 **Swagger UI:** http://localhost:8080/swagger-ui.html

| # | API | 메서드 / 경로 |
|---|---|---|
| 1 | 코인 획득 | `POST /api/coins` |
| 2 | 사용자 코인 수량 조회 | `GET /api/members/{id}/coins` |
| 3 | 전체 코인 현황 조회 | `GET /api/coins` |
| 4 | 쿠폰 응모 | `POST /api/coupons/{couponId}/entries` |
| 5 | 응모 취소 | `DELETE /api/coupons/{couponId}/entries` |
| 6 | 사용자 응모 현황 조회 | `GET /api/members/{id}/entries` |
| 7 | 쿠폰별 응모 현황 조회 | `GET /api/coupons/{couponId}/entries` |

오류 응답은 `{timestamp, traceId, code, message, path}` 일관 포맷이며, 요청별 `traceId`가
로그·응답 헤더(`X-Trace-Id`)·body에 함께 노출되어 오류를 추적할 수 있다.

## 의도적 제외 범위
실제 추첨/당첨자 선정, 추첨 기간 스케줄러, 인증/인가는 API 목록·요구사항에 없어 제외했다.
("추첨 전까지 회수"는 응모 취소로 충족, 사용자는 `memberId` 파라미터로 식별.)

## MSA 확장 경로
도메인 간 의존이 없어 각 모듈을 독립 서비스로 추출 가능하다. app 오케스트레이터는
도메인별 DB가 분리되는 순간 Outbox + Kafka 기반 **Saga 오케스트레이터**로 진화한다.
코인 초고경합은 Redis 원자 연산/분산 락으로 다중 인스턴스 확장 가능하다.

## 회고 및 아키텍처 트레이드오프 (Trade-off)

### 1. 조건부 업데이트(Row Lock)와 커넥션 풀(Connection Pool) 고갈에 대한 고민
* **현상 및 장점**:
  - `MemberCoinHoldingRepository`의 조건부 업데이트(`UPDATE ... WHERE held < 3`)를 통해 데이터베이스 레벨의 행 잠금(Row Lock)을 획득하여 동시성 문제를 별도의 외부 락 시스템 없이 직관적이고 안전하게 해결했습니다.
* **트레이드오프(Trade-off) 및 우려점**:
  - 이 방식은 동일한 회원이 악의적인 목적(예: 매크로 어뷰징 등)으로 초고빈도의 동시 획득 요청을 보낼 경우, 행 잠금을 획득하기 위해 대기하는 데이터베이스 커넥션들이 릴리즈되지 않고 붙잡혀 **커넥션 풀 고갈(Connection Pool Exhaustion)** 현상을 초래할 위험이 있습니다.
* **현재 분산 락(Distributed Lock) 등을 미도입한 사유**:
  - 본 비즈니스 요구사항상 단일 유저가 단시간에 코인을 수십 회 이상 연속해서 획득하는 시나리오는 극히 드물며, 발생 빈도가 낮은 경로라고 판단했습니다. 이에 따라 과도한 조기 최적화(Premature Optimization)와 추가 인프라(Redis 등) 도입으로 인한 아키텍처 복잡성을 낮추기 위해 단순하고 확실한 데이터베이스 레벨의 제약 및 잠금을 유지했습니다.
* **향후 개선 계획**:
  - 만약 실서비스 운영 환경에서 동일 유저가 유발하는 초고빈도 요청의 경합 가능성이 감지되거나 이를 보다 안전하게 예방해야 한다면, Redis 분산 락(Redisson 등)을 도입하여 데이터베이스 커넥션을 획득하기 전에 애플리케이션 입구에서 빠르게 실패(Fail-Fast) 처리하도록 커넥션 풀 보호 장치를 마련할 예정입니다.
# kstd-lezhin
