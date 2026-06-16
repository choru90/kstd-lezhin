INSERT INTO coin_inventory (id, total, remaining) VALUES (1, 900, 900);

INSERT INTO coupon (coupon_type, winner_count, required_coin_count) VALUES ('ONE_DAY', 3, 1), ('THREE_DAY', 3, 2);

-- 동시성 테스트용 사용자 1000명 + holding 시드 (재귀 CTE)
-- MySQL 기본 cte_max_recursion_depth(1000) 경계 회피를 위해 한도를 충분히 올린다.
SET SESSION cte_max_recursion_depth = 100000;
INSERT INTO member (name)
WITH RECURSIVE seq (n) AS (
    SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 1000
)
SELECT CONCAT('member-', n) FROM seq;

INSERT INTO member_coin_holding (member_id, held, applied)
SELECT id, 0, 0 FROM member;
